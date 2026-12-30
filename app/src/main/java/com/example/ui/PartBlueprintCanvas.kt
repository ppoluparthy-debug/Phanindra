package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.data.ManufacturingData
import com.example.data.PartMetrics
import com.example.data.PartProfile
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

private val BlueprintCanvasBg = Color(0xFF0A1724)
private val BlueprintGridMinor = Color(0x186BB8FF)
private val BlueprintGridMajor = Color(0x306BB8FF)
private val BlueprintLine = Color(0xFF93D0FF)
private val BlueprintFill = Color(0x2838BDF8)
private val BlueprintCenterline = Color(0x99FBBF24)
private val BlueprintDimLine = Color(0xCC6EE7B7)
private val BlueprintInkLight = Color(0xFFE6F1FA)
private val BlueprintInkMuted = Color(0xFF8FB4D3)

@Composable
fun PartBlueprintCard(
    profile: PartProfile,
    partName: String,
    lengthMm: Float,
    widthMm: Float,
    heightMm: Float,
    featureCount: Int,
    materialName: String,
    processName: String,
    toleranceLabel: String,
    metrics: PartMetrics,
    modifier: Modifier = Modifier
) {
    val massText = if (metrics.massKg >= 1f) {
        String.format(Locale.US, "%.2f kg", metrics.massKg)
    } else {
        String.format(Locale.US, "%.0f g", metrics.massKg * 1000f)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = BlueprintCanvasBg,
        border = BorderStroke(1.dp, BlueprintGridMajor)
    ) {
        Column {
            // Blueprint Header Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "LIVE CAD CONCEPT SKETCH • ${profile.displayName.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = BlueprintDimLine
                    )
                    Text(
                        text = partName.ifBlank { "Untitled component" },
                        style = MaterialTheme.typography.titleSmall,
                        color = BlueprintInkLight,
                        maxLines = 1
                    )
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0x266EE7B7),
                    border = BorderStroke(1.dp, BlueprintDimLine.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = ManufacturingData.formatDimensions(lengthMm, widthMm, heightMm),
                        style = MaterialTheme.typography.labelSmall,
                        color = BlueprintDimLine,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Blueprint Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawBlueprintGrid()
                    when (profile) {
                        PartProfile.BRACKET_PLATE -> drawBracketPlate(lengthMm, widthMm, featureCount)
                        PartProfile.FLANGED_BUSHING -> drawFlangedBushing(widthMm, heightMm, featureCount)
                        PartProfile.DRIVE_SHAFT -> drawDriveShaft(lengthMm, widthMm, heightMm, featureCount)
                        PartProfile.SPUR_GEAR -> drawSpurGear(widthMm, featureCount)
                        PartProfile.ENCLOSURE_BOX -> drawEnclosureBox(lengthMm, widthMm, heightMm, featureCount)
                        PartProfile.COOLING_FIN -> drawCoolingFinBlock(lengthMm, widthMm, heightMm, featureCount)
                    }
                    drawDimensionBars(profile, lengthMm, widthMm)
                }

                // Scale & Datum corner indicator
                Text(
                    text = "NTS • MM",
                    style = MaterialTheme.typography.labelSmall,
                    color = BlueprintInkMuted,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
                Text(
                    text = "${profile.featureLabel}: $featureCount",
                    style = MaterialTheme.typography.labelSmall,
                    color = BlueprintCenterline,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            // Title Block Footer
            Surface(
                color = Color(0xFF07111B),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    BlueprintMetaColumn("MAT", materialName.substringBefore(" (").take(16), Modifier.weight(1.2f))
                    BlueprintMetaColumn("PROC", processName.take(15), Modifier.weight(1.1f))
                    BlueprintMetaColumn("TOL", toleranceLabel.substringBefore(" "), Modifier.weight(0.65f))
                    BlueprintMetaColumn("MASS", massText, Modifier.weight(0.7f), highlight = true)
                }
            }
        }
    }
}

