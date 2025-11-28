package com.example.heroesdelahorro.ventanas.tienda

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Icecream
import androidx.compose.ui.graphics.vector.ImageVector

object IconCatalog {
    fun icon(name: String?): ImageVector? = when (name) {
        "SmartToy" -> Icons.Filled.SmartToy
        "Icecream" -> Icons.Outlined.Icecream
        "Tablet"   -> Icons.Filled.Tablet
        else       -> null
    }
    fun overlay(name: String?): ImageVector? = when (name) {
        "AccessTime" -> Icons.Filled.AccessTime
        else         -> null
    }
}
