package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.EngineeringData
import com.example.data.EngineeringProject
import com.example.data.ManufacturingData
import com.example.data.PartMetrics
import com.example.data.PartProfile
import com.example.data.ProjectDraft
import java.util.Locale
import com.example.data.StudentProfile
import com.example.data.StudioRepository
import com.example.data.StudioTab
import com.example.data.UiState
import com.example.data.userFriendlyFirestoreMessage
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class StudioUiState(
    val activeTab: StudioTab = StudioTab.HOME,
    val selectedVehicle: String = EngineeringData.DEFAULT_VEHICLE,
    val selectedPart: String = EngineeringData.DEFAULT_PART,
    val repairChecks: List<Boolean> = List(EngineeringData.repairTasks.size) { false },
    val repairNotes: String = "",
    val editingProjectId: String? = null,
    val designTitle: String = "New component concept",
    val designMaterial: String = ManufacturingData.materials.first().name,
    val designDimensions: String = ManufacturingData.formatDimensions(120f, 64f, 14f),
    val designLengthMm: Float = 120f,
    val designWidthMm: Float = 64f,
    val designHeightMm: Float = 14f,
    val designFeatureCount: Int = 4,
    val designPartProfile: String = ManufacturingData.DEFAULT_PROFILE,
    val designProcess: String = ManufacturingData.DEFAULT_PROCESS,
    val designTolerance: String = ManufacturingData.DEFAULT_TOLERANCE,
    val designSurfaceFinish: String = ManufacturingData.DEFAULT_FINISH,
    val designBatchQty: Int = 10,
    val designNotes: String = "",
    val completedMfgChecks: Set<String> = emptySet(),
    val projectVehicleFilter: String = ALL_VEHICLES_FILTER,
    val projectSearchQuery: String = "",
    val pendingDeleteProject: EngineeringProject? = null,
    val isSaving: Boolean = false,
    val syncLabel: String = "Cloud synced",
    val snackbarMessage: String? = null
) {
    val completedRepairCount: Int get() = repairChecks.count { it }

    val partMetrics: PartMetrics
        get() = ManufacturingData.calculatePartMetrics(
            profileName = designPartProfile,
            lengthMm = designLengthMm,
            widthMm = designWidthMm,
            heightMm = designHeightMm,
            featureCount = designFeatureCount,
            materialName = designMaterial,
            processName = designProcess,
            toleranceLabel = designTolerance,
            batchQuantity = designBatchQty
        )

    companion object {
        const val ALL_VEHICLES_FILTER = "__all__"
    }
}

