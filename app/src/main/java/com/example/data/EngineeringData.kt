package com.example.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.ElectricCar
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.TwoWheeler
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.AviationIndigo
import com.example.ui.theme.CarSteel
import com.example.ui.theme.EvCyan
import com.example.ui.theme.MotorcycleCopper
import com.example.ui.theme.OtherSlate

data class VehicleSpec(
    val name: String,
    val parts: List<String>,
    val icon: ImageVector,
    val accent: Color,
    val safetyNote: String
)

data class LearningModule(
    val id: String,
    val order: Int,
    val title: String,
    val summary: String,
    val keyTopics: List<String>
)

object EngineeringData {
    const val DEFAULT_VEHICLE = "Motorcycle"
    const val DEFAULT_PART = "Engine"

    val vehicles: List<VehicleSpec> = listOf(
        VehicleSpec(
            name = "Motorcycle",
            parts = listOf("Engine", "Clutch", "Transmission", "Brakes", "Suspension", "Electrical system", "Frame"),
            icon = Icons.Outlined.TwoWheeler,
            accent = MotorcycleCopper,
            safetyNote = "Stabilize the motorcycle securely on a paddock stand or lift before inspecting wheels, drivetrain, or suspension."
        ),
        VehicleSpec(
            name = "Car",
            parts = listOf("Engine", "Gearbox", "Brakes", "Steering", "Suspension", "Cooling system", "Electrical system"),
            icon = Icons.Outlined.DirectionsCar,
            accent = CarSteel,
            safetyNote = "Always support raised vehicles on rated axle stands — never rely solely on a hydraulic jack."
        ),
        VehicleSpec(
            name = "Aeroplane",
            parts = listOf("Piston/Turbine engine", "Landing gear", "Flight controls", "Hydraulics", "Electrical system", "Airframe"),
            icon = Icons.Outlined.Flight,
            accent = AviationIndigo,
            safetyNote = "Aircraft systems require specialist aviation training, calibrated tooling, and certified sign-off authority."
        ),
        VehicleSpec(
            name = "Electric vehicle",
            parts = listOf("Battery pack", "Motor", "Inverter", "Cooling system", "Brakes", "Power electronics"),
            icon = Icons.Outlined.ElectricCar,
            accent = EvCyan,
            safetyNote = "High-voltage EV systems require lockout/tagout isolation, insulated PPE, and high-voltage authorization."
        ),
        VehicleSpec(
            name = "Other vehicle",
            parts = listOf("Engine / motor", "Transmission", "Brakes", "Suspension", "Electrical system", "Body / frame"),
            icon = Icons.Outlined.Build,
            accent = OtherSlate,
            safetyNote = "Consult the manufacturer service documentation and instructor-approved procedures before physical work."
        )
    )

    val vehicleNames: List<String> = vehicles.map { it.name }

    fun specFor(vehicleName: String): VehicleSpec =
        vehicles.firstOrNull { it.name == vehicleName } ?: vehicles.first()

    fun partsFor(vehicleName: String): List<String> = specFor(vehicleName).parts

    val lessons: List<LearningModule> = listOf(
        LearningModule(
            id = "workshop_safety",
            order = 1,
            title = "Workshop safety",
            summary = "Identify hazards, use PPE, isolate power sources, and follow instructor-approved procedures.",
            keyTopics = listOf("PPE selection", "Lockout / tagout", "Fluid & spill control", "Emergency shutoffs")
        ),
        LearningModule(
            id = "motor_fundamentals",
            order = 2,
            title = "Motor fundamentals",
            summary = "Study torque, speed, power, cooling, lubrication, and common motor components.",
            keyTopics = listOf("Torque vs power curves", "Thermal management", "Bearing & lubrication basics", "Efficiency losses")
        ),
        LearningModule(
            id = "inspection_workflow",
            order = 3,
            title = "Inspection workflow",
            summary = "Learn visual inspection, symptom recording, measurement, and fault-report writing.",
            keyTopics = listOf("Visual checks", "Symptom logging", "Calipers & gauges", "Clear fault reporting")
        ),
        LearningModule(
            id = "vehicle_systems",
            order = 4,
            title = "Vehicle systems",
            summary = "Understand how the engine/motor, transmission, brakes, steering, and electrical systems interact.",
            keyTopics = listOf("Power flow paths", "Braking & load transfer", "Harness & sensor links", "System trade-offs")
        ),
        LearningModule(
            id = "part_design_process",
            order = 5,
            title = "Part design process",
            summary = "Define requirements, measure interfaces, sketch concepts, check clearances, and review loads.",
            keyTopics = listOf("Interface datums", "Material candidates", "Clearance envelopes", "Load-path review")
        ),
        LearningModule(
            id = "quality_checks",
            order = 6,
            title = "Quality checks",
            summary = "Record tolerances, inspect workmanship, document test results, and obtain instructor sign-off.",
            keyTopics = listOf("Tolerance bands", "Torque witness marks", "Test-sheet logging", "Instructor sign-off")
        )
    )

    val repairTasks: List<String> = listOf(
        "Read the work order and identify the vehicle system.",
        "Review the relevant service manual and safety precautions.",
        "Inspect the component and record symptoms.",
        "List tools, PPE, and replacement parts required.",
        "Record measurements and compare with approved specifications.",
        "Document the proposed repair for instructor review.",
        "Complete the supervised practical check and record results."
    )

    val workflowSteps: List<String> = listOf(
        "1. Select a vehicle",
        "2. Explore a component",
        "3. Create a repair record",
        "4. Develop a part concept",
        "5. Save & review with instructor"
    )
}
