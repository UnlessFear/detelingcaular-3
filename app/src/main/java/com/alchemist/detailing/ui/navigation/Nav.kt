package com.alchemist.detailing.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Timer
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Dest(val route: String, val title: String, val icon: ImageVector) {
    data object Calculator : Dest("calculator", "Калькулятор", Icons.Filled.Calculate)
    data object Shelf : Dest("shelf", "Моя полка", Icons.Filled.Inventory2)
    data object Guide : Dest("guide", "Шпаргалка", Icons.Filled.Timer)
    data object History : Dest("history", "История", Icons.Filled.History)
}

val bottomDests = listOf(Dest.Calculator, Dest.Shelf, Dest.Guide, Dest.History)
