package com.m3e.miremote.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Dvr
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.ModeFanOff
import androidx.compose.material.icons.rounded.Power
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.SatelliteAlt
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SurroundSound
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material.icons.rounded.WindPower
import androidx.compose.ui.graphics.vector.ImageVector

fun categoryIcon(id: String): ImageVector = when (id) {
    "tv" -> Icons.Rounded.Tv
    "ac" -> Icons.Rounded.AcUnit
    "stb" -> Icons.Rounded.Dvr
    "box" -> Icons.Rounded.Router
    "fan" -> Icons.Rounded.WindPower
    "purifier" -> Icons.Rounded.Air
    "projector" -> Icons.Rounded.Videocam
    "dvd" -> Icons.Rounded.Album
    "speaker" -> Icons.Rounded.Speaker
    "avr" -> Icons.Rounded.SurroundSound
    "camera" -> Icons.Rounded.CameraAlt
    "light" -> Icons.Rounded.Lightbulb
    "water_heater" -> Icons.Rounded.WaterDrop
    "iptv" -> Icons.Rounded.SatelliteAlt
    "vacuum" -> Icons.Rounded.CleaningServices
    "cooler" -> Icons.Rounded.ModeFanOff
    "room_heater" -> Icons.Rounded.Whatshot
    "plug" -> Icons.Rounded.Power
    "monitor" -> Icons.Rounded.DesktopWindows
    "gaming" -> Icons.Rounded.SportsEsports
    "custom" -> Icons.Rounded.Build
    else -> Icons.Rounded.LiveTv
}
