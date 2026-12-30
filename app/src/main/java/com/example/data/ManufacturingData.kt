package com.example.data

import kotlin.math.PI
import kotlin.math.max
import kotlin.math.roundToInt

enum class PartProfile(
    val displayName: String,
    val volumeFactor: Float,
    val featureLabel: String,
    val minFeatures: Int,
    val maxFeatures: Int,
    val defaultFeatures: Int,
    val widthLabel: String,
    val heightLabel: String
) {
    BRACKET_PLATE(
        displayName = "Bracket / Plate",
        volumeFactor = 0.78f,
        featureLabel = "Mounting holes",
        minFeatures = 0,
        maxFeatures = 8,
        defaultFeatures = 4,
        widthLabel = "Width (mm)",
        heightLabel = "Thickness (mm)"
    ),
    FLANGED_BUSHING(
        displayName = "Flanged Bushing",
        volumeFactor = 0.56f,
        featureLabel = "Bolt holes",
        minFeatures = 0,
        maxFeatures = 8,
        defaultFeatures = 4,
        widthLabel = "Outer Ø (mm)",
        heightLabel = "Bore Ø (mm)"
    ),
    DRIVE_SHAFT(
        displayName = "Drive Shaft",
        volumeFactor = 0.72f,
        featureLabel = "Keyway / grooves",
        minFeatures = 1,
        maxFeatures = 6,
        defaultFeatures = 2,
        widthLabel = "Shaft Ø (mm)",
        heightLabel = "Step Ø (mm)"
    ),
    SPUR_GEAR(
        displayName = "Spur Gear",
        volumeFactor = 0.64f,
        featureLabel = "Tooth count",
        minFeatures = 8,
        maxFeatures = 24,
        defaultFeatures = 14,
        widthLabel = "Pitch Ø (mm)",
        heightLabel = "Face width (mm)"
    ),
    ENCLOSURE_BOX(
        displayName = "Enclosure Box",
        volumeFactor = 0.34f,
        featureLabel = "Corner bosses",
        minFeatures = 0,
        maxFeatures = 8,
        defaultFeatures = 4,
        widthLabel = "Width (mm)",
        heightLabel = "Depth (mm)"
    ),
    COOLING_FIN(
        displayName = "Cooling Fin Block",
        volumeFactor = 0.52f,
        featureLabel = "Cooling fins",
        minFeatures = 3,
        maxFeatures = 12,
        defaultFeatures = 7,
        widthLabel = "Width (mm)",
        heightLabel = "Fin height (mm)"
    );

    companion object {
        fun fromName(name: String): PartProfile =
            entries.firstOrNull { it.displayName == name } ?: BRACKET_PLATE
    }
}

data class EngineeringMaterialSpec(
    val name: String,
    val densityGPerCm3: Float,
    val tensileMpa: Int,
    val costPerKgUsd: Float,
    val category: String,
    val bestFor: String
)

data class ManufacturingProcessSpec(
    val name: String,
    val typicalToleranceMm: Float,
    val typicalToleranceLabel: String,
    val surfaceFinishRa: String,
    val toolingLevel: String,
    val idealBatchRange: String,
    val setupCostUsd: Float,
    val unitMultiplier: Float,
    val summary: String,
    val incompatibleCategories: Set<String> = emptySet(),
    val minWallMm: Float = 1.5f
)

data class ToleranceGradeSpec(
    val label: String,
    val plusMinusMm: Float,
    val description: String
)

data class DfmCheck(
    val title: String,
    val detail: String,
    val severity: DfmSeverity
)

enum class DfmSeverity { PASS, WARN, TIP }

data class PartMetrics(
    val volumeCm3: Float,
    val massKg: Float,
    val estUnitCostUsd: Float,
    val estBatchCostUsd: Float,
    val checks: List<DfmCheck>
)

data class ManufacturingStage(
    val order: Int,
    val title: String,
    val equipment: String,
    val targetTolerance: String,
    val inspectionFocus: String,
    val qualityChecks: List<String>
)

object ManufacturingData {
    const val DEFAULT_PROCESS = "CNC Milling"
    const val DEFAULT_TOLERANCE = "IT8 (±0.05 mm)"
    const val DEFAULT_FINISH = "Anodized"
    const val DEFAULT_PROFILE = "Bracket / Plate"