@Composable
private fun BlueprintMetaColumn(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = BlueprintInkMuted
        )
        Spacer(modifier = Modifier.height(1.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = if (highlight) BlueprintDimLine else BlueprintInkLight,
            maxLines = 1
        )
    }
}

private fun DrawScope.drawBlueprintGrid() {
    val minorStep = 20.dp.toPx()
    val majorStep = minorStep * 3f

    var x = 0f
    while (x <= size.width) {
        val isMajor = ((x / majorStep) % 1f) < 0.05f || ((x / majorStep) % 1f) > 0.95f
        drawLine(
            color = if (isMajor) BlueprintGridMajor else BlueprintGridMinor,
            start = Offset(x, 0f),
            end = Offset(x, size.height),
            strokeWidth = if (isMajor) 1.2f else 0.7f
        )
        x += minorStep
    }

    var y = 0f
    while (y <= size.height) {
        val isMajor = ((y / majorStep) % 1f) < 0.05f || ((y / majorStep) % 1f) > 0.95f
        drawLine(
            color = if (isMajor) BlueprintGridMajor else BlueprintGridMinor,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = if (isMajor) 1.2f else 0.7f
        )
        y += minorStep
    }
}

private fun DrawScope.drawCenterCross(cx: Float, cy: Float, halfW: Float, halfH: Float) {
    val dash = PathEffect.dashPathEffect(floatArrayOf(14f, 8f, 3f, 8f), 0f)
    drawLine(
        color = BlueprintCenterline,
        start = Offset(cx - halfW, cy),
        end = Offset(cx + halfW, cy),
        strokeWidth = 1.5f,
        pathEffect = dash
    )
    drawLine(
        color = BlueprintCenterline,
        start = Offset(cx, cy - halfH),
        end = Offset(cx, cy + halfH),
        strokeWidth = 1.5f,
        pathEffect = dash
    )
}

private fun DrawScope.drawBracketPlate(lengthMm: Float, widthMm: Float, holes: Int) {
    val cx = size.width / 2f
    val cy = size.height / 2f - 4.dp.toPx()
    val maxW = size.width * 0.64f
    val maxH = size.height * 0.56f
    val ratio = (lengthMm / widthMm.coerceAtLeast(1f)).coerceIn(0.65f, 3.2f)
    val rectW: Float
    val rectH: Float
    if (ratio >= maxW / maxH) {
        rectW = maxW
        rectH = (maxW / ratio).coerceAtLeast(maxH * 0.42f)
    } else {
        rectH = maxH
        rectW = (maxH * ratio).coerceAtLeast(maxW * 0.35f)
    }
    val topLeft = Offset(cx - rectW / 2f, cy - rectH / 2f)
    val corner = CornerRadius(14.dp.toPx(), 14.dp.toPx())

    drawCenterCross(cx, cy, rectW / 2f + 16.dp.toPx(), rectH / 2f + 14.dp.toPx())
    drawRoundRect(
        color = BlueprintFill,
        topLeft = topLeft,
        size = Size(rectW, rectH),
        cornerRadius = corner
    )
    drawRoundRect(
        color = BlueprintLine,
        topLeft = topLeft,
        size = Size(rectW, rectH),
        cornerRadius = corner,
        style = Stroke(width = 2.6f)
    )

    // Center lightening pocket
    val pocketW = rectW * 0.34f
    val pocketH = rectH * 0.42f
    drawRoundRect(
        color = BlueprintCanvasBg,
        topLeft = Offset(cx - pocketW / 2f, cy - pocketH / 2f),
        size = Size(pocketW, pocketH),
        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
    )
    drawRoundRect(
        color = BlueprintLine.copy(alpha = 0.7f),
        topLeft = Offset(cx - pocketW / 2f, cy - pocketH / 2f),
        size = Size(pocketW, pocketH),
        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
        style = Stroke(width = 1.6f)
    )

    // Dynamic mounting holes
    val holeRadius = (min(rectW, rectH) * 0.085f).coerceIn(4.dp.toPx(), 9.dp.toPx())
    val insetX = rectW * 0.37f
    val insetY = rectH * 0.30f
    val candidatePoints = listOf(
        Offset(cx - insetX, cy - insetY),
        Offset(cx + insetX, cy - insetY),
        Offset(cx - insetX, cy + insetY),
        Offset(cx + insetX, cy + insetY),
        Offset(cx, cy - insetY),
        Offset(cx, cy + insetY),
        Offset(cx - insetX, cy),
        Offset(cx + insetX, cy)
    )
    candidatePoints.take(holes.coerceIn(0, 8)).forEach { pt ->
        drawCircle(color = BlueprintCanvasBg, radius = holeRadius, center = pt)
        drawCircle(color = BlueprintLine, radius = holeRadius, center = pt, style = Stroke(width = 2f))
        drawCircle(color = BlueprintCenterline, radius = holeRadius * 0.3f, center = pt)
    }
}

