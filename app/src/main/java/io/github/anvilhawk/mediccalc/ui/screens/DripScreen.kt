package io.github.anvilhawk.mediccalc.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import io.github.anvilhawk.mediccalc.domain.DoseRateUnit
import io.github.anvilhawk.mediccalc.domain.DoseRangeStatus
import io.github.anvilhawk.mediccalc.domain.DripMode
import io.github.anvilhawk.mediccalc.domain.DripPreset
import io.github.anvilhawk.mediccalc.domain.MedicMath
import io.github.anvilhawk.mediccalc.domain.MedicationUnit
import io.github.anvilhawk.mediccalc.domain.TimeUnit
import io.github.anvilhawk.mediccalc.domain.WeightUnit
import io.github.anvilhawk.mediccalc.ui.DripUiState
import io.github.anvilhawk.mediccalc.ui.components.ClinicalSectionCard
import io.github.anvilhawk.mediccalc.ui.components.HeroResultCard
import io.github.anvilhawk.mediccalc.ui.components.MedicNumericField
import io.github.anvilhawk.mediccalc.ui.components.ProtocolDoseBanner
import io.github.anvilhawk.mediccalc.ui.components.SegmentedChoiceRow
import io.github.anvilhawk.mediccalc.ui.components.SelectablePillChip
import io.github.anvilhawk.mediccalc.ui.theme.JetBrainsMonoFontFamily
import io.github.anvilhawk.mediccalc.ui.theme.LocalClinicalStatusColors
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DripScreen(
    state: DripUiState,
    onModeChange: (DripMode) -> Unit,
    onVolumeChange: (String) -> Unit,
    onTimeChange: (String) -> Unit,
    onTimeUnitChange: (TimeUnit) -> Unit,
    onDropFactorSelect: (Int) -> Unit,
    onEnableCustomDropFactor: () -> Unit,
    onCustomDropFactorChange: (String) -> Unit,
    onWeightChange: (String) -> Unit,
    onWeightUnitChange: (WeightUnit) -> Unit,
    onDesiredDoseChange: (String) -> Unit,
    onDoseRateUnitChange: (DoseRateUnit) -> Unit,
    onConcentrationModeChange: (Boolean) -> Unit,
    onConcentrationPerMlChange: (String) -> Unit,
    onConcentrationUnitChange: (MedicationUnit) -> Unit,
    onQuickConcentrationSelect: (String, MedicationUnit) -> Unit,
    onDrugAmountChange: (String) -> Unit,
    onDrugUnitChange: (MedicationUnit) -> Unit,
    onBagVolumeChange: (String) -> Unit,
    onApplyPreset: (DripPreset) -> Unit,
    onClearPreset: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleMetronome: () -> Unit,
    onTapDrip: () -> Unit,
    onResetTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val result = state.result
    var beatActive by remember { mutableStateOf(false) }

    val canMetronomeBeat = result != null &&
        result.warning == null &&
        result.gttPerMinute in 1.0..180.0

    LaunchedEffect(state.metronomeEnabled, result?.secondsPerDrop, canMetronomeBeat) {
        if (state.metronomeEnabled && canMetronomeBeat && result?.secondsPerDrop != null) {
            val intervalMs = (result.secondsPerDrop * 1000.0).toLong().coerceAtLeast(333L)
            while (true) {
                beatActive = true
                delay(140L.coerceAtMost(intervalMs / 2))
                beatActive = false
                delay((intervalMs - 140L).coerceAtLeast(160L))
            }
        } else {
            beatActive = false
        }
    }

    val pulseScale by animateFloatAsState(
        targetValue = if (beatActive) 1.24f else 1.0f,
        animationSpec = tween(durationMillis = 120),
        label = "dripBeatScale"
    )
    val pulseColor by animateColorAsState(
        targetValue = if (beatActive) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        animationSpec = tween(durationMillis = 120),
        label = "dripBeatColor"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Quick EMS Drip Presets
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PROTOCOL DRIPS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Customize",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onOpenSettings() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("drip_customize_protocols")
                )
            }
            if (state.presets.isEmpty()) {
                SelectablePillChip(
                    label = "+ Add Drip Protocol",
                    subLabel = "Open Settings",
                    selected = false,
                    onClick = onOpenSettings,
                    testTag = "drip_empty_add_chip"
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.presets.forEach { preset ->
                        val isSelected = (state.selectedPresetId != null && state.selectedPresetId == preset.id) ||
                            (state.selectedPresetId == null && state.selectedPresetName == preset.name)
                        SelectablePillChip(
                            label = preset.name,
                            subLabel = preset.subtitle,
                            selected = isSelected,
                            onClick = { onApplyPreset(preset) },
                            testTag = "drip_preset_${preset.name.lowercase()}"
                        )
                    }
                }
            }
        }

        AnimatedVisibility(visible = state.protocolValidation != null) {
            state.protocolValidation?.let { validation ->
                ProtocolDoseBanner(
                    validation = validation,
                    onDismiss = onClearPreset,
                    testTag = "drip_protocol_banner"
                )
            }
        }

        // Hero Result Card + Visual Drip Beat & Tap-to-Count
        val statusColors = LocalClinicalStatusColors.current
        val validation = state.protocolValidation
        val isProtocolCritical = validation?.status == DoseRangeStatus.ABOVE_MAX ||
            validation?.status == DoseRangeStatus.MAX_SINGLE_EXCEEDED
        val isProtocolCaution = validation?.status == DoseRangeStatus.BELOW_MIN
        val heroAccent = when {
            isProtocolCritical -> statusColors.critical
            isProtocolCaution -> statusColors.caution
            else -> MaterialTheme.colorScheme.primary
        }
        val protocolWarning = if (isProtocolCritical || isProtocolCaution) validation?.message else null
        val combinedWarning = listOfNotNull(protocolWarning, result?.warning)
            .distinct()
            .joinToString("\n")
            .ifEmpty { null }

        val secPerDropStr = result?.secondsPerDrop?.let { sec ->
            if (sec >= 1.0) "${MedicMath.formatNumber(sec, 2)} s" else "< 1 s"
        } ?: "--"

        val metricsList = buildList {
            add("15s Count" to (result?.let { "${MedicMath.formatNumber(it.gttPer15Seconds, 1)} gtt" } ?: "--"))
            add("Pump Rate" to (result?.let { "${MedicMath.formatNumber(it.mlPerHour, 1)} mL/h" } ?: "--"))
            add(
                if (result?.concentrationText != null) "Bag Conc." to result.concentrationText
                else "Drop Interval" to secPerDropStr
            )
        }

        HeroResultCard(
            label = "Target IV Drip Rate",
            primaryValue = result?.let {
                if (it.warning?.startsWith("Unit mismatch") == true) "--"
                else "${it.roundedGttPerMinute}"
            } ?: "--",
            primaryUnit = "gtt/min",
            accentColor = heroAccent,
            subtitle = result?.let {
                if (it.warning?.startsWith("Unit mismatch") == true) null
                else "Exact ${MedicMath.formatNumber(it.gttPerMinute, 1)} gtt/min · ${state.effectiveDropFactor ?: "--"} gtt/mL"
            },
            warningText = combinedWarning,
            isCriticalWarning = isProtocolCritical,
            metrics = metricsList,
            modifier = Modifier.testTag("drip_result_card")
        ) {
            // Drip Cadence Beat + Manual Chamber Tap Counter
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = canMetronomeBeat) { onToggleMetronome() }
                        .testTag("drip_metronome_button"),
                    shape = RoundedCornerShape(12.dp),
                    color = if (state.metronomeEnabled && canMetronomeBeat) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    },
                    border = BorderStroke(
                        1.dp,
                        if (state.metronomeEnabled && canMetronomeBeat) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outline
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .scale(pulseScale)
                                .clip(CircleShape)
                                .background(pulseColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (beatActive) {
                                    Icons.Rounded.WaterDrop
                                } else if (state.metronomeEnabled && canMetronomeBeat) {
                                    Icons.Rounded.Stop
                                } else {
                                    Icons.Rounded.PlayArrow
                                },
                                contentDescription = "Toggle Visual Drip Beat",
                                tint = if (beatActive) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Column {
                            Text(
                                text = if (state.metronomeEnabled && canMetronomeBeat) "Stop Beat" else "Visual Beat",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when {
                                    result == null -> "Enter values"
                                    !canMetronomeBeat -> ">180 gtt/m too fast"
                                    else -> "Flash every $secPerDropStr"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Manual Tap-to-Measure existing chamber
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onTapDrip() }
                        .testTag("drip_tap_measure_button"),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TouchApp,
                                contentDescription = "Tap to count live drops",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = state.measuredTapGttPerMin?.let {
                                        "${MedicMath.formatNumber(it, 0)} gtt/m"
                                    } ?: "Tap Drops",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = if (state.measuredTapGttPerMin != null) {
                                            JetBrainsMonoFontFamily
                                        } else MaterialTheme.typography.labelLarge.fontFamily
                                    ),
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (state.tapTimestampsMs.isEmpty()) "Count live IV"
                                    else "${state.tapTimestampsMs.size} taps",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (state.tapTimestampsMs.isNotEmpty()) {
                            IconButton(
                                onClick = onResetTap,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Reset Tap Counter",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Mode Switcher
        SegmentedChoiceRow(
            options = DripMode.entries,
            selected = state.mode,
            onSelect = onModeChange,
            labelProvider = { it.label },
            testTagPrefix = "drip_mode"
        )

        // Inputs Card
        AnimatedVisibility(visible = state.mode == DripMode.VOLUME_TIME) {
            ClinicalSectionCard(title = "Infusion Volume & Time") {
                MedicNumericField(
                    value = state.volumeMl,
                    onValueChange = onVolumeChange,
                    label = "Total Volume to Infuse",
                    unitSuffix = "mL",
                    testTag = "drip_volume_input",
                    imeAction = ImeAction.Next
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MedicNumericField(
                        value = state.timeValue,
                        onValueChange = onTimeChange,
                        label = "Infusion Duration",
                        unitSuffix = state.timeUnit.label,
                        testTag = "drip_time_input",
                        modifier = Modifier.weight(1.3f)
                    )
                    SegmentedChoiceRow(
                        options = TimeUnit.entries,
                        selected = state.timeUnit,
                        onSelect = onTimeUnitChange,
                        labelProvider = { it.label },
                        testTagPrefix = "drip_time_unit",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        AnimatedVisibility(visible = state.mode == DripMode.MED_INFUSION) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ClinicalSectionCard(title = "Ordered Dose & Weight") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MedicNumericField(
                            value = state.desiredDose,
                            onValueChange = onDesiredDoseChange,
                            label = "Ordered Dose",
                            unitSuffix = state.doseRateUnit.label,
                            testTag = "drip_dose_input",
                            modifier = Modifier.weight(1f),
                            imeAction = ImeAction.Next
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DoseRateUnit.entries.forEach { unit ->
                            SelectablePillChip(
                                label = unit.label,
                                selected = state.doseRateUnit == unit,
                                onClick = { onDoseRateUnitChange(unit) },
                                testTag = "drip_dose_unit_${unit.name.lowercase()}"
                            )
                        }
                    }

                    AnimatedVisibility(visible = state.doseRateUnit.isWeightBased) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MedicNumericField(
                                value = state.weight,
                                onValueChange = onWeightChange,
                                label = "Patient Weight",
                                unitSuffix = state.weightUnit.label,
                                testTag = "drip_weight_input",
                                modifier = Modifier.weight(1.3f),
                                imeAction = ImeAction.Next
                            )
                            SegmentedChoiceRow(
                                options = WeightUnit.entries,
                                selected = state.weightUnit,
                                onSelect = onWeightUnitChange,
                                labelProvider = { it.label },
                                testTagPrefix = "drip_weight_unit",
                                modifier = Modifier.weight(0.9f)
                            )
                        }
                    }
                }

                ClinicalSectionCard(title = "IV Bag Concentration") {
                    SegmentedChoiceRow(
                        options = listOf(true, false),
                        selected = state.isConcentrationMode,
                        onSelect = onConcentrationModeChange,
                        labelProvider = { if (it) "Conc. (/mL)" else "Total Drug" },
                        testTagPrefix = "drip_conc_mode"
                    )

                    if (state.isConcentrationMode) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                Triple("200", MedicationUnit.MCG, "200 mcg/mL"),
                                Triple("400", MedicationUnit.MCG, "400 mcg/mL"),
                                Triple("1", MedicationUnit.MG, "1 mg/mL"),
                                Triple("4", MedicationUnit.MG, "4 mg/mL"),
                                Triple("10", MedicationUnit.MG, "10 mg/mL")
                            ).forEach { (amount, unit, label) ->
                                SelectablePillChip(
                                    label = label,
                                    selected = state.concentrationPerMl == amount && state.concentrationUnit == unit,
                                    onClick = { onQuickConcentrationSelect(amount, unit) },
                                    testTag = "drip_quick_conc_${amount}_${unit.label.lowercase()}"
                                )
                            }
                        }

                        MedicNumericField(
                            value = state.concentrationPerMl,
                            onValueChange = onConcentrationPerMlChange,
                            label = "Bag Concentration",
                            unitSuffix = "${state.concentrationUnit.label}/mL",
                            testTag = "drip_conc_input",
                            imeAction = ImeAction.Next
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                MedicationUnit.MCG,
                                MedicationUnit.MG,
                                MedicationUnit.G,
                                MedicationUnit.UNITS
                            ).forEach { unit ->
                                SelectablePillChip(
                                    label = "${unit.label}/mL",
                                    selected = state.concentrationUnit == unit,
                                    onClick = { onConcentrationUnitChange(unit) },
                                    testTag = "drip_conc_unit_${unit.label.lowercase()}"
                                )
                            }
                        }
                    } else {
                        MedicNumericField(
                            value = state.drugAmount,
                            onValueChange = onDrugAmountChange,
                            label = "Drug Added to Bag",
                            unitSuffix = state.drugUnit.label,
                            testTag = "drip_drug_amount_input",
                            imeAction = ImeAction.Next
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                MedicationUnit.MCG,
                                MedicationUnit.MG,
                                MedicationUnit.G,
                                MedicationUnit.UNITS
                            ).forEach { unit ->
                                SelectablePillChip(
                                    label = unit.label,
                                    selected = state.drugUnit == unit,
                                    onClick = { onDrugUnitChange(unit) },
                                    testTag = "drip_bag_unit_${unit.label.lowercase()}"
                                )
                            }
                        }
                    }

                    MedicNumericField(
                        value = state.bagVolumeMl,
                        onValueChange = onBagVolumeChange,
                        label = "Bag Fluid Volume",
                        unitSuffix = "mL",
                        testTag = "drip_bag_volume_input"
                    )

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("50", "100", "250", "500", "1000").forEach { vol ->
                            SelectablePillChip(
                                label = "$vol mL",
                                selected = state.bagVolumeMl == vol,
                                onClick = { onBagVolumeChange(vol) },
                                testTag = "drip_bag_vol_$vol"
                            )
                        }
                    }

                    if (state.isConcentrationMode && state.drugAmount.isNotEmpty() && state.bagVolumeMl.isNotEmpty()) {
                        Text(
                            text = "Mix Total: ${state.drugAmount} ${state.drugUnit.label} in ${state.bagVolumeMl} mL",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily
                            ),
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.testTag("drip_mix_total_summary")
                        )
                    }
                }
            }
        }

        // Tubing Drop Factor Card
        ClinicalSectionCard(title = "IV Tubing Drop Factor (gtt/mL)") {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MedicMath.STANDARD_DROP_FACTORS.forEach { factor ->
                    val label = if (factor == 60) "60 (Micro)" else "$factor"
                    SelectablePillChip(
                        label = label,
                        subLabel = "gtt/mL",
                        selected = !state.isCustomDropFactor && state.dropFactor == factor,
                        onClick = { onDropFactorSelect(factor) },
                        testTag = "drip_factor_$factor"
                    )
                }
                SelectablePillChip(
                    label = "Custom",
                    subLabel = "gtt/mL",
                    selected = state.isCustomDropFactor,
                    onClick = onEnableCustomDropFactor,
                    testTag = "drip_factor_custom"
                )
            }

            AnimatedVisibility(visible = state.isCustomDropFactor) {
                MedicNumericField(
                    value = state.customDropFactor,
                    onValueChange = onCustomDropFactorChange,
                    label = "Custom Drop Factor",
                    unitSuffix = "gtt/mL",
                    testTag = "drip_custom_factor_input",
                    allowDecimal = false
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}
