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
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.example.engine.BoardPoint
import com.example.engine.LudoBoardGeometry
import com.example.model.BoardTheme
import com.example.model.GameState
import com.example.model.PlayerColor
import com.example.model.TokenState
import com.example.model.TokenStyle
import com.example.model.TurnPhase
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassGoldDark
import com.example.ui.theme.IvoryBoard
import com.example.ui.theme.IvoryTileAlt
import com.example.ui.theme.LudoBlue
import com.example.ui.theme.LudoGreen
import com.example.ui.theme.LudoRed
import com.example.ui.theme.LudoYellow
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

private data class BoardPalette(
    val frameOuter: Color,
    val frameInner: Color,
    val frameAccent: Color,
    val boardSurface: Color,
    val tileAlt: Color,
    val gridLine: Color,
    val starTint: Color,
    val yardInnerSurface: Color
)

private fun BoardTheme.toPalette(): BoardPalette = when (this) {
    BoardTheme.ROYAL_WOOD -> BoardPalette(
        frameOuter = Color(0xFF082257),
        frameInner = Color(0xFF154EC1),
        frameAccent = BrassGold,
        boardSurface = Color.White,
        tileAlt = Color.White,
        gridLine = Color(0xFF9BA3B4),
        starTint = Color(0xFF6B7280),
        yardInnerSurface = Color.White
    )
    BoardTheme.EMERALD_CLUB -> BoardPalette(
        frameOuter = Color(0xFF0E3A2C),
        frameInner = Color(0xFF1A5B46),
        frameAccent = Color(0xFFE7C778),
        boardSurface = Color(0xFFF3FAF5),
        tileAlt = Color(0xFFE1EFE6),
        gridLine = Color(0xFFB3CFBC),
        starTint = Color(0xFF2B6F56),
        yardInnerSurface = Color(0xFFF7FCF8)
    )
    BoardTheme.MIDNIGHT_NEON -> BoardPalette(
        frameOuter = Color(0xFF12162A),
        frameInner = Color(0xFF232C4F),
        frameAccent = Color(0xFF38BDF8),
        boardSurface = Color(0xFF1B233C),
        tileAlt = Color(0xFF263052),
        gridLine = Color(0xFF425282),
        starTint = Color(0xFF7DD3FC),
        yardInnerSurface = Color(0xFF151C32)
    )
}

