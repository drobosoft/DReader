package com.drobosoft.DReader.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EInkSettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
    onNavigateSection: (SettingsSection) -> Unit = {},
    listState: LazyListState? = null,
    availableSections: List<SettingsSection> = SettingsSection.EpubSections
) {
    val settings by viewModel.settings.collectAsState()
    SettingsScreenFrame(
        SettingsSection.EInk,
        onBack,
        onNavigateSection,
        listState = listState,
        availableSections = availableSections
    ) {
        item { SettingHeader("E-INK REFRESH", onReset = {
            val defaults = com.drobosoft.DReader.data.UserSettings()
            viewModel.updateSettings { it.copy(refreshMode = defaults.refreshMode, fullRefreshInterval = defaults.fullRefreshInterval) }
        }) }
        item {
            SettingsGroupContainer {
                DropdownMenuSettingItem(
                    label = "Page Refresh Mode",
                    value = if (settings.refreshMode.equals("QUALITY", true)) "QUALITY" else "FAST",
                    options = listOf("FAST", "QUALITY"),
                    onOptionSelected = { mode -> viewModel.updateSettings { it.copy(refreshMode = mode) } }
                )
                HorizontalDivider(color = Color.Black, thickness = 1.dp)
                IntSliderWithDefaultTick(
                    label = "Full Refresh Interval",
                    value = settings.fullRefreshInterval,
                    valueRange = 1f..50f,
                    onValueChange = { value -> viewModel.updateSettingsFromSlider { it.copy(fullRefreshInterval = value) } },
                    displayValue = "${settings.fullRefreshInterval} pages",
                    defaultValue = 5,
                    step = 1,
                    defaultDisplayValue = "5 pages"
                )
            }
        }
        item { SettingHeader("DEVICE OPTIMIZATION") }
        item {
            SettingsGroupContainer {
                Text(
                    "BOOX refresh integration is enabled automatically on supported devices.",
                    color = Color.Black,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }
        }
    }
}
