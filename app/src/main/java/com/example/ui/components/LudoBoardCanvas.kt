package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.engine.BoardPoint
import com.example.engine.LudoBoardGeometry
import com.example.model.GameState
import com.example.model.PlayerColor
import com.example.model.TokenState
import com.example.model.TurnPhase
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassGoldDark
import com.example.ui.theme.IvoryBoard
import com.example.ui.theme.IvoryTileAlt
import com.example.ui.theme.LudoBlue
import com.example.ui.theme.LudoBlueDark
import com.example.ui.theme.LudoGreen
import com.example.ui.theme.LudoGreenDark
import com.example.ui.theme.LudoRed
import com.example.ui.theme.LudoRedDark
import com.example.ui.theme.LudoYellow
import com.example.ui.theme.LudoYellowDark
import com.example.ui.theme.SafeStarTint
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

private data class RenderedToken(
    val token: TokenState,
    val center: Offset,
    val radius: Float,
    val isSelectable: Boolean
)

@Composable
fun LudoBoardCanvas(
    gameState: GameState,
    onTokenTapped: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val pulseTransition = rememberInfiniteTransition(label = "tokenPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 680, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 680, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    val legalTokenIds = if (gameState.phase == TurnPhase.SELECTING_TOKEN) {
        gameState.legalMoves.map { it.tokenId }.toSet()
    } else {
        emptySet()
    }

    val allTokens = gameState.players.flatMap { it.tokens }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .testTag("ludo_board_canvas")
            .semantics {
                contentDescription = "Roshan Ludo 15 by 15 game board"
            }
            .pointerInput(gameState.players, legalTokenIds, gameState.phase) {
                detectTapGestures { tapOffset ->
                    if (legalTokenIds.isEmpty()) return@detectTapGestures

                    val boardMargin = size.width * 0.025f
                    val boardSize = size.width - boardMargin * 2f
                    val cellSize = boardSize / LudoBoardGeometry.GRID_SIZE

                    val rendered = computeRenderedTokens(
                        tokens = allTokens,
                        legalTokenIds = legalTokenIds,
                        animatingTokenId = gameState.animatingTokenId,
                        animatingProgress = gameState.animatingProgress,
                        boardMargin = boardMargin,
                        cellSize = cellSize
                    )

                    // Prefer tapping legal tokens within generous 1.6x touch radius
                    val hit = rendered
                        .filter { it.isSelectable }
                        .minByOrNull { hypot(tapOffset.x - it.center.x, tapOffset.y - it.center.y) }

                    if (hit != null) {
                        val dist = hypot(tapOffset.x - hit.center.x, tapOffset.y - hit.center.y)
                        if (dist <= (cellSize * 0.95f).coerceAtLeast(hit.radius * 2.1f)) {
                            onTokenTapped(hit.token.id)
                        }
                    }
                }
            }
    ) {
        val boardMargin = size.width * 0.025f
        val boardSize = size.width - boardMargin * 2f
        val cell = boardSize / LudoBoardGeometry.GRID_SIZE

        // 1. Mahogany & Brass outer frame
        drawRoundRect(
            brush = Brush.linearGradient(listOf(WoodFrameOuter, WoodFrameInner, WoodFrameOuter)),
            topLeft = Offset.Zero,
            size = size,
            cornerRadius = CornerRadius(size.width * 0.045f)
        )
        drawRoundRect(
            color = BrassGold,
            topLeft = Offset(boardMargin * 0.45f, boardMargin * 0.45f),
            size = Size(size.width - boardMargin * 0.9f, size.height - boardMargin * 0.9f),
            cornerRadius = CornerRadius(size.width * 0.036f),
            style = Stroke(width = boardMargin * 0.22f)
        )

        // 2. Ivory board interior
        drawRoundRect(
            color = IvoryBoard,
            topLeft = Offset(boardMargin, boardMargin),
            size = Size(boardSize, boardSize),
            cornerRadius = CornerRadius(size.width * 0.025f)
        )

        // 3. Draw 52 outer track tiles
        for ((index, gridCell) in LudoBoardGeometry.mainTrack.withIndex()) {
            val topLeft = Offset(
                x = boardMargin + gridCell.col * cell,
                y = boardMargin + gridCell.row * cell
            )
            val startColor = LudoBoardGeometry.startTrackIndices[index]
            val isStar = gameState.rules.safeStarsEnabled && index in LudoBoardGeometry.starTrackIndices

            val tileColor = when {
                startColor != null -> startColor.primaryColor()
                isStar -> IvoryTileAlt
                index % 2 == 0 -> IvoryBoard
                else -> IvoryTileAlt.copy(alpha = 0.45f)
            }

            drawRect(
                color = tileColor,
                topLeft = topLeft,
                size = Size(cell, cell)
            )
            drawRect(
                color = TileGridLine,
                topLeft = topLeft,
                size = Size(cell, cell),
                style = Stroke(width = 1.2f)
            )

            if (startColor != null) {
                drawStarShape(
                    center = Offset(topLeft.x + cell / 2f, topLeft.y + cell / 2f),
                    outerRadius = cell * 0.30f,
                    color = Color.White.copy(alpha = 0.92f)
                )
            } else if (isStar) {
                drawStarShape(
                    center = Offset(topLeft.x + cell / 2f, topLeft.y + cell / 2f),
                    outerRadius = cell * 0.29f,
                    color = SafeStarTint.copy(alpha = 0.72f)
                )
            }
        }

        // 4. Draw 4 colored Home Stretches
        for ((color, cells) in LudoBoardGeometry.homeStretches) {
            for (gridCell in cells) {
                val topLeft = Offset(
                    x = boardMargin + gridCell.col * cell,
                    y = boardMargin + gridCell.row * cell
                )
                drawRect(
                    color = color.primaryColor(),
                    topLeft = topLeft,
                    size = Size(cell, cell)
                )
                drawRect(
                    color = Color.White.copy(alpha = 0.45f),
                    topLeft = topLeft,
                    size = Size(cell, cell),
                    style = Stroke(width = 1.2f)
                )
            }
        }

        // 5. Draw 4 Corner Home Yards (6x6 each)
        drawCornerYard(PlayerColor.RED, 0, 0, boardMargin, cell, gameState.currentPlayer.color == PlayerColor.RED)
        drawCornerYard(PlayerColor.GREEN, 0, 9, boardMargin, cell, gameState.currentPlayer.color == PlayerColor.GREEN)
        drawCornerYard(PlayerColor.YELLOW, 9, 9, boardMargin, cell, gameState.currentPlayer.color == PlayerColor.YELLOW)
        drawCornerYard(PlayerColor.BLUE, 9, 0, boardMargin, cell, gameState.currentPlayer.color == PlayerColor.BLUE)

        // 6. Draw Center 3x3 Finish Triangles
        drawCenterHomeTriangles(boardMargin, cell)

        // 7. Draw all tokens (non-selectable first, selectable on top, animating last)
        val renderedTokens = computeRenderedTokens(
            tokens = allTokens,
            legalTokenIds = legalTokenIds,
            animatingTokenId = gameState.animatingTokenId,
            animatingProgress = gameState.animatingProgress,
            boardMargin = boardMargin,
            cellSize = cell
        ).sortedWith(
            compareBy<RenderedToken> { it.isSelectable }
                .thenBy { it.token.id == gameState.animatingTokenId }
        )

        for (item in renderedTokens) {
            drawLudoPawn(
                center = item.center,
                radius = item.radius,
                color = item.token.color,
                isSelectable = item.isSelectable,
                pulseScale = pulseScale,
                pulseAlpha = pulseAlpha
            )
        }
    }
}

