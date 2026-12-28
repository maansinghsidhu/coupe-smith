package com.northfield.coupesmith.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.northfield.coupesmith.R
import com.northfield.coupesmith.domain.model.BalanceZone
import com.northfield.coupesmith.domain.model.CocktailThermodynamics
import com.northfield.coupesmith.ui.theme.TabularMetricStyle
import java.util.Locale
import kotlin.math.min

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TernaryBalanceCanvas(
    thermo: CocktailThermodynamics,
    onProbePointSelected: (acidNorm: Float, brixNorm: Float, dilutionNorm: Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    var previousZone by remember { mutableStateOf(thermo.balanceZone) }
    LaunchedEffect(thermo.balanceZone) {
        if (thermo.balanceZone != previousZone) {
            previousZone = thermo.balanceZone
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    val animAcid by animateFloatAsState(
        targetValue = thermo.ternaryAcidNorm,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "acidNorm",
    )
    val animBrix by animateFloatAsState(
        targetValue = thermo.ternaryBrixNorm,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "brixNorm",
    )
    val animDilution by animateFloatAsState(
        targetValue = thermo.ternaryDilutionNorm,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "dilutionNorm",
    )
    val fillLevel by animateFloatAsState(
        targetValue = (thermo.finalVolumeMl / 180.0).toFloat().coerceIn(0.18f, 0.94f),
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "coupeFill",
    )

    val zoneColor by animateColorAsState(
        targetValue = when (thermo.balanceZone) {
            BalanceZone.BALANCED_CRISP -> MaterialTheme.colorScheme.secondary
            BalanceZone.ZERO_PROOF_CRISP -> MaterialTheme.colorScheme.secondary
            BalanceZone.TART_SHARP -> MaterialTheme.colorScheme.tertiary
            BalanceZone.SWEET_RICH -> MaterialTheme.colorScheme.primary
            BalanceZone.BOOZY_SPIRIT_FORWARD -> MaterialTheme.colorScheme.primary
            BalanceZone.EMPTY -> MaterialTheme.colorScheme.onSurfaceVariant
        },
        label = "zoneColor",
    )

    val zoneLabel = when (thermo.balanceZone) {
        BalanceZone.BALANCED_CRISP -> stringResource(R.string.zone_balanced_crisp)
        BalanceZone.TART_SHARP -> stringResource(R.string.zone_tart_sharp)
        BalanceZone.SWEET_RICH -> stringResource(R.string.zone_sweet_rich)
        BalanceZone.BOOZY_SPIRIT_FORWARD -> stringResource(R.string.zone_boozy_spirit)
        BalanceZone.ZERO_PROOF_CRISP -> stringResource(R.string.zone_zero_proof_crisp)
        BalanceZone.EMPTY -> stringResource(R.string.zone_empty)
    }

    val outlineColor = MaterialTheme.colorScheme.outline
    val outlineVariant = MaterialTheme.colorScheme.outlineVariant
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val inkColor = MaterialTheme.colorScheme.onSurface
    val surfaceLow = MaterialTheme.colorScheme.surfaceContainerLow

    val labelAcid = stringResource(R.string.canvas_vertex_acid)
    val labelBrix = stringResource(R.string.canvas_vertex_brix)
    val labelDilution = stringResource(R.string.canvas_vertex_dilution)
    val labelStyle = MaterialTheme.typography.labelSmall.copy(color = inkColor)
    val textMeasurer: TextMeasurer = rememberTextMeasurer()
    val canvasDesc = stringResource(
        R.string.cd_ternary_canvas,
        zoneLabel,
        thermo.postDilutionAbvPercent,
        thermo.predictedDilutionPercent,
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, outlineVariant, RoundedCornerShape(16.dp)),
        color = surfaceLow,
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.ternary_plot_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = inkColor,
                    )
                    Text(
                        text = zoneLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = zoneColor,
                        modifier = Modifier.testTag("txt_balance_zone"),
                    )
                }
                Box(
                    modifier = Modifier
                        .background(zoneColor.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
                        .border(1.dp, zoneColor.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = if (thermo.isZeroProof) {
                            stringResource(R.string.badge_zero_proof_abv)
                        } else {
                            String.format(Locale.US, "%.1f%% ABV", thermo.postDilutionAbvPercent)
                        },
                        style = TabularMetricStyle.copy(fontSize = MaterialTheme.typography.labelLarge.fontSize),
                        color = zoneColor,
                        modifier = Modifier.testTag("txt_post_abv_badge"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(204.dp)
                    .testTag("canvas_ternary_balance")
                    .semantics { contentDescription = canvasDesc }
                    .pointerInput(Unit) {
                        detectTapGestures { tap ->
                            val triWidth = size.width * 0.60f
                            val padV = 24.dp.toPx()
                            val padH = 12.dp.toPx()
                            val topY = padV
                            val bottomY = size.height - padV
                            val vTop = Offset(triWidth * 0.50f, topY)
                            val vLeft = Offset(padH, bottomY)
                            val vRight = Offset(triWidth - padH, bottomY)
                            val bary = barycentric(tap, vTop, vLeft, vRight)
                            if (bary != null) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onProbePointSelected(bary.first, bary.second, bary.third)
                            }
                        }
                    },
            ) {
                val leftWidth = size.width * 0.60f
                val rightStart = size.width * 0.64f
                val rightWidth = size.width - rightStart
                val padV = 24.dp.toPx()
                val padH = 12.dp.toPx()

                val acidMeasure = textMeasurer.measure(labelAcid, labelStyle)
                val brixMeasure = textMeasurer.measure(labelBrix, labelStyle)
                val dilMeasure = textMeasurer.measure(labelDilution, labelStyle)

                // Ternary Triangle vertices: Top = Acid, Bottom-Left = Brix, Bottom-Right = Dilution
                val vTop = Offset(leftWidth * 0.50f, padV)
                val vLeft = Offset(padH, size.height - padV)
                val vRight = Offset(leftWidth - padH, size.height - padV)

                val trianglePath = Path().apply {
                    moveTo(vTop.x, vTop.y)
                    lineTo(vLeft.x, vLeft.y)
                    lineTo(vRight.x, vRight.y)
                    close()
                }

                // Soft zone shading inside triangle
                drawPath(
                    path = trianglePath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            tertiaryColor.copy(alpha = 0.14f),
                            secondaryColor.copy(alpha = 0.10f),
                            primaryColor.copy(alpha = 0.12f),
                        ),
                        startY = vTop.y,
                        endY = vLeft.y,
                    ),
                )

                // Gridlines at 33% and 66%
                listOf(0.33f, 0.66f).forEach { t ->
                    val pL = lerpOffset(vTop, vLeft, t)
                    val pR = lerpOffset(vTop, vRight, t)
                    drawLine(outlineVariant.copy(alpha = 0.65f), pL, pR, strokeWidth = 1.5f)
                }

                // Ideal sweet-spot target pocket polygon near center
                val center = Offset(
                    (vTop.x + vLeft.x + vRight.x) / 3f,
                    (vTop.y + vLeft.y + vRight.y) / 3f,
                )
                drawCircle(
                    color = secondaryColor.copy(alpha = 0.22f),
                    radius = min(leftWidth, size.height) * 0.15f,
                    center = center,
                )
                drawCircle(
                    color = secondaryColor.copy(alpha = 0.7f),
                    radius = min(leftWidth, size.height) * 0.15f,
                    center = center,
                    style = Stroke(width = 2f),
                )

                drawPath(
                    path = trianglePath,
                    color = outlineColor,
                    style = Stroke(width = 2.5f, join = StrokeJoin.Round),
                )

                // Vertex labels positioned cleanly with measured text bounds
                drawText(
                    textLayoutResult = acidMeasure,
                    topLeft = Offset((vTop.x - acidMeasure.size.width / 2f).coerceAtLeast(2f), 2.dp.toPx()),
                )
                drawText(
                    textLayoutResult = brixMeasure,
                    topLeft = Offset(
                        2.dp.toPx(),
                        (size.height - brixMeasure.size.height - 2.dp.toPx()).coerceAtLeast(0f),
                    ),
                )
                drawText(
                    textLayoutResult = dilMeasure,
                    topLeft = Offset(
                        (vRight.x - dilMeasure.size.width).coerceAtLeast(leftWidth * 0.48f),
                        (size.height - dilMeasure.size.height - 2.dp.toPx()).coerceAtLeast(0f),
                    ),
                )

                // Live cocktail equilibrium puck
                val sum = (animAcid + animBrix + animDilution).coerceAtLeast(0.001f)
                val wA = animAcid / sum
                val wB = animBrix / sum
                val wD = animDilution / sum
                val puck = Offset(
                    x = wA * vTop.x + wB * vLeft.x + wD * vRight.x,
                    y = wA * vTop.y + wB * vLeft.y + wD * vRight.y,
                )
                drawCircle(color = zoneColor.copy(alpha = 0.24f), radius = 16f, center = puck)
                drawCircle(color = zoneColor, radius = 8.5f, center = puck)
                drawCircle(color = Color.White, radius = 3.5f, center = puck)

                // Right side: Animated Coupe Glass Liquid Fill Gauge
                val coupeCenterX = rightStart + rightWidth * 0.52f
                val bowlTopY = 24f
                val bowlBottomY = size.height * 0.62f
                val bowlHalfW = rightWidth * 0.36f
                val footY = size.height - 18f

                val bowlPath = Path().apply {
                    moveTo(coupeCenterX - bowlHalfW, bowlTopY)
                    lineTo(coupeCenterX + bowlHalfW, bowlTopY)
                    cubicTo(
                        coupeCenterX + bowlHalfW * 0.92f,
                        bowlBottomY,
                        coupeCenterX + 10f,
                        bowlBottomY,
                        coupeCenterX + 4f,
                        bowlBottomY,
                    )
                    lineTo(coupeCenterX - 4f, bowlBottomY)
                    cubicTo(
                        coupeCenterX - 10f,
                        bowlBottomY,
                        coupeCenterX - bowlHalfW * 0.92f,
                        bowlBottomY,
                        coupeCenterX - bowlHalfW,
                        bowlTopY,
                    )
                    close()
                }

                // Liquid fill inside clipped coupe bowl
                clipPath(bowlPath) {
                    val liquidTopY = bowlBottomY - ((bowlBottomY - bowlTopY) * fillLevel)
                    val dilutionRatio = (thermo.predictedDilutionPercent / 100.0).toFloat().coerceIn(0f, 0.5f)
                    val dilutionSliceHeight = (bowlBottomY - liquidTopY) * dilutionRatio
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                zoneColor.copy(alpha = 0.68f),
                                zoneColor.copy(alpha = 0.88f),
                            ),
                            startY = liquidTopY,
                            endY = bowlBottomY,
                        ),
                        topLeft = Offset(coupeCenterX - bowlHalfW, liquidTopY),
                        size = androidx.compose.ui.geometry.Size(bowlHalfW * 2f, bowlBottomY - liquidTopY),
                    )
                    // Meniscus highlight
                    drawLine(
                        color = Color.White.copy(alpha = 0.65f),
                        start = Offset(coupeCenterX - bowlHalfW, liquidTopY + 1.5f),
                        end = Offset(coupeCenterX + bowlHalfW, liquidTopY + 1.5f),
                        strokeWidth = 2.5f,
                    )
                    // Subtle dilution water band at bottom of bowl
                    if (dilutionSliceHeight > 2f) {
                        drawRect(
                            color = Color.White.copy(alpha = 0.18f),
                            topLeft = Offset(coupeCenterX - bowlHalfW, bowlBottomY - dilutionSliceHeight),
                            size = androidx.compose.ui.geometry.Size(bowlHalfW * 2f, dilutionSliceHeight),
                        )
                    }
                }

                // Coupe outline + stem + foot
                drawPath(bowlPath, color = inkColor, style = Stroke(width = 2.5f, join = StrokeJoin.Round))
                drawLine(
                    color = inkColor,
                    start = Offset(coupeCenterX, bowlBottomY),
                    end = Offset(coupeCenterX, footY),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = inkColor,
                    start = Offset(coupeCenterX - bowlHalfW * 0.55f, footY),
                    end = Offset(coupeCenterX + bowlHalfW * 0.55f, footY),
                    strokeWidth = 3.2f,
                    cap = StrokeCap.Round,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                MetricPill(
                    label = stringResource(R.string.metric_dilution),
                    value = String.format(Locale.US, "%.1f%%", thermo.predictedDilutionPercent),
                    tag = "metric_dilution",
                )
                MetricPill(
                    label = stringResource(R.string.metric_brix),
                    value = String.format(Locale.US, "%.1f Bx", thermo.finalBrix),
                    tag = "metric_brix",
                )
                MetricPill(
                    label = stringResource(R.string.metric_acid),
                    value = String.format(Locale.US, "%.2f%%", thermo.finalAcidPercent),
                    tag = "metric_acid",
                )
                MetricPill(
                    label = stringResource(R.string.metric_serve_vol),
                    value = String.format(Locale.US, "%.0f mL", thermo.finalVolumeMl),
                    tag = "metric_serve_vol",
                )
            }
        }
    }
}

@Composable
private fun MetricPill(
    label: String,
    value: String,
    tag: String,
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.testTag(tag),
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = TabularMetricStyle,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

private fun lerpOffset(a: Offset, b: Offset, t: Float): Offset =
    Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)

private fun barycentric(p: Offset, a: Offset, b: Offset, c: Offset): Triple<Float, Float, Float>? {
    val det = (b.y - c.y) * (a.x - c.x) + (c.x - b.x) * (a.y - c.y)
    if (kotlin.math.abs(det) < 1e-3f) return null
    val l1 = ((b.y - c.y) * (p.x - c.x) + (c.x - b.x) * (p.y - c.y)) / det
    val l2 = ((c.y - a.y) * (p.x - c.x) + (a.x - c.x) * (p.y - c.y)) / det
    val l3 = 1f - l1 - l2
    val inside = l1 >= -0.1f && l2 >= -0.1f && l3 >= -0.1f
    return if (!inside) {
        null
    } else {
        val c1 = l1.coerceIn(0.05f, 0.90f)
        val c2 = l2.coerceIn(0.05f, 0.90f)
        val c3 = l3.coerceIn(0.05f, 0.90f)
        val s = c1 + c2 + c3
        Triple(c1 / s, c2 / s, c3 / s)
    }
}