@Composable
fun LudoBoardCanvas(
    gameState: GameState,
    boardTheme: BoardTheme = BoardTheme.ROYAL_WOOD,
    tokenStyle: TokenStyle = TokenStyle.CLASSIC_PAWN,
    onTokenTapped: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = boardTheme.toPalette()
    val textMeasurer = rememberTextMeasurer()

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

                    val boardMargin = size.width * 0.012f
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
        val boardMargin = size.width * 0.012f
        val boardSize = size.width - boardMargin * 2f
        val cell = boardSize / LudoBoardGeometry.GRID_SIZE

        // 1. Clean crisp outer frame matching Play Store board
        drawRect(
            color = palette.frameOuter,
            topLeft = Offset.Zero,
            size = size
        )
        drawRect(
            color = palette.frameAccent.copy(alpha = 0.75f),
            topLeft = Offset(boardMargin * 0.4f, boardMargin * 0.4f),
            size = Size(size.width - boardMargin * 0.8f, size.height - boardMargin * 0.8f),
            style = Stroke(width = 2.5f)
        )

        // 2. Board interior
        drawRect(
            color = palette.boardSurface,
            topLeft = Offset(boardMargin, boardMargin),
            size = Size(boardSize, boardSize)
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
                else -> palette.boardSurface
            }

            drawRect(
                color = tileColor,
                topLeft = topLeft,
                size = Size(cell, cell)
            )
            drawRect(
                color = palette.gridLine,
                topLeft = topLeft,
                size = Size(cell, cell),
                style = Stroke(width = 1.4f)
            )

            if (startColor != null) {
                drawStarShape(
                    center = Offset(topLeft.x + cell / 2f, topLeft.y + cell / 2f),
                    outerRadius = cell * 0.34f,
                    color = Color.White,
                    outlinedOnly = true
                )
            } else if (isStar) {
                drawStarShape(
                    center = Offset(topLeft.x + cell / 2f, topLeft.y + cell / 2f),
                    outerRadius = cell * 0.34f,
                    color = palette.starTint,
                    outlinedOnly = true
                )
            } else {
                // Draw directional entry arrows on home-column gateway tiles (indices 50, 11, 24, 37)
                val arrowInfo = when (index) {
                    50 -> PlayerColor.RED to 0f       // (7,0) pointing Right ->
                    11 -> PlayerColor.GREEN to 90f    // (0,7) pointing Down v
                    24 -> PlayerColor.YELLOW to 180f  // (7,14) pointing Left <-
                    37 -> PlayerColor.BLUE to 270f    // (14,7) pointing Up ^
                    else -> null
                }
                if (arrowInfo != null) {
                    drawEntryArrow(
                        center = Offset(topLeft.x + cell / 2f, topLeft.y + cell / 2f),
                        size = cell * 0.42f,
                        angleDeg = arrowInfo.second,
                        color = arrowInfo.first.primaryColor()
                    )
                }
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

        // 5. Draw 4 Corner Home Yards (6x6 each) with active player labels
        val playerByColor = gameState.players.associateBy { it.color }
        drawCornerYard(PlayerColor.RED, 0, 0, boardMargin, cell, gameState.currentPlayer.color == PlayerColor.RED, playerByColor[PlayerColor.RED]?.name, false, palette, textMeasurer)
        drawCornerYard(PlayerColor.GREEN, 0, 9, boardMargin, cell, gameState.currentPlayer.color == PlayerColor.GREEN, playerByColor[PlayerColor.GREEN]?.name, false, palette, textMeasurer)
        drawCornerYard(PlayerColor.YELLOW, 9, 9, boardMargin, cell, gameState.currentPlayer.color == PlayerColor.YELLOW, playerByColor[PlayerColor.YELLOW]?.name, true, palette, textMeasurer)
        drawCornerYard(PlayerColor.BLUE, 9, 0, boardMargin, cell, gameState.currentPlayer.color == PlayerColor.BLUE, playerByColor[PlayerColor.BLUE]?.name, true, palette, textMeasurer)

        // 6. Draw Center 3x3 Finish Triangles
        drawCenterHomeTriangles(boardMargin, cell, palette.frameAccent)

        // 7. Draw all tokens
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
                tokenStyle = tokenStyle,
                isInYard = item.token.isInYard,
                isSelectable = item.isSelectable,
                pulseScale = pulseScale,
                pulseAlpha = pulseAlpha,
                highlightColor = palette.frameAccent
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
                token.isInYard -> cellSize * 0.52f
                token.isFinished -> cellSize * 0.23f
                else -> cellSize * 0.36f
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
    isActiveTurn: Boolean,
    playerLabel: String?,
    labelAtBottom: Boolean,
    palette: BoardPalette,
    textMeasurer: TextMeasurer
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
            color = palette.frameAccent,
            topLeft = Offset(left + 2f, top + 2f),
            size = Size(yardSize - 4f, yardSize - 4f),
            style = Stroke(width = cell * 0.14f)
        )
    } else {
        drawRect(
            color = color.darkColor().copy(alpha = 0.6f),
            topLeft = Offset(left, top),
            size = Size(yardSize, yardSize),
            style = Stroke(width = 1.8f)
        )
    }

    val innerLeft = left + cell
    val innerTop = top + cell
    val innerSize = cell * 4f
    drawRect(
        color = palette.yardInnerSurface,
        topLeft = Offset(innerLeft, innerTop),
        size = Size(innerSize, innerSize)
    )
    drawRect(
        color = color.darkColor().copy(alpha = 0.28f),
        topLeft = Offset(innerLeft, innerTop),
        size = Size(innerSize, innerSize),
        style = Stroke(width = 1.8f)
    )

    val padOffsets = listOf(
        Offset(left + 2f * cell, top + 2f * cell),
        Offset(left + 4f * cell, top + 2f * cell),
        Offset(left + 2f * cell, top + 4f * cell),
        Offset(left + 4f * cell, top + 4f * cell)
    )
    for (padCenter in padOffsets) {
        drawCircle(
            color = color.primaryColor(),
            radius = cell * 0.56f,
            center = padCenter
        )
        drawCircle(
            color = color.darkColor().copy(alpha = 0.45f),
            radius = cell * 0.56f,
            center = padCenter,
            style = Stroke(width = 1.6f)
        )
    }

    if (!playerLabel.isNullOrBlank()) {
        val measured = textMeasurer.measure(
            text = playerLabel,
            style = TextStyle(
                fontSize = (cell * 0.48f / density).coerceIn(10f, 15f).sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
        )
        val labelX = left + (yardSize - measured.size.width) / 2f
        val labelY = if (labelAtBottom) {
            top + yardSize - cell * 0.92f + (cell * 0.92f - measured.size.height) / 2f
        } else {
            top + (cell * 0.92f - measured.size.height) / 2f
        }
        drawText(
            textLayoutResult = measured,
            topLeft = Offset(labelX, labelY)
        )
    }
}

