package com.javastudio.mobile.ui.theme

import androidx.compose.ui.graphics.Color

val StudioNight = Color(0xFF0D1016)
val StudioNightSurface = Color(0xFF141821)
val StudioNightRaised = Color(0xFF1A1F2A)
val StudioNightBorder = Color(0xFF2A3140)
val StudioNightText = Color(0xFFE8ECF4)
val StudioNightMuted = Color(0xFF93A0B5)
val StudioBlue = Color(0xFF6FA8FF)
val StudioGreen = Color(0xFF7DD3A7)
val StudioAmber = Color(0xFFFFC56E)
val StudioRed = Color(0xFFFF7B82)
val StudioViolet = Color(0xFFC4A7FF)
val StudioCyan = Color(0xFF74D6E8)

val StudioLight = Color(0xFFF6F8FC)
val StudioLightSurface = Color(0xFFFFFFFF)
val StudioLightRaised = Color(0xFFEEF2F8)
val StudioLightBorder = Color(0xFFD7DEE9)
val StudioLightText = Color(0xFF17202D)
val StudioLightMuted = Color(0xFF607086)
val StudioBlueLight = Color(0xFF155FC4)

enum class AccentChoice(val label: String, val dark: Color, val light: Color) {
    Blue("Blue", StudioBlue, StudioBlueLight),
    Green("Green", StudioGreen, Color(0xFF187D55)),
    Amber("Amber", StudioAmber, Color(0xFF9A6100)),
    Violet("Violet", StudioViolet, Color(0xFF7442C8)),
}