    val materials: List<EngineeringMaterialSpec> = listOf(
        EngineeringMaterialSpec(
            name = "Aluminum 6061-T6",
            densityGPerCm3 = 2.70f,
            tensileMpa = 310,
            costPerKgUsd = 6.5f,
            category = "Aluminum",
            bestFor = "Brackets, housings, chassis mounts, heat sinks"
        ),
        EngineeringMaterialSpec(
            name = "Aluminum 7075-T6",
            densityGPerCm3 = 2.81f,
            tensileMpa = 572,
            costPerKgUsd = 14.0f,
            category = "Aluminum",
            bestFor = "High-stress suspension, aerospace ribs, levers"
        ),
        EngineeringMaterialSpec(
            name = "Mild Steel 1018",
            densityGPerCm3 = 7.87f,
            tensileMpa = 440,
            costPerKgUsd = 3.2f,
            category = "Steel",
            bestFor = "Welded frames, jigs, general brackets"
        ),
        EngineeringMaterialSpec(
            name = "Chromoly Steel 4130",
            densityGPerCm3 = 7.85f,
            tensileMpa = 670,
            costPerKgUsd = 7.8f,
            category = "Steel",
            bestFor = "Roll cages, tubular frames, shafts, gears"
        ),
        EngineeringMaterialSpec(
            name = "Stainless Steel 304",
            densityGPerCm3 = 8.00f,
            tensileMpa = 515,
            costPerKgUsd = 9.5f,
            category = "Steel",
            bestFor = "Exhaust hardware, fasteners, corrosion-prone areas"
        ),
        EngineeringMaterialSpec(
            name = "Cast Iron (Gray)",
            densityGPerCm3 = 7.20f,
            tensileMpa = 250,
            costPerKgUsd = 2.8f,
            category = "Iron",
            bestFor = "Brake rotors, engine blocks, vibration-damped bases"
        ),
        EngineeringMaterialSpec(
            name = "Titanium Ti-6Al-4V",
            densityGPerCm3 = 4.43f,
            tensileMpa = 950,
            costPerKgUsd = 48.0f,
            category = "Titanium",
            bestFor = "Aircraft fasteners, connecting rods, lightweight hubs"
        ),
        EngineeringMaterialSpec(
            name = "Carbon Fiber Composite",
            densityGPerCm3 = 1.60f,
            tensileMpa = 700,
            costPerKgUsd = 55.0f,
            category = "Composite",
            bestFor = "Aero panels, fairings, monocoque tubs"
        ),
        EngineeringMaterialSpec(
            name = "ABS / Engineering Polymer",
            densityGPerCm3 = 1.07f,
            tensileMpa = 45,
            costPerKgUsd = 4.5f,
            category = "Polymer",
            bestFor = "Shrouds, ducting, switch housings, prototypes"
        )
    )

