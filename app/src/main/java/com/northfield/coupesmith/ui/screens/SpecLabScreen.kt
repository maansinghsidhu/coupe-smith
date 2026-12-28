package com.northfield.coupesmith.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.northfield.coupesmith.domain.engine.CocktailThermodynamicsEngine
import com.northfield.coupesmith.domain.model.CocktailSpec
import com.northfield.coupesmith.domain.model.CocktailThermodynamics
import com.northfield.coupesmith.domain.model.IngredientInput
import com.northfield.coupesmith.domain.model.ShakeTechnique
import com.northfield.coupesmith.ui.components.TernaryBalanceCanvas
import com.northfield.coupesmith.ui.theme.TabularMetricStyle
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpecLabScreen(
    spec: CocktailSpec?,
    thermo: CocktailThermodynamics,
    preferOz: Boolean,
    isProActive: Boolean,
    onSelectTechnique: (ShakeTechnique) -> Unit,
    onIceWetnessChanged: (Double) -> Unit,
    onAdjustVolume: (String, Double) -> Unit,
    onTernaryProbe: (Float, Float, Float) -> Unit,
    onAddIngredient: (name: String, ml: Double, abv: Double, brix: Double, ta: Double) -> Unit,
    onOpenSpecBook: () -> Unit,
    onOpenThermoMatrix: () -> Unit,
    onDuplicateVersion: () -> Unit,
    onCreateCustomSpec: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAddForm by rememberSaveable { mutableStateOf(false) }
    var newIngName by rememberSaveable { mutableStateOf("") }
    var newIngMl by rememberSaveable { mutableStateOf("20") }
    var newIngAbv by rememberSaveable { mutableStateOf("0") }
    var newIngBrix by rememberSaveable { mutableStateOf("8") }
    var newIngTa by rememberSaveable { mutableStateOf("5.5") }

    if (spec == null) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.empty_spec_title),
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { onCreateCustomSpec("House Lab Sour", false) },
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.action_create_first_spec))
            }
        }
        return
    }

    val listState = rememberLazyListState()
    LaunchedEffect(spec.id) {
        listState.scrollToItem(0)
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .testTag("list_spec_lab"),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = 96.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = spec.styleTag.uppercase(Locale.US),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = spec.name,
                        style = MaterialTheme.typography.headlineMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("txt_active_spec_name"),
                    )
                }
                OutlinedButton(
                    onClick = onOpenSpecBook,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_switch_spec"),
                ) {
                    Text(stringResource(R.string.action_switch_spec))
                }
            }
        }

        item {
            TernaryBalanceCanvas(
                thermo = thermo,
                onProbePointSelected = onTernaryProbe,
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp)),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = stringResource(R.string.label_technique),
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ShakeTechnique.entries.forEach { tech ->
                            val labelRes = when (tech) {
                                ShakeTechnique.SHAKEN -> R.string.tech_shaken
                                ShakeTechnique.STIRRED -> R.string.tech_stirred
                                ShakeTechnique.BUILT_ON_ROCKS -> R.string.tech_built
                                ShakeTechnique.NEAT_OR_BATCHED -> R.string.tech_batched
                            }
                            FilterChip(
                                selected = spec.technique == tech,
                                onClick = { onSelectTechnique(tech) },
                                label = { Text(stringResource(labelRes)) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("chip_tech_${tech.name}"),
                            )
                        }
                    }

                    if (spec.technique != ShakeTechnique.NEAT_OR_BATCHED) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = stringResource(R.string.label_ice_wetness),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            Text(
                                text = String.format(Locale.US, "%.2fx", spec.iceWetnessFactor),
                                style = TabularMetricStyle.copy(
                                    fontSize = MaterialTheme.typography.bodyMedium.fontSize,
                                ),
                            )
                        }
                        Slider(
                            value = spec.iceWetnessFactor.toFloat(),
                            onValueChange = { onIceWetnessChanged(it.toDouble()) },
                            valueRange = 0.80f..1.20f,
                            modifier = Modifier.testTag("slider_ice_wetness"),
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.section_ingredients),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onOpenThermoMatrix,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_open_thermo_matrix"),
                    ) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null)
                        Spacer(modifier = Modifier.widthIn(min = 6.dp))
                        Text(stringResource(R.string.action_matrix_detail))
                    }
                    OutlinedButton(
                        onClick = { showAddForm = !showAddForm },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_toggle_add_ingredient"),
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null)
                        Spacer(modifier = Modifier.widthIn(min = 4.dp))
                        Text(stringResource(R.string.action_add))
                    }
                }
            }
        }

        if (showAddForm) {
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
                            value = newIngName,
                            onValueChange = { newIngName = it },
                            label = { Text(stringResource(R.string.field_ingredient_name)) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_new_ing_name"),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedTextField(
                                value = newIngMl,
                                onValueChange = { newIngMl = it },
                                label = { Text(stringResource(R.string.field_ml)) },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedTextField(
                                value = newIngAbv,
                                onValueChange = { newIngAbv = it },
                                label = { Text(stringResource(R.string.field_abv)) },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedTextField(
                                value = newIngBrix,
                                onValueChange = { newIngBrix = it },
                                label = { Text(stringResource(R.string.field_brix)) },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedTextField(
                                value = newIngTa,
                                onValueChange = { newIngTa = it },
                                label = { Text(stringResource(R.string.field_ta)) },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Button(
                            enabled = newIngName.isNotBlank(),
                            onClick = {
                                onAddIngredient(
                                    newIngName,
                                    newIngMl.toDoubleOrNull() ?: 15.0,
                                    newIngAbv.toDoubleOrNull() ?: 0.0,
                                    newIngBrix.toDoubleOrNull() ?: 0.0,
                                    newIngTa.toDoubleOrNull() ?: 0.0,
                                )
                                newIngName = ""
                                showAddForm = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("btn_confirm_add_ingredient"),
                        ) {
                            Text(stringResource(R.string.action_save_ingredient))
                        }
                    }
                }
            }
        }

        items(spec.ingredients, key = { it.id }) { ingredient ->
            IngredientLedgerRow(
                ingredient = ingredient,
                preferOz = preferOz,
                onDecrease = { onAdjustVolume(ingredient.id, -5.0) },
                onIncrease = { onAdjustVolume(ingredient.id, 5.0) },
            )
        }

        item {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onDuplicateVersion,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_version_spec"),
                ) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = null)
                    Spacer(modifier = Modifier.widthIn(min = 6.dp))
                    Text(
                        if (isProActive) {
                            stringResource(R.string.action_save_version_pro, spec.version + 1)
                        } else {
                            stringResource(R.string.action_clone_spec)
                        },
                    )
                }
                OutlinedButton(
                    onClick = { onCreateCustomSpec("Botanical Verjus Fizz", true) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_new_zero_proof"),
                ) {
                    Text(stringResource(R.string.action_new_zero_proof))
                }
            }
        }
    }
}

