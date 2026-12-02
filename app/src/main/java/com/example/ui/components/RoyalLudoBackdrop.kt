package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PlayerColor
import com.example.model.TokenStyle
import com.example.ui.theme.BrassGold
import com.example.ui.theme.LudoBlue
import com.example.ui.theme.LudoGreen
import com.example.ui.theme.LudoRed
import com.example.ui.theme.LudoYellow
import com.example.ui.theme.darkColor
import com.example.ui.theme.primaryColor
import com.example.ui.theme.softColor

/**
 * Classic Play Store-style Royal Blue backdrop with subtle diagonal Ludo board watermark tiles.
 */
@Composable
fun RoyalBlueLudoBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF154EC1),
                        Color(0xFF0A2E7A),
                        Color(0xFF061947)
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = size.minDimension * 0.42f
            rotate(degrees = -24f, pivot = Offset(size.width / 2f, size.height / 2f)) {
                var y = -size.height
                while (y < size.height * 2f) {
                    var x = -size.width
                    while (x < size.width * 2f) {
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.045f),
                            topLeft = Offset(x, y),
                            size = Size(step * 0.86f, step * 0.86f),
                            style = Stroke(width = 2.5f)
                        )
                        val pad = step * 0.16f
                        val dotR = step * 0.075f
                        drawCircle(Color.White.copy(alpha = 0.04f), dotR, Offset(x + pad, y + pad))
                        drawCircle(Color.White.copy(alpha = 0.04f), dotR, Offset(x + step * 0.70f, y + pad))
                        drawCircle(Color.White.copy(alpha = 0.04f), dotR, Offset(x + pad, y + step * 0.70f))
                        drawCircle(Color.White.copy(alpha = 0.04f), dotR, Offset(x + step * 0.70f, y + step * 0.70f))
                        x += step
                    }
                    y += step
                }
            }
        }
        content()
    }
}

/**
 * Play Store-style Roshan Ko Ludo centerpiece emblem:
 * Golden Crown over colored L-U-D-O circles + 3D perspective board, dice & 4 pawns.
 */
@Composable
fun RoshanLudoLogoEmblem(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 18.dp)
            ) {
                LudoLetterCircle("L", LudoBlue)
                LudoLetterCircle("U", LudoRed)
                LudoLetterCircle("D", LudoGreen)
                LudoLetterCircle("O", LudoYellow)
            }

            // Golden Crown tilted over the 'L'
            Canvas(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = (-14).dp, y = (-4).dp)
                    .rotate(-22f)
                    .size(46.dp)
            ) {
                val w = size.width
                val h = size.height
                val crown = Path().apply {
                    moveTo(w * 0.10f, h * 0.85f)
                    lineTo(w * 0.04f, h * 0.24f)
                    lineTo(w * 0.32f, h * 0.56f)
                    lineTo(w * 0.50f, h * 0.08f)
                    lineTo(w * 0.68f, h * 0.56f)
                    lineTo(w * 0.96f, h * 0.24f)
                    lineTo(w * 0.90f, h * 0.85f)
                    close()
                }
                drawPath(
                    path = crown,
                    brush = Brush.verticalGradient(listOf(Color(0xFFFFEE58), BrassGold, Color(0xFFA66308)))
                )
                drawPath(path = crown, color = Color(0xFF4A2800), style = Stroke(width = 2.2f))
                drawCircle(LudoRed, w * 0.07f, Offset(w * 0.50f, h * 0.65f))
                drawCircle(LudoBlue, w * 0.055f, Offset(w * 0.26f, h * 0.68f))
                drawCircle(LudoGreen, w * 0.055f, Offset(w * 0.74f, h * 0.68f))
            }

            // Golden "ROSHAN" ribbon text above the 'O' (matching "KING" placement)
            Text(
                text = "ROSHAN",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.5.sp,
                color = BrassGold,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 6.dp, y = 0.dp)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Mini Isometric Ludo Board + 4 Large Glossy Pawns + Center Die
        Canvas(modifier = Modifier.size(width = 248.dp, height = 104.dp)) {
            val w = size.width
            val h = size.height
            val boardPath = Path().apply {
                moveTo(w * 0.20f, h * 0.24f)
                lineTo(w * 0.80f, h * 0.24f)
                lineTo(w * 0.94f, h * 0.90f)
                lineTo(w * 0.06f, h * 0.90f)
                close()
            }
            drawPath(path = boardPath, color = Color(0xFFFFFFFF))
            drawPath(path = boardPath, color = Color(0xFFB87914), style = Stroke(width = 4.5f))

            // Four corner blocks on isometric mini board
            drawRect(LudoRed, Offset(w * 0.22f, h * 0.28f), Size(w * 0.16f, h * 0.18f))
            drawRect(LudoGreen, Offset(w * 0.62f, h * 0.28f), Size(w * 0.16f, h * 0.18f))
            drawRect(LudoBlue, Offset(w * 0.13f, h * 0.55f), Size(w * 0.21f, h * 0.27f))
            drawRect(LudoYellow, Offset(w * 0.66f, h * 0.55f), Size(w * 0.21f, h * 0.27f))

            fun miniPawn(cx: Float, cy: Float, r: Float, color: PlayerColor) {
                drawOval(Color.Black.copy(alpha = 0.36f), Offset(cx - r * 1.05f, cy + r * 0.45f), Size(r * 2.1f, r * 0.85f))
                val body = Path().apply {
                    moveTo(cx - r * 0.84f, cy + r * 0.86f)
                    lineTo(cx - r * 0.36f, cy - r * 0.58f)
                    lineTo(cx + r * 0.36f, cy - r * 0.58f)
                    lineTo(cx + r * 0.84f, cy + r * 0.86f)
                    close()
                }
                drawPath(body, Brush.horizontalGradient(listOf(color.darkColor(), color.primaryColor(), color.softColor())))
                drawPath(body, Color(0xFF1F2937), style = Stroke(width = 1.8f))
                drawCircle(color.primaryColor(), r * 0.60f, Offset(cx, cy - r * 0.68f))
                drawCircle(Color(0xFF1F2937), r * 0.60f, Offset(cx, cy - r * 0.68f), style = Stroke(width = 1.8f))
                drawCircle(Color.White.copy(alpha = 0.88f), r * 0.20f, Offset(cx - r * 0.20f, cy - r * 0.85f))
            }

            miniPawn(w * 0.24f, h * 0.38f, 13f, PlayerColor.RED)
            miniPawn(w * 0.76f, h * 0.38f, 13f, PlayerColor.GREEN)
            miniPawn(w * 0.13f, h * 0.60f, 21f, PlayerColor.BLUE)
            miniPawn(w * 0.87f, h * 0.60f, 21f, PlayerColor.YELLOW)

            // Center 3D Ivory Die
            val dieSize = 36f
            val dx = w * 0.5f - dieSize / 2f
            val dy = h * 0.38f - dieSize / 2f
            rotate(degrees = -14f, pivot = Offset(w * 0.5f, h * 0.38f)) {
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(dx, dy),
                    size = Size(dieSize, dieSize),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f)
                )
                drawRoundRect(
                    color = Color(0xFF64748B),
                    topLeft = Offset(dx, dy),
                    size = Size(dieSize, dieSize),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f),
                    style = Stroke(width = 2.0f)
                )
                val pipR = 3.2f
                drawCircle(Color(0xFF1B2038), pipR, Offset(dx + dieSize * 0.28f, dy + dieSize * 0.28f))
                drawCircle(Color(0xFF1B2038), pipR, Offset(dx + dieSize * 0.72f, dy + dieSize * 0.28f))
                drawCircle(Color(0xFF1B2038), pipR, Offset(dx + dieSize * 0.50f, dy + dieSize * 0.50f))
                drawCircle(Color(0xFF1B2038), pipR, Offset(dx + dieSize * 0.28f, dy + dieSize * 0.72f))
                drawCircle(Color(0xFF1B2038), pipR, Offset(dx + dieSize * 0.72f, dy + dieSize * 0.72f))
            }
        }
    }
}

