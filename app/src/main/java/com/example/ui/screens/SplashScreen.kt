package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.RoshanLudoLogoEmblem
import com.example.ui.components.RoyalBlueLudoBackdrop
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassGoldSoft
import kotlinx.coroutines.delay

private val STUDIO_TILES = listOf(
    Triple("r", Color(0xFFEA1D24), -4f),
    Triple("o", Color(0xFF8BC34A), 3f),
    Triple("s", Color(0xFFE040FB), -3f),
    Triple("h", Color(0xFFFFEB3B), 4f),
    Triple("a", Color(0xFF29B6F6), -3f),
    Triple("n", Color(0xFFFF9800), 3f)
)

@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    var showMainRoyalSplash by remember { mutableStateOf(false) }
    val progress = remember { Animatable(0f) }
    val scale = remember { Animatable(0.84f) }

    LaunchedEffect(Unit) {
        delay(650)
        showMainRoyalSplash = true
        scale.animateTo(1f, animationSpec = tween(480, easing = FastOutSlowInEasing))
        progress.animateTo(1f, animationSpec = tween(950, easing = FastOutSlowInEasing))
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinished
            )
            .testTag("splash_screen")
    ) {
        // Phase 1: Deep Blue Studio Spotlight (Screenshot 1)
        AnimatedVisibility(
            visible = !showMainRoyalSplash,
            enter = fadeIn(),
            exit = fadeOut(animationSpec = tween(300))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF0A4EC4),
                                Color(0xFF041D56),
                                Color(0xFF020B26)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    STUDIO_TILES.forEach { (letter, bgColor, tilt) ->
                        Box(
                            modifier = Modifier
                                .size(width = 40.dp, height = 46.dp)
                                .rotate(tilt)
                                .background(bgColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = letter,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF10131C)
                            )
                        }
                    }
                }
            }
        }

        // Phase 2: Royal Blue Diagonal Ludo Emblem + Loading Bar (Screenshot 6)
        AnimatedVisibility(
            visible = showMainRoyalSplash,
            enter = fadeIn(animationSpec = tween(320))
        ) {
            RoyalBlueLudoBackdrop {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier.graphicsLayer {
                            scaleX = scale.value
                            scaleY = scale.value
                        }
                    ) {
                        RoshanLudoLogoEmblem()
                    }

                    Spacer(modifier = Modifier.height(44.dp))

                    Box(
                        modifier = Modifier
                            .width(220.dp)
                            .height(14.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF06163B))
                            .border(1.5.dp, BrassGold, RoundedCornerShape(10.dp))
                            .padding(2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progress.value.coerceIn(0.05f, 1f))
                                .clip(RoundedCornerShape(8.dp))
                                .background(Brush.horizontalGradient(listOf(BrassGold, Color(0xFFFFE57F))))
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Loading Roshan Ko Ludo...",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = BrassGoldSoft
                    )
                }
            }
        }
    }
}
