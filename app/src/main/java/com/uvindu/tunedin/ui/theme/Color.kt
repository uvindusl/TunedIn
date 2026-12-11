package com.uvindu.tunedin.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Core brand & acoustic palette (Dark-first audio lab)
val SkyCyan80 = Color(0xFF38BDF8)
val SkyCyan20 = Color(0xFF00344C)
val SkyCyan30 = Color(0xFF004C6D)
val SkyCyan90 = Color(0xFFC5E7FF)

val Teal80 = Color(0xFF2DD4BF)
val Teal20 = Color(0xFF003731)
val Teal30 = Color(0xFF005048)
val Teal90 = Color(0xFF99F6E4)

val Amber80 = Color(0xFFFBBF24)
val Amber20 = Color(0xFF452B00)
val Amber30 = Color(0xFF633F00)
val Amber90 = Color(0xFFFDE68A)

val ErrorDark = Color(0xFFF87171)
val ErrorContainerDark = Color(0xFF7F1D1D)

// Dark surfaces (deep slate/obsidian for clear FR curve contrast)
val DarkBackground = Color(0xFF0B111A)
val DarkSurface = Color(0xFF0F1722)
val DarkSurfaceVariant = Color(0xFF1A2535)
val DarkSurfaceContainerLow = Color(0xFF131C29)
val DarkSurfaceContainer = Color(0xFF182232)
val DarkSurfaceContainerHigh = Color(0xFF212E42)
val DarkOnSurface = Color(0xFFE6EDF5)
val DarkOnSurfaceVariant = Color(0xFF9FB0C3)
val DarkOutline = Color(0xFF34455B)
val DarkOutlineVariant = Color(0xFF223044)

// Light palette
val SkyCyan40 = Color(0xFF0284C7)
val Teal40 = Color(0xFF0D9488)
val Amber40 = Color(0xFFD97706)
val ErrorLight = Color(0xFFDC2626)

val LightBackground = Color(0xFFF6F9FC)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFE6EEF6)
val LightSurfaceContainerLow = Color(0xFFF0F5FA)
val LightSurfaceContainer = Color(0xFFE8EFF7)
val LightSurfaceContainerHigh = Color(0xFFDCE6F2)
val LightOnSurface = Color(0xFF0F172A)
val LightOnSurfaceVariant = Color(0xFF475569)
val LightOutline = Color(0xFF94A3B8)
val LightOutlineVariant = Color(0xFFCBD5E1)

@Immutable
data class TunedInExtendedColors(
    val frCurve: Color,
    val targetCurve: Color,
    val postEqCurve: Color,
    val headroomSafe: Color,
    val clipAlert: Color,
    val gridLine: Color,
)

val DarkExtendedColors = TunedInExtendedColors(
    frCurve = Color(0xFF94A3B8),
    targetCurve = Color(0xFFF59E0B),
    postEqCurve = Color(0xFF38BDF8),
    headroomSafe = Color(0xFF34D399),
    clipAlert = Color(0xFFF87171),
    gridLine = Color(0xFF223044),
)

val LightExtendedColors = TunedInExtendedColors(
    frCurve = Color(0xFF64748B),
    targetCurve = Color(0xFFD97706),
    postEqCurve = Color(0xFF0284C7),
    headroomSafe = Color(0xFF059669),
    clipAlert = Color(0xFFDC2626),
    gridLine = Color(0xFFE2E8F0),
)
