package com.drobosoft.DReader.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drobosoft.DReader.data.CustomAiProvider
import com.drobosoft.DReader.data.UserSettings

@Composable
fun DeleteCustomAiProviderDialog(
    provider: CustomAiProvider,
    onConfirmDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onConfirmDelete) {
                Text("DELETE", color = Color.Black, fontWeight = FontWeight.Black)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        title = { Text("Delete Provider?", color = Color.Black, fontWeight = FontWeight.Black) },
        text = { Text("Are you sure you want to delete '${provider.name}'?", color = Color.Black) },
        containerColor = Color.White,
        shape = RoundedCornerShape(12.dp),
        tonalElevation = 0.dp
    )
}

@Composable
fun CustomAiProvidersSection(
    settings: UserSettings,
    editingProviderId: String?,
    onSelectEditingProvider: (String) -> Unit,
    onRequestDelete: (CustomAiProvider) -> Unit,
    viewModel: SettingsViewModel
) {
    val editingProvider = settings.customAiProviders.find { it.id == editingProviderId }
        ?: settings.customAiProviders.firstOrNull()

    if (settings.orderedCustomAiProviders.isNotEmpty()) {
        SettingsBoxedList(title = "AI Priority & Fallback Order") {
            settings.orderedCustomAiProviders.forEachIndexed { index, provider ->
                if (index > 0) SettingsRowDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${index + 1}. ${provider.name}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (index == 0) "Primary" else "Backup #$index",
                            fontSize = 12.sp,
                            color = Color.DarkGray
                        )
                    }
                    IconButton(
                        enabled = index > 0,
                        onClick = {
                            val order = settings.orderedCustomAiProviders.map { it.id }.toMutableList()
                            val moved = order.removeAt(index)
                            order.add(index - 1, moved)
                            viewModel.updateSettings {
                                it.copy(
                                    translationProviderOrder = order,
                                    activeCustomAiProviderId = order.firstOrNull()
                                )
                            }
                        }
                    ) {
                        Icon(
                            Icons.Default.KeyboardArrowUp,
                            contentDescription = "Move ${provider.name} earlier",
                            tint = if (index > 0) Color.Black else Color.LightGray
                        )
                    }
                    IconButton(
                        enabled = index < settings.orderedCustomAiProviders.lastIndex,
                        onClick = {
                            val order = settings.orderedCustomAiProviders.map { it.id }.toMutableList()
                            val moved = order.removeAt(index)
                            order.add(index + 1, moved)
                            viewModel.updateSettings {
                                it.copy(
                                    translationProviderOrder = order,
                                    activeCustomAiProviderId = order.firstOrNull()
                                )
                            }
                        }
                    ) {
                        Icon(
                            Icons.Default.KeyboardArrowDown,
                            contentDescription = "Move ${provider.name} later",
                            tint = if (index < settings.orderedCustomAiProviders.lastIndex) Color.Black else Color.LightGray
                        )
                    }
                }
            }
        }
        SettingsTips("Priority order applies to both paragraph translation and Word Explanation fallback.")
    }

    SettingsBoxedList(
        title = "Custom AI Profile",
        onReset = {
            val defaults = CustomAiProvider()
            viewModel.updateSettings { state ->
                state.copy(
                    temperature = 0.2f,
                    customAiProviders = state.customAiProviders.map { profile ->
                        if (profile.id == editingProvider?.id) profile.copy(url = defaults.url, model = defaults.model) else profile
                    }
                )
            }
        }
    ) {
        if (settings.customAiProviders.isNotEmpty()) {
            SettingsComboRow(
                title = "Configure Profile",
                selectedLabel = editingProvider?.name ?: "Select Profile",
                options = settings.customAiProviders.map { it.id to it.name },
                onOptionSelected = onSelectEditingProvider
            )
        }
        if (settings.customAiProviders.size < 3) {
            if (settings.customAiProviders.isNotEmpty()) SettingsRowDivider()
            SettingsActionRow(
                title = "Add AI Profile",
                subtitle = "${settings.customAiProviders.size}/3 configured",
                leadingIcon = Icons.Default.Add,
                onClick = {
                    val newProvider = CustomAiProvider(name = "Provider ${settings.customAiProviders.size + 1}")
                    onSelectEditingProvider(newProvider.id)
                    viewModel.updateSettings {
                        it.copy(customAiProviders = it.customAiProviders + newProvider)
                    }
                }
            )
        }

        if (editingProvider != null) {
            SettingsRowDivider()
            TextFieldSetting("Provider Name", editingProvider.name) { name ->
                viewModel.updateSettings { s ->
                    s.copy(customAiProviders = s.customAiProviders.map {
                        if (it.id == editingProvider.id) it.copy(name = name) else it
                    })
                }
            }
            SettingsRowDivider()
            TextFieldSetting("API URL", editingProvider.url) { url ->
                viewModel.updateSettings { s ->
                    s.copy(customAiProviders = s.customAiProviders.map {
                        if (it.id == editingProvider.id) it.copy(url = url) else it
                    })
                }
            }
            SettingsRowDivider()
            TextFieldSetting("Model Name", editingProvider.model) { model ->
                viewModel.updateSettings { s ->
                    s.copy(customAiProviders = s.customAiProviders.map {
                        if (it.id == editingProvider.id) it.copy(model = model) else it
                    })
                }
            }
            SettingsRowDivider()
            TextFieldSetting("API Key", editingProvider.apiKey, isPassword = true) { key ->
                viewModel.updateSettings { s ->
                    s.copy(customAiProviders = s.customAiProviders.map {
                        if (it.id == editingProvider.id) it.copy(apiKey = key) else it
                    })
                }
            }
            SettingsRowDivider()
            SliderSetting(
                label = "Temperature",
                value = settings.temperature,
                valueRange = 0f..1f,
                onValueChange = { v -> viewModel.updateSettingsFromSlider { it.copy(temperature = v) } },
                displayValue = "%.1f".format(settings.temperature),
                defaultValue = 0.2f,
                steps = 9,
                stepSize = 0.1f,
                defaultDisplayValue = "0.2"
            )
            if (settings.customAiProviders.size > 1) {
                SettingsRowDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = { onRequestDelete(editingProvider) },
                        colors = ButtonDefaults.textButtonColors(contentColor = Color.Black)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("DELETE PROVIDER", fontWeight = FontWeight.Black, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