private fun DrawScope.drawFlangedBushing(outerMm: Float, innerMm: Float, boltHoles: Int) {
    val cx = size.width / 2f
    val cy = size.height / 2f - 4.dp.toPx()
    val outerR = min(size.width, size.height) * 0.34f
    val innerRatio = (innerMm / outerMm.coerceAtLeast(1f)).coerceIn(0.22f, 0.72f)
    val boreR = outerR * innerRatio
    val bodyR = outerR * (0.58f + (innerRatio * 0.2f)).coerceAtMost(0.84f)
    val pcdR = (outerR + bodyR) / 2f

    drawCenterCross(cx, cy, outerR + 18.dp.toPx(), outerR + 14.dp.toPx())
    drawCircle(color = BlueprintFill, radius = outerR, center = Offset(cx, cy))
    drawCircle(color = BlueprintLine, radius = outerR, center = Offset(cx, cy), style = Stroke(width = 2.6f))
    drawCircle(
        color = BlueprintCenterline,
        radius = pcdR,
        center = Offset(cx, cy),
        style = Stroke(width = 1.3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f))
    )
    drawCircle(color = BlueprintLine.copy(alpha = 0.85f), radius = bodyR, center = Offset(cx, cy), style = Stroke(width = 1.8f))
    drawCircle(color = BlueprintCanvasBg, radius = boreR, center = Offset(cx, cy))
    drawCircle(color = BlueprintLine, radius = boreR, center = Offset(cx, cy), style = Stroke(width = 2.4f))

    val hCount = boltHoles.coerceIn(0, 8)
    val boltR = ((outerR - bodyR) * 0.32f).coerceIn(3.dp.toPx(), 7.dp.toPx())
    for (i in 0 until hCount) {
        val angle = (2.0 * PI * i / hCount) - (PI / 4.0)
        val pt = Offset(cx + cos(angle).toFloat() * pcdR, cy + sin(angle).toFloat() * pcdR)
        drawCircle(color = BlueprintCanvasBg, radius = boltR, center = pt)
        drawCircle(color = BlueprintLine, radius = boltR, center = pt, style = Stroke(width = 1.8f))
    }
}

