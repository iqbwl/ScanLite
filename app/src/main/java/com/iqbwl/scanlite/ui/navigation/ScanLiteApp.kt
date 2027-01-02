package com.iqbwl.scanlite.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.iqbwl.scanlite.R
import com.iqbwl.scanlite.data.repository.ScanHistoryRepository
import com.iqbwl.scanlite.tile.QuickSettingsTileTracker
import com.iqbwl.scanlite.ui.common.ActionHelpers
import com.iqbwl.scanlite.ui.common.AppOptionsDialog
import com.iqbwl.scanlite.ui.common.LocalAppLanguage
import com.iqbwl.scanlite.ui.common.LocalLocalizedContext
import com.iqbwl.scanlite.ui.common.TileAddResult
import com.iqbwl.scanlite.ui.common.localizedString
import com.iqbwl.scanlite.ui.create.CreateQrScreen
import com.iqbwl.scanlite.ui.create.CreateQrViewModel
import com.iqbwl.scanlite.ui.history.HistoryScreen
import com.iqbwl.scanlite.ui.history.HistoryViewModel
import com.iqbwl.scanlite.ui.scanner.ScannerScreen
import com.iqbwl.scanlite.ui.scanner.ScannerViewModel
import com.iqbwl.scanlite.util.LanguageManager
import kotlinx.coroutines.launch

@Composable
fun ScanLiteApp(
    repository: ScanHistoryRepository,
    openScannerSignal: Int = 0,
    modifier: Modifier = Modifier
) {
    val baseContext = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var currentLanguage by remember { mutableStateOf(LanguageManager.getLanguage(baseContext)) }
    val localizedContext = remember(baseContext, currentLanguage) {
        LanguageManager.createLocalizedContext(baseContext, currentLanguage)
    }

    LaunchedEffect(baseContext) {
        QuickSettingsTileTracker.ensureInitialized(baseContext)
    }

    DisposableEffect(lifecycleOwner, baseContext) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                QuickSettingsTileTracker.refresh(baseContext)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val isQuickSettingsTileAdded by QuickSettingsTileTracker.isTileAdded.collectAsStateWithLifecycle()

    var showOptionsDialog by remember { mutableStateOf(false) }
    val globalSnackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    LaunchedEffect(openScannerSignal) {
        if (openScannerSignal > 0 && currentRoute != ScanLiteDestination.SCANNER.route) {
            navController.navigate(ScanLiteDestination.SCANNER.route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    val openOptions: () -> Unit = {
        QuickSettingsTileTracker.refresh(baseContext)
        showOptionsDialog = true
    }

    CompositionLocalProvider(
        LocalLocalizedContext provides localizedContext,
        LocalAppLanguage provides currentLanguage
    ) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = globalSnackbarHostState) },
            bottomBar = {
                NavigationBar {
                    ScanLiteDestination.entries.forEach { destination ->
                        val selected = currentRoute == destination.route
                        val label = localizedString(destination.labelRes)
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (!selected) {
                                    navController.navigate(destination.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = destination.icon,
                                    contentDescription = label
                                )
                            },
                            label = { Text(label) }
                        )
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = ScanLiteDestination.SCANNER.route,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                composable(ScanLiteDestination.SCANNER.route) {
                    val scannerViewModel: ScannerViewModel = viewModel(
                        factory = ScannerViewModel.Factory(repository)
                    )
                    ScannerScreen(
                        viewModel = scannerViewModel,
                        onOpenOptions = openOptions
                    )
                }

                composable(ScanLiteDestination.CREATE.route) {
                    val createQrViewModel: CreateQrViewModel = viewModel()
                    CreateQrScreen(
                        viewModel = createQrViewModel,
                        onOpenOptions = openOptions
                    )
                }

                composable(ScanLiteDestination.HISTORY.route) {
                    val historyViewModel: HistoryViewModel = viewModel(
                        factory = HistoryViewModel.Factory(repository)
                    )
                    HistoryScreen(
                        viewModel = historyViewModel,
                        onOpenOptions = openOptions
                    )
                }
            }
        }

        if (showOptionsDialog) {
            AppOptionsDialog(
                currentLanguage = currentLanguage,
                isQuickSettingsTileAdded = isQuickSettingsTileAdded,
                onSelectLanguage = { selectedLanguage ->
                    LanguageManager.setLanguage(baseContext, selectedLanguage)
                    currentLanguage = selectedLanguage
                },
                onRequestAddQuickSettingsTile = {
                    showOptionsDialog = false
                    ActionHelpers.requestAddQuickSettingsTile(
                        context = baseContext,
                        localizedContext = localizedContext
                    ) { result ->
                        val messageRes = when (result) {
                            TileAddResult.ADDED -> R.string.qs_tile_added
                            TileAddResult.ALREADY_ADDED -> R.string.qs_tile_already_added
                            TileAddResult.MANUAL_REQUIRED -> R.string.qs_tile_manual_hint
                            TileAddResult.CANCELLED -> null
                        }
                        if (messageRes != null) {
                            coroutineScope.launch {
                                globalSnackbarHostState.showSnackbar(
                                    localizedContext.getString(messageRes)
                                )
                            }
                        }
                    }
                },
                onDismiss = { showOptionsDialog = false }
            )
        }
    }
}
