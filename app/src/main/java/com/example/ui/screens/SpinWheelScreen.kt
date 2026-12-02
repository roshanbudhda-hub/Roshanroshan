package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserPreferences
import com.example.ui.theme.BrassGold
import com.example.ui.theme.LudoBlue
import com.example.ui.theme.LudoGreen
import com.example.ui.theme.LudoRed
import com.example.ui.theme.LudoYellow
import com.example.ui.theme.TextOnGold
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class SpinSlice(
    val label: String,
    val coins: Int,
    val diamonds: Int,
    val color: Color
)

private val SPIN_SLICES = listOf(
    SpinSlice("+100 🪙", 100, 0, LudoRed),
    SpinSlice("+250 🪙", 250, 0, LudoBlue),
    SpinSlice("+10 💎", 0, 10, Color(0xFF00ACC1)),
    SpinSlice("+500 🪙", 500, 0, LudoGreen),
    SpinSlice("+150 🪙", 150, 0, LudoYellow),
    SpinSlice("+25 💎", 0, 25, Color(0xFF7B1FA2)),
    SpinSlice("+300 🪙", 300, 0, Color(0xFFE65100)),
    SpinSlice("+50 🪙", 50, 0, Color(0xFF283593))
)

@Composable
fun SpinWheelScreen(
    preferences: UserPreferences,
    onSpinComplete: (coinsWon: Int, diamondsWon: Int, useFreeSpin: Boolean) -> Unit,
    onUiTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val rotation = remember { Animatable(0f) }
    var isSpinning by remember { mutableStateOf(false) }
    var lastRewardMessage by remember { mutableStateOf("Spin the Royal Wheel to win Coins & Diamonds!") }

    val epochDay = System.currentTimeMillis() / 86_400_000L
    val hasFreeSpin = preferences.canFreeSpin(epochDay)
    val canAffordPaidSpin = preferences.coins >= 100
    val textMeasurer = rememberTextMeasurer()

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "LUCKY SPIN WHEEL",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = BrassGold
            )

            // Result Banner
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF071D4F),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, BrassGold.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
            ) {
                Text(
                    text = lastRewardMessage,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }

            // Wheel + Top Pointer
            Box(
                contentAlignment = Alignment.TopCenter,
                modifier = Modifier.size(286.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .size(268.dp)
                        .align(Alignment.BottomCenter)
                ) {
                    val sliceAngle = 360f / SPIN_SLICES.size
                    val radius = size.minDimension / 2f
                    val center = Offset(size.width / 2f, size.height / 2f)

                    // Outer Gold Rim
                    drawCircle(color = BrassGold, radius = radius, center = center)

                    rotate(degrees = rotation.value, pivot = center) {
                        val innerRadius = radius * 0.92f
                        val topLeft = Offset(center.x - innerRadius, center.y - innerRadius)
                        val arcSize = Size(innerRadius * 2f, innerRadius * 2f)

                        SPIN_SLICES.forEachIndexed { idx, slice ->
                            // Start from -90 (top) so slice 0 aligns cleanly at top
                            val startDeg = -90f + idx * sliceAngle - sliceAngle / 2f
                            drawArc(
                                color = slice.color,
                                startAngle = startDeg,
                                sweepAngle = sliceAngle,
                                useCenter = true,
                                topLeft = topLeft,
                                size = arcSize
                            )
                            drawArc(
                                color = Color.White.copy(alpha = 0.7f),
                                startAngle = startDeg,
                                sweepAngle = sliceAngle,
                                useCenter = true,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = 2.5f)
                            )

                            val midRad = (-90.0 + idx * sliceAngle) * (PI / 180.0)
                            val labelRadius = innerRadius * 0.64f
                            val lx = center.x + (labelRadius * cos(midRad)).toFloat()
                            val ly = center.y + (labelRadius * sin(midRad)).toFloat()

                            val measured = textMeasurer.measure(
                                text = slice.label,
                                style = TextStyle(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            )
                            drawText(
                                textLayoutResult = measured,
                                topLeft = Offset(
                                    x = lx - measured.size.width / 2f,
                                    y = ly - measured.size.height / 2f
                                )
                            )
                        }
                    }

                    // Center Golden Hub
                    drawCircle(color = Color.White, radius = radius * 0.19f, center = center)
                    drawCircle(color = BrassGold, radius = radius * 0.15f, center = center)
                }

                // Top Triangle Pointer
                Canvas(modifier = Modifier.size(34.dp)) {
                    val p = Path().apply {
                        moveTo(size.width * 0.15f, 0f)
                        lineTo(size.width * 0.85f, 0f)
                        lineTo(size.width * 0.50f, size.height * 0.90f)
                        close()
                    }
                    drawPath(p, BrassGold)
                    drawPath(p, Color.White, style = Stroke(width = 2.5f))
                }
            }

            Button(
                onClick = {
                    if (isSpinning) return@Button
                    val useFree = hasFreeSpin
                    if (!useFree && !canAffordPaidSpin) return@Button

                    onUiTap()
                    isSpinning = true
                    val targetSliceIdx = Random.nextInt(SPIN_SLICES.size)
                    val sliceAngle = 360f / SPIN_SLICES.size
                    val currentMod = ((rotation.value % 360f) + 360f) % 360f
                    val desiredMod = ((360f - targetSliceIdx * sliceAngle) % 360f + 360f) % 360f
                    val deltaMod = ((desiredMod - currentMod) + 360f) % 360f
                    val targetRotation = rotation.value + 360f * 5f + deltaMod

                    scope.launch {
                        rotation.animateTo(
                            targetValue = targetRotation,
                            animationSpec = tween(
                                durationMillis = 3200,
                                easing = CubicBezierEasing(0.12f, 0.82f, 0.24f, 1f)
                            )
                        )
                        val won = SPIN_SLICES[targetSliceIdx]
                        lastRewardMessage = "You won ${won.label}!"
                        onSpinComplete(won.coins, won.diamonds, useFree)
                        isSpinning = false
                    }
                },
                enabled = !isSpinning && (hasFreeSpin || canAffordPaidSpin),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrassGold,
                    contentColor = TextOnGold
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("spin_wheel_button")
            ) {
                Text(
                    text = when {
                        isSpinning -> "Spinning..."
                        hasFreeSpin -> "FREE DAILY SPIN"
                        canAffordPaidSpin -> "SPIN FOR 100 COINS"
                        else -> "Need 100 Coins to Spin"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
