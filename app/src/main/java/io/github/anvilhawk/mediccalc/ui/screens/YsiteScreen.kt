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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dangerous
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.anvilhawk.mediccalc.domain.YsiteCategory
import io.github.anvilhawk.mediccalc.domain.YsiteDrug
import io.github.anvilhawk.mediccalc.domain.YsiteMath
import io.github.anvilhawk.mediccalc.domain.YsiteQuickPair
import io.github.anvilhawk.mediccalc.domain.YsiteStatus
import io.github.anvilhawk.mediccalc.ui.YsiteUiState
import io.github.anvilhawk.mediccalc.ui.components.ClinicalSectionCard
import io.github.anvilhawk.mediccalc.ui.components.HeroResultCard
import io.github.anvilhawk.mediccalc.ui.components.SelectablePillChip
import io.github.anvilhawk.mediccalc.ui.theme.JetBrainsMonoFontFamily
import io.github.anvilhawk.mediccalc.ui.theme.LocalClinicalStatusColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun YsiteScreen(
    state: YsiteUiState,
    onToggleDrug: (String) -> Unit,
    onRemoveDrug: (String) -> Unit,
    onApplyQuickPair: (YsiteQuickPair) -> Unit,
    onClearSelection: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCategoryChange: (YsiteCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    val result = state.result
    val statusColors = LocalClinicalStatusColors.current

    fun statusColor(status: YsiteStatus): Color = when (status) {
        YsiteStatus.COMPATIBLE -> statusColors.safe
        YsiteStatus.CONDITIONAL -> statusColors.caution
        YsiteStatus.UNVERIFIED -> statusColors.caution
        YsiteStatus.INCOMPATIBLE -> statusColors.critical
    }

    val heroAccent = if (result.selectedDrugs.size < 2) {
        MaterialTheme.colorScheme.primary
    } else {
        statusColor(result.overallStatus)
    }

    val primaryHeadline = when {
        result.selectedDrugs.isEmpty() -> "--"
        result.selectedDrugs.size == 1 -> "PICK 2ND"
        else -> result.overallStatus.badgeText
    }

    val subtitle = when {
        result.selectedDrugs.isEmpty() -> "No agents selected"
        result.selectedDrugs.size == 1 -> "1 agent selected"
        else -> "${result.selectedDrugs.size} agents · ${result.pairs.size} pair${if (result.pairs.size > 1) "s" else ""}"
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Quick Common Pairs
        ClinicalSectionCard(title = "Quick Y-Site Checks") {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                YsiteMath.QUICK_PAIRS.forEach { quick ->
                    val tagSuffix = quick.label.lowercase()
                        .replace(" + ", "_")
                        .replace(" ", "_")
                    val isSelected = state.selectedDrugIds == quick.drugIds
                    SelectablePillChip(
                        label = quick.label,
                        subLabel = quick.detail,
                        selected = isSelected,
                        onClick = { onApplyQuickPair(quick) },
                        testTag = "ysite_quick_$tagSuffix"
                    )
                }
            }
        }

        // Hero Compatibility Verdict Card
        HeroResultCard(
            label = "Y-Site Lumen Compatibility",
            primaryValue = primaryHeadline,
            primaryUnit = "",
            subtitle = subtitle,
            accentColor = heroAccent,
            warningText = if (result.selectedDrugs.size >= 2 && result.overallStatus == YsiteStatus.INCOMPATIBLE) {
                "DO NOT co-infuse in the same Y-site lumen. Use a separate IV line or dedicated multi-lumen port."
            } else null,
            isCriticalWarning = result.overallStatus == YsiteStatus.INCOMPATIBLE,
            modifier = Modifier.testTag("ysite_result_card")
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = heroAccent.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, heroAccent.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = result.headline,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = result.actionGuidance,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (result.pairs.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        result.pairs.forEach { pair ->
                            val pairColor = statusColor(pair.status)
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, pairColor.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ysite_pair_${pair.drugA.id}_${pair.drugB.id}")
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
                                        Text(
                                            text = "${pair.drugA.name} + ${pair.drugB.name}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        YsiteStatusBadge(
                                            status = pair.status,
                                            color = pairColor
                                        )
                                    }
                                    Text(
                                        text = pair.reason,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Active Lumen Chips
        ClinicalSectionCard(
            title = "Active Lumen (${result.selectedDrugs.size}/5)",
            trailingContent = if (result.selectedDrugs.isNotEmpty()) {
                {
                    TextButton(
                        onClick = onClearSelection,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("ysite_clear_button")
                    ) {
                        Text("Clear")
                    }
                }
            } else null
        ) {
            if (result.selectedDrugs.isEmpty()) {
                Text(
                    text = "Tap any 2 to 5 medications or IV fluids below to evaluate Y-site compatibility.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    result.selectedDrugs.forEach { drug ->
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onRemoveDrug(drug.id) }
                                .testTag("ysite_selected_${drug.id}"),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = drug.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Remove ${drug.name}",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Drug & Fluid Picker with Live Compatibility Badges
        ClinicalSectionCard(title = "Medications & IV Fluids") {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Search Norepi, Bicarb, Propofol, LR...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null
                    )
                },
                trailingIcon = if (state.searchQuery.isNotEmpty()) {
                    {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ysite_search_input")
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                YsiteCategory.entries.forEach { cat ->
                    SelectablePillChip(
                        label = cat.label,
                        selected = state.selectedCategory == cat,
                        onClick = { onCategoryChange(cat) },
                        testTag = "ysite_cat_${cat.name.lowercase()}"
                    )
                }
            }

            if (state.filteredDrugs.isEmpty()) {
                Text(
                    text = "No matching drugs or fluids found.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.filteredDrugs.forEach { drug ->
                        val isSelected = drug.id in state.selectedDrugIds
                        val candidateStatus = if (!isSelected) {
                            YsiteMath.statusAgainstSelection(drug.id, state.selectedDrugIds)
                        } else null
                        YsiteDrugRowCard(
                            drug = drug,
                            isSelected = isSelected,
                            candidateStatus = candidateStatus,
                            candidateStatusColor = candidateStatus?.let { statusColor(it) },
                            onClick = { onToggleDrug(drug.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun YsiteDrugRowCard(
    drug: YsiteDrug,
    isSelected: Boolean,
    candidateStatus: YsiteStatus?,
    candidateStatusColor: Color?,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("ysite_drug_${drug.id}"),
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        },
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) {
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
                    Text(
                        text = drug.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = drug.category.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.size(6.dp))

                if (isSelected) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Text(
                            text = "SELECTED",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                } else if (candidateStatus != null && candidateStatusColor != null) {
                    YsiteStatusBadge(
                        status = candidateStatus,
                        color = candidateStatusColor
                    )
                }
            }

            Text(
                text = drug.note,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun YsiteStatusBadge(
    status: YsiteStatus,
    color: Color
) {
    val icon = when (status) {
        YsiteStatus.COMPATIBLE -> Icons.Rounded.CheckCircle
        YsiteStatus.CONDITIONAL -> Icons.Rounded.WarningAmber
        YsiteStatus.UNVERIFIED -> Icons.AutoMirrored.Rounded.HelpOutline
        YsiteStatus.INCOMPATIBLE -> Icons.Rounded.Dangerous
    }
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = color.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = status.badgeText,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = color
            )
        }
    }
}
