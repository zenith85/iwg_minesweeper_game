package com.example.iwg_mine_sweeper

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iwg_mine_sweeper.minesweeper.Cell
import com.example.iwg_mine_sweeper.minesweeper.MinesweeperViewModel

class MainActivity : ComponentActivity() {
    private val vm by viewModels<MinesweeperViewModel>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MinesweeperScreen(vm) }
    }
}

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun MinesweeperScreen(vm: MinesweeperViewModel) {
    val grid = vm.uiCells
    val rows = grid.size.coerceAtLeast(1)
    val cols = grid.firstOrNull()?.size ?: 1

    var showModeDialog by remember { mutableStateOf(true) }
    var showSizeDialog by remember { mutableStateOf(false) }

    var wText by remember { mutableStateOf("12") }
    var hText by remember { mutableStateOf("16") }
    var mText by remember { mutableStateOf("24") }

    val w = wText.toIntOrNull()
    val h = hText.toIntOrNull()
    val m = mText.toIntOrNull()
    val minW = 3
    val minH = 3
    val maxW = 60
    val maxH = 40
    val valid = w != null && h != null && m != null &&
            w in minW..maxW && h in minH..maxH &&
            m in 1 until (w * h)

    if (showModeDialog) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Select mode") },
            text = { Text("Choose how you want to play.") },
            confirmButton = {
                Button(onClick = {
                    vm.setCustomMode()
                    showModeDialog = false
                    showSizeDialog = true
                }) { Text("Custom") }
            },
            dismissButton = {
                Button(onClick = {
                    showModeDialog = false
                    showSizeDialog = false
                    vm.startCampaign()
                }) { Text("Campaign") }
            }
        )
    }

    if (showSizeDialog) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("New game") },
            text = {
                Column {
                    Text("Choose board size and mines")
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = wText,
                            onValueChange = { wText = it.filter(Char::isDigit).take(2) },
                            label = { Text("Width") },
                            singleLine = true,
                            modifier = Modifier.width(120.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        OutlinedTextField(
                            value = hText,
                            onValueChange = { hText = it.filter(Char::isDigit).take(2) },
                            label = { Text("Height") },
                            singleLine = true,
                            modifier = Modifier.width(120.dp)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = mText,
                        onValueChange = { mText = it.filter(Char::isDigit).take(4) },
                        label = { Text("Mines") },
                        singleLine = true,
                        modifier = Modifier.width(180.dp)
                    )
                    if (!valid) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Width $minW-$maxW, Height $minH-$maxH, Mines < width×height",
                            style = TextStyle(fontSize = 12.sp, color = Color.Red)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = valid,
                    onClick = {
                        vm.newGame(w!!, h!!, m!!)
                        showSizeDialog = false
                    }
                ) { Text("Start") }
            }
        )
    }
    if (vm.lostNow) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("You lost") },
            text = { Text(if (vm.campaignMode) "Mine detonated. Campaign resets to 3×3." else "Mine detonated.") },
            confirmButton = {
                Button(onClick = { vm.acknowledgeLoss() }) { Text("OK") }
            }
        )
    }
    if (vm.wonNow) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Congratulations!") },
            text = { Text(vm.winMessage) },
            confirmButton = {
                Button(onClick = { vm.acknowledgeWin() }) { Text("OK") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier=Modifier
                .fillMaxWidth()
                .background(Color(0xFFF5F5F5))
                .padding(horizontal=12.dp,vertical=8.dp),
            verticalAlignment=Alignment.CenterVertically,
            horizontalArrangement=Arrangement.Center
        ){
            Text(
                text="Mines left: ${vm.remainingMines()}",
                style=TextStyle(fontSize=18.sp,fontWeight=FontWeight.Bold)
            )
        }
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val cellW = maxWidth / cols
            val cellH = maxHeight / rows
            val cellSize = if (cellW < cellH) cellW else cellH

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column {
                    for (y in 0 until rows) {
                        Row {
                            for (x in 0 until cols) {
                                CellView(
                                    cell = grid[y][x],
                                    size = cellSize,
                                    onTap = { vm.onReveal(x, y) },
                                    onLongPress = { vm.onFlag(x, y) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CellView(
    cell: Cell,
    size: Dp,
    onTap: () -> Unit,
    onLongPress: () -> Unit
) {
    var lastTap by remember { mutableStateOf(0L) }
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp)

    val bg = if (cell.isRevealed) Color.White else Color(0xFFE5E5E5)

    val isNumber = cell.isRevealed && !cell.isMine && cell.neighborMines > 0
    val text = when {
        cell.isRevealed && cell.isMine -> "X"
        isNumber -> cell.neighborMines.toString()
        cell.isFlagged -> "⚑"
        else -> ""
    }

    val textColor = when {
        cell.isRevealed && cell.isMine -> Color.Black
        isNumber -> Color.Black
        cell.isFlagged -> Color(0xFF303030)
        else -> Color.Transparent
    }

    val textStyle = when (text) {
        "X" -> TextStyle(fontSize = (size.value * 0.7f).sp, fontWeight = FontWeight.Black)
        "⚑" -> TextStyle(fontSize = (size.value * 0.6f).sp, fontWeight = FontWeight.SemiBold)
        else -> TextStyle(fontSize = (size.value * 0.65f).sp, fontWeight = FontWeight.Bold)
    }

    Box(
        modifier = Modifier
            .size(size)
            .border(1.dp, Color(0xFF8E8E8E), shape)
            .background(bg, shape)
            .pointerInput(cell) {
                detectTapGestures(
                    onTap = {
                        val now = android.os.SystemClock.elapsedRealtime()
                        if (now - lastTap > 120) {
                            lastTap = now
                            onTap()
                        }
                    },
                    onLongPress = { onLongPress() }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        if (text.isNotEmpty()) {
            Text(text = text, style = textStyle, color = textColor)
        }
    }
}