private fun DrawScope.drawCenterHomeTriangles(boardMargin: Float, cell: Float, accentColor: Color) {
    val left = boardMargin + 6f * cell
    val top = boardMargin + 6f * cell
    val right = boardMargin + 9f * cell
    val bottom = boardMargin + 9f * cell
    val center = Offset(boardMargin + 7.5f * cell, boardMargin + 7.5f * cell)

    drawPath(
        path = Path().apply {
            moveTo(left, top)
            lineTo(center.x, center.y)
            lineTo(left, bottom)
            close()
        },
        color = LudoRed
    )
    drawPath(
        path = Path().apply {
            moveTo(left, top)
            lineTo(right, top)
            lineTo(center.x, center.y)
            close()
        },
        color = LudoGreen
    )
    drawPath(
        path = Path().apply {
            moveTo(right, top)
            lineTo(right, bottom)
            lineTo(center.x, center.y)
            close()
        },
        color = LudoYellow
    )
    drawPath(
        path = Path().apply {
            moveTo(left, bottom)
            lineTo(center.x, center.y)
            lineTo(right, bottom)
            close()
        },
        color = LudoBlue
    )

    drawRect(
        color = BrassGoldDark,
        topLeft = Offset(left, top),
        size = Size(cell * 3f, cell * 3f),
        style = Stroke(width = 2.5f)
    )
    drawLine(Color.White.copy(alpha = 0.8f), Offset(left, top), Offset(right, bottom), strokeWidth = 2f)
    drawLine(Color.White.copy(alpha = 0.8f), Offset(right, top), Offset(left, bottom), strokeWidth = 2f)

    drawCircle(
        color = accentColor,
        radius = cell * 0.42f,
        center = center
    )
    drawCircle(
        color = Color.White,
        radius = cell * 0.42f,
        center = center,
        style = Stroke(width = 2.2f)
    )
    // Crown silhouette inside center finish medallion
    val cw = cell * 0.36f
    val ch = cell * 0.26f
    val crownPath = Path().apply {
        moveTo(center.x - cw * 0.55f, center.y + ch * 0.45f)
        lineTo(center.x - cw * 0.65f, center.y - ch * 0.35f)
        lineTo(center.x - cw * 0.25f, center.y + ch * 0.05f)
        lineTo(center.x, center.y - ch * 0.55f)
        lineTo(center.x + cw * 0.25f, center.y + ch * 0.05f)
        lineTo(center.x + cw * 0.65f, center.y - ch * 0.35f)
        lineTo(center.x + cw * 0.55f, center.y + ch * 0.45f)
        close()
    }
    drawPath(path = crownPath, color = Color(0xFF231604))
}