    val processes: List<ManufacturingProcessSpec> = listOf(
        ManufacturingProcessSpec(
            name = "CNC Milling",
            typicalToleranceMm = 0.05f,
            typicalToleranceLabel = "±0.05 mm",
            surfaceFinishRa = "Ra 0.8–3.2 µm",
            toolingLevel = "Low (fixtures)",
            idealBatchRange = "1–250 pcs",
            setupCostUsd = 95f,
            unitMultiplier = 3.2f,
            summary = "Subtractive 3/5-axis machining for accurate prismatic parts, pockets, and mounting surfaces.",
            incompatibleCategories = setOf("Composite"),
            minWallMm = 2.0f
        ),
        ManufacturingProcessSpec(
            name = "CNC Turning",
            typicalToleranceMm = 0.03f,
            typicalToleranceLabel = "±0.03 mm",
            surfaceFinishRa = "Ra 0.4–1.6 µm",
            toolingLevel = "Low (inserts)",
            idealBatchRange = "1–500 pcs",
            setupCostUsd = 70f,
            unitMultiplier = 2.4f,
            summary = "High-concentricity lathe machining for shafts, bushings, spacers, pulleys, and threaded bosses.",
            incompatibleCategories = setOf("Composite"),
            minWallMm = 1.5f
        ),
        ManufacturingProcessSpec(
            name = "Die Casting",
            typicalToleranceMm = 0.15f,
            typicalToleranceLabel = "±0.15 mm",
            surfaceFinishRa = "Ra 1.6–6.3 µm",
            toolingLevel = "Very High (steel mold)",
            idealBatchRange = "500+ pcs",
            setupCostUsd = 1800f,
            unitMultiplier = 1.3f,
            summary = "High-volume molten metal forming for engine cases, inverter housings, and complex ribbed shells.",
            incompatibleCategories = setOf("Steel", "Titanium", "Composite", "Polymer"),
            minWallMm = 2.5f
        ),
        ManufacturingProcessSpec(
            name = "Sheet Metal & Welding",
            typicalToleranceMm = 0.25f,
            typicalToleranceLabel = "±0.25 mm",
            surfaceFinishRa = "Ra 1.6–3.2 µm",
            toolingLevel = "Medium (laser/brake)",
            idealBatchRange = "10–1,000 pcs",
            setupCostUsd = 120f,
            unitMultiplier = 1.7f,
            summary = "Laser-cut plates, press-brake bends, and TIG/MIG welding for frames, brackets, and battery trays.",
            incompatibleCategories = setOf("Iron", "Composite", "Polymer"),
            minWallMm = 1.2f
        ),
        ManufacturingProcessSpec(
            name = "Forging",
            typicalToleranceMm = 0.30f,
            typicalToleranceLabel = "±0.30 mm",
            surfaceFinishRa = "Ra 6.3–12.5 µm",
            toolingLevel = "High (forging dies)",
            idealBatchRange = "250+ pcs",
            setupCostUsd = 1400f,
            unitMultiplier = 1.9f,
            summary = "Aligned grain structure for peak fatigue strength in crankshafts, gears, con-rods, and hubs.",
            incompatibleCategories = setOf("Iron", "Composite", "Polymer"),
            minWallMm = 4.0f
        ),
        ManufacturingProcessSpec(
            name = "Injection Molding",
            typicalToleranceMm = 0.12f,
            typicalToleranceLabel = "±0.12 mm",
            surfaceFinishRa = "Ra 0.4–1.6 µm",
            toolingLevel = "Very High (cavity tool)",
            idealBatchRange = "1,000+ pcs",
            setupCostUsd = 2200f,
            unitMultiplier = 0.9f,
            summary = "Ultra-repeatable mass production for plastic trims, connectors, reservoirs, and shrouds.",
            incompatibleCategories = setOf("Aluminum", "Steel", "Iron", "Titanium", "Composite"),
            minWallMm = 1.5f
        ),
        ManufacturingProcessSpec(
            name = "3D Printing (AM)",
            typicalToleranceMm = 0.20f,
            typicalToleranceLabel = "±0.20 mm",
            surfaceFinishRa = "Ra 3.2–12.5 µm",
            toolingLevel = "None",
            idealBatchRange = "1–25 pcs",
            setupCostUsd = 18f,
            unitMultiplier = 4.0f,
            summary = "Rapid prototyping for fit checks, air ducts, jigs, and topology-optimized lightweight concepts.",
            incompatibleCategories = setOf("Iron"),
            minWallMm = 1.6f
        ),
        ManufacturingProcessSpec(
            name = "Composite Layup",
            typicalToleranceMm = 0.30f,
            typicalToleranceLabel = "±0.30 mm",
            surfaceFinishRa = "Ra 0.8–3.2 µm",
            toolingLevel = "Medium (mold)",
            idealBatchRange = "1–100 pcs",
            setupCostUsd = 320f,
            unitMultiplier = 4.8f,
            summary = "Autoclave or vacuum-infused fiber layup for ultra-lightweight aero fairings and structural panels.",
            incompatibleCategories = setOf("Aluminum", "Steel", "Iron", "Titanium", "Polymer"),
            minWallMm = 1.8f
        )
    )

    val toleranceGrades: List<ToleranceGradeSpec> = listOf(
        ToleranceGradeSpec("IT6 (±0.02 mm)", 0.02f, "Precision bearing fits, shafts & mating bores"),
        ToleranceGradeSpec("IT8 (±0.05 mm)", 0.05f, "Standard CNC functional interfaces & housings"),
        ToleranceGradeSpec("IT10 (±0.12 mm)", 0.12f, "General brackets, covers & cast features"),
        ToleranceGradeSpec("IT12 (±0.30 mm)", 0.30f, "Welded structures, rough blanks & clearances")
    )

    val surfaceFinishes: List<String> = listOf(
        "As-manufactured",
        "Anodized",
        "Powder Coated",
        "Bead Blasted",
        "Ground & Polished",
        "Heat Treated / Black Oxide"
    )

