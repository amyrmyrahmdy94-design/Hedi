package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Scale
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.GpaCourseEntry
import com.example.core.MeasurementUnit
import com.example.core.PersianFormatters
import com.example.core.ProCalculatorEngine
import com.example.core.QuadraticSolution
import com.example.core.UnitCategory
import com.example.core.UnitConverterEngine
import com.example.ui.components.PildarCard
import com.example.ui.components.SoftButterflyWatermark
import com.example.ui.theme.LocalPildarColors

@Composable
fun StudyUnitConverterPanel(
    usePersianDigits: Boolean,
    initialInputValue: String? = null,
    onConsumeInitialInput: () -> Unit = {},
    onSendValueToCalculator: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    var selectedCategory by remember { mutableStateOf(UnitCategory.LENGTH) }
    val categoryUnits = remember(selectedCategory) { UnitConverterEngine.unitsFor(selectedCategory) }
    var fromUnit by remember { mutableStateOf(UnitConverterEngine.defaultPair(UnitCategory.LENGTH).first) }
    var toUnit by remember { mutableStateOf(UnitConverterEngine.defaultPair(UnitCategory.LENGTH).second) }
    var inputText by remember { mutableStateOf("1") }
    var copiedNotice by remember { mutableStateOf(false) }

    LaunchedEffect(initialInputValue) {
        if (!initialInputValue.isNullOrBlank()) {
            inputText = filterSignedDecimal(initialInputValue)
            onConsumeInitialInput()
        }
    }

    val parsedInput = remember(inputText) {
        PersianFormatters.toEnglishDigits(inputText).toDoubleOrNull()
    }
    val convertedValue = remember(parsedInput, fromUnit, toUnit) {
        parsedInput?.let { UnitConverterEngine.convert(it, fromUnit, toUnit) }
    }
    val allConversions = remember(parsedInput, fromUnit) {
        if (parsedInput != null) UnitConverterEngine.convertToAll(parsedInput, fromUnit) else emptyList()
    }
    val formulaHint = remember(fromUnit, toUnit, usePersianDigits) {
        UnitConverterEngine.formulaHint(fromUnit, toUnit, usePersianDigits)
    }

    fun selectCategory(category: UnitCategory) {
        selectedCategory = category
        val pair = UnitConverterEngine.defaultPair(category)
        fromUnit = pair.first
        toUnit = pair.second
        copiedNotice = false
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .testTag("study_unit_converter_panel"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Horizontal Category Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            UnitCategory.entries.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectCategory(cat) },
                    leadingIcon = {
                        Icon(
                            imageVector = iconForCategory(cat),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text(cat.titleFa, style = MaterialTheme.typography.labelMedium) },
                    modifier = Modifier.testTag("unit_cat_${cat.id}")
                )
            }
        }

        // Main Interactive Converter Card
        PildarCard(
            borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "تبدیل واحد ${selectedCategory.titleFa}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (copiedNotice) {
                        Text(
                            text = "کپی شد ✓",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Value input + sign toggle (especially useful for negative temperatures)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = {
                            inputText = filterSignedDecimal(it)
                            copiedNotice = false
                        },
                        label = { Text("مقدار (${fromUnit.nameFa})", style = MaterialTheme.typography.labelMedium) },
                        suffix = {
                            Text(
                                text = fromUnit.symbol,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("unit_converter_input")
                    )

                    if (selectedCategory == UnitCategory.TEMPERATURE) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    inputText = if (inputText.startsWith("-")) inputText.drop(1)
                                    else "-$inputText"
                                }
                                .testTag("unit_sign_toggle")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "±",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }

                // Quick Input Presets
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val presets = if (selectedCategory == UnitCategory.TEMPERATURE) {
                        listOf("0", "25", "37", "100")
                    } else {
                        listOf("1", "10", "100", "1000")
                    }
                    presets.forEach { preset ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    inputText = preset
                                    copiedNotice = false
                                }
                        ) {
                            Text(
                                text = if (usePersianDigits) PersianFormatters.toPersianDigits(preset) else preset,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 7.dp)
                            )
                        }
                    }
                }

                // From <-> Swap <-> To Unit Selectors
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    UnitDropdownSelector(
                        label = "از واحد",
                        selectedUnit = fromUnit,
                        options = categoryUnits,
                        onSelect = {
                            fromUnit = it
                            copiedNotice = false
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("unit_from_selector")
                    )

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable {
                                val prev = fromUnit
                                fromUnit = toUnit
                                toUnit = prev
                                copiedNotice = false
                            }
                            .testTag("unit_swap_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.SwapHoriz,
                                contentDescription = "جابه‌جایی واحدها",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    UnitDropdownSelector(
                        label = "به واحد",
                        selectedUnit = toUnit,
                        options = categoryUnits,
                        onSelect = {
                            toUnit = it
                            copiedNotice = false
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("unit_to_selector")
                    )
                }

                // Luminous Conversion Result Box with Warm Gradient & Butterfly Watermark
                val isDark = LocalPildarColors.current.isDark
                val resultBrush = if (isDark) {
                    Brush.linearGradient(listOf(Color(0xFF422116), Color(0xFF2B1A26), Color(0xFF221614)))
                } else {
                    Brush.linearGradient(listOf(Color(0xFFFFEFE3), Color(0xFFFBE9F2)))
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(resultBrush)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        SoftButterflyWatermark(
                            size = 44.dp,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            rotationDeg = -20f,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(end = 12.dp, top = 8.dp)
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "نتیجه تبدیل به ${toUnit.nameFa}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Text(
                                    text = if (convertedValue != null) {
                                        ProCalculatorEngine.formatResult(convertedValue, usePersianDigits)
                                    } else {
                                        "—"
                                    },
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .weight(1f, fill = false)
                                        .testTag("unit_converter_result")
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = toUnit.symbol,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }

                        if (formulaHint.isNotBlank()) {
                            Text(
                                text = "رابطه: $formulaHint",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    convertedValue?.let { v ->
                                        val formatted = "${ProCalculatorEngine.formatResult(v, usePersianDigits)} ${toUnit.symbol}"
                                        clipboard.setText(AnnotatedString(formatted))
                                        copiedNotice = true
                                    }
                                },
                                enabled = convertedValue != null,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("کپی نتیجه", style = MaterialTheme.typography.labelMedium)
                            }
                            OutlinedButton(
                                onClick = { convertedValue?.let(onSendValueToCalculator) },
                                enabled = convertedValue != null,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("unit_send_to_calc")
                            ) {
                                Icon(Icons.Rounded.Calculate, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("ارسال به علمی", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
        }

        // All Units Quick Comparison Table
        if (allConversions.isNotEmpty()) {
            PildarCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "معادل در همه واحدهای ${selectedCategory.titleFa}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    allConversions.forEach { (unit, value) ->
                        val isTarget = unit.id == toUnit.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isTarget) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                )
                                .clickable {
                                    toUnit = unit
                                    copiedNotice = false
                                }
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = unit.nameFa,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (isTarget) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isTarget) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = unit.symbol,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = ProCalculatorEngine.formatResult(value, usePersianDigits),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isTarget) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun UnitDropdownSelector(
    label: String,
    selectedUnit: MeasurementUnit,
    options: List<MeasurementUnit>,
    onSelect: (MeasurementUnit) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable { expanded = true }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${selectedUnit.nameFa} (${selectedUnit.symbol})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = label,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { unit ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "${unit.nameFa} (${unit.symbol})",
                            fontWeight = if (unit.id == selectedUnit.id) FontWeight.Bold else FontWeight.Normal,
                            color = if (unit.id == selectedUnit.id) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    },
                    onClick = {
                        onSelect(unit)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun StudyExtraToolsPanel(
    usePersianDigits: Boolean,
    onSendValueToCalculator: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTool by remember { mutableIntStateOf(0) } // 0 = GPA, 1 = Quadratic

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .testTag("study_extra_tools_panel"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedTool == 0,
                onClick = { selectedTool = 0 },
                leadingIcon = { Icon(Icons.Rounded.School, contentDescription = null, modifier = Modifier.size(16.dp)) },
                label = { Text("محاسبه معدل (با ضریب)") },
                modifier = Modifier.testTag("study_tool_gpa")
            )
            FilterChip(
                selected = selectedTool == 1,
                onClick = { selectedTool = 1 },
                leadingIcon = { Icon(Icons.Rounded.Timeline, contentDescription = null, modifier = Modifier.size(16.dp)) },
                label = { Text(PersianFormatters.formatDigits("معادله درجه 2", usePersianDigits)) },
                modifier = Modifier.testTag("study_tool_quadratic")
            )
        }

        if (selectedTool == 0) {
            WeightedGpaCard(usePersianDigits = usePersianDigits)
        } else {
            QuadraticEquationCard(
                usePersianDigits = usePersianDigits,
                onSendValueToCalculator = onSendValueToCalculator
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun WeightedGpaCard(usePersianDigits: Boolean) {
    val pildarColors = LocalPildarColors.current
    var nextId by remember { mutableIntStateOf(4) }
    val courses = remember {
        mutableStateListOf(
            GpaCourseEntry(1, "ریاضی", "18.5", "4"),
            GpaCourseEntry(2, "فیزیک", "17", "3"),
            GpaCourseEntry(3, "ادبیات", "19", "2")
        )
    }

    val summary = UnitConverterEngine.calculateWeightedGpa(courses)

    PildarCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "محاسبه‌گر معدل مدرسه و دانشگاه",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = summary.statusLabelFa,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Live GPA Result Banner with Warm Gradient & Butterfly Watermark
            val gpaBrush = if (pildarColors.isDark) {
                Brush.linearGradient(listOf(Color(0xFF422116), Color(0xFF2B1A26), Color(0xFF221614)))
            } else {
                Brush.linearGradient(listOf(Color(0xFFFFEFE3), Color(0xFFFBE9F2)))
            }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.Transparent,
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.48f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(gpaBrush)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    SoftButterflyWatermark(
                        size = 40.dp,
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        rotationDeg = 18f,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 6.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = PersianFormatters.formatDigits("معدل کل (از 20)", usePersianDigits),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            val unitsFormatted = ProCalculatorEngine.formatResult(summary.totalWeight, usePersianDigits)
                            Text(
                                text = "جمع واحد / ضریب: $unitsFormatted",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        val gpaStr = if (summary.validCourseCount > 0) {
                            val raw = "%.2f".format(java.util.Locale.US, summary.weightedAverage)
                            if (usePersianDigits) PersianFormatters.toPersianDigits(raw) else raw
                        } else "—"
                        Text(
                            text = gpaStr,
                            style = MaterialTheme.typography.displaySmall.copy(fontSize = 30.sp, fontWeight = FontWeight.Bold),
                            color = if (summary.weightedAverage >= 16.0) pildarColors.income else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("gpa_result_text")
                        )
                    }
                }
            }

            // Course rows
            courses.forEachIndexed { index, course ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = course.name,
                        onValueChange = { courses[index] = course.copy(name = it) },
                        label = { Text("نام درس", style = MaterialTheme.typography.labelSmall) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.3f)
                    )
                    OutlinedTextField(
                        value = course.gradeText,
                        onValueChange = { courses[index] = course.copy(gradeText = filterUnsignedDecimal(it)) },
                        label = { Text("نمره", style = MaterialTheme.typography.labelSmall) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(0.85f)
                    )
                    OutlinedTextField(
                        value = course.weightText,
                        onValueChange = { courses[index] = course.copy(weightText = filterUnsignedDecimal(it)) },
                        label = { Text("واحد", style = MaterialTheme.typography.labelSmall) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(0.75f)
                    )
                    if (courses.size > 1) {
                        IconButton(
                            onClick = { courses.removeAt(index) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "حذف درس",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    val idx = nextId++
                    courses.add(GpaCourseEntry(idx, "درس $idx", "", "2"))
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("gpa_add_course_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("افزودن درس جدید")
            }
        }
    }
}

@Composable
private fun QuadraticEquationCard(
    usePersianDigits: Boolean,
    onSendValueToCalculator: (Double) -> Unit
) {
    val pildarColors = LocalPildarColors.current
    var aText by remember { mutableStateOf("1") }
    var bText by remember { mutableStateOf("-5") }
    var cText by remember { mutableStateOf("6") }

    val a = PersianFormatters.toEnglishDigits(aText).toDoubleOrNull() ?: 0.0
    val b = PersianFormatters.toEnglishDigits(bText).toDoubleOrNull() ?: 0.0
    val c = PersianFormatters.toEnglishDigits(cText).toDoubleOrNull() ?: 0.0
    val solution = remember(a, b, c) { UnitConverterEngine.solveQuadratic(a, b, c) }

    PildarCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = PersianFormatters.formatDigits("حل معادله درجه 2 (ax² + bx + c = 0)", usePersianDigits),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = aText,
                    onValueChange = { aText = filterSignedDecimal(it) },
                    label = { Text("ضریب a") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = bText,
                    onValueChange = { bText = filterSignedDecimal(it) },
                    label = { Text("ضریب b") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = cText,
                    onValueChange = { cText = filterSignedDecimal(it) },
                    label = { Text("ثابت c") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            fun fmt(v: Double): String = ProCalculatorEngine.formatResult(v, usePersianDigits)

            when (solution) {
                QuadraticSolution.InvalidAllZero -> {
                    Text(
                        text = "حداقل یکی از ضرایب a یا b باید مخالف صفر باشد.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                is QuadraticSolution.LinearRoot -> {
                    StudyMetricRow("نوع معادله", PersianFormatters.formatDigits("خطی (درجه 1)", usePersianDigits), MaterialTheme.colorScheme.secondary)
                    StudyMetricRow("ریشه x", fmt(solution.x), MaterialTheme.colorScheme.primary)
                }
                is QuadraticSolution.TwoRealRoots -> {
                    StudyMetricRow("دلتا (Δ)", fmt(solution.delta), pildarColors.income)
                    StudyMetricRow("ریشه اول (x₁)", fmt(solution.x1), MaterialTheme.colorScheme.primary)
                    StudyMetricRow("ریشه دوم (x₂)", fmt(solution.x2), MaterialTheme.colorScheme.primary)
                    StudyMetricRow("رأس سهمی (x, y)", "(${fmt(solution.vertexX)} , ${fmt(solution.vertexY)})", MaterialTheme.colorScheme.onSurface)
                    OutlinedButton(
                        onClick = { onSendValueToCalculator(solution.x1) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("ارسال ریشه اول (x₁) به ماشین‌حساب علمی")
                    }
                }
                is QuadraticSolution.DoubleRealRoot -> {
                    StudyMetricRow("دلتا (Δ)", fmt(0.0), pildarColors.warning)
                    StudyMetricRow("ریشه مضاعف (x₁ = x₂)", fmt(solution.x), MaterialTheme.colorScheme.primary)
                    StudyMetricRow("رأس سهمی (x, y)", "(${fmt(solution.vertexX)} , ${fmt(solution.vertexY)})", MaterialTheme.colorScheme.onSurface)
                }
                is QuadraticSolution.ComplexRoots -> {
                    StudyMetricRow("دلتا (Δ < 0)", fmt(solution.delta), pildarColors.expense)
                    StudyMetricRow(
                        "ریشه‌های مختلط",
                        "${fmt(solution.realPart)} ± ${fmt(solution.imagPart)}i",
                        MaterialTheme.colorScheme.primary
                    )
                    StudyMetricRow("رأس سهمی (x, y)", "(${fmt(solution.vertexX)} , ${fmt(solution.vertexY)})", MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

@Composable
private fun StudyMetricRow(
    label: String,
    value: String,
    valueColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.width(8.dp))
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(text = value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = valueColor)
        }
    }
}

private fun iconForCategory(category: UnitCategory): ImageVector = when (category) {
    UnitCategory.LENGTH -> Icons.Rounded.Straighten
    UnitCategory.MASS -> Icons.Rounded.Scale
    UnitCategory.TEMPERATURE -> Icons.Rounded.Thermostat
    UnitCategory.TIME -> Icons.Rounded.AccessTime
    UnitCategory.AREA -> Icons.Rounded.CropSquare
    UnitCategory.VOLUME -> Icons.Rounded.LocalDrink
    UnitCategory.SPEED -> Icons.Rounded.Speed
    UnitCategory.ENERGY -> Icons.Rounded.Bolt
    UnitCategory.PRESSURE -> Icons.Rounded.Compress
    UnitCategory.ANGLE -> Icons.Rounded.Timeline
    UnitCategory.DATA -> Icons.Rounded.Memory
}

private fun filterSignedDecimal(raw: String): String {
    val eng = PersianFormatters.toEnglishDigits(raw)
    var seenDot = false
    return buildString {
        eng.forEachIndexed { idx, c ->
            when {
                c == '-' && idx == 0 -> append(c)
                c.isDigit() -> append(c)
                c == '.' && !seenDot -> {
                    seenDot = true
                    append(c)
                }
            }
        }
    }
}

private fun filterUnsignedDecimal(raw: String): String {
    val eng = PersianFormatters.toEnglishDigits(raw)
    var seenDot = false
    return buildString {
        for (c in eng) {
            if (c.isDigit()) append(c)
            else if (c == '.' && !seenDot) {
                seenDot = true
                append(c)
            }
        }
    }
}