private fun DrawScope.drawEntryArrow(
    center: Offset,
    size: Float,
    angleDeg: Float,
    color: Color
) {
    val rad = angleDeg * (PI / 180.0)
    val cosA = cos(rad).toFloat()
    val sinA = sin(rad).toFloat()
    fun rot(x: Float, y: Float): Offset = Offset(
        x = center.x + x * cosA - y * sinA,
        y = center.y + x * sinA + y * cosA
    )
    val arrow = Path().apply {
        moveTo(rot(-size * 0.55f, -size * 0.22f).x, rot(-size * 0.55f, -size * 0.22f).y)
        lineTo(rot(size * 0.05f, -size * 0.22f).x, rot(size * 0.05f, -size * 0.22f).y)
        lineTo(rot(size * 0.05f, -size * 0.50f).x, rot(size * 0.05f, -size * 0.50f).y)
        lineTo(rot(size * 0.60f, 0f).x, rot(size * 0.60f, 0f).y)
        lineTo(rot(size * 0.05f, size * 0.50f).x, rot(size * 0.05f, size * 0.50f).y)
        lineTo(rot(size * 0.05f, size * 0.22f).x, rot(size * 0.05f, size * 0.22f).y)
        lineTo(rot(-size * 0.55f, size * 0.22f).x, rot(-size * 0.55f, size * 0.22f).y)
        close()
    }
    drawPath(path = arrow, color = color.copy(alpha = 0.85f))
}

private fun DrawScope.drawStarShape(
    center: Offset,
    outerRadius: Float,
    color: Color,
    outlinedOnly: Boolean = false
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
    if (outlinedOnly) {
        drawPath(path = path, color = color, style = Stroke(width = (outerRadius * 0.14f).coerceAtLeast(1.8f)))
    } else {
        drawPath(path = path, color = color)
    }
}

