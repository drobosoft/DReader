package com.drobosoft.DReader.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
    SettingHeader("CUSTOM AI PROVIDERS", onReset = {
        val defaults = CustomAiProvider()
        viewModel.updateSettings { state ->
            state.copy(
                temperature = 0.2f,
                customAiProviders = state.customAiProviders.map { profile ->
                    if (profile.id == editingProviderId) profile.copy(url = defaults.url, model = defaults.model) else profile
                }
            )
        }
    })
    SettingsGroupContainer {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Translation Fallback Order", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            settings.orderedCustomAiProviders.forEachIndexed { index, provider ->
                Row(
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${index + 1}. ${provider.name}", modifier = Modifier.weight(1f), color = Color.Black, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(if (index == 0) "PRIMARY" else "BACKUP", color = Color.DarkGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    IconButton(
                        enabled = index > 0,
                        onClick = {
                            val order = settings.orderedCustomAiProviders.map { it.id }.toMutableList()
                            val moved = order.removeAt(index)
                            order.add(index - 1, moved)
                            viewModel.updateSettings { it.copy(translationProviderOrder = order, activeCustomAiProviderId = order.firstOrNull()) }
                        }
                    ) {
                        Icon(Icons.Default.KeyboardArrowUp, "Move ${provider.name} earlier", tint = Color.Black)
                    }
                    IconButton(
                        enabled = index < settings.orderedCustomAiProviders.lastIndex,
                        onClick = {
                            val order = settings.orderedCustomAiProviders.map { it.id }.toMutableList()
                            val moved = order.removeAt(index)
                            order.add(index + 1, moved)
                            viewModel.updateSettings { it.copy(translationProviderOrder = order, activeCustomAiProviderId = order.firstOrNull()) }
                        }
                    ) {
                        Icon(Icons.Default.KeyboardArrowDown, "Move ${provider.name} later", tint = Color.Black)
                    }
                }
            }
            HorizontalDivider(color = Color.Black, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Configure Profile:", modifier = Modifier.weight(0.4f), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                Box(modifier = Modifier.weight(0.6f)) {
                    var expanded by remember { mutableStateOf(false) }
                    val editingProvider = settings.customAiProviders.find { it.id == editingProviderId } ?: settings.customAiProviders.firstOrNull()
                    val displayName = editingProvider?.name ?: "Select Profile"

                    OutlinedButton(
                        onClick = { expanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.5.dp, Color.Black),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(displayName.uppercase(), color = Color.Black, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.background(Color.White).border(1.5.dp, Color.Black)
                    ) {
                        settings.customAiProviders.forEach { provider ->
                            DropdownMenuItem(
                                text = { Text(provider.name.uppercase(), color = Color.Black, fontWeight = FontWeight.Bold) },
                                onClick = {
                                    onSelectEditingProvider(provider.id)
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                if (settings.customAiProviders.size < 3) {
                    IconButton(
                        onClick = {
                            val newProvider = CustomAiProvider(name = "Provider ${settings.customAiProviders.size + 1}")
                            onSelectEditingProvider(newProvider.id)
                            viewModel.updateSettings {
                                it.copy(
                                    customAiProviders = it.customAiProviders + newProvider
                                )
                            }
                        },
                        modifier = Modifier.border(1.5.dp, Color.Black, RoundedCornerShape(8.dp))
                    ) {
                        Icon(Icons.Default.Add, "Add Provider", tint = Color.Black)
                    }
                }
            }

            val editingProvider = settings.customAiProviders.find { it.id == editingProviderId } ?: settings.customAiProviders.firstOrNull()
            if (editingProvider != null) {
                HorizontalDivider(color = Color.Black, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 12.dp))

                TextFieldSetting("Provider Name", editingProvider.name) { name ->
                    viewModel.updateSettings { s ->
                        s.copy(customAiProviders = s.customAiProviders.map {
                            if (it.id == editingProvider.id) it.copy(name = name) else it
                        })
                    }
                }
                HorizontalDivider(color = Color.Black, thickness = 0.5.dp)
                TextFieldSetting("API URL", editingProvider.url) { url ->
                    viewModel.updateSettings { s ->
                        s.copy(customAiProviders = s.customAiProviders.map {
                            if (it.id == editingProvider.id) it.copy(url = url) else it
                        })
                    }
                }
                HorizontalDivider(color = Color.Black, thickness = 0.5.dp)
                TextFieldSetting("Model Name", editingProvider.model) { model ->
                    viewModel.updateSettings { s ->
                        s.copy(customAiProviders = s.customAiProviders.map {
                            if (it.id == editingProvider.id) it.copy(model = model) else it
                        })
                    }
                }
                HorizontalDivider(color = Color.Black, thickness = 0.5.dp)
                TextFieldSetting("API Key", editingProvider.apiKey, isPassword = true) { key ->
                    viewModel.updateSettings { s ->
                        s.copy(customAiProviders = s.customAiProviders.map {
                            if (it.id == editingProvider.id) it.copy(apiKey = key) else it
                        })
                    }
                }

                HorizontalDivider(color = Color.Black, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 12.dp))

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
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = { onRequestDelete(editingProvider) },
                            colors = ButtonDefaults.textButtonColors(contentColor = Color.Black)
                        ) {
                            Icon(Icons.Default.Delete, null, tint = Color.Black)
                            Spacer(Modifier.width(4.dp))
                            Text("DELETE PROVIDER", fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }
    }
}
