package com.example.iwg_mine_sweeper.minesweeper

import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class Level(val w:Int,val h:Int,val m:Int)

class MinesweeperViewModel:ViewModel(){
    private var board=Board(width=12,height=16,mines=24)

    var uiCells by mutableStateOf(board.cells());private set
    var totalMines by mutableStateOf(24);private set

    var campaignMode by mutableStateOf(false);private set
    var lostNow by mutableStateOf(false);private set
    var wonNow by mutableStateOf(false);private set
    var winMessage by mutableStateOf("");private set

    fun flagsPlaced():Int=uiCells.sumOf{row->row.count{it.isFlagged}}
    fun remainingMines():Int=(totalMines-flagsPlaced()).coerceAtLeast(0)

    private val campaignLevels = listOf(
        Level(3, 3, 2),   // 3x3 -> 2 mines (change this number)
        Level(4, 4, 4),   // 4x4 -> 4 mines
        Level(6, 6, 9),   // 6x6 -> 9 mines
        Level(8, 8, 16),  // 8x8 -> 16 mines
        Level(12, 12, 32),   // 8x8 -> 16 mines
        Level(16, 16, 64)
    )

    private var campaignIndex=0

    private var publishJob:Job?=null
    private var lastActionMs=0L
    private val minIntervalMs=120L

    fun setCustomMode(){campaignMode=false}

    fun newGame(width:Int,height:Int,mines:Int){
        campaignMode=false
        totalMines=mines
        board=Board(width=width,height=height,mines=mines)
        requestPublish()
    }

    fun startCampaign(){
        campaignMode=true
        campaignIndex=0
        applyLevel(campaignLevels[campaignIndex])
    }

    private fun nextCampaignLevel(){
        if(campaignIndex<campaignLevels.lastIndex)campaignIndex+=1
        applyLevel(campaignLevels[campaignIndex])
    }

    private fun resetCampaignToStart(){
        campaignIndex=0
        applyLevel(campaignLevels[campaignIndex])
    }

    private fun applyLevel(l:Level){
        totalMines=l.m
        board=Board(width=l.w,height=l.h,mines=l.m)
        requestPublish()
    }

    fun onReveal(x:Int,y:Int){
        if(!acceptAction())return
        board.reveal(x,y)
        if(board.isLose()){
            lostNow=true
            requestPublish()
            return
        }
        if(board.isWin()){
            if(campaignMode){
                val atLast=campaignIndex==campaignLevels.lastIndex
                val next=campaignLevels.getOrNull(campaignIndex+1)
                winMessage=if(atLast) "Campaign complete! Restarting at 3×3." else "Level cleared! Next: ${next!!.w}×${next.h} (${next.m} mines)"
            }else{
                winMessage="You win! Same board will restart."
            }
            wonNow=true
            requestPublish()
            return
        }
        requestPublish()
    }

    fun onFlag(x:Int,y:Int){
        if(!acceptAction())return
        board.toggleFlag(x,y)
        requestPublish()
    }

    fun acknowledgeLoss(){
        if(campaignMode)resetCampaignToStart() else board=Board(width=board.width,height=board.height,mines=totalMines)
        lostNow=false
        requestPublish()
    }

    fun acknowledgeWin(){
        if(campaignMode){
            val atLast=campaignIndex==campaignLevels.lastIndex
            if(atLast)resetCampaignToStart() else nextCampaignLevel()
        }else{
            board=Board(width=board.width,height=board.height,mines=totalMines)
            requestPublish()
        }
        wonNow=false
        winMessage=""
    }

    fun isWin()=board.isWin()
    fun isLose()=board.isLose()

    private fun requestPublish(){
        publishJob?.cancel()
        publishJob=viewModelScope.launch{
            delay(120)
            uiCells=board.cells()
        }
    }

    private fun acceptAction():Boolean{
        val now=SystemClock.elapsedRealtime()
        if(now-lastActionMs<minIntervalMs)return false
        lastActionMs=now
        return true
    }
}