private fun computeRenderedTokens(
    tokens: List<TokenState>,
    legalTokenIds: Set<Int>,
    animatingTokenId: Int?,
    animatingProgress: Int?,
    boardMargin: Float,
    cellSize: Float
): List<RenderedToken> {
    val effectiveTokens = tokens.map { token ->
        if (token.id == animatingTokenId && animatingProgress != null) {
            token.copy(progress = animatingProgress)
        } else {
            token
        }
    }

    val grouped = effectiveTokens.groupBy { LudoBoardGeometry.getCellKey(it) }
    val result = ArrayList<RenderedToken>(effectiveTokens.size)

    for ((_, group) in grouped) {
        val count = group.size
        val basePoint: BoardPoint = LudoBoardGeometry.getBoardPoint(group.first())
        val baseCenter = Offset(
            x = boardMargin + basePoint.col * cellSize,
            y = boardMargin + basePoint.row * cellSize
        )

        if (count == 1) {
            val token = group.first()
            val radius = when {
                token.isInYard -> cellSize * 0.40f
                token.isFinished -> cellSize * 0.23f
                else -> cellSize * 0.35f
            }
            result += RenderedToken(
                token = token,
                center = baseCenter,
                radius = radius,
                isSelectable = token.id in legalTokenIds
            )
        } else {
            val clusterRadius = cellSize * 0.23f
            val offsetDist = cellSize * 0.21f
            for ((idx, token) in group.withIndex()) {
                val angle = (2.0 * PI * idx / count) - PI / 4.0
                val dx = (cos(angle) * offsetDist).toFloat()
                val dy = (sin(angle) * offsetDist).toFloat()
                result += RenderedToken(
                    token = token,
                    center = Offset(baseCenter.x + dx, baseCenter.y + dy),
                    radius = clusterRadius,
                    isSelectable = token.id in legalTokenIds
                )
            }
        }
    }
    return result
}

