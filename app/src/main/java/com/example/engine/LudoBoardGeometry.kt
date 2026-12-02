package com.example.engine

import com.example.model.PlayerColor
import com.example.model.TokenState

data class GridCell(val row: Int, val col: Int)

data class BoardPoint(val row: Float, val col: Float)

object LudoBoardGeometry {

    const val GRID_SIZE = 15

    /**
     * 52 outer track squares ordered clockwise starting from Red's start tile at (6, 1).
     */
    val mainTrack: List<GridCell> = listOf(
        // 0..4: Red arm top row moving right
        GridCell(6, 1), GridCell(6, 2), GridCell(6, 3), GridCell(6, 4), GridCell(6, 5),
        // 5..10: Top arm left col moving up
        GridCell(5, 6), GridCell(4, 6), GridCell(3, 6), GridCell(2, 6), GridCell(1, 6), GridCell(0, 6),
        // 11..12: Top bridge
        GridCell(0, 7), GridCell(0, 8),
        // 13..17: Top arm right col moving down (13 is Green start)
        GridCell(1, 8), GridCell(2, 8), GridCell(3, 8), GridCell(4, 8), GridCell(5, 8),
        // 18..23: Right arm top row moving right
        GridCell(6, 9), GridCell(6, 10), GridCell(6, 11), GridCell(6, 12), GridCell(6, 13), GridCell(6, 14),
        // 24..25: Right bridge
        GridCell(7, 14), GridCell(8, 14),
        // 26..30: Right arm bottom row moving left (26 is Yellow start)
        GridCell(8, 13), GridCell(8, 12), GridCell(8, 11), GridCell(8, 10), GridCell(8, 9),
        // 31..36: Bottom arm right col moving down
        GridCell(9, 8), GridCell(10, 8), GridCell(11, 8), GridCell(12, 8), GridCell(13, 8), GridCell(14, 8),
        // 37..38: Bottom bridge
        GridCell(14, 7), GridCell(14, 6),
        // 39..43: Bottom arm left col moving up (39 is Blue start)
        GridCell(13, 6), GridCell(12, 6), GridCell(11, 6), GridCell(10, 6), GridCell(9, 6),
        // 44..49: Left arm bottom row moving left
        GridCell(8, 5), GridCell(8, 4), GridCell(8, 3), GridCell(8, 2), GridCell(8, 1), GridCell(8, 0),
        // 50..51: Left bridge
        GridCell(7, 0), GridCell(6, 0)
    )

    /**
     * Colored start tiles on the main track (0, 13, 26, 39) and Star safe tiles (8, 21, 34, 47).
     */
    val startTrackIndices: Map<Int, PlayerColor> = mapOf(
        0 to PlayerColor.RED,
        13 to PlayerColor.GREEN,
        26 to PlayerColor.YELLOW,
        39 to PlayerColor.BLUE
    )

    val starTrackIndices: Set<Int> = setOf(8, 21, 34, 47)

    val allSafeTrackIndices: Set<Int> = startTrackIndices.keys + starTrackIndices

    /**
     * 5-tile Home Stretch per color (progress 51..55).
     */
    val homeStretches: Map<PlayerColor, List<GridCell>> = mapOf(
        PlayerColor.RED to listOf(
            GridCell(7, 1), GridCell(7, 2), GridCell(7, 3), GridCell(7, 4), GridCell(7, 5)
        ),
        PlayerColor.GREEN to listOf(
            GridCell(1, 7), GridCell(2, 7), GridCell(3, 7), GridCell(4, 7), GridCell(5, 7)
        ),
        PlayerColor.YELLOW to listOf(
            GridCell(7, 13), GridCell(7, 12), GridCell(7, 11), GridCell(7, 10), GridCell(7, 9)
        ),
        PlayerColor.BLUE to listOf(
            GridCell(13, 7), GridCell(12, 7), GridCell(11, 7), GridCell(10, 7), GridCell(9, 7)
        )
    )