private fun DrawScope.drawDriveShaft(lengthMm: Float, shaftOd: Float, stepOd: Float, grooves: Int) {
    val cx = size.width / 2f
    val cy = size.height / 2f - 4.dp.toPx()
    val totalW = (size.width * 0.72f * (lengthMm / 220f).coerceIn(0.68f, 1.0f))
    val left = cx - totalW / 2f
    val right = cx + totalW / 2f
    val mainH = size.height * 0.30f
    val stepRatio = (stepOd / shaftOd.coerceAtLeast(1f)).coerceIn(0.45f, 0.90f)
    val stepH = mainH * stepRatio

    drawCenterCross(cx, cy, totalW / 2f + 16.dp.toPx(), mainH / 2f + 18.dp.toPx())

    val segments = listOf(
        Triple(left, left + totalW * 0.22f, stepH),
        Triple(left + totalW * 0.22f, left + totalW * 0.78f, mainH),
        Triple(left + totalW * 0.78f, right, stepH)
    )
    segments.forEach { (sLeft, sRight, sHeight) ->
        drawRect(
            color = BlueprintFill,
            topLeft = Offset(sLeft, cy - sHeight / 2f),
            size = Size(sRight - sLeft, sHeight)
        )
        drawRect(
            color = BlueprintLine,
            topLeft = Offset(sLeft, cy - sHeight / 2f),
            size = Size(sRight - sLeft, sHeight),
            style = Stroke(width = 2.4f)
        )
    }

    // Keyway / snap-ring grooves
    val bodyLeft = left + totalW * 0.28f
    val bodySpan = totalW * 0.44f
    val gCount = grooves.coerceIn(1, 6)
    for (i in 0 until gCount) {
        val x = if (gCount == 1) cx else bodyLeft + (bodySpan * i / (gCount - 1))
        drawLine(
            color = BlueprintDimLine,
            start = Offset(x, cy - mainH / 2f),
            end = Offset(x, cy + mainH / 2f),
            strokeWidth = 1.6f
        )
    }
    // Chamfer end hints
    drawLine(BlueprintLine.copy(alpha = 0.7f), Offset(left + 6f, cy - stepH / 2f), Offset(left + 6f, cy + stepH / 2f), 1.4f)
    drawLine(BlueprintLine.copy(alpha = 0.7f), Offset(right - 6f, cy - stepH / 2f), Offset(right - 6f, cy + stepH / 2f), 1.4f)
}

private fun DrawScope.drawSpurGear(pitchMm: Float, teethCount: Int) {
    val cx = size.width / 2f
    val cy = size.height / 2f - 4.dp.toPx()
    val teeth = teethCount.coerceIn(8, 24)
    val pitchR = (min(size.width, size.height) * 0.29f * (pitchMm / 120f).coerceIn(0.75f, 1.15f))
    val addendum = pitchR * 0.14f
    val dedendum = pitchR * 0.14f
    val outerR = pitchR + addendum
    val rootR = pitchR - dedendum
    val boreR = pitchR * 0.28f
    val hubR = pitchR * 0.46f

    drawCenterCross(cx, cy, outerR + 14.dp.toPx(), outerR + 12.dp.toPx())

    val path = Path()
    val step = (2.0 * PI) / teeth
    for (i in 0 until teeth) {
        val base = i * step
        val a0 = base
        val a1 = base + step * 0.22
        val a2 = base + step * 0.48
        val a3 = base + step * 0.72
        val p0 = Offset(cx + cos(a0).toFloat() * rootR, cy + sin(a0).toFloat() * rootR)
        val p1 = Offset(cx + cos(a1).toFloat() * outerR, cy + sin(a1).toFloat() * outerR)
        val p2 = Offset(cx + cos(a2).toFloat() * outerR, cy + sin(a2).toFloat() * outerR)
        val p3 = Offset(cx + cos(a3).toFloat() * rootR, cy + sin(a3).toFloat() * rootR)
        if (i == 0) path.moveTo(p0.x, p0.y) else path.lineTo(p0.x, p0.y)
        path.lineTo(p1.x, p1.y)
        path.lineTo(p2.x, p2.y)
        path.lineTo(p3.x, p3.y)
    }
    path.close()

    drawPath(path = path, color = BlueprintFill)
    drawPath(path = path, color = BlueprintLine, style = Stroke(width = 2.2f))
    drawCircle(
        color = BlueprintCenterline,
        radius = pitchR,
        center = Offset(cx, cy),
        style = Stroke(width = 1.2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f))
    )
    drawCircle(color = BlueprintLine.copy(alpha = 0.8f), radius = hubR, center = Offset(cx, cy), style = Stroke(width = 1.6f))
    drawCircle(color = BlueprintCanvasBg, radius = boreR, center = Offset(cx, cy))
    drawCircle(color = BlueprintLine, radius = boreR, center = Offset(cx, cy), style = Stroke(width = 2.2f))

    // Keyway slot at top of bore
    val keyW = boreR * 0.42f
    val keyH = boreR * 0.32f
    drawRect(
        color = BlueprintCanvasBg,
        topLeft = Offset(cx - keyW / 2f, cy - boreR - keyH * 0.65f),
        size = Size(keyW, keyH)
    )
    drawRect(
        color = BlueprintLine,
        topLeft = Offset(cx - keyW / 2f, cy - boreR - keyH * 0.65f),
        size = Size(keyW, keyH),
        style = Stroke(width = 1.5f)
    )
}

