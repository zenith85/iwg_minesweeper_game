package com.example.iwg_mine_sweeper.minesweeper

import kotlin.random.Random

class Board(
    val width: Int,
    val height: Int,
    private val mines: Int,
    seed: Long = System.currentTimeMillis()
) {
    private val rng = Random(seed)
    private var grid: Array<Array<Cell>> = Array(height) { y ->
        Array(width) { x -> Cell(x, y) }
    }

    init {
        placeMines()
        computeNeighbors()
    }

    fun cells(): List<List<Cell>> = grid.map { it.toList() }

    fun reveal(x: Int, y: Int) {
        if (!inBounds(x, y)) return
        val c = grid[y][x]
        if (c.isRevealed || c.isFlagged) return
        grid[y][x] = c.copy(isRevealed = true)
        if (c.isMine) return
        if (c.neighborMines == 0) {
            neighbors(x, y).forEach { (nx, ny) -> reveal(nx, ny) }
        }
    }

    fun toggleFlag(x: Int, y: Int) {
        if (!inBounds(x, y)) return
        val c = grid[y][x]
        if (c.isRevealed) return
        grid[y][x] = c.copy(isFlagged = !c.isFlagged)
    }

    fun isWin(): Boolean {
        var covered = 0
        for (row in grid) for (cell in row) if (!cell.isRevealed) covered++
        return covered == mines
    }

    fun isLose(): Boolean {
        for (row in grid) for (cell in row) if (cell.isRevealed && cell.isMine) return true
        return false
    }

    fun reset(seed: Long = System.currentTimeMillis()) {
        val b = Board(width, height, mines, seed)
        this.grid = b.grid
    }

    private fun placeMines() {
        var placed = 0
        while (placed < mines) {
            val x = rng.nextInt(width)
            val y = rng.nextInt(height)
            val c = grid[y][x]
            if (!c.isMine) {
                grid[y][x] = c.copy(isMine = true)
                placed++
            }
        }
    }

    private fun computeNeighbors() {
        for (y in 0 until height) {
            for (x in 0 until width) {
                val c = grid[y][x]
                if (c.isMine) {
                    grid[y][x] = c
                    continue
                }
                val count = neighbors(x, y).count { (nx, ny) -> grid[ny][nx].isMine }
                grid[y][x] = c.copy(neighborMines = count)
            }
        }
    }

    private fun neighbors(x: Int, y: Int): List<Pair<Int, Int>> =
        buildList {
            for (dy in -1..1) for (dx in -1..1) {
                if (dx == 0 && dy == 0) continue
                val nx = x + dx
                val ny = y + dy
                if (inBounds(nx, ny)) add(nx to ny)
            }
        }

    private fun inBounds(x: Int, y: Int): Boolean =
        x in 0 until width && y in 0 until height
}
