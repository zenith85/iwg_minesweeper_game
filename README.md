# iwg_minesweeper_game
Android Minesweeper for e-ink and phones. Compose UI. Custom mode+Campaign mode with auto level-up.
## Features
- Custom board: choose Width×Height and Mines
- Campaign: 3×3→4×4→6×6→8×8; win advances, detonate resets to 3×3
- E-ink friendly: input debounce+update throttle
- Tap=reveal, Long-press=flag
- Hidden tiles=light gray; revealed=white; detonated mine shows X
- Top bar shows remaining mines (flags subtracted)
## Build
- Min SDK 24, Kotlin, Jetpack Compose Material3
- Open in Android Studio, run the `app` configuration
## Change Defaults (exact files)
- Custom dialog default mines text: `app/src/main/java/com/example/iwg_mine_sweeper/MainActivity.kt` inside `MinesweeperScreen`, variable `var mText`
- Campaign levels (size+mines): `app/src/main/java/com/example/iwg_mine_sweeper/minesweeper/MinesweeperViewModel.kt`, list `private val campaignLevels`
## Code Map
app/src/main/java/com/example/iwg_mine_sweeper/MainActivity.kt → UI (dialogs, board grid, cells)
app/src/main/java/com/example/iwg_mine_sweeper/minesweeper/Cell.kt → data class for a tile
app/src/main/java/com/example/iwg_mine_sweeper/minesweeper/Board.kt → game logic (mines, neighbors, reveal/flag)
app/src/main/java/com/example/iwg_mine_sweeper/minesweeper/MinesweeperViewModel.kt → state, custom/campaign flow, win/lose dialogs, throttling
## Controls
- Tap cell: reveal
- Long-press cell: toggle flag
## Dialogs
- Mode picker: Custom or Campaign
- Custom: Width/Height/Mines fields
- Win: shows next step (or restart)
- Lose: shows reset note; OK resets (campaign to 3×3)
## Notes
- Remaining mines=Total mines−Flags placed
- To change tile colors, edit `CellView` in `MainActivity.kt`
## License
MIT (or your choice)