private fun DrawScope.drawEnclosureBox(lengthMm: Float, widthMm: Float, depthMm: Float, bosses: Int) {
    val cx = size.width / 2f
    val cy = size.height / 2f - 4.dp.toPx()
    val maxW = size.width * 0.62f
    val maxH = size.height * 0.56f
    val ratio = (lengthMm / widthMm.coerceAtLeast(1f)).coerceIn(0.8f, 2.6f)
    val boxW = if (ratio >= maxW / maxH) maxW else (maxH * ratio).coerceAtLeast(maxW * 0.42f)
    val boxH = if (ratio >= maxW / maxH) (maxW / ratio).coerceAtLeast(maxH * 0.45f) else maxH
    val wall = (min(boxW, boxH) * 0.11f * (depthMm / 35f).coerceIn(0.65f, 1.3f)).coerceIn(7.dp.toPx(), 15.dp.toPx())

    drawCenterCross(cx, cy, boxW / 2f + 14.dp.toPx(), boxH / 2f + 14.dp.toPx())

    // Outer shell
    drawRoundRect(
        color = BlueprintFill,
        topLeft = Offset(cx - boxW / 2f, cy - boxH / 2f),
        size = Size(boxW, boxH),
        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
    )
    drawRoundRect(
        color = BlueprintLine,
        topLeft = Offset(cx - boxW / 2f, cy - boxH / 2f),
        size = Size(boxW, boxH),
        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
        style = Stroke(width = 2.6f)
    )
    // Inner cavity
    drawRoundRect(
        color = BlueprintCanvasBg,
        topLeft = Offset(cx - boxW / 2f + wall, cy - boxH / 2f + wall),
        size = Size(boxW - wall * 2f, boxH - wall * 2f),
        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
    )
    drawRoundRect(
        color = BlueprintLine.copy(alpha = 0.78f),
        topLeft = Offset(cx - boxW / 2f + wall, cy - boxH / 2f + wall),
        size = Size(boxW - wall * 2f, boxH - wall * 2f),
        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
        style = Stroke(width = 1.6f)
    )

    // Ribs inside cavity
    drawLine(BlueprintGridMajor, Offset(cx - boxW / 4f, cy - boxH / 2f + wall), Offset(cx - boxW / 4f, cy + boxH / 2f - wall), 1.4f)
    drawLine(BlueprintGridMajor, Offset(cx + boxW / 4f, cy - boxH / 2f + wall), Offset(cx + boxW / 4f, cy + boxH / 2f - wall), 1.4f)

    // Bosses
    val ix = boxW / 2f - wall * 1.45f
    val iy = boxH / 2f - wall * 1.45f
    val bossPts = listOf(
        Offset(cx - ix, cy - iy),
        Offset(cx + ix, cy - iy),
        Offset(cx - ix, cy + iy),
        Offset(cx + ix, cy + iy),
        Offset(cx, cy - iy),
        Offset(cx, cy + iy),
        Offset(cx - ix, cy),
        Offset(cx + ix, cy)
    )
    val bRadius = (wall * 0.45f).coerceIn(4.dp.toPx(), 7.dp.toPx())
    bossPts.take(bosses.coerceIn(0, 8)).forEach { pt ->
        drawCircle(color = BlueprintFill, radius = bRadius, center = pt)
        drawCircle(color = BlueprintLine, radius = bRadius, center = pt, style = Stroke(width = 1.8f))
        drawCircle(color = BlueprintCanvasBg, radius = bRadius * 0.45f, center = pt)
    }
}