private fun DrawScope.drawLudoPawn(
    center: Offset,
    radius: Float,
    color: PlayerColor,
    tokenStyle: TokenStyle,
    isInYard: Boolean,
    isSelectable: Boolean,
    pulseScale: Float,
    pulseAlpha: Float,
    highlightColor: Color
) {
    val baseCenter = if (tokenStyle == TokenStyle.STAR_DISC || isInYard) {
        center
    } else {
        Offset(center.x, center.y + radius * 0.24f)
    }

    if (isSelectable) {
        drawCircle(
            color = highlightColor.copy(alpha = pulseAlpha),
            radius = radius * pulseScale * 1.32f,
            center = baseCenter
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.96f),
            radius = radius * 1.20f,
            center = baseCenter,
            style = Stroke(width = 3.2f)
        )
    }

    if (tokenStyle == TokenStyle.STAR_DISC) {
        // Glossy Medallion Star Disc (Screenshot 4 style)
        drawCircle(color = Color.Black.copy(alpha = 0.34f), radius = radius, center = Offset(center.x + 2f, center.y + 4f))
        drawCircle(color = Color.White, radius = radius, center = center)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(color.softColor(), color.primaryColor(), color.darkColor()),
                center = Offset(center.x - radius * 0.25f, center.y - radius * 0.25f),
                radius = radius * 1.2f
            ),
            radius = radius * 0.88f,
            center = center
        )
        drawStarShape(center = center, outerRadius = radius * 0.56f, color = Color.White.copy(alpha = 0.92f))
        return
    }

    if (tokenStyle == TokenStyle.CLASSIC_PAWN) {
        // Play Store Teardrop Map-Pin Goti with bullseye ring pedestal
        if (isInYard) {
            // Circular bullseye target base seated directly on the yard pad circle
            drawCircle(
                color = color.primaryColor(),
                radius = radius * 1.02f,
                center = baseCenter
            )
            drawCircle(
                color = Color(0xFF9C1B1B),
                radius = radius * 0.72f,
                center = baseCenter,
                style = Stroke(width = (radius * 0.18f).coerceAtLeast(2.0f))
            )
            drawCircle(
                color = color.primaryColor(),
                radius = radius * 0.62f,
                center = baseCenter
            )
        } else {
            drawOval(
                color = Color.Black.copy(alpha = 0.30f),
                topLeft = Offset(baseCenter.x - radius * 0.95f, baseCenter.y - radius * 0.28f),
                size = Size(radius * 1.90f, radius * 0.94f)
            )
            drawOval(
                color = color.primaryColor(),
                topLeft = Offset(baseCenter.x - radius * 0.86f, baseCenter.y - radius * 0.34f),
                size = Size(radius * 1.72f, radius * 0.82f)
            )
            drawOval(
                color = Color(0xFF9C1B1B),
                topLeft = Offset(baseCenter.x - radius * 0.60f, baseCenter.y - radius * 0.22f),
                size = Size(radius * 1.20f, radius * 0.52f),
                style = Stroke(width = (radius * 0.14f).coerceAtLeast(1.8f))
            )
        }

        val headRadius = radius * 0.78f
        val d = headRadius * 1.48f
        val tipY = baseCenter.y + radius * 0.08f
        val headCenter = Offset(center.x, tipY - d)
        val thetaDeg = 47.5f // acos(1 / 1.48) in degrees
        val startAngle = 90f + thetaDeg
        val sweepAngle = 360f - 2f * thetaDeg

        // Soft drop shadow behind teardrop pin
        val shadowPath = Path().apply {
            arcTo(
                rect = androidx.compose.ui.geometry.Rect(
                    left = headCenter.x - headRadius + radius * 0.08f,
                    top = headCenter.y - headRadius + radius * 0.10f,
                    right = headCenter.x + headRadius + radius * 0.08f,
                    bottom = headCenter.y + headRadius + radius * 0.10f
                ),
                startAngleDegrees = startAngle,
                sweepAngleDegrees = sweepAngle,
                forceMoveTo = true
            )
            lineTo(center.x + radius * 0.08f, tipY + radius * 0.08f)
            close()
        }
        drawPath(path = shadowPath, color = Color.Black.copy(alpha = 0.24f))

        // Seamless metallic white teardrop silhouette
        val pinPath = Path().apply {
            arcTo(
                rect = androidx.compose.ui.geometry.Rect(
                    left = headCenter.x - headRadius,
                    top = headCenter.y - headRadius,
                    right = headCenter.x + headRadius,
                    bottom = headCenter.y + headRadius
                ),
                startAngleDegrees = startAngle,
                sweepAngleDegrees = sweepAngle,
                forceMoveTo = true
            )
            lineTo(center.x, tipY)
            close()
        }
        drawPath(
            path = pinPath,
            brush = Brush.radialGradient(
                colors = listOf(Color.White, Color(0xFFF1F5F9), Color(0xFFB8C4D4)),
                center = Offset(headCenter.x - headRadius * 0.28f, headCenter.y - headRadius * 0.28f),
                radius = headRadius * 2.1f
            )
        )
        drawPath(
            path = pinPath,
            color = Color(0xFF232C3B),
            style = Stroke(width = (radius * 0.09f).coerceAtLeast(1.4f))
        )

        // Colored center jewel inside pin head
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(color.softColor(), color.primaryColor(), color.darkColor()),
                center = Offset(headCenter.x - headRadius * 0.20f, headCenter.y - headRadius * 0.20f),
                radius = headRadius * 0.85f
            ),
            radius = headRadius * 0.56f,
            center = headCenter
        )
        drawCircle(
            color = Color(0xFF1E293B),
            radius = headRadius * 0.56f,
            center = headCenter,
            style = Stroke(width = (radius * 0.08f).coerceAtLeast(1.2f))
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.85f),
            radius = headRadius * 0.16f,
            center = Offset(headCenter.x - headRadius * 0.20f, headCenter.y - headRadius * 0.20f)
        )
        return
    }

    // Elliptical ground shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.36f),
        topLeft = Offset(baseCenter.x - radius * 0.95f, baseCenter.y - radius * 0.32f),
        size = Size(radius * 1.90f, radius * 0.98f)
    )

    // 3D Pawn Pedestal Base
    drawCircle(
        color = color.darkColor(),
        radius = radius * 0.96f,
        center = baseCenter
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color.softColor(), color.primaryColor(), color.darkColor()),
            center = Offset(baseCenter.x - radius * 0.2f, baseCenter.y - radius * 0.2f),
            radius = radius
        ),
        radius = radius * 0.88f,
        center = baseCenter
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.85f),
        radius = radius * 0.88f,
        center = baseCenter,
        style = Stroke(width = (radius * 0.12f).coerceAtLeast(1.5f))
    )

    val headCenter = Offset(center.x, center.y - radius * 0.42f)

    if (tokenStyle == TokenStyle.CRYSTAL_SHIELD) {
        val gemPath = Path().apply {
            moveTo(headCenter.x, headCenter.y - radius * 0.65f)
            lineTo(headCenter.x + radius * 0.65f, headCenter.y + radius * 0.1f)
            lineTo(baseCenter.x, baseCenter.y + radius * 0.15f)
            lineTo(headCenter.x - radius * 0.65f, headCenter.y + radius * 0.1f)
            close()
        }
        drawPath(
            path = gemPath,
            brush = Brush.linearGradient(listOf(color.softColor(), color.primaryColor(), color.darkColor()))
        )
        drawPath(path = gemPath, color = Color.White.copy(alpha = 0.88f), style = Stroke(width = 2f))
        return
    }

    val bodyPath = Path().apply {
        moveTo(baseCenter.x - radius * 0.64f, baseCenter.y)
        lineTo(headCenter.x - radius * 0.34f, headCenter.y + radius * 0.16f)
        lineTo(headCenter.x + radius * 0.34f, headCenter.y + radius * 0.16f)
        lineTo(baseCenter.x + radius * 0.64f, baseCenter.y)
        close()
    }
    drawPath(
        path = bodyPath,
        brush = Brush.horizontalGradient(
            colors = listOf(color.darkColor(), color.primaryColor(), color.softColor(), color.darkColor()),
            startX = baseCenter.x - radius * 0.64f,
            endX = baseCenter.x + radius * 0.64f
        )
    )
    drawPath(
        path = bodyPath,
        color = Color.White.copy(alpha = 0.55f),
        style = Stroke(width = (radius * 0.08f).coerceAtLeast(1.2f))
    )

    val headRadius = radius * 0.56f
    drawCircle(color = Color.White, radius = headRadius, center = headCenter)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color.softColor(), color.primaryColor(), color.darkColor()),
            center = Offset(headCenter.x - headRadius * 0.28f, headCenter.y - headRadius * 0.28f),
            radius = headRadius * 1.25f
        ),
        radius = headRadius * 0.88f,
        center = headCenter
    )

    if (tokenStyle == TokenStyle.ROYAL_CROWN) {
        val cw = headRadius * 0.9f
        val ch = headRadius * 0.65f
        val crownTop = Offset(headCenter.x, headCenter.y - headRadius * 0.85f)
        val crown = Path().apply {
            moveTo(crownTop.x - cw * 0.6f, crownTop.y + ch * 0.5f)
            lineTo(crownTop.x - cw * 0.7f, crownTop.y - ch * 0.4f)
            lineTo(crownTop.x - cw * 0.25f, crownTop.y + ch * 0.05f)
            lineTo(crownTop.x, crownTop.y - ch * 0.6f)
            lineTo(crownTop.x + cw * 0.25f, crownTop.y + ch * 0.05f)
            lineTo(crownTop.x + cw * 0.7f, crownTop.y - ch * 0.4f)
            lineTo(crownTop.x + cw * 0.6f, crownTop.y + ch * 0.5f)
            close()
        }
        drawPath(path = crown, color = BrassGold)
        drawPath(path = crown, color = Color.White, style = Stroke(width = 1.2f))
    }

    drawCircle(
        color = Color.White.copy(alpha = 0.82f),
        radius = headRadius * 0.24f,
        center = Offset(headCenter.x - headRadius * 0.26f, headCenter.y - headRadius * 0.26f)
    )
}
