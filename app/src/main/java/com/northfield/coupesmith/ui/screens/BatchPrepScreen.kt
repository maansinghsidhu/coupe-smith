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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.coupesmith.R
import com.northfield.coupesmith.domain.model.BatchScaleResult
import com.northfield.coupesmith.domain.model.CocktailSpec
import com.northfield.coupesmith.domain.model.FreezerPourability
import com.northfield.coupesmith.domain.model.SuperJuiceCitrus
import com.northfield.coupesmith.domain.model.SuperJuiceResult
import com.northfield.coupesmith.ui.theme.TabularMetricStyle
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BatchPrepScreen(
    spec: CocktailSpec?,
    batchResult: BatchScaleResult?,
    servings: Int,
    includePreDilutionWater: Boolean,
    preferOz: Boolean,
    isProActive: Boolean,
    superJuiceCitrus: SuperJuiceCitrus,
    superJuicePeelGrams: Double,
    superJuiceTargetAcid: Double,
    superJuiceResult: SuperJuiceResult,
    onServingsChanged: (Int) -> Unit,
    onScaleToBottle: (Double) -> Unit,
    onIncludeWaterChanged: (Boolean) -> Unit,
    onSaveBatchPrep: () -> Unit,
    onExportTextCard: () -> Unit,
    onExportCsv: () -> Unit,
    onExportPdf: () -> Unit,
    onUpdateSuperJuice: (SuperJuiceCitrus, Double, Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("list_batch_prep"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text(
                text = stringResource(R.string.batch_header_title),
                style = MaterialTheme.typography.headlineSmall,
            )
            if (spec != null) {
                Text(
                    text = spec.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        if (batchResult != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp)),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.label_servings),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onServingsChanged(servings - 1) },
                                    modifier = Modifier
                                        .widthIn(min = 48.dp)
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_batch_dec"),
                                ) {
                                    Icon(
                                        Icons.Outlined.Remove,
                                        contentDescription = stringResource(R.string.cd_decrease_servings),
                                    )
                                }
                                Text(
                                    text = "${batchResult.servings}x",
                                    style = TabularMetricStyle,
                                    modifier = Modifier.testTag("txt_batch_servings"),
                                )
                                IconButton(
                                    onClick = { onServingsChanged(servings + 1) },
                                    modifier = Modifier
                                        .widthIn(min = 48.dp)
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_batch_inc"),
                                ) {
                                    Icon(
                                        Icons.Outlined.Add,
                                        contentDescription = stringResource(R.string.cd_increase_servings),
                                    )
                                }
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            listOf(4, 8, 12, 20).forEach { preset ->
                                FilterChip(
                                    selected = batchResult.servings == preset,
                                    onClick = { onServingsChanged(preset) },
                                    label = { Text("${preset}x") },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("chip_preset_$preset"),
                                )
                            }
                            OutlinedButton(
                                onClick = { onScaleToBottle(750.0) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_fit_750ml"),
                            ) {
                                Text(stringResource(R.string.action_fit_750ml))
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.label_include_predilution),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f),
                            )
                            Switch(
                                checked = includePreDilutionWater,
                                onCheckedChange = onIncludeWaterChanged,
                                modifier = Modifier.testTag("switch_predilution"),
                            )
                        }

                        val pourabilityText = when (batchResult.freezerPourability) {
                            FreezerPourability.FREEZER_SILKY_POUR -> stringResource(R.string.freezer_silky)
                            FreezerPourability.SLUSHY_CHILL_RISK -> stringResource(R.string.freezer_slushy)
                            FreezerPourability.FREEZES_SOLID_FRIDGE_ONLY -> stringResource(R.string.freezer_fridge_only)
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = pourabilityText,
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.testTag("txt_freezer_status"),
                                )
                                Text(
                                    text = String.format(
                                        Locale.US,
                                        "Yield: %.0f mL (%.1f oz) · %.1f%% ABV · ~%.1f°C freeze · $%.2f/pour",
                                        batchResult.totalBatchVolumeMl,
                                        batchResult.totalBatchVolumeOz,
                                        batchResult.finalAbvPercent,
                                        batchResult.estimatedFreezingPointC,
                                        batchResult.costPerServeUsd,
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        batchResult.lines.forEach { line ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = line.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = if (preferOz) {
                                        String.format(Locale.US, "%.2f oz", line.batchOz)
                                    } else {
                                        String.format(Locale.US, "%.0f mL", line.batchMl)
                                    },
                                    style = TabularMetricStyle.copy(
                                        fontSize = MaterialTheme.typography.bodyMedium.fontSize,
                                    ),
                                )
                            }
                        }

                        if (batchResult.preDilutionWaterMl > 0.0) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = stringResource(R.string.label_predilution_water),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                                Text(
                                    text = String.format(Locale.US, "%.0f mL", batchResult.preDilutionWaterMl),
                                    style = TabularMetricStyle.copy(
                                        fontSize = MaterialTheme.typography.bodyMedium.fontSize,
                                    ),
                                    color = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.testTag("txt_batch_water_ml"),
                                )
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = onSaveBatchPrep,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_save_batch"),
                            ) {
                                Text(stringResource(R.string.action_log_batch))
                            }
                            OutlinedButton(
                                onClick = onExportTextCard,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_export_text"),
                            ) {
                                Icon(Icons.Outlined.Share, contentDescription = null)
                                Spacer(modifier = Modifier.widthIn(min = 6.dp))
                                Text(stringResource(R.string.action_share_card))
                            }
                            OutlinedButton(
                                onClick = onExportCsv,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_export_csv"),
                            ) {
                                Text(stringResource(R.string.action_export_csv))
                            }
                            OutlinedButton(
                                onClick = onExportPdf,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_export_pdf"),
                            ) {
                                Icon(Icons.Outlined.PictureAsPdf, contentDescription = null)
                                Spacer(modifier = Modifier.widthIn(min = 6.dp))
                                Text(
                                    if (isProActive) {
                                        stringResource(R.string.action_export_pdf)
                                    } else {
                                        stringResource(R.string.action_export_pdf_pro)
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }

        // Super-Juice & Verjus Acid Adjuster
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp)),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = stringResource(R.string.super_juice_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        SuperJuiceCitrus.entries.forEach { citrus ->
                            val labelRes = when (citrus) {
                                SuperJuiceCitrus.LIME -> R.string.citrus_lime
                                SuperJuiceCitrus.LEMON -> R.string.citrus_lemon
                                SuperJuiceCitrus.GRAPEFRUIT -> R.string.citrus_grapefruit
                                SuperJuiceCitrus.VERJUS_FORTIFY -> R.string.citrus_verjus
                            }
                            FilterChip(
                                selected = superJuiceCitrus == citrus,
                                onClick = {
                                    val defaultAcid = when (citrus) {
                                        SuperJuiceCitrus.LIME -> 6.0
                                        SuperJuiceCitrus.LEMON -> 5.8
                                        SuperJuiceCitrus.GRAPEFRUIT -> 1.6
                                        SuperJuiceCitrus.VERJUS_FORTIFY -> 5.5
                                    }
                                    onUpdateSuperJuice(citrus, superJuicePeelGrams, defaultAcid)
                                },
                                label = { Text(stringResource(labelRes)) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("chip_sj_${citrus.name}"),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(stringResource(R.string.label_peel_grams))
                        Text(
                            text = String.format(Locale.US, "%.0f g", superJuicePeelGrams),
                            style = TabularMetricStyle.copy(fontSize = MaterialTheme.typography.bodyMedium.fontSize),
                        )
                    }
                    Slider(
                        value = superJuicePeelGrams.toFloat(),
                        onValueChange = { onUpdateSuperJuice(superJuiceCitrus, it.toDouble(), superJuiceTargetAcid) },
                        valueRange = 15f..300f,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(stringResource(R.string.label_target_ta))
                        Text(
                            text = String.format(Locale.US, "%.1f%% TA", superJuiceTargetAcid),
                            style = TabularMetricStyle.copy(fontSize = MaterialTheme.typography.bodyMedium.fontSize),
                        )
                    }
                    Slider(
                        value = superJuiceTargetAcid.toFloat(),
                        onValueChange = {
                            onUpdateSuperJuice(superJuiceCitrus, superJuicePeelGrams, it.toDouble())
                        },
                        valueRange = 1.2f..8.0f,
                    )

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("card_super_juice_output"),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = String.format(
                                    Locale.US,
                                    "Yield: %.0f mL | Water: %.0f mL",
                                    superJuiceResult.totalYieldMl,
                                    superJuiceResult.waterMl,
                                ),
                                style = TabularMetricStyle.copy(
                                    fontSize = MaterialTheme.typography.bodyMedium.fontSize,
                                ),
                            )
                            Text(
                                text = String.format(
                                    Locale.US,
                                    "Citric: %.1f g | Malic: %.1f g | Tartaric: %.1f g",
                                    superJuiceResult.citricAcidGrams,
                                    superJuiceResult.malicAcidGrams,
                                    superJuiceResult.tartaricAcidGrams,
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}
