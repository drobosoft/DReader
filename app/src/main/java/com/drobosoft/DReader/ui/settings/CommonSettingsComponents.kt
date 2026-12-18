package com.drobosoft.DReader.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

internal fun snapSettingValue(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    step: Float,
    defaultValue: Float
): Float {
    if (step <= 0f) return value.coerceIn(valueRange.start, valueRange.endInclusive)
    val nearest = valueRange.start + ((value - valueRange.start) / step).roundToInt() * step
    val snapped = if (kotlin.math.abs(value - defaultValue) <= step * 0.6f ||
        kotlin.math.abs(nearest - defaultValue) <= step * 0.6f
    ) defaultValue else nearest
    return snapped.coerceIn(valueRange.start, valueRange.endInclusive)
}

internal fun stepSettingValue(
    value: Float,
    direction: Int,
    valueRange: ClosedFloatingPointRange<Float>,
    step: Float,
    defaultValue: Float
): Float = snapSettingValue(value + direction * step, valueRange, step, defaultValue)

@Composable
fun SettingHeader(
    title: String,
    isExpandable: Boolean = false,
    isExpanded: Boolean = false,
    onToggle: () -> Unit = {},
    onReset: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 14.dp, bottom = 6.dp)
            .then(if (isExpandable) Modifier.clickable(onClick = onToggle) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title.uppercase(),
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            color = Color.Black
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (onReset != null) {
                IconButton(onClick = onReset, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reset $title to defaults", tint = Color.Black, modifier = Modifier.size(19.dp))
                }
            }
            if (isExpandable) {
                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun SettingsGroupContainer(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, Color.Black),
        color = Color.White
    ) {
        Column(content = content)
    }
}

@Composable
fun SwitchSetting(label: String, checked: Boolean, enabled: Boolean = true, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = if (enabled) Color.Black else Color.DarkGray, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color.Black,
                uncheckedThumbColor = Color.Black,
                uncheckedTrackColor = Color.White,
                uncheckedBorderColor = Color.Black,
                disabledCheckedTrackColor = Color.LightGray,
                disabledUncheckedTrackColor = Color.White,
                disabledUncheckedBorderColor = Color.LightGray
            )
        )
    }
}