private fun DrawScope.drawCornerYard(
    color: PlayerColor,
    startRow: Int,
    startCol: Int,
    boardMargin: Float,
    cell: Float,
    isActiveTurn: Boolean
) {
    val left = boardMargin + startCol * cell
    val top = boardMargin + startRow * cell
    val yardSize = cell * 6f

    drawRect(
        color = color.primaryColor(),
        topLeft = Offset(left, top),
        size = Size(yardSize, yardSize)
    )

    if (isActiveTurn) {
        drawRect(
            color = BrassGold,
            topLeft = Offset(left + 2f, top + 2f),
            size = Size(yardSize - 4f, yardSize - 4f),
            style = Stroke(width = cell * 0.14f)
        )
    } else {
        drawRect(
            color = color.darkColor(),
            topLeft = Offset(left, top),
            size = Size(yardSize, yardSize),
            style = Stroke(width = 2f)
        )
    }

    // Inner ivory cushion (4x4 centered inside 6x6 yard)
    val innerLeft = left + cell
    val innerTop = top + cell
    val innerSize = cell * 4f
    drawRoundRect(
        color = IvoryBoard,
        topLeft = Offset(innerLeft, innerTop),
        size = Size(innerSize, innerSize),
        cornerRadius = CornerRadius(cell * 0.45f)
    )
    drawRoundRect(
        color = color.darkColor().copy(alpha = 0.28f),
        topLeft = Offset(innerLeft, innerTop),
        size = Size(innerSize, innerSize),
        cornerRadius = CornerRadius(cell * 0.45f),
        style = Stroke(width = 2.5f)
    )

    // 4 circular token pads
    val padOffsets = listOf(
        Offset(left + 2f * cell, top + 2f * cell),
        Offset(left + 4f * cell, top + 2f * cell),
        Offset(left + 2f * cell, top + 4f * cell),
        Offset(left + 4f * cell, top + 4f * cell)
    )
    for (padCenter in padOffsets) {
        drawCircle(
            color = color.softColor(),
            radius = cell * 0.56f,
            center = padCenter
        )
        drawCircle(
            color = color.primaryColor().copy(alpha = 0.65f),
            radius = cell * 0.56f,
            center = padCenter,
            style = Stroke(width = 2.2f)
        )
    }
}

