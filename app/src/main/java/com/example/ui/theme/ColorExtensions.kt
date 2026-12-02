package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.model.PlayerColor

fun PlayerColor.primaryColor(): Color = when (this) {
    PlayerColor.RED -> LudoRed
    PlayerColor.GREEN -> LudoGreen
    PlayerColor.YELLOW -> LudoYellow
    PlayerColor.BLUE -> LudoBlue
}

fun PlayerColor.darkColor(): Color = when (this) {
    PlayerColor.RED -> LudoRedDark
    PlayerColor.GREEN -> LudoGreenDark
    PlayerColor.YELLOW -> LudoYellowDark
    PlayerColor.BLUE -> LudoBlueDark
}

fun PlayerColor.softColor(): Color = when (this) {
    PlayerColor.RED -> LudoRedSoft
    PlayerColor.GREEN -> LudoGreenSoft
    PlayerColor.YELLOW -> LudoYellowSoft
    PlayerColor.BLUE -> LudoBlueSoft
}
