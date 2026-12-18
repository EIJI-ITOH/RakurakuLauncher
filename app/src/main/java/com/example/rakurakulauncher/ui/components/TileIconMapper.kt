package com.example.rakurakulauncher.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.rakurakulauncher.ui.theme.RakurakuColors

object TileIconMapper {
    fun resolveIcon(iconName: String): ImageVector {
        return when (iconName.lowercase()) {
            "phone" -> Icons.Default.Phone
            "contacts" -> Icons.Default.Contacts
            "camera" -> Icons.Default.CameraAlt
            "photo" -> Icons.Default.PhotoLibrary
            "chat", "line" -> Icons.Default.Chat
            "sos" -> Icons.Default.Warning
            "calendar" -> Icons.Default.CalendarMonth
            "car" -> Icons.Default.DirectionsCar
            "list" -> Icons.Default.ListAlt
            "map" -> Icons.Default.Map
            "manual" -> Icons.Default.MenuBook
            "search" -> Icons.Default.Search
            "loan" -> Icons.Default.AccountBalance
            "survey_private" -> Icons.Default.Assignment
            "survey_gov" -> Icons.Default.FactCheck
            "calculator" -> Icons.Default.Calculate
            "study" -> Icons.Default.School
            "dictionary" -> Icons.Default.MenuBook
            "test" -> Icons.Default.Quiz
            "browser" -> Icons.Default.Language
            "location" -> Icons.Default.LocationOn
            "menu" -> Icons.Default.RestaurantMenu
            "order" -> Icons.Default.ShoppingCart
            "info" -> Icons.Default.Info
            "wifi" -> Icons.Default.Wifi
            "bell" -> Icons.Default.NotificationsActive
            else -> Icons.Default.Apps
        }
    }

    fun resolveColor(colorName: String): Color {
        return when (colorName.uppercase()) {
            "GREEN" -> RakurakuColors.DeepGreen
            "RED" -> RakurakuColors.AlertRed
            else -> RakurakuColors.DeepBlue
        }
    }
}
