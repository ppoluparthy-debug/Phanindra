package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Architecture
import androidx.compose.material.icons.outlined.BuildCircle
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Architecture
import androidx.compose.material.icons.rounded.BuildCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.auth.signOutUser
import com.example.data.StudioTab
import com.example.data.UiState

private data class NavDestinationItem(
    val tab: StudioTab,
    val shortLabel: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val phoneDestinations = listOf(
    NavDestinationItem(StudioTab.HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    NavDestinationItem(StudioTab.VEHICLE_LAB, "Lab", Icons.Rounded.BuildCircle, Icons.Outlined.BuildCircle),
    NavDestinationItem(StudioTab.REPAIR, "Repair", Icons.Rounded.Checklist, Icons.Outlined.Checklist),
    NavDestinationItem(StudioTab.DESIGN, "Design", Icons.Rounded.Architecture, Icons.Outlined.Architecture),
    NavDestinationItem(StudioTab.PROJECTS, "Projects", Icons.Rounded.FolderOpen, Icons.Outlined.FolderOpen)
)

private val railDestinations = listOf(
    NavDestinationItem(StudioTab.HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    NavDestinationItem(StudioTab.VEHICLE_LAB, "Lab", Icons.Rounded.BuildCircle, Icons.Outlined.BuildCircle),
    NavDestinationItem(StudioTab.REPAIR, "Repair", Icons.Rounded.Checklist, Icons.Outlined.Checklist),
    NavDestinationItem(StudioTab.DESIGN, "Design", Icons.Rounded.Architecture, Icons.Outlined.Architecture),
    NavDestinationItem(StudioTab.LEARN, "Learn", Icons.Rounded.School, Icons.Outlined.School),
    NavDestinationItem(StudioTab.PROJECTS, "Projects", Icons.Rounded.FolderOpen, Icons.Outlined.FolderOpen),
    NavDestinationItem(StudioTab.PLANS, "Plans", Icons.Rounded.AccountCircle, Icons.Outlined.AccountCircle)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioShell(
    viewModel: StudioViewModel,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val projectsState by viewModel.projectsState.collectAsStateWithLifecycle()
    val progressState by viewModel.lessonProgressState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.consumeSnackbar()
    }

    val projects = (projectsState as? UiState.Success)?.data.orEmpty()
    val lessonProgress = (progressState as? UiState.Success)?.data.orEmpty()
    val profile = (profileState as? UiState.Success)?.data
    val completedLessons = lessonProgress.values.count { it }

    if (uiState.activeTab != StudioTab.HOME) {
        BackHandler { viewModel.selectTab(StudioTab.HOME) }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "MOTION GRAPHICS",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer
                            ) {
                                Text(
                                    text = stringResource(R.string.plan_free_badge),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    },
                    actions = {
                        if (!useRail) {
                            IconButton(
                                onClick = { viewModel.selectTab(StudioTab.LEARN) },
                                modifier = Modifier.testTag("top_learn_button")
                            ) {
                                Icon(
                                    imageVector = if (uiState.activeTab == StudioTab.LEARN) Icons.Rounded.School
                                    else Icons.Outlined.School,
                                    contentDescription = stringResource(R.string.nav_learn),
                                    tint = if (uiState.activeTab == StudioTab.LEARN) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = { viewModel.selectTab(StudioTab.PLANS) },
                                modifier = Modifier.testTag("top_plans_button")
                            ) {
                                Icon(
                                    imageVector = if (uiState.activeTab == StudioTab.PLANS) Icons.Rounded.AccountCircle
                                    else Icons.Outlined.AccountCircle,
                                    contentDescription = stringResource(R.string.nav_plans),
                                    tint = if (uiState.activeTab == StudioTab.PLANS) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                        phoneDestinations.forEach { dest ->
                            val selected = uiState.activeTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.tab.label
                                    )
                                },
                                label = { Text(dest.shortLabel) },
                                modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                    ) {
                        Spacer(modifier = Modifier.height(8.dp))
                        railDestinations.forEach { dest ->
                            val selected = uiState.activeTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.tab.label,
                                        modifier = Modifier.size(22.dp)
                                    )
                                },
                                label = { Text(dest.shortLabel) }
                            )
                        }
                    }
                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }

                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(modifier = Modifier.widthIn(max = 980.dp).fillMaxSize()) {
                        when (uiState.activeTab) {
                            StudioTab.HOME -> HomeDashboardPane(
                                projectCount = projects.size,
                                completedLessons = completedLessons,
                                completedRepairTasks = uiState.completedRepairCount,
                                onNavigate = { viewModel.selectTab(it) }
                            )

                            StudioTab.VEHICLE_LAB -> VehicleLabPane(
                                selectedVehicle = uiState.selectedVehicle,
                                selectedPart = uiState.selectedPart,
                                completedMfgChecks = uiState.completedMfgChecks,
                                onSelectVehicle = { viewModel.selectVehicle(it) },
                                onSelectPart = { viewModel.selectPart(it) },
                                onToggleMfgCheck = { viewModel.toggleManufacturingCheck(it) },
                                onUseProcessInDesign = { viewModel.applyRecommendedProcessForLab(it) },
                                onStartRepair = { viewModel.selectTab(StudioTab.REPAIR) },
                                onStartDesign = { viewModel.selectTab(StudioTab.DESIGN) }
                            )

                            StudioTab.REPAIR -> RepairPracticePane(
                                selectedVehicle = uiState.selectedVehicle,
                                selectedPart = uiState.selectedPart,
                                checks = uiState.repairChecks,
                                repairNotes = uiState.repairNotes,
                                onToggleCheck = { viewModel.toggleRepairCheck(it) },
                                onNotesChange = { viewModel.updateRepairNotes(it) },
                                onCopyToDesign = { viewModel.copyRepairNotesToDesign() },
                                onReset = { viewModel.resetRepairChecklist() }
                            )

                            StudioTab.DESIGN -> PartDesignPane(
                                editingProjectId = uiState.editingProjectId,
                                selectedVehicle = uiState.selectedVehicle,
                                selectedPart = uiState.selectedPart,
                                title = uiState.designTitle,
                                material = uiState.designMaterial,
                                dimensions = uiState.designDimensions,
                                lengthMm = uiState.designLengthMm,
                                widthMm = uiState.designWidthMm,
                                heightMm = uiState.designHeightMm,
                                featureCount = uiState.designFeatureCount,
                                partProfileName = uiState.designPartProfile,
                                manufacturingProcess = uiState.designProcess,
                                toleranceGrade = uiState.designTolerance,
                                surfaceFinish = uiState.designSurfaceFinish,
                                batchQty = uiState.designBatchQty,
                                notes = uiState.designNotes,
                                metrics = uiState.partMetrics,
                                isSaving = uiState.isSaving,
                                onSelectVehicle = { viewModel.selectVehicle(it) },
                                onSelectPart = { viewModel.selectPart(it) },
                                onTitleChange = { viewModel.updateDesignTitle(it) },
                                onMaterialChange = { viewModel.updateDesignMaterial(it) },
                                onDimensionsChange = { viewModel.updateDesignDimensions(it) },
                                onParametricChange = { l, w, h -> viewModel.updateParametricDimensions(l, w, h) },
                                onProfileChange = { viewModel.updateDesignProfile(it) },
                                onFeatureCountChange = { viewModel.updateDesignFeatureCount(it) },
                                onProcessChange = { viewModel.updateDesignProcess(it) },
                                onToleranceChange = { viewModel.updateDesignTolerance(it) },
                                onFinishChange = { viewModel.updateDesignSurfaceFinish(it) },
                                onBatchQtyChange = { viewModel.updateDesignBatchQty(it) },
                                onInsertSpecSheet = { viewModel.insertManufacturingSpecSheet() },
                                onNotesChange = { viewModel.updateDesignNotes(it) },
                                onNewConcept = { viewModel.startNewConcept() },
                                onSaveProject = { viewModel.saveCurrentProject() }
                            )

                            StudioTab.LEARN -> LearningPathPane(
                                progressMap = lessonProgress,
                                onToggleLesson = { id, done -> viewModel.toggleLessonComplete(id, done) }
                            )

                            StudioTab.PROJECTS -> ProjectsPane(
                                projects = projects,
                                vehicleFilter = uiState.projectVehicleFilter,
                                searchQuery = uiState.projectSearchQuery,
                                onFilterChange = { viewModel.updateProjectFilter(it) },
                                onSearchChange = { viewModel.updateProjectSearch(it) },
                                onOpenProject = { viewModel.openProjectInDesign(it) },
                                onDeleteProject = { viewModel.requestDeleteProject(it) },
                                onCreateNew = { viewModel.selectTab(StudioTab.DESIGN) }
                            )

                            StudioTab.PLANS -> PlansCloudPane(
                                displayName = profile?.displayName.orEmpty(),
                                userEmail = viewModel.userEmail,
                                syncLabel = uiState.syncLabel,
                                projectCount = projects.size,
                                completedLessons = completedLessons,
                                onSignOut = {
                                    signOutUser(
                                        credentialManager = credentialManager,
                                        scope = scope,
                                        onSignOutComplete = onSignedOut
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    uiState.pendingDeleteProject?.let { project ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissDeleteProject() },
            title = { Text(stringResource(R.string.delete_project_title)) },
            text = { Text("\"${project.title}\" — ${stringResource(R.string.delete_project_body)}") },
            confirmButton = {
                Button(
                    onClick = { viewModel.confirmDeleteProject() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissDeleteProject() }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}