@Composable
private fun LudoLetterCircle(letter: String, color: Color) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color.White)
            .border(4.dp, color, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = letter,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = color
        )
    }
}

/**
 * Small token skin preview used in Inventory and Pre-Game Select Token carousel.
 */
@Composable
fun TokenSkinPreview(
    style: TokenStyle,
    color: PlayerColor = PlayerColor.BLUE,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(42.dp)) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension * 0.34f
        when (style) {
            TokenStyle.CLASSIC_PAWN -> {
                // Seamless Teardrop Map-Pin Goti matching Play Store Ludo
                val hr = r * 0.82f
                val d = hr * 1.48f
                val tipY = c.y + r * 0.92f
                val head = Offset(c.x, tipY - d)
                val thetaDeg = 47.5f
                val pin = Path().apply {
                    arcTo(
                        rect = androidx.compose.ui.geometry.Rect(
                            left = head.x - hr,
                            top = head.y - hr,
                            right = head.x + hr,
                            bottom = head.y + hr
                        ),
                        startAngleDegrees = 90f + thetaDeg,
                        sweepAngleDegrees = 360f - 2f * thetaDeg,
                        forceMoveTo = true
                    )
                    lineTo(c.x, tipY)
                    close()
                }
                drawPath(pin, Brush.radialGradient(listOf(Color.White, Color(0xFFD5DCE8)), center = Offset(head.x - hr * 0.2f, head.y - hr * 0.2f), radius = hr * 2f))
                drawPath(pin, Color(0xFF232C3B), style = Stroke(width = 2.2f))
                drawCircle(color.primaryColor(), hr * 0.56f, head)
                drawCircle(Color(0xFF1E293B), hr * 0.56f, head, style = Stroke(width = 1.5f))
            }
            TokenStyle.STAR_DISC -> {
                drawCircle(Color.White, r * 0.95f, c)
                drawCircle(color.primaryColor(), r * 0.82f, c)
                drawCircle(Color.White, r * 0.35f, c)
            }
            TokenStyle.ROYAL_CROWN -> {
                val base = Offset(c.x, c.y + r * 0.35f)
                val head = Offset(c.x, c.y - r * 0.25f)
                drawCircle(color.primaryColor(), r * 0.8f, base)
                drawCircle(BrassGold, r * 0.55f, head)
                drawCircle(Color.White, r * 0.55f, head, style = Stroke(width = 2f))
            }
            TokenStyle.CRYSTAL_SHIELD -> {
                val gem = Path().apply {
                    moveTo(c.x, c.y - r * 1.05f)
                    lineTo(c.x + r * 0.85f, c.y - r * 0.1f)
                    lineTo(c.x, c.y + r * 1.0f)
                    lineTo(c.x - r * 0.85f, c.y - r * 0.1f)
                    close()
                }
                drawPath(gem, color.primaryColor())
                drawPath(gem, Color.White, style = Stroke(width = 2.2f))
            }
        }
    }
}