@Composable
private fun IngredientLedgerRow(
    ingredient: IngredientInput,
    preferOz: Boolean,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
) {
    val volumeText = if (preferOz) {
        String.format(Locale.US, "%.2f oz", CocktailThermodynamicsEngine.mlToOz(ingredient.volumeMl))
    } else {
        String.format(Locale.US, "%.1f mL", ingredient.volumeMl)
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = ingredient.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = String.format(
                        Locale.US,
                        "%.0f%% ABV · %.0f Bx · %.1f%% TA",
                        ingredient.abvPercent,
                        ingredient.brix,
                        ingredient.titratableAcidPercent,
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                IconButton(
                    onClick = onDecrease,
                    modifier = Modifier
                        .widthIn(min = 48.dp)
                        .heightIn(min = 48.dp)
                        .testTag("btn_dec_${ingredient.ingredientKey}"),
                ) {
                    Icon(
                        Icons.Outlined.Remove,
                        contentDescription = stringResource(R.string.cd_decrease_ml, ingredient.name),
                    )
                }
                Text(
                    text = volumeText,
                    style = TabularMetricStyle,
                    modifier = Modifier.widthIn(min = 66.dp),
                )
                IconButton(
                    onClick = onIncrease,
                    modifier = Modifier
                        .widthIn(min = 48.dp)
                        .heightIn(min = 48.dp)
                        .testTag("btn_inc_${ingredient.ingredientKey}"),
                ) {
                    Icon(
                        Icons.Outlined.Add,
                        contentDescription = stringResource(R.string.cd_increase_ml, ingredient.name),
                    )
                }
            }
        }
    }
}