class StudioViewModel(
    private val repository: StudioRepository,
    val currentUserId: String,
    val userEmail: String,
    private val initialDisplayName: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(StudioUiState())
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

    val profileState: StateFlow<UiState<StudentProfile?>> =
        repository.observeProfile(currentUserId)
            .map<StudentProfile?, UiState<StudentProfile?>> { UiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing profile", fsError ?: error)
                emit(UiState.Error(userFriendlyFirestoreMessage(fsError ?: error)))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val projectsState: StateFlow<UiState<List<EngineeringProject>>> =
        repository.observeProjects(currentUserId)
            .map<List<EngineeringProject>, UiState<List<EngineeringProject>>> { UiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing projects", fsError ?: error)
                emit(UiState.Error(userFriendlyFirestoreMessage(fsError ?: error)))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val lessonProgressState: StateFlow<UiState<Map<String, Boolean>>> =
        repository.observeLessonProgress(currentUserId)
            .map<Map<String, Boolean>, UiState<Map<String, Boolean>>> { UiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing lesson progress", fsError ?: error)
                emit(UiState.Error(userFriendlyFirestoreMessage(fsError ?: error)))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    init {
        viewModelScope.launch {
            val result = repository.ensureProfile(currentUserId, initialDisplayName)
            if (result.isFailure) {
                _uiState.value = _uiState.value.copy(
                    syncLabel = "Check connection",
                    snackbarMessage = result.exceptionOrNull()?.let { userFriendlyFirestoreMessage(it) }
                )
            }
        }
    }

    fun selectTab(tab: StudioTab) {
        _uiState.value = _uiState.value.copy(activeTab = tab)
    }

    fun selectVehicle(vehicle: String) {
        val parts = EngineeringData.partsFor(vehicle)
        _uiState.value = _uiState.value.copy(
            selectedVehicle = vehicle,
            selectedPart = parts.first()
        )
    }

    fun selectPart(part: String) {
        _uiState.value = _uiState.value.copy(selectedPart = part)
    }

    fun toggleRepairCheck(index: Int) {
        val current = _uiState.value.repairChecks.toMutableList()
        if (index in current.indices) {
            current[index] = !current[index]
            _uiState.value = _uiState.value.copy(repairChecks = current)
        }
    }

    fun updateRepairNotes(notes: String) {
        _uiState.value = _uiState.value.copy(repairNotes = notes)
    }

    fun resetRepairChecklist() {
        _uiState.value = _uiState.value.copy(
            repairChecks = List(EngineeringData.repairTasks.size) { false },
            repairNotes = ""
        )
    }

    fun copyRepairNotesToDesign() {
        val state = _uiState.value
        val completedLines = EngineeringData.repairTasks.mapIndexed { idx, task ->
            val mark = if (state.repairChecks.getOrNull(idx) == true) "[x]" else "[ ]"
            "$mark $task"
        }.joinToString("\n")
        val summary = buildString {
            appendLine("Repair checklist completed: ${state.completedRepairCount}/${EngineeringData.repairTasks.size}")
            appendLine("System: ${state.selectedVehicle} — ${state.selectedPart}")
            appendLine()
            appendLine(completedLines)
            if (state.repairNotes.isNotBlank()) {
                appendLine()
                appendLine("Observations / instructor notes:")
                append(state.repairNotes.trim())
            }
        }
        _uiState.value = state.copy(
            designNotes = summary.take(4000),
            activeTab = StudioTab.DESIGN,
            snackbarMessage = "Checklist copied into Part Design notes"
        )
    }

    fun updateDesignTitle(value: String) {
        _uiState.value = _uiState.value.copy(designTitle = value.take(120))
    }

    fun updateDesignMaterial(value: String) {
        _uiState.value = _uiState.value.copy(designMaterial = value.take(120))
    }

    fun updateDesignDimensions(value: String) {
        val (l, w, h) = ManufacturingData.parseDimensions(value)
        _uiState.value = _uiState.value.copy(
            designDimensions = value.take(120),
            designLengthMm = l,
            designWidthMm = w,
            designHeightMm = h
        )
    }

    fun updateParametricDimensions(lengthMm: Float, widthMm: Float, heightMm: Float) {
        val clampedL = lengthMm.coerceIn(20f, 400f)
        val clampedW = widthMm.coerceIn(10f, 260f)
        val clampedH = heightMm.coerceIn(2f, 120f)
        _uiState.value = _uiState.value.copy(
            designLengthMm = clampedL,
            designWidthMm = clampedW,
            designHeightMm = clampedH,
            designDimensions = ManufacturingData.formatDimensions(clampedL, clampedW, clampedH)
        )
    }

    fun updateDesignProfile(profileName: String) {
        val profile = PartProfile.fromName(profileName)
        _uiState.value = _uiState.value.copy(
            designPartProfile = profile.displayName,
            designFeatureCount = profile.defaultFeatures
        )
    }

    fun updateDesignFeatureCount(count: Int) {
        val profile = PartProfile.fromName(_uiState.value.designPartProfile)
        _uiState.value = _uiState.value.copy(
            designFeatureCount = count.coerceIn(profile.minFeatures, profile.maxFeatures)
        )
    }

    fun updateDesignProcess(process: String) {
        _uiState.value = _uiState.value.copy(designProcess = process.take(80))
    }

    fun updateDesignTolerance(tolerance: String) {
        _uiState.value = _uiState.value.copy(designTolerance = tolerance.take(40))
    }

    fun updateDesignSurfaceFinish(finish: String) {
        _uiState.value = _uiState.value.copy(designSurfaceFinish = finish.take(60))
    }

    fun updateDesignBatchQty(qty: Int) {
        _uiState.value = _uiState.value.copy(designBatchQty = qty.coerceIn(1, 100000))
    }

    fun toggleManufacturingCheck(checkKey: String) {
        val current = _uiState.value.completedMfgChecks.toMutableSet()
        if (!current.add(checkKey)) current.remove(checkKey)
        _uiState.value = _uiState.value.copy(completedMfgChecks = current)
    }

    fun insertManufacturingSpecSheet() {
        val s = _uiState.value
        val m = s.partMetrics
        val massText = if (m.massKg >= 1f) {
            String.format(Locale.US, "%.2f kg", m.massKg)
        } else {
            String.format(Locale.US, "%.0f g", m.massKg * 1000f)
        }
        val specBlock = buildString {
            appendLine("=== MANUFACTURING & DFM SPEC SHEET ===")
            appendLine("Vehicle / Part: ${s.selectedVehicle} — ${s.selectedPart}")
            appendLine("Profile: ${s.designPartProfile} (${PartProfile.fromName(s.designPartProfile).featureLabel}: ${s.designFeatureCount})")
            appendLine("Dimensions: ${s.designDimensions}")
            appendLine("Material: ${s.designMaterial}")
            appendLine("Process: ${s.designProcess}")
            appendLine("Tolerance: ${s.designTolerance} | Finish: ${s.designSurfaceFinish}")
            appendLine("Batch qty: ${s.designBatchQty} pcs")
            appendLine("Est. volume / mass: ${String.format(Locale.US, "%.1f", m.volumeCm3)} cm³ / $massText")
            appendLine("Est. unit / batch cost (concept): $${String.format(Locale.US, "%.2f", m.estUnitCostUsd)} / $${String.format(Locale.US, "%.0f", m.estBatchCostUsd)}")
            appendLine("DFM checks:")
            m.checks.forEach { check ->
                appendLine("  [${check.severity}] ${check.title}: ${check.detail}")
            }
        }
        val existing = s.designNotes.trim()
        val combined = if (existing.isEmpty()) specBlock else "$existing\n\n$specBlock"
        _uiState.value = s.copy(
            designNotes = combined.take(4000),
            snackbarMessage = "Manufacturing spec sheet added to notes"
        )
    }

    fun applyRecommendedProcessForLab(processName: String) {
        _uiState.value = _uiState.value.copy(
            designProcess = processName,
            activeTab = StudioTab.DESIGN,
            snackbarMessage = "Loaded $processName in Part Design"
        )
    }

    fun updateDesignNotes(value: String) {
        _uiState.value = _uiState.value.copy(designNotes = value.take(4000))
    }

    fun startNewConcept() {
        _uiState.value = _uiState.value.copy(
            editingProjectId = null,
            designTitle = "New component concept",
            designMaterial = ManufacturingData.materials.first().name,
            designLengthMm = 120f,
            designWidthMm = 64f,
            designHeightMm = 14f,
            designFeatureCount = 4,
            designPartProfile = ManufacturingData.DEFAULT_PROFILE,
            designProcess = ManufacturingData.DEFAULT_PROCESS,
            designTolerance = ManufacturingData.DEFAULT_TOLERANCE,
            designSurfaceFinish = ManufacturingData.DEFAULT_FINISH,
            designBatchQty = 10,
            designDimensions = ManufacturingData.formatDimensions(120f, 64f, 14f),
            designNotes = ""
        )
    }

    fun updateProjectFilter(vehicleFilter: String) {
        _uiState.value = _uiState.value.copy(projectVehicleFilter = vehicleFilter)
    }

    fun updateProjectSearch(query: String) {
        _uiState.value = _uiState.value.copy(projectSearchQuery = query)
    }

    fun openProjectInDesign(project: EngineeringProject) {
        val validVehicle = if (project.vehicle in EngineeringData.vehicleNames) {
            project.vehicle
        } else EngineeringData.DEFAULT_VEHICLE
        val validPart = project.part.takeIf { it in EngineeringData.partsFor(validVehicle) }
            ?: EngineeringData.partsFor(validVehicle).first()
        val (l, w, h) = ManufacturingData.parseDimensions(project.dimensions)
        val profile = PartProfile.fromName(project.partProfile)
        _uiState.value = _uiState.value.copy(
            editingProjectId = project.id,
            selectedVehicle = validVehicle,
            selectedPart = validPart,
            designTitle = project.title,
            designMaterial = project.material.ifBlank { ManufacturingData.materials.first().name },
            designDimensions = project.dimensions.ifBlank { ManufacturingData.formatDimensions(l, w, h) },
            designLengthMm = l,
            designWidthMm = w,
            designHeightMm = h,
            designFeatureCount = profile.defaultFeatures,
            designPartProfile = profile.displayName,
            designProcess = project.manufacturingProcess.ifBlank { ManufacturingData.DEFAULT_PROCESS },
            designTolerance = project.toleranceGrade.ifBlank { ManufacturingData.DEFAULT_TOLERANCE },
            designSurfaceFinish = project.surfaceFinish.ifBlank { ManufacturingData.DEFAULT_FINISH },
            designBatchQty = project.batchQuantity.toInt().coerceIn(1, 100000),
            designNotes = project.notes,
            activeTab = StudioTab.DESIGN
        )
    }

    fun saveCurrentProject() {
        val state = _uiState.value
        val draft = ProjectDraft(
            title = state.designTitle,
            vehicle = state.selectedVehicle,
            part = state.selectedPart,
            material = state.designMaterial,
            dimensions = state.designDimensions,
            notes = state.designNotes,
            checklistCompleted = state.completedRepairCount,
            manufacturingProcess = state.designProcess,
            toleranceGrade = state.designTolerance,
            surfaceFinish = state.designSurfaceFinish,
            partProfile = state.designPartProfile,
            batchQuantity = state.designBatchQty
        )
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, syncLabel = "Saving…")
            val result = repository.saveProject(currentUserId, state.editingProjectId, draft)
            result.fold(
                onSuccess = { savedId ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        editingProjectId = savedId,
                        syncLabel = "Cloud synced",
                        snackbarMessage = if (state.editingProjectId == null) {
                            "Project saved to your cloud workspace"
                        } else {
                            "Project updated"
                        }
                    )
                },
                onFailure = { err ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        syncLabel = "Check connection",
                        snackbarMessage = userFriendlyFirestoreMessage(err)
                    )
                }
            )
        }
    }

    fun requestDeleteProject(project: EngineeringProject) {
        _uiState.value = _uiState.value.copy(pendingDeleteProject = project)
    }

    fun dismissDeleteProject() {
        _uiState.value = _uiState.value.copy(pendingDeleteProject = null)
    }

    fun confirmDeleteProject() {
        val target = _uiState.value.pendingDeleteProject ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(pendingDeleteProject = null, syncLabel = "Syncing…")
            val result = repository.deleteProject(currentUserId, target.id)
            _uiState.value = _uiState.value.copy(
                editingProjectId = if (_uiState.value.editingProjectId == target.id) null
                else _uiState.value.editingProjectId,
                syncLabel = if (result.isSuccess) "Cloud synced" else "Check connection",
                snackbarMessage = result.exceptionOrNull()?.let { userFriendlyFirestoreMessage(it) }
                    ?: "Removed \"${target.title}\""
            )
        }
    }

    fun toggleLessonComplete(lessonId: String, currentlyCompleted: Boolean) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(syncLabel = "Syncing…")
            val result = repository.setLessonCompleted(currentUserId, lessonId, !currentlyCompleted)
            _uiState.value = _uiState.value.copy(
                syncLabel = if (result.isSuccess) "Cloud synced" else "Check connection",
                snackbarMessage = result.exceptionOrNull()?.let { userFriendlyFirestoreMessage(it) }
            )
        }
    }

    fun consumeSnackbar() {
        _uiState.value = _uiState.value.copy(snackbarMessage = null)
    }

    companion object {
        private const val TAG = "StudioViewModel"
        private const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
