package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.attemptAutoSignIn
import com.example.engine.HighRefreshRateHelper
import com.example.engine.ImeStatusHelper
import com.example.ui.screens.ClipboardHubScreen
import com.example.ui.screens.CustomizeStudioScreen
import com.example.ui.screens.SetDefaultKeyboardDialog
import com.example.ui.screens.SetupOnboardingScreen
import com.example.ui.screens.SplashVideoScreen
import com.example.ui.screens.StudioTab
import com.example.ui.screens.StudioViewModel
import com.example.ui.screens.TryKeyboardScreen
import com.example.ui.theme.GlossKeyTheme
import com.example.ui.theme.GlossThemes
import com.example.ui.theme.LocalGlossTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        HighRefreshRateHelper.applyMaxRefreshRate(window)
        setContent {
            GlossKeyApp()
        }
    }

    override fun onResume() {
        super.onResume()
        HighRefreshRateHelper.applyMaxRefreshRate(window)
    }
}

@Composable
fun GlossKeyApp(
    viewModel: StudioViewModel = viewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val prefsLoaded by viewModel.prefsLoaded.collectAsStateWithLifecycle()
    val showSetupGuide by viewModel.showSetupGuide.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val imeStatus by viewModel.imeStatus.collectAsStateWithLifecycle()
    val themeSpec = remember(prefs.themeId) {
        GlossThemes.byId(prefs.themeId)
    }

    var showSplash by remember { mutableStateOf(true) }
    var showDefaultPrompt by remember { mutableStateOf(false) }
    var dismissedDefaultPrompt by remember { mutableStateOf(false) }

    // Automatically pop up the "Set GlossKey as Default" dialog once onboarding is done if not yet default
    LaunchedEffect(showSplash, prefsLoaded, prefs.onboardingCompleted, showSetupGuide, imeStatus.isSelected, dismissedDefaultPrompt) {
        if (!showSplash && prefsLoaded && prefs.onboardingCompleted && !showSetupGuide && !imeStatus.isSelected && !dismissedDefaultPrompt) {
            showDefaultPrompt = true
        } else if (imeStatus.isSelected) {
            showDefaultPrompt = false
        }
    }

    // Observe Firebase Auth changes
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener {
            viewModel.onAuthStateChanged()
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    // Silent Credential Manager auto sign-in on startup (never forces login — Guest Mode stays open!)
    LaunchedEffect(Unit) {
        val cm = CredentialManager.create(context)
        attemptAutoSignIn(
            context = context,
            credentialManager = cm,
            scope = scope,
            onAuthSuccess = { viewModel.onAuthStateChanged() },
            onUnauthenticated = { viewModel.onAuthStateChanged() }
        )
    }

    // Refresh IME enabled/default status whenever user returns from Android Settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshSystemStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Snackbar messages
    LaunchedEffect(Unit) {
        viewModel.snackbar.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Zero-permission SAF font file picker (.ttf / .otf)
    val fontPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importCustomFont(uri)
        }
    }

    // Runtime RECORD_AUDIO permission for on-device voice typing
    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.startVoiceTyping()
        } else {
            viewModel.emitMessage(context.getString(R.string.error_mic_permission))
        }
    }

    val startVoiceWithPermission: () -> Unit = {
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            viewModel.startVoiceTyping()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    BackHandler(enabled = activeTab != StudioTab.TRY) {
        viewModel.selectTab(StudioTab.TRY)
    }

    val view = LocalView.current
    SideEffect {
        val window = (view.context as? android.app.Activity)?.window ?: return@SideEffect
        val controller = WindowInsetsControllerCompat(window, view)
        val useLightBars = !showSplash && themeSpec.isLight
        controller.isAppearanceLightStatusBars = useLightBars
        controller.isAppearanceLightNavigationBars = useLightBars
    }

    GlossKeyTheme(spec = themeSpec) {
        val theme = LocalGlossTheme.current
        if (showSplash) {
            SplashVideoScreen(
                onFinished = { showSplash = false }
            )
            return@GlossKeyTheme
        }

        if (!prefsLoaded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(theme.surface)
            )
            return@GlossKeyTheme
        }

        if (!prefs.onboardingCompleted || showSetupGuide) {
            SetupOnboardingScreen(
                viewModel = viewModel,
                prefs = prefs,
                imeStatus = imeStatus,
                onFinished = { viewModel.selectTab(StudioTab.TRY) }
            )
            return@GlossKeyTheme
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(theme.surface)
        ) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = theme.surface,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useRail) {
                        Column {
                            HorizontalDivider(
                                thickness = 0.5.dp,
                                color = theme.textSecondary.copy(alpha = if (theme.isLight) 0.12f else 0.14f)
                            )
                            NavigationBar(
                                containerColor = theme.surface,
                                tonalElevation = 0.dp,
                                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                            ) {
                                StudioTab.entries.forEach { tab ->
                                    val selected = tab == activeTab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(tab) },
                                        icon = {
                                            Icon(
                                                imageVector = tabIcon(tab, selected),
                                                contentDescription = tabLabel(tab)
                                            )
                                        },
                                        label = { Text(tabLabel(tab)) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = theme.primary,
                                            selectedTextColor = theme.primary,
                                            indicatorColor = theme.primary.copy(alpha = 0.12f),
                                            unselectedIconColor = theme.textSecondary,
                                            unselectedTextColor = theme.textSecondary
                                        ),
                                        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                    )
                                }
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
                            containerColor = theme.keyboardDeckBottom
                        ) {
                            StudioTab.entries.forEach { tab ->
                                val selected = tab == activeTab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab, selected),
                                            contentDescription = tabLabel(tab)
                                        )
                                    },
                                    label = { Text(tabLabel(tab)) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = theme.primary,
                                        selectedTextColor = theme.primary,
                                        indicatorColor = theme.primary.copy(alpha = 0.16f),
                                        unselectedIconColor = theme.textSecondary,
                                        unselectedTextColor = theme.textSecondary
                                    ),
                                    modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        AnimatedContent(
                            targetState = activeTab,
                            transitionSpec = {
                                if (prefs.ecoModeEnabled) {
                                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                                } else {
                                    val forward = targetState.ordinal > initialState.ordinal
                                    (fadeIn(tween(220)) +
                                        slideInHorizontally(spring(dampingRatio = 0.85f, stiffness = 480f)) {
                                            if (forward) it / 8 else -it / 8
                                        } +
                                        scaleIn(tween(220), initialScale = 0.975f)) togetherWith
                                        (fadeOut(tween(150)) +
                                            slideOutHorizontally(tween(170)) {
                                                if (forward) -it / 10 else it / 10
                                            })
                                }
                            },
                            label = "studioTabTransition"
                        ) { tab ->
                            when (tab) {
                                StudioTab.TRY -> TryKeyboardScreen(
                                    viewModel = viewModel,
                                    prefs = prefs,
                                    imeStatus = imeStatus,
                                    onRequestMicAndStartVoice = startVoiceWithPermission
                                )
                                StudioTab.STUDIO -> CustomizeStudioScreen(
                                    viewModel = viewModel,
                                    prefs = prefs,
                                    onPickCustomFont = {
                                        fontPickerLauncher.launch(
                                            arrayOf("font/ttf", "font/otf", "application/x-font-ttf", "application/octet-stream", "*/*")
                                        )
                                    }
                                )
                                StudioTab.CLIPBOARD -> ClipboardHubScreen(
                                    viewModel = viewModel,
                                    onInsertedIntoTryBar = {
                                        viewModel.emitMessage("Inserted into Try Keyboard Bar")
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (showDefaultPrompt) {
                SetDefaultKeyboardDialog(
                    imeStatus = imeStatus,
                    onEnableClick = { ImeStatusHelper.openInputMethodSettings(context) },
                    onSwitchDefaultClick = { ImeStatusHelper.showInputMethodPicker(context) },
                    onDismiss = {
                        showDefaultPrompt = false
                        dismissedDefaultPrompt = true
                    }
                )
            }
        }
    }
}

private fun tabIcon(tab: StudioTab, selected: Boolean) = when (tab) {
    StudioTab.TRY -> if (selected) Icons.Filled.Keyboard else Icons.Outlined.Keyboard
    StudioTab.STUDIO -> if (selected) Icons.Filled.Palette else Icons.Outlined.Palette
    StudioTab.CLIPBOARD -> if (selected) Icons.Filled.ContentPaste else Icons.Outlined.ContentPaste
}

@Composable
private fun tabLabel(tab: StudioTab): String = when (tab) {
    StudioTab.TRY -> stringResource(R.string.tab_try)
    StudioTab.STUDIO -> stringResource(R.string.tab_studio)
    StudioTab.CLIPBOARD -> stringResource(R.string.tab_clipboard)
}
