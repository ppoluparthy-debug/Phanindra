package com.example.ui

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DfmSeverity
import com.example.data.EngineeringData
import com.example.data.ManufacturingData
import com.example.data.PartMetrics
import com.example.data.PartProfile
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PartDesignPane(
    editingProjectId: String?,
    selectedVehicle: String,
    selectedPart: String,
    title: String,
    material: String,
    dimensions: String,
    lengthMm: Float,
    widthMm: Float,
    heightMm: Float,
    featureCount: Int,
    partProfileName: String,
    manufacturingProcess: String,
    toleranceGrade: String,
    surfaceFinish: String,
    batchQty: Int,
    notes: String,
    metrics: PartMetrics,
    isSaving: Boolean,
    onSelectVehicle: (String) -> Unit,
    onSelectPart: (String) -> Unit,
    onTitleChange: (String) -> Unit,
    onMaterialChange: (String) -> Unit,
    onDimensionsChange: (String) -> Unit,
    onParametricChange: (lengthMm: Float, widthMm: Float, heightMm: Float) -> Unit,
    onProfileChange: (String) -> Unit,
    onFeatureCountChange: (Int) -> Unit,
    onProcessChange: (String) -> Unit,
    onToleranceChange: (String) -> Unit,
    onFinishChange: (String) -> Unit,
    onBatchQtyChange: (Int) -> Unit,
    onInsertSpecSheet: () -> Unit,
    onNotesChange: (String) -> Unit,
    onNewConcept: () -> Unit,
    onSaveProject: () -> Unit,
    modifier: Modifier = Modifier
) {
    val parts = EngineeringData.partsFor(selectedVehicle)
    val profile = PartProfile.fromName(partProfileName)
    val selectedMaterialSpec = ManufacturingData.materialFor(material)
    val selectedProcessSpec = ManufacturingData.processFor(manufacturingProcess)
    val selectedToleranceSpec = ManufacturingData.toleranceFor(toleranceGrade)
    var showDfmDetails by remember { mutableStateOf(true) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Part design & DFM studio",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (editingProjectId != null) "Editing saved cloud project"
                    else "Sketch parameters, pick manufacturing specs & review DFM checks",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (editingProjectId != null) {
                OutlinedButton(
                    onClick = onNewConcept,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.testTag("new_concept_button")
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.action_new_concept))
                }
            }
        }

        // Live Interactive Blueprint Sketch
        PartBlueprintCard(
            profile = profile,
            partName = title,
            lengthMm = lengthMm,
            widthMm = widthMm,
            heightMm = heightMm,
            featureCount = featureCount,
            materialName = material,
            processName = manufacturingProcess,
            toleranceLabel = toleranceGrade,
            metrics = metrics
        )

        // Part Profile Selector
        SectionLabel("PART GEOMETRY PROFILE")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PartProfile.entries.forEach { p ->
                FilterChip(
                    selected = p == profile,
                    onClick = { onProfileChange(p.displayName) },
                    label = { Text(p.displayName) },
                    modifier = Modifier.testTag("profile_chip_${p.name.lowercase()}")
                )
            }
        }

        // Parametric Sliders Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Parametric dimensions",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                DimensionSliderRow(
                    label = "Length (mm)",
                    value = lengthMm,
                    range = 20f..360f,
                    onValueChange = { onParametricChange(it, widthMm, heightMm) }
                )
                DimensionSliderRow(
                    label = profile.widthLabel,
                    value = widthMm,
                    range = 16f..220f,
                    onValueChange = { onParametricChange(lengthMm, it, heightMm) }
                )
                DimensionSliderRow(
                    label = profile.heightLabel,
                    value = heightMm,
                    range = 2f..80f,
                    onValueChange = { onParametricChange(lengthMm, widthMm, it) }
                )

                // Feature count stepper
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = profile.featureLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Updates CAD sketch & cost factor",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onFeatureCountChange(featureCount - 1) },
                            enabled = featureCount > profile.minFeatures,
                            modifier = Modifier.testTag("feature_minus_button")
                        ) {
                            Icon(Icons.Outlined.Remove, contentDescription = "Decrease ${profile.featureLabel}")
                        }
                        Text(
                            text = "$featureCount",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        IconButton(
                            onClick = { onFeatureCountChange(featureCount + 1) },
                            enabled = featureCount < profile.maxFeatures,
                            modifier = Modifier.testTag("feature_plus_button")
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = "Increase ${profile.featureLabel}")
                        }
                    }
                }
            }
        }

        // Vehicle & Component Chips
        SectionLabel("VEHICLE & TARGET SYSTEM")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EngineeringData.vehicles.forEach { vehicle ->
                FilterChip(
                    selected = vehicle.name == selectedVehicle,
                    onClick = { onSelectVehicle(vehicle.name) },
                    label = { Text(vehicle.name) }
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            parts.forEach { part ->
                FilterChip(
                    selected = part == selectedPart,
                    onClick = { onSelectPart(part) },
                    label = { Text(part) }
                )
            }
        }

        // Identity Fields
        OutlinedTextField(
            value = title,
            onValueChange = onTitleChange,
            label = { Text("Project / part name") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("design_title_input")
        )

        OutlinedTextField(
            value = dimensions,
            onValueChange = onDimensionsChange,
            label = { Text("Key dimensions (mm / units)") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("design_dimensions_input")
        )

        // Material Library Picker
        SectionLabel("MATERIAL LIBRARY")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ManufacturingData.materials.forEach { mat ->
                FilterChip(
                    selected = material == mat.name,
                    onClick = { onMaterialChange(mat.name) },
                    label = { Text(mat.name) }
                )
            }
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Text(
                text = "Density: ${selectedMaterialSpec.densityGPerCm3} g/cm³ • Tensile: ${selectedMaterialSpec.tensileMpa} MPa • Best for: ${selectedMaterialSpec.bestFor}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }
        OutlinedTextField(
            value = material,
            onValueChange = onMaterialChange,
            label = { Text("Custom / specified material grade") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("design_material_input")
        )

        // Manufacturing Process, Tolerance, Surface Finish & Batch
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Manufacturing specifications",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                SectionLabel("PROCESS")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ManufacturingData.processes.forEach { proc ->
                        FilterChip(
                            selected = proc.name == manufacturingProcess,
                            onClick = { onProcessChange(proc.name) },
                            label = { Text(proc.name) }
                        )
                    }
                }
                Text(
                    text = "${selectedProcessSpec.summary} Typical: ${selectedProcessSpec.typicalToleranceLabel}, ${selectedProcessSpec.surfaceFinishRa}, Tooling: ${selectedProcessSpec.toolingLevel}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                SectionLabel("TOLERANCE GRADE")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ManufacturingData.toleranceGrades.forEach { tol ->
                        FilterChip(
                            selected = tol.label == toleranceGrade,
                            onClick = { onToleranceChange(tol.label) },
                            label = { Text(tol.label) }
                        )
                    }
                }
                Text(
                    text = selectedToleranceSpec.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                SectionLabel("SURFACE FINISH")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ManufacturingData.surfaceFinishes.forEach { finish ->
                        FilterChip(
                            selected = finish == surfaceFinish,
                            onClick = { onFinishChange(finish) },
                            label = { Text(finish) }
                        )
                    }
                }

                SectionLabel("PRODUCTION BATCH QUANTITY")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ManufacturingData.batchPresets.forEach { qty ->
                        FilterChip(
                            selected = batchQty == qty,
                            onClick = { onBatchQtyChange(qty) },
                            label = { Text("$qty pcs") }
                        )
                    }
                }
            }
        }

        // Real-time Mass, Cost Estimate & DFM Checks Card
        val massText = if (metrics.massKg >= 1f) {
            String.format(Locale.US, "%.2f kg", metrics.massKg)
        } else {
            String.format(Locale.US, "%.0f g", metrics.massKg * 1000f)
        }
        val warnCount = metrics.checks.count { it.severity == DfmSeverity.WARN }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = if (warnCount > 0) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.42f),
            border = BorderStroke(
                1.dp,
                if (warnCount > 0) MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)
                else MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f)
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDfmDetails = !showDfmDetails },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Manufacturability (DFM) & estimate",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (warnCount > 0) "$warnCount warning(s) to review before tooling"
                            else "All core DFM checks look aligned",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (warnCount > 0) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.tertiary
                    ) {
                        Text(
                            text = if (warnCount > 0) "REVIEW" else "READY",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (warnCount > 0) MaterialTheme.colorScheme.onSecondary
                            else MaterialTheme.colorScheme.onTertiary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // 4 Live Readout Tiles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EstimateTile("Est. mass", massText, Modifier.weight(1f))
                    EstimateTile("Volume", String.format(Locale.US, "%.0f cm³", metrics.volumeCm3), Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EstimateTile(
                        "Est. unit",
                        String.format(Locale.US, "$%.2f", metrics.estUnitCostUsd),
                        Modifier.weight(1f)
                    )
                    EstimateTile(
                        "Batch ($batchQty)",
                        String.format(Locale.US, "$%.0f", metrics.estBatchCostUsd),
                        Modifier.weight(1f)
                    )
                }

                AnimatedVisibility(visible = showDfmDetails) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        metrics.checks.forEach { check ->
                            val (icon, tint) = when (check.severity) {
                                DfmSeverity.PASS -> Icons.Outlined.CheckCircle to MaterialTheme.colorScheme.tertiary
                                DfmSeverity.WARN -> Icons.Outlined.WarningAmber to MaterialTheme.colorScheme.secondary
                                DfmSeverity.TIP -> Icons.Outlined.Lightbulb to MaterialTheme.colorScheme.primary
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(tint.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = check.severity.name,
                                        tint = tint,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = check.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = check.detail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                Text(
                    text = "Educational concept estimate only — confirm loads, materials & quotes with a qualified engineer or supplier.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedButton(
                    onClick = onInsertSpecSheet,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("insert_spec_sheet_button")
                ) {
                    Icon(Icons.Outlined.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Insert manufacturing spec sheet into notes")
                }
            }
        }

        // Design & Review Notes
        OutlinedTextField(
            value = notes,
            onValueChange = onNotesChange,
            label = { Text("Design requirements, tolerances, calculations & review notes") },
            minLines = 5,
            maxLines = 14,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("design_notes_input")
        )

        Button(
            onClick = onSaveProject,
            enabled = !isSaving,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("save_project_button")
        ) {
            if (isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text("Saving to cloud…")
            } else {
                Icon(Icons.Outlined.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (editingProjectId == null) stringResource(R.string.action_save_project)
                    else stringResource(R.string.action_update_project)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun DimensionSliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${value.roundToInt()} mm",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = { onValueChange(it.roundToInt().toFloat()) },
            valueRange = range
        )
    }
}

@Composable
private fun EstimateTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