    val batchPresets: List<Int> = listOf(1, 10, 50, 250, 1000)

    fun materialFor(name: String): EngineeringMaterialSpec =
        materials.firstOrNull { name.contains(it.name.substringBefore(" "), ignoreCase = true) }
            ?: materials.firstOrNull { it.name.equals(name, ignoreCase = true) }
            ?: materials.first()

    fun processFor(name: String): ManufacturingProcessSpec =
        processes.firstOrNull { it.name == name } ?: processes.first()

    fun toleranceFor(label: String): ToleranceGradeSpec =
        toleranceGrades.firstOrNull { it.label == label } ?: toleranceGrades[1]

    fun formatDimensions(lengthMm: Float, widthMm: Float, heightMm: Float): String {
        return "${lengthMm.roundToInt()} × ${widthMm.roundToInt()} × ${heightMm.roundToInt()} mm"
    }

    fun parseDimensions(dimensions: String): Triple<Float, Float, Float> {
        val nums = Regex("""\d+(?:\.\d+)?""").findAll(dimensions)
            .mapNotNull { it.value.toFloatOrNull() }
            .toList()
        return if (nums.size >= 3) {
            Triple(
                nums[0].coerceIn(20f, 500f),
                nums[1].coerceIn(10f, 350f),
                nums[2].coerceIn(2f, 150f)
            )
        } else {
            Triple(120f, 64f, 14f)
        }
    }

    fun calculatePartMetrics(
        profileName: String,
        lengthMm: Float,
        widthMm: Float,
        heightMm: Float,
        featureCount: Int,
        materialName: String,
        processName: String,
        toleranceLabel: String,
        batchQuantity: Int
    ): PartMetrics {
        val profile = PartProfile.fromName(profileName)
        val mat = materialFor(materialName)
        val proc = processFor(processName)
        val tol = toleranceFor(toleranceLabel)
        val qty = max(1, batchQuantity)

        val boundingCm3 = when (profile) {
            PartProfile.FLANGED_BUSHING, PartProfile.DRIVE_SHAFT, PartProfile.SPUR_GEAR -> {
                val rCm = (widthMm / 2f) / 10f
                val hCm = lengthMm / 10f
                (PI.toFloat() * rCm * rCm * hCm) * profile.volumeFactor
            }
            else -> {
                ((lengthMm / 10f) * (widthMm / 10f) * (heightMm / 10f)) * profile.volumeFactor
            }
        }
        val volumeCm3 = boundingCm3.coerceAtLeast(1.0f)
        val massKg = (volumeCm3 * mat.densityGPerCm3) / 1000f

        val tolFactor = when {
            tol.plusMinusMm <= 0.025f -> 1.55f
            tol.plusMinusMm <= 0.06f -> 1.15f
            tol.plusMinusMm <= 0.15f -> 1.0f
            else -> 0.88f
        }
        val featureFactor = 1f + (featureCount.coerceAtMost(24) * 0.02f)
        val rawMaterialCost = massKg * mat.costPerKgUsd * 1.35f // waste/allowance
        val amortizedSetup = proc.setupCostUsd / qty.toFloat()
        val unitCost = (rawMaterialCost * proc.unitMultiplier * tolFactor * featureFactor) +
            amortizedSetup + (3.5f * proc.unitMultiplier)

        val checks = buildList {
            // Material x Process compatibility
            if (mat.category in proc.incompatibleCategories) {
                add(
                    DfmCheck(
                        title = "Process / material mismatch",
                        detail = "${proc.name} is normally not used with ${mat.category}. Consider an alternative process.",
                        severity = DfmSeverity.WARN
                    )
                )
            } else {
                add(
                    DfmCheck(
                        title = "Material matches process",
                        detail = "${mat.name} works well with ${proc.name} (${mat.bestFor}).",
                        severity = DfmSeverity.PASS
                    )
                )
            }

            // Tolerance vs process capability
            if (tol.plusMinusMm < proc.typicalToleranceMm) {
                add(
                    DfmCheck(
                        title = "Tight tolerance requires finishing",
                        detail = "${tol.label} is tighter than typical ${proc.name} (${proc.typicalToleranceLabel}). Plan secondary grinding/reaming.",
                        severity = DfmSeverity.WARN
                    )
                )
            } else {
                add(
                    DfmCheck(
                        title = "Achievable tolerance band",
                        detail = "${proc.name} can hold ${tol.label} with typical finish ${proc.surfaceFinishRa}.",
                        severity = DfmSeverity.PASS
                    )
                )
            }

            // Wall / thickness check
            if (profile != PartProfile.FLANGED_BUSHING && heightMm < proc.minWallMm) {
                add(
                    DfmCheck(
                        title = "Thin section alert",
                        detail = "Thickness ${heightMm.roundToInt()} mm is below recommended ${proc.minWallMm} mm minimum for ${proc.name}.",
                        severity = DfmSeverity.WARN
                    )
                )
            }

            // Batch quantity guidance
            if ((proc.name == "Die Casting" || proc.name == "Injection Molding" || proc.name == "Forging") && qty < 100) {
                add(
                    DfmCheck(
                        title = "High tooling cost for small batch",
                        detail = "${proc.name} setup is amortized best at ${proc.idealBatchRange}. Try CNC or 3D Printing for $qty pcs.",
                        severity = DfmSeverity.TIP
                    )
                )
            } else if (proc.name == "3D Printing (AM)" && qty > 50) {
                add(
                    DfmCheck(
                        title = "Consider production tooling",
                        detail = "For $qty units, switching from 3D Printing to molding, stamping, or CNC reduces unit cost.",
                        severity = DfmSeverity.TIP
                    )
                )
            } else {
                add(
                    DfmCheck(
                        title = "Batch size aligned",
                        detail = "$qty pcs fits ${proc.name} target range (${proc.idealBatchRange}).",
                        severity = DfmSeverity.PASS
                    )
                )
            }
        }

        return PartMetrics(
            volumeCm3 = volumeCm3,
            massKg = massKg,
            estUnitCostUsd = unitCost,
            estBatchCostUsd = unitCost * qty,
            checks = checks
        )
    }

