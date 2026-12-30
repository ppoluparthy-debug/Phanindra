package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Architecture
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.EngineeringData

@Composable
fun VehicleLabPane(
    selectedVehicle: String,
    selectedPart: String,
    completedMfgChecks: Set<String>,
    onSelectVehicle: (String) -> Unit,
    onSelectPart: (String) -> Unit,
    onToggleMfgCheck: (String) -> Unit,
    onUseProcessInDesign: (String) -> Unit,
    onStartRepair: () -> Unit,
    onStartDesign: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spec = EngineeringData.specFor(selectedVehicle)
    var labMode by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "Vehicle systems explorer",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Select a vehicle type and component to review structured engineering study notes.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Vehicle Selector
        Text(
            text = "VEHICLE TYPE",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EngineeringData.vehicles.forEach { vehicle ->
                val isSelected = vehicle.name == selectedVehicle
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectVehicle(vehicle.name) },
                    label = { Text(vehicle.name) },
                    leadingIcon = {
                        Icon(
                            imageVector = vehicle.icon,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = vehicle.accent.copy(alpha = 0.2f),
                        selectedLabelColor = MaterialTheme.colorScheme.onSurface,
                        selectedLeadingIconColor = vehicle.accent
                    ),
                    modifier = Modifier.testTag("vehicle_chip_${vehicle.name}")
                )
            }
        }

        // System / Part Selector
        Text(
            text = "SYSTEM / PART",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            spec.parts.forEach { part ->
                FilterChip(
                    selected = part == selectedPart,
                    onClick = { onSelectPart(part) },
                    label = { Text(part) },
                    modifier = Modifier.testTag("part_chip_$part")
                )
            }
        }

        // Mode Switcher: System Study vs Manufacturing Line
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier.fillMaxWidth()
        ) {
            SegmentedButton(
                selected = labMode == 0,
                onClick = { labMode = 0 },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                modifier = Modifier.testTag("lab_mode_study")
            ) {
                Text("System Study")
            }
            SegmentedButton(
                selected = labMode == 1,
                onClick = { labMode = 1 },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                modifier = Modifier.testTag("lab_mode_manufacturing")
            ) {
                Text("Manufacturing Line")
            }
        }

        if (labMode == 1) {
            ManufacturingPipelineSection(
                vehicleName = spec.name,
                selectedPart = selectedPart,
                accent = spec.accent,
                completedChecks = completedMfgChecks,
                onToggleCheck = onToggleMfgCheck,
                onUseProcessInDesign = onUseProcessInDesign
            )
            Spacer(modifier = Modifier.height(24.dp))
            return@Column
        }

        // Blueprint Technical Study Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(spec.accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = spec.icon,
                            contentDescription = null,
                            tint = spec.accent,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "VEHICLE: ${spec.name.uppercase()}",
                            style = MaterialTheme.typography.labelMedium,
                            color = spec.accent
                        )
                        Text(
                            text = selectedPart,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                StudyBullet(
                    heading = "Purpose",
                    detail = "Identify what this system does in the complete ${spec.name.lowercase()}."
                )
                StudyBullet(
                    heading = "Interfaces",
                    detail = "Note the parts, fasteners, wiring, fluids, or structures connected to $selectedPart."
                )
                StudyBullet(
                    heading = "Engineering topics",
                    detail = "Function, loads, materials, tolerances, heat, vibration, and common failure modes."
                )
                StudyBullet(
                    heading = "Practical activity",
                    detail = "Inspect a training model, label sub-components, and record measurements or observations."
                )
            }
        }

        // Safety Notice tailored to vehicle type
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Outlined.WarningAmber,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(20.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Safety & authorization",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = spec.safetyNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        // Action CTAs straight into workflow
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onStartRepair,
                modifier = Modifier.weight(1f).height(50.dp).testTag("lab_start_repair_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Outlined.Checklist, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Repair Check")
            }
            Button(
                onClick = onStartDesign,
                modifier = Modifier.weight(1f).height(50.dp).testTag("lab_start_design_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Outlined.Architecture, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Design Concept")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun StudyBullet(heading: String, detail: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = heading.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = detail,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
