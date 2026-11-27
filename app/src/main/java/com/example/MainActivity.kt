package com.example

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedDispatcherOwner
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.StageTab
import com.example.ui.StageViewModel
import com.example.ui.components.CreateCueModal
import com.example.ui.components.NeverlandModal
import com.example.ui.components.StageConsoleHeader
import com.example.ui.screens.CueLibraryScreen
import com.example.ui.screens.MusicAdvisorScreen
import com.example.ui.screens.SoundboardScreen
import com.example.ui.theme.StageAmberContainer
import com.example.ui.theme.StageAmberPrimary
import com.example.ui.theme.StageBorderSubtle
import com.example.ui.theme.StageConsoleSurface
import com.example.ui.theme.StageCueTheme
import com.example.ui.theme.StageObsidian
import com.example.ui.theme.StageTextSecondary
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            StageCueTheme {
                StageCueApp()
            }
        }
    }
}

@Composable
fun StageCueApp(
    viewModel: StageViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val baseContext = LocalContext.current
    val localizedContext = remember(baseContext, uiState.appLanguage) {
        val locale = Locale.forLanguageTag(uiState.appLanguage.code)
        val config = Configuration(baseContext.resources.configuration).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
        baseContext.createConfigurationContext(config)
    }

    val systemDirection = LocalLayoutDirection.current
    val resolvedDirection = when (uiState.rtlOverride) {
        true -> LayoutDirection.Rtl
        false -> LayoutDirection.Ltr
        null -> if (uiState.appLanguage.isRtl) LayoutDirection.Rtl else systemDirection
    }
    val isRtl = resolvedDirection == LayoutDirection.Rtl

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    BackHandler(
        enabled = uiState.isCreateModalOpen ||
            uiState.isNeverlandOpen ||
            uiState.selectedTab != StageTab.ADVISOR
    ) {
        when {
            uiState.isNeverlandOpen -> viewModel.closeNeverlandModal()
            uiState.isCreateModalOpen -> viewModel.closeCreateModal()
            uiState.selectedTab != StageTab.ADVISOR -> viewModel.selectTab(StageTab.ADVISOR)
        }
    }

    val activityResultRegistryOwner = LocalActivityResultRegistryOwner.current
        ?: (baseContext as? ActivityResultRegistryOwner)
    val onBackPressedDispatcherOwner = LocalOnBackPressedDispatcherOwner.current
        ?: (baseContext as? OnBackPressedDispatcherOwner)

    val providedValues = buildList {
        add(LocalContext provides localizedContext)
        add(LocalLayoutDirection provides resolvedDirection)
        if (activityResultRegistryOwner != null) {
            add(LocalActivityResultRegistryOwner provides activityResultRegistryOwner)
        }
        if (onBackPressedDispatcherOwner != null) {
            add(LocalOnBackPressedDispatcherOwner provides onBackPressedDispatcherOwner)
        }
    }.toTypedArray()

    CompositionLocalProvider(*providedValues) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(StageObsidian)
        ) {
            val useNavRail = maxWidth >= 700.dp

            Scaffold(
                containerColor = StageObsidian,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    StageConsoleHeader(
                        activeCount = uiState.activeCueIds.count { !it.startsWith("__") },
                        masterVolume = uiState.masterVolume,
                        appLanguage = uiState.appLanguage,
                        isRtl = isRtl,
                        onVolumeChange = viewModel::setMasterVolume,
                        onStopAll = viewModel::stopAll,
                        onOpenNeverland = viewModel::openNeverlandModal,
                        onToggleRtl = { viewModel.toggleRtl(isRtl) },
                        onSelectLanguage = viewModel::setAppLanguage
                    )
                },
                bottomBar = {
                    if (!useNavRail) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(StageConsoleSurface)
                                .windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            NavigationBar(
                                containerColor = StageConsoleSurface,
                                tonalElevation = 0.dp,
                                windowInsets = WindowInsets(0, 0, 0, 0)
                            ) {
                            NavigationBarItem(
                                selected = uiState.selectedTab == StageTab.ADVISOR,
                                onClick = { viewModel.selectTab(StageTab.ADVISOR) },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = stringResource(R.string.tab_advisor)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(R.string.tab_advisor),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = StageAmberPrimary,
                                    selectedTextColor = StageAmberPrimary,
                                    indicatorColor = StageAmberContainer,
                                    unselectedIconColor = StageTextSecondary,
                                    unselectedTextColor = StageTextSecondary
                                ),
                                modifier = Modifier.testTag("nav_tab_advisor")
                            )
                            NavigationBarItem(
                                selected = uiState.selectedTab == StageTab.SOUNDBOARD,
                                onClick = { viewModel.selectTab(StageTab.SOUNDBOARD) },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Rounded.GridView,
                                        contentDescription = stringResource(R.string.tab_soundboard)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(R.string.tab_soundboard),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = StageAmberPrimary,
                                    selectedTextColor = StageAmberPrimary,
                                    indicatorColor = StageAmberContainer,
                                    unselectedIconColor = StageTextSecondary,
                                    unselectedTextColor = StageTextSecondary
                                ),
                                modifier = Modifier.testTag("nav_tab_soundboard")
                            )
                            NavigationBarItem(
                                selected = uiState.selectedTab == StageTab.LIBRARY,
                                onClick = { viewModel.selectTab(StageTab.LIBRARY) },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Rounded.LibraryMusic,
                                        contentDescription = stringResource(R.string.tab_library)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(R.string.tab_library),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = StageAmberPrimary,
                                    selectedTextColor = StageAmberPrimary,
                                    indicatorColor = StageAmberContainer,
                                    unselectedIconColor = StageTextSecondary,
                                    unselectedTextColor = StageTextSecondary
                                ),
                                modifier = Modifier.testTag("nav_tab_library")
                            )
                        }
                            CreatorFooterBar()
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavRail) {
                        NavigationRail(
                            containerColor = StageConsoleSurface,
                            modifier = Modifier
                                .fillMaxHeight()
                                .windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            NavigationRailItem(
                                selected = uiState.selectedTab == StageTab.ADVISOR,
                                onClick = { viewModel.selectTab(StageTab.ADVISOR) },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = stringResource(R.string.tab_advisor)
                                    )
                                },
                                label = { Text(stringResource(R.string.tab_advisor)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = StageAmberPrimary,
                                    selectedTextColor = StageAmberPrimary,
                                    indicatorColor = StageAmberContainer,
                                    unselectedIconColor = StageTextSecondary,
                                    unselectedTextColor = StageTextSecondary
                                )
                            )
                            NavigationRailItem(
                                selected = uiState.selectedTab == StageTab.SOUNDBOARD,
                                onClick = { viewModel.selectTab(StageTab.SOUNDBOARD) },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Rounded.GridView,
                                        contentDescription = stringResource(R.string.tab_soundboard)
                                    )
                                },
                                label = { Text(stringResource(R.string.tab_soundboard)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = StageAmberPrimary,
                                    selectedTextColor = StageAmberPrimary,
                                    indicatorColor = StageAmberContainer,
                                    unselectedIconColor = StageTextSecondary,
                                    unselectedTextColor = StageTextSecondary
                                )
                            )
                            NavigationRailItem(
                                selected = uiState.selectedTab == StageTab.LIBRARY,
                                onClick = { viewModel.selectTab(StageTab.LIBRARY) },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Rounded.LibraryMusic,
                                        contentDescription = stringResource(R.string.tab_library)
                                    )
                                },
                                label = { Text(stringResource(R.string.tab_library)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = StageAmberPrimary,
                                    selectedTextColor = StageAmberPrimary,
                                    indicatorColor = StageAmberContainer,
                                    unselectedIconColor = StageTextSecondary,
                                    unselectedTextColor = StageTextSecondary
                                )
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            when (uiState.selectedTab) {
                                StageTab.ADVISOR -> {
                                    MusicAdvisorScreen(
                                        messages = uiState.advisorMessages,
                                        isThinking = uiState.isAdvisorThinking,
                                        appLanguage = uiState.appLanguage,
                                        onSendPrompt = viewModel::sendScenePrompt,
                                        onAddRecommendation = viewModel::addRecommendationToSoundboard,
                                        onOpenSoundboard = { viewModel.selectTab(StageTab.SOUNDBOARD) },
                                        onClearChat = viewModel::clearAdvisorChat
                                    )
                                }

                                StageTab.SOUNDBOARD -> {
                                    SoundboardScreen(
                                        cues = uiState.cues,
                                        activeCueIds = uiState.activeCueIds,
                                        selectedFilter = uiState.soundboardFilter,
                                        searchQuery = uiState.searchQuery,
                                        onSelectFilter = viewModel::selectFilter,
                                        onSearchQueryChange = viewModel::updateSearchQuery,
                                        onToggleCue = viewModel::toggleCue,
                                        onCueVolumeChange = viewModel::setCueVolume,
                                        onDeleteCue = viewModel::deleteCue,
                                        onOpenCreateModal = viewModel::openCreateModal
                                    )
                                }

                                StageTab.LIBRARY -> {
                                    CueLibraryScreen(
                                        selectedPack = uiState.selectedLibraryPack,
                                        activeCueIds = uiState.activeCueIds,
                                        onSelectPack = viewModel::selectLibraryPack,
                                        onPreviewPreset = { preset ->
                                            viewModel.previewPreset(
                                                preset = preset,
                                                behavior = preset.defaultBehavior,
                                                previewId = "__lib_${preset.name}__"
                                            )
                                        },
                                        onStopPreview = { preset ->
                                            viewModel.stopPreview("__lib_${preset.name}__")
                                        },
                                        onAddPresetToBoard = viewModel::addPresetFromLibrary
                                    )
                                }
                            }
                        }

                        if (useNavRail) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(StageConsoleSurface)
                                    .windowInsetsPadding(WindowInsets.navigationBars)
                            ) {
                                CreatorFooterBar()
                            }
                        }
                    }
                }
            }

            if (uiState.isCreateModalOpen) {
                CreateCueModal(
                    importedAudio = uiState.importedAudio,
                    isImportingAudio = uiState.isImportingAudio,
                    isPreviewPlaying = uiState.activeCueIds.contains("__preview__"),
                    onDismiss = viewModel::closeCreateModal,
                    onImportAudioUri = viewModel::importAudioFile,
                    onClearImportedAudio = viewModel::clearImportedAudio,
                    onPreviewPreset = { preset, behavior ->
                        viewModel.previewPreset(preset, behavior, "__preview__")
                    },
                    onStopPreview = { viewModel.stopPreview("__preview__") },
                    onSaveCue = viewModel::createCustomCue
                )
            }

            if (uiState.isNeverlandOpen) {
                NeverlandModal(
                    appLanguage = uiState.appLanguage,
                    existingCueIds = uiState.cues.map { it.id }.toSet(),
                    activeCueIds = uiState.activeCueIds,
                    onDismiss = viewModel::closeNeverlandModal,
                    onPreviewCue = { spec ->
                        viewModel.previewPreset(
                            preset = spec.preset,
                            behavior = spec.behavior,
                            previewId = "__neverland_${spec.id}__"
                        )
                    },
                    onStopPreview = { spec ->
                        viewModel.stopPreview("__neverland_${spec.id}__")
                    },
                    onAddCue = viewModel::addNeverlandCue,
                    onLoadAllCues = viewModel::loadAllNeverlandCues
                )
            }
        }
    }
}

@Composable
private fun CreatorFooterBar() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(StageConsoleSurface),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalDivider(color = StageBorderSubtle.copy(alpha = 0.55f), thickness = 1.dp)
        Text(
            text = stringResource(R.string.creator_footer),
            style = MaterialTheme.typography.labelSmall,
            color = StageTextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 5.dp, horizontal = 12.dp)
                .testTag("creator_footer_text")
        )
    }
}
