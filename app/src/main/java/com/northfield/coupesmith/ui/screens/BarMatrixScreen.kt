package com.northfield.coupesmith.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.coupesmith.R
import com.northfield.coupesmith.domain.model.BarBottle
import com.northfield.coupesmith.domain.model.IngredientCategory
import com.northfield.coupesmith.domain.model.OneBottleUnlock
import com.northfield.coupesmith.domain.model.SpecMatchResult
import com.northfield.coupesmith.ui.theme.TabularMetricStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BarMatrixScreen(
    bottles: List<BarBottle>,
    matchResults: List<SpecMatchResult>,
    oneBottleUnlocks: List<OneBottleUnlock>,
    zeroProofOnly: Boolean,
    searchQuery: String,
    onZeroProofFilterChange: (Boolean) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleBottle: (String) -> Unit,
    onAddCustomBottle: (String, Double, IngredientCategory) -> Unit,
    onLoadSpecInLab: (String) -> Unit,
    onOpenProShelfScanner: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAddBottle by rememberSaveable { mutableStateOf(false) }
    var newBottleName by rememberSaveable { mutableStateOf("") }
    var newBottleAbv by rememberSaveable { mutableStateOf("40") }

    val filteredMatches = matchResults.filter { item ->
        val matchesZp = !zeroProofOnly || item.spec.isZeroProof
        val matchesQuery = searchQuery.isBlank() ||
            item.spec.name.contains(searchQuery, ignoreCase = true) ||
            item.spec.ingredients.any { it.name.contains(searchQuery, ignoreCase = true) }
        matchesZp && matchesQuery
    }
    val makeNow = filteredMatches.filter { it.missingKeys.isEmpty() }
    val filteredBottles = bottles.filter { bottle ->
        (!zeroProofOnly || bottle.isZeroProof) &&
            (searchQuery.isBlank() || bottle.name.contains(searchQuery, ignoreCase = true))
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("list_bar_matrix"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(
                                R.string.bar_summary_title,
                                bottles.count { it.inStock },
                                makeNow.size,
                            ),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = stringResource(R.string.bar_summary_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenProShelfScanner,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_scan_shelf_ai"),
                    ) {
                        Icon(Icons.Outlined.CameraAlt, contentDescription = null)
                        Spacer(modifier = Modifier.widthIn(min = 6.dp))
                        Text(stringResource(R.string.action_scan_shelf))
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                label = { Text(stringResource(R.string.field_search_bar)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_bar_search"),
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilterChip(
                    selected = !zeroProofOnly,
                    onClick = { onZeroProofFilterChange(false) },
                    label = { Text(stringResource(R.string.filter_all_specs)) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("chip_filter_all"),
                )
                FilterChip(
                    selected = zeroProofOnly,
                    onClick = { onZeroProofFilterChange(true) },
                    label = { Text(stringResource(R.string.filter_zero_proof_only)) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("chip_filter_zero_proof"),
                )
                OutlinedButton(
                    onClick = { showAddBottle = !showAddBottle },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_toggle_add_bottle"),
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null)
                    Spacer(modifier = Modifier.widthIn(min = 4.dp))
                    Text(stringResource(R.string.action_add_bottle))
                }
            }
        }

        if (showAddBottle) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = newBottleName,
                            onValueChange = { newBottleName = it },
                            label = { Text(stringResource(R.string.field_bottle_name)) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_custom_bottle_name"),
                        )
                        OutlinedTextField(
                            value = newBottleAbv,
                            onValueChange = { newBottleAbv = it },
                            label = { Text(stringResource(R.string.field_abv)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Button(
                            enabled = newBottleName.isNotBlank(),
                            onClick = {
                                val abv = newBottleAbv.toDoubleOrNull() ?: 40.0
                                val cat = if (abv < 0.5) {
                                    IngredientCategory.VERJUS_ZERO_PROOF
                                } else {
                                    IngredientCategory.SPIRIT
                                }
                                onAddCustomBottle(newBottleName, abv, cat)
                                newBottleName = ""
                                showAddBottle = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("btn_save_custom_bottle"),
                        ) {
                            Text(stringResource(R.string.action_save_bottle))
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = stringResource(R.string.section_make_now, makeNow.size),
                style = MaterialTheme.typography.titleMedium,
            )
        }

        if (makeNow.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.empty_make_now_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = stringResource(R.string.empty_make_now_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (zeroProofOnly || searchQuery.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    onZeroProofFilterChange(false)
                                    onSearchQueryChange("")
                                },
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text(stringResource(R.string.action_reset_filters))
                            }
                        }
                    }
                }
            }
        } else {
            items(makeNow, key = { "make_${it.spec.id}" }) { match ->
                Surface(
                    onClick = { onLoadSpecInLab(match.spec.id) },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                        .testTag("card_make_now_${match.spec.id}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = match.spec.name,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = match.spec.styleTag,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = if (match.spec.isZeroProof) {
                                stringResource(R.string.badge_zero_proof_short)
                            } else {
                                stringResource(R.string.action_load_lab)
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
            }
        }

        if (oneBottleUnlocks.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.section_one_bottle_away),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            items(oneBottleUnlocks.take(6), key = { "unlock_${it.missingKey}" }) { unlock ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(
                                    R.string.unlock_bottle_title,
                                    unlock.missingDisplayName,
                                    unlock.unlockedSpecs.size,
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = unlock.unlockedSpecs.joinToString(", ") { it.name },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        val matchingBottle = bottles.firstOrNull { it.ingredientKey == unlock.missingKey }
                        if (matchingBottle != null) {
                            OutlinedButton(
                                onClick = { onToggleBottle(matchingBottle.id) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_unlock_${unlock.missingKey}"),
                            ) {
                                Text(stringResource(R.string.action_stock_it))
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.section_backbar_inventory),
                style = MaterialTheme.typography.titleMedium,
            )
        }

        items(filteredBottles, key = { it.id }) { bottle ->
            Surface(
                onClick = { onToggleBottle(bottle.id) },
                shape = RoundedCornerShape(12.dp),
                color = if (bottle.inStock) {
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.36f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                    .testTag("bottle_${bottle.ingredientKey}"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = bottle.name,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (bottle.isZeroProof) {
                                stringResource(R.string.label_zero_proof_ingredient)
                            } else {
                                "${bottle.abvPercent.toInt()}% ABV"
                            },
                            style = TabularMetricStyle.copy(fontSize = MaterialTheme.typography.labelMedium.fontSize),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(
                        imageVector = if (bottle.inStock) {
                            Icons.Outlined.CheckCircle
                        } else {
                            Icons.Outlined.RadioButtonUnchecked
                        },
                        contentDescription = stringResource(
                            if (bottle.inStock) R.string.cd_bottle_in_stock else R.string.cd_bottle_out_of_stock,
                            bottle.name,
                        ),
                        tint = if (bottle.inStock) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.outline
                        },
                    )
                }
            }
        }
    }
}