@Composable
fun SliderSetting(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    displayValue: String,
    defaultValue: Float,
    steps: Int = 0,
    stepSize: Float? = null,
    defaultDisplayValue: String = defaultValue.toString()
) {
    SliderWithDefaultTick(
        label = label,
        value = value,
        valueRange = valueRange,
        onValueChange = onValueChange,
        displayValue = displayValue,
        defaultValue = defaultValue,
        steps = steps,
        stepSize = stepSize,
        defaultDisplayValue = defaultDisplayValue
    )
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun SliderWithDefaultTick(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    displayValue: String,
    defaultValue: Float,
    steps: Int = 0,
    stepSize: Float? = null,
    defaultDisplayValue: String = defaultValue.toString()
) {
    val interval = stepSize ?: if (steps > 0) {
        (valueRange.endInclusive - valueRange.start) / (steps + 1)
    } else {
        (valueRange.endInclusive - valueRange.start) / 100f
    }
    Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            Text(text = label, color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(
                text = displayValue,
                color = Color.Black,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black
            )
        }
        
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Text("APP DEFAULT  $defaultDisplayValue", color = Color.DarkGray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
        
        Row(
            modifier = Modifier.fillMaxWidth().height(48.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(
                onClick = { onValueChange(stepSettingValue(value, -1, valueRange, interval, defaultValue)) },
                enabled = value > valueRange.start,
                modifier = Modifier.size(44.dp)
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Decrease $label", tint = Color.Black)
            }
            Slider(
                value = value,
                onValueChange = { rawValue ->
                    onValueChange(snapSettingValue(rawValue, valueRange, interval, defaultValue))
                },
                valueRange = valueRange,
                steps = steps.coerceAtLeast(0),
                modifier = Modifier.weight(1f).height(40.dp),
                thumb = { EInkSliderThumb() },
                track = { sliderState ->
                    Canvas(Modifier.fillMaxWidth().height(28.dp)) {
                        val centerY = size.height / 2f
                        val fraction = ((sliderState.value - valueRange.start) /
                            (valueRange.endInclusive - valueRange.start)).coerceIn(0f, 1f)
                        val defaultFraction = ((defaultValue - valueRange.start) /
                            (valueRange.endInclusive - valueRange.start)).coerceIn(0f, 1f)
                        drawLine(
                            color = Color.Black,
                            start = Offset(0f, centerY),
                            end = Offset(size.width, centerY),
                            strokeWidth = 1.dp.toPx()
                        )
                        if (fraction > 0f) {
                            drawLine(
                                color = Color.Black,
                                start = Offset(0f, centerY),
                                end = Offset(size.width * fraction, centerY),
                                strokeWidth = 5.dp.toPx()
                            )
                        }
                        val defaultX = size.width * defaultFraction
                        drawLine(
                            color = Color.Black,
                            start = Offset(defaultX, centerY - 5.dp.toPx()),
                            end = Offset(defaultX, centerY + 5.dp.toPx()),
                            strokeWidth = 1.5.dp.toPx()
                        )
                    }
                }
            )
            IconButton(
                onClick = { onValueChange(stepSettingValue(value, 1, valueRange, interval, defaultValue)) },
                enabled = value < valueRange.endInclusive,
                modifier = Modifier.size(44.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Increase $label", tint = Color.Black)
            }
        }
    }
}

@Composable
internal fun EInkSliderThumb() {
    Box(
        modifier = Modifier
            .size(width = 12.dp, height = 22.dp)
            .background(Color.White, RoundedCornerShape(2.dp))
            .border(1.5.dp, Color.Black, RoundedCornerShape(2.dp)),
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.fillMaxHeight(0.55f).width(2.dp).background(Color.Black))
    }
}

@Composable
fun IntSliderWithDefaultTick(
    label: String,
    value: Int,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Int) -> Unit,
    displayValue: String = value.toString(),
    defaultValue: Int,
    step: Int = 1,
    defaultDisplayValue: String = defaultValue.toString()
) {
    val safeStep = step.coerceAtLeast(1)
    val steps = (((valueRange.endInclusive - valueRange.start) / safeStep).roundToInt() - 1).coerceAtLeast(0)
    val stepSize = safeStep.toFloat()
    SliderWithDefaultTick(
        label = label,
        value = value.toFloat(),
        valueRange = valueRange,
        onValueChange = { rawValue ->
            onValueChange(snapSettingValue(rawValue, valueRange, stepSize, defaultValue.toFloat()).roundToInt())
        },
        displayValue = displayValue,
        defaultValue = defaultValue.toFloat(),
        steps = steps,
        stepSize = stepSize,
        defaultDisplayValue = defaultDisplayValue
    )
}

@Composable
fun NumericSettingItem(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    valueRange: IntRange,
    step: Int = 1
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 15.sp, color = Color.Black, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(value.toString(), fontSize = 16.sp, color = Color.Black, fontWeight = FontWeight.Black, modifier = Modifier.padding(end = 16.dp))
            
            IconButton(
                onClick = { if (value > valueRange.first) onValueChange(value - step) },
                modifier = Modifier.size(36.dp).border(1.5.dp, Color.Black, CircleShape)
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(20.dp), tint = Color.Black)
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            IconButton(
                onClick = { if (value < valueRange.last) onValueChange(value + step) },
                modifier = Modifier.size(36.dp).border(1.5.dp, Color.Black, CircleShape)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(20.dp), tint = Color.Black)
            }
        }
    }
}

@Composable
fun DropdownSettingItem(
    label: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 15.sp, color = Color.Black, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color.White,
            border = BorderStroke(1.5.dp, Color.Black),
            modifier = Modifier.padding(start = 8.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(value, fontSize = 14.sp, color = Color.Black, fontWeight = FontWeight.Black)
                Spacer(Modifier.width(6.dp))
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.Black)
            }
        }
    }
}

