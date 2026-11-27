package com.alchemist.detailing.ui.components

import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.alchemist.detailing.ui.theme.CardDark2
import com.alchemist.detailing.ui.theme.NeonCyan
import com.alchemist.detailing.ui.theme.TextPrimary
import com.alchemist.detailing.ui.theme.TextSecondary
import com.alchemist.detailing.viewmodel.AlchemistViewModel

@Composable
fun chipColors(selected: Boolean) = FilterChipDefaults.filterChipColors(
    containerColor = CardDark2,
    labelColor = TextPrimary,
    selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
    selectedLabelColor = NeonCyan
)

@Composable
fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedContainerColor = CardDark2,
    unfocusedContainerColor = CardDark2,
    focusedBorderColor = NeonCyan,
    unfocusedBorderColor = Color(0xFF444444),
    focusedLabelColor = NeonCyan,
    unfocusedLabelColor = TextSecondary,
    cursorColor = NeonCyan
)

@Composable
fun switchColors() = SwitchDefaults.colors(
    checkedThumbColor = Color.Black,
    checkedTrackColor = NeonCyan,
    uncheckedThumbColor = TextSecondary,
    uncheckedTrackColor = Color(0xFF555555)
)

fun fmtMl(v: Double): String = AlchemistViewModel.fmtMl(AlchemistViewModel.round05(v))
fun fmtMoney(v: Double): String = String.format("%.2f", v)
