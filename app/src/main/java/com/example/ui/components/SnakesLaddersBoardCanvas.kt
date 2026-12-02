package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.example.engine.SnakesLaddersEngine
import com.example.engine.SnakesLaddersPlayer
import com.example.engine.SnakesLaddersState
import com.example.model.BoardTheme
import com.example.model.PlayerColor
import com.example.ui.theme.BrassGold
import com.example.ui.theme.IvoryBoard
import com.example.ui.theme.IvoryTileAlt
import com.example.ui.theme.TileGridLine
import com.example.ui.theme.WoodFrameInner
import com.example.ui.theme.WoodFrameOuter
import com.example.ui.theme.darkColor
import com.example.ui.theme.primaryColor
import com.example.ui.theme.softColor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun SnakesLaddersBoardCanvas(
    state: SnakesLaddersState,
    boardTheme: BoardTheme,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()

    val (frameOuter, frameInner, frameAccent) = when (boardTheme) {
        BoardTheme.ROYAL_WOOD -> Triple(WoodFrameOuter, WoodFrameInner, BrassGold)
        BoardTheme.EMERALD_CLUB -> Triple(Color(0xFF0E3A2C), Color(0xFF1A5B46), Color(0xFFE7C778))
        BoardTheme.MIDNIGHT_NEON -> Triple(Color(0xFF12162A), Color(0xFF232C4F), Color(0xFF38BDF8))
    }

    val (tileEven, tileOdd, tileTextColor) = when (boardTheme) {
        BoardTheme.MIDNIGHT_NEON -> Triple(Color(0xFF1D243E), Color(0xFF273154), Color(0xFFD6E4FF))
        else -> Triple(IvoryBoard, IvoryTileAlt, Color(0xFF3E2D1E))
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .testTag("snakes_ladders_board_canvas")
            .semantics {
                contentDescription = "Snakes and Ladders 10 by 10 board"
            }
    ) {
        val margin = size.width * 0.025f
        val boardSize = size.width - margin * 2f
        val cell = boardSize / 10f

        // Outer Frame
        drawRoundRect(
            brush = Brush.linearGradient(listOf(frameOuter, frameInner, frameOuter)),
            topLeft = Offset.Zero,
            size = size,
            cornerRadius = CornerRadius(size.width * 0.04f)
        )
        drawRoundRect(
            color = frameAccent,
            topLeft = Offset(margin * 0.45f, margin * 0.45f),
            size = Size(size.width - margin * 0.9f, size.height - margin * 0.9f),
            cornerRadius = CornerRadius(size.width * 0.032f),
            style = Stroke(width = margin * 0.2f)
        )

        // Draw 100 Tiles
        for (sq in 1..100) {
            val grid = SnakesLaddersEngine.squareToGrid(sq)
            val topLeft = Offset(margin + grid.col * cell, margin + grid.row * cell)
            val isAlt = (grid.row + grid.col) % 2 == 1

            val bg = when {
                sq == 100 -> BrassGold.copy(alpha = 0.85f)
                sq == 1 -> Color(0xFF4CAF50).copy(alpha = 0.25f)
                sq in SnakesLaddersEngine.ladders -> Color(0xFF66BB6A).copy(alpha = 0.22f)
                sq in SnakesLaddersEngine.snakes -> Color(0xFFEF5350).copy(alpha = 0.20f)
                isAlt -> tileOdd
                else -> tileEven
            }

            drawRect(color = bg, topLeft = topLeft, size = Size(cell, cell))
            drawRect(
                color = if (boardTheme == BoardTheme.MIDNIGHT_NEON) Color(0xFF425282) else TileGridLine,
                topLeft = topLeft,
                size = Size(cell, cell),
                style = Stroke(width = 1f)
            )

            drawSquareNumber(
                textMeasurer = textMeasurer,
                square = sq,
                topLeft = topLeft,
                cell = cell,
                color = if (sq == 100) Color(0xFF231604) else tileTextColor.copy(alpha = 0.78f)
            )
        }

        fun squareCenter(sq: Int): Offset {
            val g = SnakesLaddersEngine.squareToGrid(sq)
            return Offset(margin + (g.col + 0.5f) * cell, margin + (g.row + 0.5f) * cell)
        }

        // Draw Wooden Ladders
        for ((bottomSq, topSq) in SnakesLaddersEngine.ladders) {
            drawLadder(
                start = squareCenter(bottomSq),
                end = squareCenter(topSq),
                cell = cell
            )
        }

        // Draw Snakes with S-curves & heads
        val snakePalettes = listOf(
            Color(0xFF2E7D32) to Color(0xFF81C784),
            Color(0xFFD32F2F) to Color(0xFFFF8A65),
            Color(0xFF6A1B9A) to Color(0xFFCE93D8),
            Color(0xFF00838F) to Color(0xFF80DEEA)
        )
        SnakesLaddersEngine.snakes.entries.forEachIndexed { idx, (headSq, tailSq) ->
            val palette = snakePalettes[idx % snakePalettes.size]
            drawSnake(
                head = squareCenter(headSq),
                tail = squareCenter(tailSq),
                cell = cell,
                bodyColor = palette.first,
                stripeColor = palette.second,
                curveSign = if (idx % 2 == 0) 1f else -1f
            )
        }

        // Draw Player Tokens on board (positions 1..100)
        val effectivePlayers = state.players.map { p ->
            if (p.color == state.animatingColor && state.animatingPosition != null) {
                p.copy(position = state.animatingPosition)
            } else {
                p
            }
        }

        val onBoard = effectivePlayers.filter { it.position in 1..100 }
        val grouped = onBoard.groupBy { it.position }

        for ((sq, group) in grouped) {
            val baseCenter = squareCenter(sq)
            if (group.size == 1) {
                drawSaapSidhiPawn(
                    center = baseCenter,
                    radius = cell * 0.34f,
                    color = group.first().color
                )
            } else {
                val offsetDist = cell * 0.22f
                group.forEachIndexed { idx, p ->
                    val angle = (2.0 * PI * idx / group.size) - PI / 4.0
                    val pos = Offset(
                        x = baseCenter.x + (cos(angle) * offsetDist).toFloat(),
                        y = baseCenter.y + (sin(angle) * offsetDist).toFloat()
                    )
                    drawSaapSidhiPawn(
                        center = pos,
                        radius = cell * 0.25f,
                        color = p.color
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawSquareNumber(
    textMeasurer: TextMeasurer,
    square: Int,
    topLeft: Offset,
    cell: Float,
    color: Color
) {
    val label = if (square == 100) "100★" else square.toString()
    val layout = textMeasurer.measure(
        text = label,
        style = TextStyle(
            fontSize = (cell * 0.24f / density).coerceIn(8f, 13f).sp,
            fontWeight = if (square == 100 || square == 1) FontWeight.Bold else FontWeight.SemiBold,
            color = color
        )
    )
    drawText(
        textLayoutResult = layout,
        topLeft = Offset(topLeft.x + cell * 0.08f, topLeft.y + cell * 0.06f)
    )
}

private fun DrawScope.drawLadder(
    start: Offset,
    end: Offset,
    cell: Float
) {
    val dx = end.x - start.x
    val dy = end.y - start.y
    val len = hypot(dx, dy).coerceAtLeast(1f)
    val ux = dx / len
    val uy = dy / len
    val px = -uy * (cell * 0.17f)
    val py = ux * (cell * 0.17f)

    val railWidth = (cell * 0.09f).coerceAtLeast(3f)
    val woodDark = Color(0xFF6D4C41)
    val woodLight = Color(0xFFFFCA7A)

    // Shadow
    drawLine(Color.Black.copy(alpha = 0.22f), Offset(start.x + px + 3f, start.y + py + 3f), Offset(end.x + px + 3f, end.y + py + 3f), strokeWidth = railWidth, cap = StrokeCap.Round)
    drawLine(Color.Black.copy(alpha = 0.22f), Offset(start.x - px + 3f, start.y - py + 3f), Offset(end.x - px + 3f, end.y - py + 3f), strokeWidth = railWidth, cap = StrokeCap.Round)

    // Rungs
    val rungCount = (len / (cell * 0.42f)).toInt().coerceIn(3, 14)
    for (i in 1 until rungCount) {
        val t = i.toFloat() / rungCount
        val cx = start.x + dx * t
        val cy = start.y + dy * t
        drawLine(
            color = woodDark,
            start = Offset(cx + px, cy + py),
            end = Offset(cx - px, cy - py),
            strokeWidth = railWidth * 0.85f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = woodLight,
            start = Offset(cx + px, cy + py),
            end = Offset(cx - px, cy - py),
            strokeWidth = railWidth * 0.35f,
            cap = StrokeCap.Round
        )
    }

    // Two side rails
    drawLine(woodDark, Offset(start.x + px, start.y + py), Offset(end.x + px, end.y + py), strokeWidth = railWidth, cap = StrokeCap.Round)
    drawLine(woodDark, Offset(start.x - px, start.y - py), Offset(end.x - px, end.y - py), strokeWidth = railWidth, cap = StrokeCap.Round)
    drawLine(woodLight, Offset(start.x + px, start.y + py), Offset(end.x + px, end.y + py), strokeWidth = railWidth * 0.32f, cap = StrokeCap.Round)
    drawLine(woodLight, Offset(start.x - px, start.y - py), Offset(end.x - px, end.y - py), strokeWidth = railWidth * 0.32f, cap = StrokeCap.Round)
}

private fun DrawScope.drawSnake(
    head: Offset,
    tail: Offset,
    cell: Float,
    bodyColor: Color,
    stripeColor: Color,
    curveSign: Float
) {
    val dx = tail.x - head.x
    val dy = tail.y - head.y
    val len = hypot(dx, dy).coerceAtLeast(1f)
    val nx = (-dy / len) * cell * 0.65f * curveSign
    val ny = (dx / len) * cell * 0.65f * curveSign

    val ctrl1 = Offset(head.x + dx * 0.33f + nx, head.y + dy * 0.33f + ny)
    val ctrl2 = Offset(head.x + dx * 0.66f - nx, head.y + dy * 0.66f - ny)

    val path = Path().apply {
        moveTo(head.x, head.y)
        cubicTo(ctrl1.x, ctrl1.y, ctrl2.x, ctrl2.y, tail.x, tail.y)
    }

    // Soft shadow
    drawPath(
        path = path,
        color = Color.Black.copy(alpha = 0.25f),
        style = Stroke(width = cell * 0.24f, cap = StrokeCap.Round)
    )
    // Main snake body
    drawPath(
        path = path,
        color = bodyColor,
        style = Stroke(width = cell * 0.21f, cap = StrokeCap.Round)
    )
    // Inner belly / pattern stripe
    drawPath(
        path = path,
        color = stripeColor.copy(alpha = 0.78f),
        style = Stroke(width = cell * 0.08f, cap = StrokeCap.Round)
    )

    // Snake Head + Eyes
    val headRadius = cell * 0.21f
    drawCircle(color = bodyColor, radius = headRadius, center = head)
    drawCircle(color = Color.White, radius = headRadius * 0.28f, center = Offset(head.x - headRadius * 0.35f, head.y - headRadius * 0.22f))
    drawCircle(color = Color.White, radius = headRadius * 0.28f, center = Offset(head.x + headRadius * 0.35f, head.y - headRadius * 0.22f))
    drawCircle(color = Color.Black, radius = headRadius * 0.14f, center = Offset(head.x - headRadius * 0.35f, head.y - headRadius * 0.22f))
    drawCircle(color = Color.Black, radius = headRadius * 0.14f, center = Offset(head.x + headRadius * 0.35f, head.y - headRadius * 0.22f))
}

private fun DrawScope.drawSaapSidhiPawn(
    center: Offset,
    radius: Float,
    color: PlayerColor
) {
    val base = Offset(center.x, center.y + radius * 0.20f)
    drawOval(
        color = Color.Black.copy(alpha = 0.35f),
        topLeft = Offset(base.x - radius * 0.9f, base.y - radius * 0.3f),
        size = Size(radius * 1.8f, radius * 0.9f)
    )
    drawCircle(color = color.darkColor(), radius = radius * 0.92f, center = base)
    drawCircle(
        color = Color.White.copy(alpha = 0.85f),
        radius = radius * 0.85f,
        center = base,
        style = Stroke(width = 1.6f)
    )
    val head = Offset(center.x, center.y - radius * 0.36f)
    val bodyPath = Path().apply {
        moveTo(base.x - radius * 0.58f, base.y)
        lineTo(head.x - radius * 0.32f, head.y + radius * 0.14f)
        lineTo(head.x + radius * 0.32f, head.y + radius * 0.14f)
        lineTo(base.x + radius * 0.58f, base.y)
        close()
    }
    drawPath(
        path = bodyPath,
        brush = Brush.horizontalGradient(listOf(color.darkColor(), color.primaryColor(), color.softColor()))
    )
    drawCircle(color = Color.White, radius = radius * 0.54f, center = head)
    drawCircle(
        brush = Brush.radialGradient(listOf(color.softColor(), color.primaryColor(), color.darkColor())),
        radius = radius * 0.47f,
        center = head
    )
}
