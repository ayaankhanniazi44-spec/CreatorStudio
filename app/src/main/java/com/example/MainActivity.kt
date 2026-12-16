package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FolderCopy
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.PermMedia
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.PermMedia
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.model.CreatorToolCatalog
import com.example.ui.CreatorViewModel
import com.example.ui.components.QuickKeySwitchSheet
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.KeyVaultScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ToolWorkspaceScreen
import com.example.ui.screens.VisualAndVideoScreen
import com.example.ui.theme.CreatorStudioTheme

private object Routes {
    const val KEY_VAULT = "key_vault"
    const val STUDIO = "studio"
    const val MEDIA = "media"
    const val LIBRARY = "library"
    const val SETTINGS = "settings"
    const val WORKSPACE = "workspace/{toolId}"

    fun workspace(toolId: String) = "workspace/$toolId"
}

private data class TopLevelNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topLevelDestinations = listOf(
    TopLevelNavItem(
        route = Routes.KEY_VAULT,
        label = "Keys",
        selectedIcon = Icons.Rounded.Key,
        unselectedIcon = Icons.Outlined.Key,
        testTag = "nav_key_space"
    ),
    TopLevelNavItem(
        route = Routes.STUDIO,
        label = "Studio",
        selectedIcon = Icons.Rounded.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        testTag = "nav_studio"
    ),
    TopLevelNavItem(
        route = Routes.MEDIA,
        label = "Media",
        selectedIcon = Icons.Rounded.PermMedia,
        unselectedIcon = Icons.Outlined.PermMedia,
        testTag = "nav_media"
    ),
    TopLevelNavItem(
        route = Routes.LIBRARY,
        label = "Library",
        selectedIcon = Icons.Rounded.FolderCopy,
        unselectedIcon = Icons.Outlined.FolderCopy,
        testTag = "nav_library"
    ),
    TopLevelNavItem(
        route = Routes.SETTINGS,
        label = "Settings",
        selectedIcon = Icons.Rounded.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_settings"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: CreatorViewModel = viewModel()
            val prefs by viewModel.preferences.collectAsStateWithLifecycle()

            CreatorStudioTheme(darkTheme = prefs.isDarkTheme) {
                CreatorStudioApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun CreatorStudioApp(viewModel: CreatorViewModel) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val keys by viewModel.keys.collectAsStateWithLifecycle()
    val activeKey by viewModel.activeKey.collectAsStateWithLifecycle()
    val library by viewModel.library.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val testingKeyIds by viewModel.testingKeyIds.collectAsStateWithLifecycle()
    val generationState by viewModel.generationState.collectAsStateWithLifecycle()
    val imageState by viewModel.imageState.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.bannerMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var showQuickSwitcher by remember { mutableStateOf(false) }
    var requestAddKeyDialog by remember { mutableStateOf(false) }
    var mediaInitialTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(bannerMessage) {
        bannerMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBannerMessage()
        }
    }

    val showTopLevelNav = currentRoute in topLevelDestinations.map { it.route }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showTopLevelNav && !useRail) {
                    NavigationBar {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag)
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
                if (showTopLevelNav && useRail) {
                    NavigationRail {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.KEY_VAULT
                    ) {
                        composable(Routes.KEY_VAULT) {
                            KeyVaultScreen(
                                keys = keys,
                                activeKey = activeKey,
                                testingKeyIds = testingKeyIds,
                                autoFailoverEnabled = prefs.autoFailoverOnRateLimit,
                                onSwitchKey = viewModel::switchActiveKey,
                                onTestKey = viewModel::testApiKey,
                                onTestAllKeys = viewModel::testAllKeys,
                                onAddKey = { label, provider, rawKey, baseUrl, model, makeActive ->
                                    viewModel.addApiKey(
                                        label = label,
                                        providerType = provider,
                                        rawApiKey = rawKey,
                                        baseUrl = baseUrl,
                                        selectedModel = model,
                                        makeActive = makeActive
                                    )
                                },
                                onUpdateKey = viewModel::updateApiKey,
                                onDeleteKey = viewModel::deleteApiKey,
                                onToggleAutoFailover = viewModel::setAutoFailover,
                                onOpenQuickSwitcher = { showQuickSwitcher = true },
                                onOpenStudio = { navigateTopLevel(Routes.STUDIO) },
                                openAddDialogRequested = requestAddKeyDialog,
                                onAddDialogConsumed = { requestAddKeyDialog = false }
                            )
                        }

                        composable(Routes.STUDIO) {
                            DashboardScreen(
                                activeKey = activeKey,
                                totalKeys = keys.size,
                                preferences = prefs,
                                libraryCount = library.size,
                                onOpenQuickSwitcher = { showQuickSwitcher = true },
                                onSelectTool = { tool ->
                                    viewModel.resetGenerationState()
                                    navController.navigate(Routes.workspace(tool.id))
                                },
                                onOpenVisualStudio = {
                                    mediaInitialTab = 0
                                    navigateTopLevel(Routes.MEDIA)
                                },
                                onOpenVideoStudio = {
                                    mediaInitialTab = 1
                                    viewModel.resetGenerationState()
                                    navigateTopLevel(Routes.MEDIA)
                                }
                            )
                        }

                        composable(Routes.MEDIA) {
                            VisualAndVideoScreen(
                                activeKey = activeKey,
                                totalKeys = keys.size,
                                defaultLanguage = prefs.defaultLanguage,
                                imageState = imageState,
                                videoGenerationState = generationState,
                                initialMode = mediaInitialTab,
                                onOpenQuickSwitcher = { showQuickSwitcher = true },
                                onGenerateImageOrPrompt = viewModel::generateImageOrPrompt,
                                onGenerateVideoBlueprint = viewModel::runVideoStudioBlueprint,
                                onExportImage = { path, title ->
                                    viewModel.exportImage(context, path, title)
                                },
                                onExportText = { title, body, meta, format ->
                                    viewModel.exportContent(context, title, body, meta, format)
                                },
                                onCopyFeedback = {
                                    viewModel.clearBannerMessage()
                                }
                            )
                        }

                        composable(Routes.LIBRARY) {
                            LibraryScreen(
                                items = library,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onToggleSavedProject = viewModel::toggleSavedProject,
                                onDelete = viewModel::deleteContent,
                                onExportText = { title, body, meta, format ->
                                    viewModel.exportContent(context, title, body, meta, format)
                                },
                                onExportImage = { path, title ->
                                    viewModel.exportImage(context, path, title)
                                },
                                onCopyFeedback = {}
                            )
                        }

                        composable(Routes.SETTINGS) {
                            SettingsScreen(
                                preferences = prefs,
                                onSetDarkTheme = viewModel::setDarkTheme,
                                onSetDefaultLanguage = viewModel::setDefaultLanguage,
                                onSetOfflineMode = viewModel::setOfflineMode,
                                onSetAutoFailover = viewModel::setAutoFailover,
                                onSetCreatorName = viewModel::setCreatorName,
                                onSetTier = viewModel::setSubscriptionTier,
                                onExportSafeBackup = { viewModel.exportSafeBackup(context) }
                            )
                        }

                        composable(Routes.WORKSPACE) { entry ->
                            val toolId = entry.arguments?.getString("toolId").orEmpty()
                            val tool = CreatorToolCatalog.byId(toolId)
                            ToolWorkspaceScreen(
                                tool = tool,
                                activeKey = activeKey,
                                totalKeys = keys.size,
                                defaultLanguage = prefs.defaultLanguage,
                                generationState = generationState,
                                onBack = { navController.popBackStack() },
                                onOpenQuickSwitcher = { showQuickSwitcher = true },
                                onGenerate = { topic, extra, platform, tone, language ->
                                    viewModel.runCreatorTool(
                                        tool = tool,
                                        topic = topic,
                                        extraDetail = extra,
                                        platform = platform,
                                        tone = tone,
                                        language = language
                                    )
                                },
                                onSaveProject = viewModel::markSavedProjectById,
                                onExport = { title, body, meta, format ->
                                    viewModel.exportContent(context, title, body, meta, format)
                                },
                                onCopyFeedback = {}
                            )
                        }
                    }
                }
            }
        }
    }

    if (showQuickSwitcher) {
        QuickKeySwitchSheet(
            keys = keys,
            onSelectKey = viewModel::switchActiveKey,
            onAddNewKey = {
                requestAddKeyDialog = true
                navigateTopLevel(Routes.KEY_VAULT)
            },
            onManageVault = {
                navigateTopLevel(Routes.KEY_VAULT)
            },
            onDismiss = { showQuickSwitcher = false }
        )
    }
}