@Composable
fun DropdownMenuSettingItem(
    label: String,
    value: String,
    options: List<String>,
    onOptionSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 15.sp, color = Color.Black, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        
        Box {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color.White,
                border = BorderStroke(1.5.dp, Color.Black),
                modifier = Modifier
                    .clickable { expanded = true }
                    .padding(start = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(value, fontSize = 14.sp, color = Color.Black, fontWeight = FontWeight.Black)
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.Black)
                }
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(Color.White).border(1.5.dp, Color.Black)
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option.uppercase(), fontWeight = FontWeight.Bold, color = Color.Black) },
                        onClick = {
                            onOptionSelected(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun TextFieldSetting(
    label: String,
    value: String,
    isPassword: Boolean = false,
    onValueChange: (String) -> Unit
) {
    var localValue by remember(value) { mutableStateOf(value) }
    var passwordVisible by remember { mutableStateOf(false) }

    val latestLocalValue by rememberUpdatedState(localValue)
    val latestCommittedValue by rememberUpdatedState(value)
    val latestOnValueChange by rememberUpdatedState(onValueChange)

    LaunchedEffect(localValue) {
        if (localValue != value) {
            delay(500)
            latestOnValueChange(localValue)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            if (latestLocalValue != latestCommittedValue) {
                latestOnValueChange(latestLocalValue)
            }
        }
    }

    Column(Modifier.fillMaxWidth().padding(16.dp)) {
        Text(
            text = label.uppercase(),
            color = Color.Black,
            fontSize = 11.sp,
            fontWeight = FontWeight.Black
        )
        OutlinedTextField(
            value = localValue,
            onValueChange = { localValue = it },
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            textStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold, color = Color.Black),
            visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
            trailingIcon = {
                if (isPassword) {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = if (passwordVisible) "Hide" else "Show",
                            tint = Color.Black
                        )
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Black,
                unfocusedBorderColor = Color.Black,
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                cursorColor = Color.Black
            ),
            singleLine = true,
            shape = RoundedCornerShape(8.dp)
        )
    }
}

@Composable
fun ProviderSetting(
    provider: String,
    onProviderChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    showDebugProvider: Boolean = false
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.5.dp, Color.Black),
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Black)
        ) {
            Text(
                text = when {
                    provider.equals("deepl", true) -> "DEEPL (ONESHOT)"
                    provider.equals("deepl_custom", true) -> "DEEPL (SERVER / DEEPLX)"
                    provider.equals("custom", true) -> "CUSTOM AI"
                    provider.equals("debug_fake", true) && showDebugProvider -> "DEBUG FAKE"
                    else -> "GOOGLE TRANSLATE"
                }.uppercase(),
                fontWeight = FontWeight.Black,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(Color.White).border(1.dp, Color.Black)
        ) {
            DropdownMenuItem(
                text = { Text("GOOGLE TRANSLATE", fontWeight = FontWeight.Bold) },
                onClick = { onProviderChange("google"); expanded = false }
            )
            DropdownMenuItem(
                text = { Text("DEEPL (ONESHOT)", fontWeight = FontWeight.Bold) },
                onClick = { onProviderChange("deepl"); expanded = false }
            )
            DropdownMenuItem(
                text = { Text("DEEPL (SERVER / DEEPLX)", fontWeight = FontWeight.Bold) },
                onClick = { onProviderChange("deepl_custom"); expanded = false }
            )
            DropdownMenuItem(
                text = { Text("CUSTOM AI", fontWeight = FontWeight.Bold) },
                onClick = { onProviderChange("custom"); expanded = false }
            )
            if (showDebugProvider) {
                DropdownMenuItem(
                    text = { Text("DEBUG FAKE", fontWeight = FontWeight.Bold) },
                    onClick = { onProviderChange("debug_fake"); expanded = false }
                )
            }
        }
    }
}

@Composable
fun ModeSelectorSetting(
    label: String,
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(16.dp)) {
        Text(text = label.uppercase(), color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { option ->
                val isSelected = option.equals(selectedOption, ignoreCase = true)
                OutlinedButton(
                    onClick = { onOptionSelected(option) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isSelected) Color.Black else Color.White,
                        contentColor = if (isSelected) Color.White else Color.Black
                    ),
                    border = BorderStroke(1.5.dp, Color.Black),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(option.uppercase(), fontSize = 12.sp, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

enum class SettingsSection(val label: String, val icon: ImageVector) {
    Appearance("Type & Layout", Icons.Default.FormatSize),
    Display("Display", Icons.Default.Tune),
    Translation("Translation", Icons.Default.Translate),
    Controls("Controls", Icons.Default.TouchApp),
    Pdf("PDF", Icons.Default.PictureAsPdf);

    companion object {
        val EpubSections = listOf(Appearance, Display, Translation, Controls)
        val PdfSections = listOf(Pdf, Display, Controls)
    }
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
fun SettingsScreenFrame(
    section: SettingsSection,
    onBack: () -> Unit,
    onSectionSelected: (SettingsSection) -> Unit,
    listState: LazyListState? = null,
    availableSections: List<SettingsSection> = SettingsSection.EpubSections,
    content: LazyListScope.() -> Unit
) {
    val activeListState = listState ?: rememberLazyListState()
    CompositionLocalProvider(LocalOverscrollFactory provides null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.38f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onBack
                )
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.8f)
                    .align(Alignment.BottomCenter)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    ),
                shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
                color = Color.White,
                contentColor = Color.Black,
                border = BorderStroke(1.dp, Color.Black)
            ) {
                Column(Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .height(50.dp)
                            .padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.Black)
                            }
                            Text(
                                text = section.label,
                                color = Color.Black,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            availableSections.forEach { tab ->
                                val selected = section == tab
                                Surface(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clickable { onSectionSelected(tab) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (selected) Color.Black else Color.White,
                                    border = BorderStroke(1.dp, Color.Black)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = tab.icon,
                                            contentDescription = tab.label,
                                            tint = if (selected) Color.White else Color.Black,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = Color.Black, thickness = 1.dp)
                    LazyColumn(
                        state = activeListState,
                        modifier = Modifier.fillMaxSize().background(Color.White),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        content = content
                    )
                }
            }
        }
    }
}