private fun DrawScope.drawCenterHomeTriangles(boardMargin: Float, cell: Float) {
    val left = boardMargin + 6f * cell
    val top = boardMargin + 6f * cell
    val right = boardMargin + 9f * cell
    val bottom = boardMargin + 9f * cell
    val center = Offset(boardMargin + 7.5f * cell, boardMargin + 7.5f * cell)

    // Left = RED
    drawPath(
        path = Path().apply {
            moveTo(left, top)
            lineTo(center.x, center.y)
            lineTo(left, bottom)
            close()
        },
        color = LudoRed
    )
    // Top = GREEN
    drawPath(
        path = Path().apply {
            moveTo(left, top)
            lineTo(right, top)
            lineTo(center.x, center.y)
            close()
        },
        color = LudoGreen
    )
    // Right = YELLOW
    drawPath(
        path = Path().apply {
            moveTo(right, top)
            lineTo(right, bottom)
            lineTo(center.x, center.y)
            close()
        },
        color = LudoYellow
    )
    // Bottom = BLUE
    drawPath(
        path = Path().apply {
            moveTo(left, bottom)
            lineTo(center.x, center.y)
            lineTo(right, bottom)
            close()
        },
        color = LudoBlue
    )

    // Crisp gold borders & diagonal dividers
    drawRect(
        color = BrassGoldDark,
        topLeft = Offset(left, top),
        size = Size(cell * 3f, cell * 3f),
        style = Stroke(width = 2.5f)
    )
    drawLine(Color.White.copy(alpha = 0.8f), Offset(left, top), Offset(right, bottom), strokeWidth = 2f)
    drawLine(Color.White.copy(alpha = 0.8f), Offset(right, top), Offset(left, bottom), strokeWidth = 2f)

    // Center gold medallion
    drawCircle(
        color = BrassGold,
        radius = cell * 0.34f,
        center = center
    )
    drawCircle(
        color = Color.White,
        radius = cell * 0.34f,
        center = center,
        style = Stroke(width = 2f)
    )
}

private fun DrawScope.drawStarShape(
    center: Offset,
    outerRadius: Float,
    color: Color
) {
    val innerRadius = outerRadius * 0.44f
    val path = Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val angle = (-PI / 2.0) + i * (PI / 5.0)
        val x = center.x + (r * cos(angle)).toFloat()
        val y = center.y + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = color)
}

private fun DrawScope.drawLudoPawn(
    center: Offset,
    radius: Float,
    color: PlayerColor,
    isSelectable: Boolean,
    pulseScale: Float,
    pulseAlpha: Float
) {
    if (isSelectable) {
        drawCircle(
            color = BrassGold.copy(alpha = pulseAlpha),
            radius = radius * pulseScale * 1.25f,
            center = center
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.95f),
            radius = radius * 1.18f,
            center = center,
            style = Stroke(width = 3.2f)
        )
    }

    // Soft drop shadow
    drawCircle(
        color = Color.Black.copy(alpha = 0.34f),
        radius = radius,
        center = Offset(center.x + radius * 0.12f, center.y + radius * 0.18f)
    )

    // Outer metallic rim
    drawCircle(
        color = Color.White,
        radius = radius,
        center = center
    )

    // Jewel-toned body gradient
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color.softColor(), color.primaryColor(), color.darkColor()),
            center = Offset(center.x - radius * 0.25f, center.y - radius * 0.25f),
            radius = radius * 1.2f
        ),
        radius = radius * 0.86f,
        center = center
    )

    // Inner crown ring
    drawCircle(
        color = Color.White.copy(alpha = 0.72f),
        radius = radius * 0.46f,
        center = center,
        style = Stroke(width = (radius * 0.14f).coerceAtLeast(1.5f))
    )

    // Specular highlight dot
    drawCircle(
        color = Color.White.copy(alpha = 0.65f),
        radius = radius * 0.18f,
        center = Offset(center.x - radius * 0.24f, center.y - radius * 0.24f)
    )
}