    fun recommendedProcessesFor(vehicle: String, part: String): List<String> {
        val p = part.lowercase()
        return when {
            p.contains("battery") || p.contains("inverter") || p.contains("power") ->
                listOf("Die Casting", "Sheet Metal & Welding", "CNC Milling")
            p.contains("gear") || p.contains("shaft") || p.contains("clutch") || p.contains("transmission") ->
                listOf("Forging", "CNC Turning", "CNC Milling")
            p.contains("frame") || p.contains("airframe") || p.contains("body") ->
                if (vehicle == "Aeroplane") listOf("Composite Layup", "Sheet Metal & Welding", "CNC Milling")
                else listOf("Sheet Metal & Welding", "Die Casting", "Forging")
            p.contains("brake") || p.contains("suspension") || p.contains("steering") ->
                listOf("Forging", "CNC Milling", "Die Casting")
            p.contains("engine") || p.contains("motor") || p.contains("cooling") ->
                listOf("Die Casting", "CNC Milling", "CNC Turning")
            p.contains("electrical") ->
                listOf("Injection Molding", "3D Printing (AM)", "Sheet Metal & Welding")
            else -> listOf("CNC Milling", "Sheet Metal & Welding", "3D Printing (AM)")
        }
    }

    fun manufacturingPipelineFor(vehicle: String): List<ManufacturingStage> = when (vehicle) {
        "Electric vehicle" -> listOf(
            ManufacturingStage(
                order = 1,
                title = "Cell & Stator Material Prep",
                equipment = "Automated lamination press & electrode coater",
                targetTolerance = "±0.02 mm stack",
                inspectionFocus = "Sheet thickness, coating uniformity & insulation resistance",
                qualityChecks = listOf("Verify incoming lot cert", "Check lamination burr height", "Sample moisture level")
            ),
            ManufacturingStage(
                order = 2,
                title = "Housing Casting & CNC Machining",
                equipment = "High-pressure die caster & 5-axis CNC mill",
                targetTolerance = "±0.05 mm datums",
                inspectionFocus = "Cooling channel integrity, flatness & bearing bore concentricity",
                qualityChecks = listOf("CMM bore alignment check", "Pressure-test coolant jackets", "Deburr gasket faces")
            ),
            ManufacturingStage(
                order = 3,
                title = "Surface Sealing & Thermal Coating",
                equipment = "Anodizing / E-coat bath & thermal paste dispenser",
                targetTolerance = "15–35 µm coat",
                inspectionFocus = "Corrosion protection and dielectric isolation",
                qualityChecks = listOf("Verify IP67 gasket groove", "Coat thickness gauge log", "Cleanroom wipe-down")
            ),
            ManufacturingStage(
                order = 4,
                title = "Battery Module & Motor Sub-Assembly",
                equipment = "Laser tab welder, hairpin bender & robotic torque arms",
                targetTolerance = "±0.10 Nm torque",
                inspectionFocus = "Weld pull-force, cell balance & thermistor routing",
                qualityChecks = listOf("Scan BMS serial pairing", "Thermal camera weld check", "Torque witness marks")
            ),
            ManufacturingStage(
                order = 5,
                title = "HV Pack & Drivetrain Integration",
                equipment = "AGV lift marriage station & HV harness jig",
                targetTolerance = "±0.50 mm mount",
                inspectionFocus = "Lockout/tagout safety, HV interlock loop & clearance",
                qualityChecks = listOf("Confirm HVIL continuity", "Check chassis grounding", "Log coolant fill volume")
            ),
            ManufacturingStage(
                order = 6,
                title = "End-of-Line (EOL) Testing",
                equipment = "Hi-pot tester, dyno bench & diagnostic CAN rig",
                targetTolerance = ">500 MΩ isolation",
                inspectionFocus = "Insulation resistance, regenerative brake balance & leak check",
                qualityChecks = listOf("Hi-pot & leak test pass", "Dyno torque curve logged", "Final supervisor sign-off")
            )
        )
        "Aeroplane" -> listOf(
            ManufacturingStage(
                order = 1,
                title = "Certified Alloy & Composite Prep",
                equipment = "Automated ply cutter & material freezer storage",
                targetTolerance = "±0.20 mm ply",
                inspectionFocus = "Traceable mill certs, shelf life & fiber orientation",
                qualityChecks = listOf("Match heat/batch number", "Check prepreg out-time", "Verify ply angle sheet")
            ),
            ManufacturingStage(
                order = 2,
                title = "Machining & Autoclave Cure",
                equipment = "5-axis gantry CNC & pressurized autoclave",
                targetTolerance = "±0.03 mm fit",
                inspectionFocus = "Wall thickness, cure temperature ramp & vacuum integrity",
                qualityChecks = listOf("Vacuum drop test pass", "Record cure chart", "Ultrasonic void scan")
            ),
            ManufacturingStage(
                order = 3,
                title = "NDT & Surface Treatment",
                equipment = "Alodine/anodize line & ultrasonic / dye-penetrant bay",
                targetTolerance = "Zero crack policy",
                inspectionFocus = "Delamination, micro-cracks & corrosion primer",
                qualityChecks = listOf("NDT inspector stamp", "Primer thickness log", "Edge sealing check")
            ),
            ManufacturingStage(
                order = 4,
                title = "Structural Sub-Assembly & Riveting",
                equipment = "Laser tracker jig & pneumatic rivet guns",
                targetTolerance = "±0.08 mm hole",
                inspectionFocus = "Hole class fit, rivet bucktail geometry & sealant squeeze-out",
                qualityChecks = listOf("Flush rivet gauge check", "Faying surface sealant", "Double-check fastener spec")
            ),
            ManufacturingStage(
                order = 5,
                title = "Avionics, Hydraulics & Controls Install",
                equipment = "Torque verification station & hydraulic flush cart",
                targetTolerance = "Zero leak rated",
                inspectionFocus = "Cable tension, redundant line routing & safety wire",
                qualityChecks = listOf("Safety wire pull check", "Hydraulic pressure soak", "Control travel sign-off")
            ),
            ManufacturingStage(
                order = 6,
                title = "Airworthiness Ground Checks",
                equipment = "Weight/balance scales & systems diagnostic bench",
                targetTolerance = "Spec envelope",
                inspectionFocus = "Control deflection, center of gravity & logbook sign-off",
                qualityChecks = listOf("Weight & balance sheet", "Full systems functional test", "Certified QA release")
            )
        )
        "Motorcycle" -> listOf(
            ManufacturingStage(
                order = 1,
                title = "Tube Bending & Raw Forgings",
                equipment = "CNC mandrel bender & closed-die forging press",
                targetTolerance = "±0.50 mm bend",
                inspectionFocus = "Ovality, wall thinning & forging flash trim",
                qualityChecks = listOf("Check tube miter gap", "Verify alloy grade tag", "Visual crack inspection")
            ),
            ManufacturingStage(
                order = 2,
                title = "Frame Welding & Engine Machining",
                equipment = "Robotic TIG frame jig & CNC boring mill",
                targetTolerance = "±0.04 mm bore",
                inspectionFocus = "Steering head angle, swingarm alignment & cylinder roundness",
                qualityChecks = listOf("Frame alignment laser log", "Weld penetration sample", "Bore dial-gauge check")
            ),
            ManufacturingStage(
                order = 3,
                title = "Powder Coat, Paint & Anodizing",
                equipment = "Blasting cabinet, powder oven & anodize tank",
                targetTolerance = "60–100 µm film",
                inspectionFocus = "Thread masking, adhesion & uniform finish",
                qualityChecks = listOf("Verify masked bearing seats", "Color & gloss match", "Check edge coverage")
            ),
            ManufacturingStage(
                order = 4,
                title = "Powertrain & Suspension Build",
                equipment = "Clean engine bench & fork seal press",
                targetTolerance = "±0.02 mm shim",
                inspectionFocus = "Valve lash, clutch pack clearance & fork stiction",
                qualityChecks = listOf("Valve clearance log", "Oil pump prime check", "Thread-lock witness dots")
            ),
            ManufacturingStage(
                order = 5,
                title = "Chassis Marriage & Harness Routing",
                equipment = "Overhead hoist jig & torque-angle wrench",
                targetTolerance = "±1.0 mm chain",
                inspectionFocus = "Chain/belt alignment, brake bleed & steering stop clearance",
                qualityChecks = listOf("Brake lever firmness", "Handlebar lock-to-lock", "Chain slack measurement")
            ),
            ManufacturingStage(
                order = 6,
                title = "Roll Test & Safety Sign-Off",
                equipment = "Drum dyno & headlight aim wall",
                targetTolerance = "OEM spec",
                inspectionFocus = "Brake stopping force, emissions & lighting check",
                qualityChecks = listOf("Leak check after warm-up", "ABS/sensor fault scan", "Rider safety checklist")
            )
        )
        else -> listOf(
            ManufacturingStage(
                order = 1,
                title = "Blanking, Stamping & Forging",
                equipment = "Hydraulic stamping press & blanking shear",
                targetTolerance = "±0.30 mm blank",
                inspectionFocus = "Sheet thickness, springback & edge burrs",
                qualityChecks = listOf("Coil material cert", "Die wear inspection", "First-article gauge check")
            ),
            ManufacturingStage(
                order = 2,
                title = "Machining & Body-in-White Welding",
                equipment = "Transfer CNC line & spot-weld robot cell",
                targetTolerance = "±0.10 mm weld",
                inspectionFocus = "Datum pin holes, weld nugget size & panel gaps",
                qualityChecks = listOf("Ultrasonic spot-weld test", "Body gap flushness log", "Engine deck flatness")
            ),
            ManufacturingStage(
                order = 3,
                title = "E-Coat, Primer & Corrosion Seal",
                equipment = "Electro-dip tank, seam sealer & paint booth",
                targetTolerance = "110–140 µm total",
                inspectionFocus = "Underbody stone-chip protection & seal continuity",
                qualityChecks = listOf("Cross-hatch adhesion test", "Film thickness map", "Drain hole clearance")
            ),
            ManufacturingStage(
                order = 4,
                title = "Powertrain & Axle Sub-Assembly",
                equipment = "Automated engine line & bearing press",
                targetTolerance = "±0.03 mm fit",
                inspectionFocus = "Bearing preload, gasket compression & torque angle",
                qualityChecks = listOf("End-play dial test", "Torque-to-yield log", "Harness continuity pass")
            ),
            ManufacturingStage(
                order = 5,
                title = "Final Trim & Chassis Marriage",
                equipment = "Overhead carrier & multi-spindle nutrunner",
                targetTolerance = "±0.50 mm datum",
                inspectionFocus = "Brake/coolant vacuum fill, fasteners & fluid lines",
                qualityChecks = listOf("ABS bleed verification", "Wheel nut torque log", "Trim clip rattle check")
            ),
            ManufacturingStage(
                order = 6,
                title = "Alignment, Water Test & EOL QA",
                equipment = "4-wheel alignment rack, rain tunnel & dyno",
                targetTolerance = "±0.1° toe",
                inspectionFocus = "Wheel alignment, weather seals, brakes & OBD diagnostics",
                qualityChecks = listOf("Alignment printout filed", "Zero cabin leak check", "OBD & safety sign-off")
            )
        )
    }
}
