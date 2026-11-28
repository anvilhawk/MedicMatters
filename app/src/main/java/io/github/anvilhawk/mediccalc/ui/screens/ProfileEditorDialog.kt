package io.github.anvilhawk.mediccalc.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.anvilhawk.mediccalc.domain.AgencyProfile
import io.github.anvilhawk.mediccalc.domain.MedicMath
import io.github.anvilhawk.mediccalc.domain.OxygenCylinder
import io.github.anvilhawk.mediccalc.domain.ProfileSeedSource
import io.github.anvilhawk.mediccalc.domain.VentPressureMode
import io.github.anvilhawk.mediccalc.domain.WeightUnit
import io.github.anvilhawk.mediccalc.ui.components.SegmentedChoiceRow
import io.github.anvilhawk.mediccalc.ui.components.SelectablePillChip
import io.github.anvilhawk.mediccalc.ui.theme.JetBrainsMonoFontFamily

@Composable
fun AgencyProfilePickerDialog(
    profiles: List<AgencyProfile>,
    activeProfile: AgencyProfile?,
    onSelectProfile: (Long) -> Unit,
    onCreateProfile: (AgencyProfile, ProfileSeedSource) -> Unit,
    onUpdateProfile: (AgencyProfile) -> Unit,
    onDeleteProfile: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    var showAddProfile by remember { mutableStateOf(false) }
    var editingProfile by remember { mutableStateOf<AgencyProfile?>(null) }
    var pendingDeleteProfile by remember { mutableStateOf<AgencyProfile?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 560.dp)
                .heightIn(max = 640.dp),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 8.dp, top = 12.dp, bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Agency Profiles",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Tap a profile to switch meds & defaults",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("profile_picker_close_button")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close agency profiles")
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    profiles.forEach { profile ->
                        val isActive = profile.id == activeProfile?.id
                        val reserveLabel = if (profile.safeResidualPsi > 0.0) {
                            "${profile.safeResidualPsi.toInt()} PSI"
                        } else {
                            "0 PSI"
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onSelectProfile(profile.id)
                                    onDismiss()
                                }
                                .testTag("profile_picker_item_${profile.name.lowercase()}"),
                            shape = RoundedCornerShape(10.dp),
                            color = if (isActive) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                            } else {
                                MaterialTheme.colorScheme.background
                            },
                            border = BorderStroke(
                                width = if (isActive) 1.5.dp else 1.dp,
                                color = if (isActive) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                }
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (isActive) {
                                                Icons.Rounded.CheckCircle
                                            } else {
                                                Icons.Outlined.Badge
                                            },
                                            contentDescription = null,
                                            tint = if (isActive) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = profile.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (isActive) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer
                                            ) {
                                                Text(
                                                    text = "ACTIVE",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { editingProfile = profile },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("profile_picker_edit_${profile.name.lowercase()}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Edit,
                                                contentDescription = "Edit ${profile.name}",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        if (profiles.size > 1) {
                                            IconButton(
                                                onClick = { pendingDeleteProfile = profile },
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("profile_picker_delete_${profile.name.lowercase()}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.DeleteOutline,
                                                    contentDescription = "Delete ${profile.name}",
                                                    tint = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        }
                                    }
                                }

                                Text(
                                    text = "${profile.defaultDropFactor} gtt/mL · ${profile.defaultWeightUnit.label} · O2 ${profile.defaultOxygenCylinder.shortName} ($reserveLabel)",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Vent: ${profile.defaultVentPressureMode.label} · ${MedicMath.formatNumber(profile.defaultVentVtMlPerKg, 0)} mL/kg IBW",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { showAddProfile = true },
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("profile_picker_add_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("New Agency Profile")
                    }
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text("Done")
                    }
                }
            }
        }
    }

    if (showAddProfile || editingProfile != null) {
        AgencyProfileEditorDialog(
            initial = editingProfile,
            onDismiss = {
                showAddProfile = false
                editingProfile = null
            },
            onSave = { savedProfile, seedSource ->
                if (editingProfile != null) {
                    onUpdateProfile(savedProfile)
                } else {
                    onCreateProfile(savedProfile, seedSource)
                }
                showAddProfile = false
                editingProfile = null
            }
        )
    }

    pendingDeleteProfile?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteProfile = null },
            title = { Text("Delete ${target.name}?") },
            text = { Text("This deletes the ${target.name} agency profile and its customized medications.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteProfile(target.id)
                        pendingDeleteProfile = null
                    },
                    modifier = Modifier.testTag("confirm_delete_profile")
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteProfile = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AgencyProfileEditorDialog(
    initial: AgencyProfile?,
    onDismiss: () -> Unit,
    onSave: (profile: AgencyProfile, seedSource: ProfileSeedSource) -> Unit
) {
    val isNew = initial == null
    var name by remember(initial) { mutableStateOf(initial?.name ?: "") }
    var seedSource by remember(initial) { mutableStateOf(ProfileSeedSource.DEFAULTS) }
    var defaultDropFactor by remember(initial) { mutableIntStateOf(initial?.defaultDropFactor ?: 60) }
    var safeResidualPsi by remember(initial) { mutableDoubleStateOf(initial?.safeResidualPsi ?: 200.0) }
    var defaultCylinder by remember(initial) {
        mutableStateOf(initial?.defaultOxygenCylinder ?: OxygenCylinder.D)
    }
    var defaultWeightUnit by remember(initial) {
        mutableStateOf(initial?.defaultWeightUnit ?: WeightUnit.KG)
    }
    var defaultVentMode by remember(initial) {
        mutableStateOf(initial?.defaultVentPressureMode ?: VentPressureMode.PCV_PLUS)
    }
    var defaultVentVt by remember(initial) {
        mutableDoubleStateOf(initial?.defaultVentVtMlPerKg ?: 7.0)
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 560.dp)
                .heightIn(max = 680.dp),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 8.dp, top = 12.dp, bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (initial == null) "New Agency Profile" else "Edit ${initial.name}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close profile editor")
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; errorMsg = null },
                        label = { Text("Agency / Service Name *") },
                        placeholder = { Text("e.g. County EMS, Flight Team 2") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_name_input")
                    )

                    if (isNew) {
                        Text(
                            text = "Starting Medication List",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        SegmentedChoiceRow(
                            options = ProfileSeedSource.entries,
                            selected = seedSource,
                            onSelect = { seedSource = it },
                            labelProvider = { it.label },
                            testTagPrefix = "profile_seed"
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Text(
                        text = "Agency Calculator Defaults",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = "Default IV Drop Factor (gtt/mL)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(10, 15, 20, 60).forEach { factor ->
                            SelectablePillChip(
                                label = "$factor gtt/mL",
                                selected = defaultDropFactor == factor,
                                onClick = { defaultDropFactor = factor },
                                testTag = "profile_drop_$factor"
                            )
                        }
                    }

                    Text(
                        text = "O2 Cylinder & Safe Reserve",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            OxygenCylinder.D,
                            OxygenCylinder.JUMBO_D,
                            OxygenCylinder.E,
                            OxygenCylinder.M
                        ).forEach { cyl ->
                            SelectablePillChip(
                                label = cyl.shortName,
                                selected = defaultCylinder == cyl,
                                onClick = { defaultCylinder = cyl },
                                testTag = "profile_cyl_${cyl.name.lowercase()}"
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SelectablePillChip(
                            label = "200 PSI Reserve",
                            selected = safeResidualPsi > 0.0,
                            onClick = { safeResidualPsi = 200.0 },
                            testTag = "profile_psi_200"
                        )
                        SelectablePillChip(
                            label = "0 PSI (To Empty)",
                            selected = safeResidualPsi == 0.0,
                            onClick = { safeResidualPsi = 0.0 },
                            testTag = "profile_psi_0"
                        )
                    }

                    Text(
                        text = "Default Patient Weight Unit",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SegmentedChoiceRow(
                        options = WeightUnit.entries,
                        selected = defaultWeightUnit,
                        onSelect = { defaultWeightUnit = it },
                        labelProvider = { it.label },
                        testTagPrefix = "profile_weight"
                    )

                    Text(
                        text = "Default Vent Mode & Target VT",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SegmentedChoiceRow(
                        options = VentPressureMode.entries,
                        selected = defaultVentMode,
                        onSelect = { defaultVentMode = it },
                        labelProvider = { it.label },
                        testTagPrefix = "profile_vent_mode"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(6.0, 7.0, 8.0).forEach { vt ->
                            val vtInt = vt.toInt()
                            SelectablePillChip(
                                label = "$vtInt mL/kg",
                                selected = defaultVentVt == vt,
                                onClick = { defaultVentVt = vt },
                                testTag = "profile_vent_vt_$vtInt"
                            )
                        }
                    }

                    if (errorMsg != null) {
                        Text(
                            text = errorMsg!!,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.padding(4.dp))
                    Button(
                        onClick = {
                            val trimmed = name.trim()
                            if (trimmed.isEmpty()) {
                                errorMsg = "Enter an agency or profile name."
                                return@Button
                            }
                            onSave(
                                AgencyProfile(
                                    id = initial?.id ?: 0L,
                                    name = trimmed,
                                    defaultDropFactor = defaultDropFactor,
                                    safeResidualPsi = safeResidualPsi,
                                    defaultOxygenCylinder = defaultCylinder,
                                    defaultWeightUnit = defaultWeightUnit,
                                    defaultVentPressureMode = defaultVentMode,
                                    defaultVentVtMlPerKg = defaultVentVt
                                ),
                                seedSource
                            )
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("profile_save_button")
                    ) {
                        Text(if (isNew) "Create Profile" else "Save Profile")
                    }
                }
            }
        }
    }
}