private fun DrawScope.drawCoolingFinBlock(lengthMm: Float, widthMm: Float, finHeightMm: Float, fins: Int) {
    val cx = size.width / 2f
    val cy = size.height / 2f - 4.dp.toPx()
    val blockW = size.width * 0.64f * (lengthMm / 160f).coerceIn(0.7f, 1.0f)
    val baseH = 16.dp.toPx()
    val finH = (size.height * 0.36f * (finHeightMm / 40f).coerceIn(0.55f, 1.15f)).coerceIn(32.dp.toPx(), 74.dp.toPx())
    val totalH = baseH + finH
    val left = cx - blockW / 2f
    val bottom = cy + totalH / 2f
    val baseTop = bottom - baseH

    drawCenterCross(cx, cy, blockW / 2f + 14.dp.toPx(), totalH / 2f + 12.dp.toPx())

    // Base slab
    drawRect(
        color = BlueprintFill,
        topLeft = Offset(left, baseTop),
        size = Size(blockW, baseH)
    )
    drawRect(
        color = BlueprintLine,
        topLeft = Offset(left, baseTop),
        size = Size(blockW, baseH),
        style = Stroke(width = 2.4f)
    )

    // Fins array
    val count = fins.coerceIn(3, 12)
    val slot = blockW / (count * 1.65f - 0.65f)
    val finW = slot.coerceAtLeast(4.dp.toPx())
    val gap = if (count > 1) (blockW - finW * count) / (count - 1) else 0f
    for (i in 0 until count) {
        val x = left + i * (finW + gap)
        drawRect(
            color = BlueprintFill,
            topLeft = Offset(x, baseTop - finH),
            size = Size(finW, finH)
        )
        drawRect(
            color = BlueprintLine,
            topLeft = Offset(x, baseTop - finH),
            size = Size(finW, finH),
            style = Stroke(width = 1.9f)
        )
    }

    // Reference width note tick
    val noteWidth = widthMm.roundToInt()
    if (noteWidth > 0) {
        drawLine(
            color = BlueprintGridMajor,
            start = Offset(left, bottom + 6.dp.toPx()),
            end = Offset(left + blockW, bottom + 6.dp.toPx()),
            strokeWidth = 1f
        )
    }
}

private fun DrawScope.drawDimensionBars(profile: PartProfile, lengthMm: Float, widthMm: Float) {
    val lineY = size.height - 24.dp.toPx()
    val startX = size.width * 0.20f
    val endX = size.width * 0.80f

    // Horizontal L dimension indicator line
    drawLine(BlueprintDimLine, Offset(startX, lineY), Offset(endX, lineY), strokeWidth = 1.4f)
    drawLine(BlueprintDimLine, Offset(startX, lineY - 5.dp.toPx()), Offset(startX, lineY + 5.dp.toPx()), strokeWidth = 1.4f)
    drawLine(BlueprintDimLine, Offset(endX, lineY - 5.dp.toPx()), Offset(endX, lineY + 5.dp.toPx()), strokeWidth = 1.4f)

    // Vertical W / Ø indicator line on left
    val dimX = 24.dp.toPx()
    val topY = size.height * 0.22f
    val botY = size.height * 0.72f
    drawLine(BlueprintDimLine, Offset(dimX, topY), Offset(dimX, botY), strokeWidth = 1.4f)
    drawLine(BlueprintDimLine, Offset(dimX - 5.dp.toPx(), topY), Offset(dimX + 5.dp.toPx(), topY), strokeWidth = 1.4f)
    drawLine(BlueprintDimLine, Offset(dimX - 5.dp.toPx(), botY), Offset(dimX + 5.dp.toPx(), botY), strokeWidth = 1.4f)

    // Subtle ticks proportional to value
    val pulseDotX = (startX + endX) / 2f
    if (profile != PartProfile.SPUR_GEAR && lengthMm > 0f && widthMm > 0f) {
        drawCircle(BlueprintDimLine, radius = 2.dp.toPx(), center = Offset(pulseDotX, lineY))
    }
}