    /**
     * Yard slot center coordinates in grid units (0..15).
     */
    private val yardPoints: Map<PlayerColor, List<BoardPoint>> = mapOf(
        PlayerColor.RED to listOf(
            BoardPoint(2.0f, 2.0f), BoardPoint(2.0f, 4.0f),
            BoardPoint(4.0f, 2.0f), BoardPoint(4.0f, 4.0f)
        ),
        PlayerColor.GREEN to listOf(
            BoardPoint(2.0f, 11.0f), BoardPoint(2.0f, 13.0f),
            BoardPoint(4.0f, 11.0f), BoardPoint(4.0f, 13.0f)
        ),
        PlayerColor.YELLOW to listOf(
            BoardPoint(11.0f, 11.0f), BoardPoint(11.0f, 13.0f),
            BoardPoint(13.0f, 11.0f), BoardPoint(13.0f, 13.0f)
        ),
        PlayerColor.BLUE to listOf(
            BoardPoint(11.0f, 2.0f), BoardPoint(11.0f, 4.0f),
            BoardPoint(13.0f, 2.0f), BoardPoint(13.0f, 4.0f)
        )
    )

    /**
     * Center finish triangle positions per token index so multiple finished tokens remain visible.
     */
    private val finishPoints: Map<PlayerColor, List<BoardPoint>> = mapOf(
        PlayerColor.RED to listOf(
            BoardPoint(7.15f, 6.45f), BoardPoint(7.85f, 6.45f),
            BoardPoint(7.50f, 6.75f), BoardPoint(7.50f, 6.25f)
        ),
        PlayerColor.GREEN to listOf(
            BoardPoint(6.45f, 7.15f), BoardPoint(6.45f, 7.85f),
            BoardPoint(6.75f, 7.50f), BoardPoint(6.25f, 7.50f)
        ),
        PlayerColor.YELLOW to listOf(
            BoardPoint(7.15f, 8.55f), BoardPoint(7.85f, 8.55f),
            BoardPoint(7.50f, 8.25f), BoardPoint(7.50f, 8.75f)
        ),
        PlayerColor.BLUE to listOf(
            BoardPoint(8.55f, 7.15f), BoardPoint(8.55f, 7.85f),
            BoardPoint(8.25f, 7.50f), BoardPoint(8.75f, 7.50f)
        )
    )

    fun toTrackIndex(color: PlayerColor, progress: Int): Int? {
        if (progress !in 0..50) return null
        return (color.startTrackOffset + progress) % mainTrack.size
    }

    fun isSafeProgress(color: PlayerColor, progress: Int, safeStarsEnabled: Boolean): Boolean {
        if (progress < 0 || progress >= 51) return true
        val trackIndex = toTrackIndex(color, progress) ?: return true
        return if (safeStarsEnabled) {
            trackIndex in allSafeTrackIndices
        } else {
            trackIndex in startTrackIndices.keys
        }
    }

    fun getBoardPoint(token: TokenState, progressOverride: Int = token.progress): BoardPoint {
        return when {
            progressOverride < 0 -> yardPoints.getValue(token.color)[token.indexInPlayer]
            progressOverride in 0..50 -> {
                val cell = mainTrack[toTrackIndex(token.color, progressOverride)!!]
                BoardPoint(cell.row + 0.5f, cell.col + 0.5f)
            }
            progressOverride in 51..55 -> {
                val cell = homeStretches.getValue(token.color)[progressOverride - 51]
                BoardPoint(cell.row + 0.5f, cell.col + 0.5f)
            }
            else -> finishPoints.getValue(token.color)[token.indexInPlayer]
        }
    }

    fun getCellKey(token: TokenState, progressOverride: Int = token.progress): String {
        return when {
            progressOverride < 0 -> "yard_${token.color}_${token.indexInPlayer}"
            progressOverride in 0..50 -> "track_${toTrackIndex(token.color, progressOverride)}"
            progressOverride in 51..55 -> "home_${token.color}_${progressOverride}"
            else -> "finish_${token.color}_${token.indexInPlayer}"
        }
    }
}
