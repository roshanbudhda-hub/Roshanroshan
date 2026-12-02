package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BrassGold
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RulesBottomSheet(
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MidnightSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "How to Play Roshan Ludo",
                style = MaterialTheme.typography.headlineMedium,
                color = BrassGold
            )

            RuleRow(
                icon = Icons.Rounded.Casino,
                title = "Roll a 6 to Enter",
                description = "A token starts inside its Home Yard and needs a roll of 6 to step onto your colored starting tile."
            )
            RuleRow(
                icon = Icons.Rounded.FlashOn,
                title = "Capture & Bonus Rolls",
                description = "Land on an opponent's token on a regular tile to send it back to their yard and earn a bonus roll! Rolling a 6 or reaching Home also awards a bonus roll."
            )
            RuleRow(
                icon = Icons.Rounded.Star,
                title = "Safe Star Tiles",
                description = "Colored starting tiles and Star squares are Safe Zones — tokens resting there cannot be captured."
            )
            RuleRow(
                icon = Icons.Rounded.WarningAmber,
                title = "Triple-6 Rule",
                description = "When enabled, rolling three consecutive 6s forfeits your turn and passes the dice to the next player."
            )
            RuleRow(
                icon = Icons.Rounded.EmojiEvents,
                title = "Exact Roll to Finish",
                description = "Guide all 4 tokens around the board and into your colored Home Stretch. You need an exact dice roll to enter the Center Crown!"
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun RuleRow(
    icon: ImageVector,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = BrassGold,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(24.dp)
        )
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}
