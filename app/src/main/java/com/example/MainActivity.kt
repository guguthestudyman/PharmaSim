package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.outlined.AccessibilityNew
import androidx.compose.material.icons.outlined.Biotech
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ai.configureAppCheck
import com.example.ui.MainDestination
import com.example.ui.PharmaViewModel
import com.example.ui.components.AddDrugAiDialog
import com.example.ui.screens.ComparativeTableScreen
import com.example.ui.screens.HepatocyteScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.TargetCellsScreen
import com.example.ui.screens.VirtualBodyScreen
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.PharmaSimTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI or ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            val viewModel: PharmaViewModel = viewModel()
            val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()

            PharmaSimTheme(darkTheme = isDarkTheme) {
                PharmaSimApp(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PharmaSimApp(viewModel: PharmaViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: MainDestination.HOME.route
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val allDrugs by viewModel.allDrugs.collectAsStateWithLifecycle()
    val filteredDrugs by viewModel.filteredDrugs.collectAsStateWithLifecycle()
    val selectedDrug by viewModel.selectedDrug.collectAsStateWithLifecycle()
    val selectedOrgan by viewModel.selectedOrgan.collectAsStateWithLifecycle()
    val selectedCellType by viewModel.selectedCellType.collectAsStateWithLifecycle()
    val isPkPlaying by viewModel.isPkPlaying.collectAsStateWithLifecycle()
    val doseFactor by viewModel.doseFactor.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val areaFilter by viewModel.areaFilter.collectAsStateWithLifecycle()
    val antimicrobialFilter by viewModel.antimicrobialFilter.collectAsStateWithLifecycle()
    val showAiDialog by viewModel.showAiDialog.collectAsStateWithLifecycle()
    val aiPrefillQuery by viewModel.aiPrefillQuery.collectAsStateWithLifecycle()
    val aiUiState by viewModel.aiUiState.collectAsStateWithLifecycle()

    val showVoiceMessage: (String) -> Unit = remember(snackbarHostState, coroutineScope) {
        { msg ->
            coroutineScope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(msg)
            }
        }
    }

    LaunchedEffect(currentRoute) {
        viewModel.setSimulatorVisible(currentRoute == MainDestination.SIMULATOR.route)
    }

    val navigateTo: (MainDestination) -> Unit = remember(navController) {
        { dest ->
            navController.navigate(dest.route) {
                popUpTo(navController.graph.startDestinationId) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = if (selectedDrug != null) {
                                "PharmaSim • ${selectedDrug!!.name}"
                            } else {
                                "PharmaSim"
                            },
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    actions = {
                        IconButton(
                            onClick = { viewModel.toggleTheme() },
                            modifier = Modifier.testTag("theme_toggle_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Brightness6,
                                contentDescription = "Alternar tema claro/escuro"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { viewModel.openAiDialog() },
                    containerColor = ElectricCyan,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("fab_add_drug_ai")
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Adicionar fármaco com IA"
                    )
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        MainDestination.entries.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(dest) },
                                icon = {
                                    Icon(
                                        imageVector = destinationIcon(dest, selected),
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${dest.route}")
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
                    NavigationRail {
                        MainDestination.entries.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(dest) },
                                icon = {
                                    Icon(
                                        imageVector = destinationIcon(dest, selected),
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) },
                                modifier = Modifier.testTag("rail_${dest.route}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = MainDestination.HOME.route,
                        enterTransition = { fadeIn(animationSpec = tween(140)) },
                        exitTransition = { fadeOut(animationSpec = tween(110)) },
                        popEnterTransition = { fadeIn(animationSpec = tween(140)) },
                        popExitTransition = { fadeOut(animationSpec = tween(110)) }
                    ) {
                        composable(MainDestination.HOME.route) {
                            HomeScreen(
                                drugs = allDrugs,
                                selectedDrug = selectedDrug,
                                onSelectDrugAndOpenAtlas = { drug ->
                                    viewModel.selectDrug(drug)
                                    navigateTo(MainDestination.SIMULATOR)
                                },
                                onSelectOrganAndOpenAtlas = { organ ->
                                    val organDrug = allDrugs.firstOrNull { it.resolvedOrgan() == organ }
                                    if (organDrug != null) {
                                        viewModel.selectDrug(organDrug)
                                    } else {
                                        viewModel.selectOrgan(organ)
                                    }
                                    navigateTo(MainDestination.SIMULATOR)
                                },
                                onNavigate = navigateTo,
                                onVoiceSearchCatalog = { spokenQuery ->
                                    viewModel.setSearchQuery(spokenQuery)
                                    navigateTo(MainDestination.TABLE)
                                },
                                onVoiceAddDrugWithAi = viewModel::openAiDialogAndSynthesize,
                                onOpenAiDialog = { viewModel.openAiDialog() },
                                onVoiceFeedback = showVoiceMessage
                            )
                        }
                        composable(MainDestination.SIMULATOR.route) {
                            VirtualBodyScreen(
                                drugs = allDrugs,
                                selectedDrug = selectedDrug,
                                selectedOrgan = selectedOrgan,
                                pkTimeHoursFlow = viewModel.pkTimeHours,
                                isPkPlaying = isPkPlaying,
                                doseFactor = doseFactor,
                                onSelectDrug = viewModel::selectDrug,
                                onSelectOrgan = viewModel::selectOrgan,
                                onPkTimeChanged = viewModel::setPkTimeHours,
                                onTogglePkPlay = viewModel::togglePkPlay,
                                onDoseFactorChanged = viewModel::setDoseFactor,
                                onNavigateToCells = { navigateTo(MainDestination.CELLS) },
                                onNavigateToHepatocyte = { navigateTo(MainDestination.HEPATOCYTE) },
                                onOpenAiDialog = { viewModel.openAiDialog() },
                                onOpenAiDialogWithQuery = viewModel::openAiDialogAndSynthesize,
                                onVoiceFeedback = showVoiceMessage
                            )
                        }
                        composable(MainDestination.CELLS.route) {
                            TargetCellsScreen(
                                drugs = allDrugs,
                                selectedDrug = selectedDrug,
                                selectedCellType = selectedCellType,
                                onSelectCellType = viewModel::selectCellType,
                                onSelectDrug = viewModel::selectDrug
                            )
                        }
                        composable(MainDestination.HEPATOCYTE.route) {
                            HepatocyteScreen(selectedDrug = selectedDrug)
                        }
                        composable(MainDestination.TABLE.route) {
                            ComparativeTableScreen(
                                drugs = filteredDrugs,
                                selectedDrug = selectedDrug,
                                searchQuery = searchQuery,
                                areaFilter = areaFilter,
                                antimicrobialFilter = antimicrobialFilter,
                                onSearchChange = viewModel::setSearchQuery,
                                onAreaFilterChange = viewModel::setAreaFilter,
                                onAntimicrobialFilterChange = viewModel::setAntimicrobialFilter,
                                onSelectDrugForSimulation = { drug ->
                                    viewModel.selectDrug(drug)
                                    navigateTo(MainDestination.SIMULATOR)
                                },
                                onDeleteCustomDrug = viewModel::deleteCustomDrug,
                                onOpenAiDialog = { viewModel.openAiDialog() },
                                onOpenAiDialogWithQuery = viewModel::openAiDialogAndSynthesize,
                                onVoiceFeedback = showVoiceMessage
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAiDialog) {
        AddDrugAiDialog(
            uiState = aiUiState,
            initialQuery = aiPrefillQuery,
            onDismiss = viewModel::closeAiDialog,
            onGenerate = viewModel::addDrugWithAi
        )
    }
}

private fun destinationIcon(dest: MainDestination, selected: Boolean) = when (dest) {
    MainDestination.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
    MainDestination.SIMULATOR -> if (selected) Icons.Filled.AccessibilityNew else Icons.Outlined.AccessibilityNew
    MainDestination.CELLS -> if (selected) Icons.Filled.Biotech else Icons.Outlined.Biotech
    MainDestination.HEPATOCYTE -> if (selected) Icons.Filled.Science else Icons.Outlined.Science
    MainDestination.TABLE -> if (selected) Icons.Filled.TableChart else Icons.Outlined.TableChart
}
