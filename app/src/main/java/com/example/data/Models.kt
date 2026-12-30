package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class StudentProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class EngineeringProject(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val vehicle: String = EngineeringData.DEFAULT_VEHICLE,
    val part: String = EngineeringData.DEFAULT_PART,
    val material: String = "",
    val dimensions: String = "",
    val notes: String = "",
    val checklistCompleted: Long = 0L,
    val manufacturingProcess: String = ManufacturingData.DEFAULT_PROCESS,
    val toleranceGrade: String = ManufacturingData.DEFAULT_TOLERANCE,
    val surfaceFinish: String = ManufacturingData.DEFAULT_FINISH,
    val partProfile: String = ManufacturingData.DEFAULT_PROFILE,
    val batchQuantity: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LessonProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val completed: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class ProjectDraft(
    val title: String,
    val vehicle: String,
    val part: String,
    val material: String,
    val dimensions: String,
    val notes: String,
    val checklistCompleted: Int,
    val manufacturingProcess: String = ManufacturingData.DEFAULT_PROCESS,
    val toleranceGrade: String = ManufacturingData.DEFAULT_TOLERANCE,
    val surfaceFinish: String = ManufacturingData.DEFAULT_FINISH,
    val partProfile: String = ManufacturingData.DEFAULT_PROFILE,
    val batchQuantity: Int = 1
)

enum class StudioTab(val label: String) {
    HOME("Home"),
    VEHICLE_LAB("Vehicle Lab"),
    REPAIR("Repair"),
    DESIGN("Design"),
    LEARN("Learn"),
    PROJECTS("Projects"),
    PLANS("Plans")
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
