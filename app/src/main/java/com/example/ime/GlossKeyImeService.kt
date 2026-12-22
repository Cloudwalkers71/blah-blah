package com.example.ime

import android.content.ClipboardManager
import android.content.ComponentCallbacks2
import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.graphics.drawable.ColorDrawable
import android.inputmethodservice.InputMethodService
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.ExtractedTextRequest
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.MainActivity
import com.example.data.KeyboardPreferences
import com.example.data.PreferencesRepository
import com.example.data.SoundProfile
import com.example.data.SupportedLanguage
import com.example.engine.FontImportManager
import com.example.engine.HapticKeyKind
import com.example.engine.HighRefreshRateHelper
import com.example.engine.KeyHapticEngine
import com.example.engine.KeySoundEngine
import com.example.engine.MultilingualDictionary
import com.example.engine.PersonalTypingLearner
import com.example.engine.VoiceTypingController
import com.example.ui.keyboard.GlossKeyBoard
import com.example.ui.theme.GlossKeyTheme
import com.example.ui.theme.GlossThemeId
import com.example.ui.theme.GlossThemes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Real system-wide Android InputMethodService hosting the shared GlossKeyBoard engine.
 * Suspends audio/voice immediately on hide and trims inactive caches under memory pressure.
 */
class GlossKeyImeService : InputMethodService(),
    LifecycleOwner,
    ViewModelStoreOwner,
    SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateController = SavedStateRegistryController.create(this)
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private lateinit var prefsRepo: PreferencesRepository
    private lateinit var soundEngine: KeySoundEngine
    private lateinit var hapticEngine: KeyHapticEngine
    private lateinit var voiceController: VoiceTypingController

    private data class AutoCorrectionRecord(
        val raw: String,
        val corrected: String,
        val delimiter: String
    )

    private var latestPrefs: KeyboardPreferences = KeyboardPreferences()
    private var currentWord by mutableStateOf("")
    private var previousWord by mutableStateOf("")
    private var twoWordsAgo by mutableStateOf("")
    private var lastAutoCorrection: AutoCorrectionRecord? = null
    private val undoneAutoCorrections = LinkedHashSet<String>()
    private var userBoosts by mutableStateOf<Map<String, Int>>(emptyMap())
    private var showEmojiDrawer by mutableStateOf(false)
    private var showVoiceOverlay by mutableStateOf(false)
    private var isSearchAction by mutableStateOf(false)
    private var isKeyboardVisible by mutableStateOf(true)
    private var openAnimTrigger by mutableIntStateOf(0)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val viewModelStore: ViewModelStore get() = store
    override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry

    override fun onCreate() {
        super.onCreate()
        savedStateController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)

        prefsRepo = PreferencesRepository(this)
        soundEngine = KeySoundEngine(this)
        hapticEngine = KeyHapticEngine(this)
        voiceController = VoiceTypingController(this) { spoken ->
            currentInputConnection?.commitText("$spoken ", 1)
            showVoiceOverlay = false
        }

        serviceScope.launch {
            prefsRepo.preferencesFlow.collect { prefs ->
                latestPrefs = prefs
                if (prefs.soundEnabled) soundEngine.warmUp()
                MultilingualDictionary.ensureLoaded(prefs.activeLanguageCode)
                userBoosts = PersonalTypingLearner.loadForLanguage(this@GlossKeyImeService, prefs.activeLanguageCode)
            }
        }
    }

    override fun onCreateInputView(): View {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        HighRefreshRateHelper.applyMaxRefreshRate(window?.window)
        if (latestPrefs.soundEnabled) soundEngine.warmUp()

        val composeView = ComposeView(this).apply {
            setBackgroundColor(AndroidColor.TRANSPARENT)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                val prefs by prefsRepo.preferencesFlow.collectAsState(initial = latestPrefs)
                val voiceState by voiceController.state.collectAsState()
                val voiceRms by voiceController.rmsLevel.collectAsState()
                val themeSpec = GlossThemes.byId(prefs.themeId)
                val fontFamily = remember(prefs.fontId, prefs.customFontPath) {
                    FontImportManager.resolveFontFamily(prefs.fontId, prefs.customFontPath)
                }
                val suggestions = remember(
                    prefs.activeLanguageCode,
                    prefs.autoCorrectEnabled,
                    currentWord,
                    previousWord,
                    twoWordsAgo,
                    userBoosts
                ) {
                    val personalNext = PersonalTypingLearner.getLearnedNextWords(
                        langCode = prefs.activeLanguageCode,
                        previousWord = previousWord,
                        twoWordsAgo = twoWordsAgo
                    )
                    MultilingualDictionary.suggest(
                        code = prefs.activeLanguageCode,
                        currentWord = currentWord,
                        previousWord = previousWord,
                        userBoosts = userBoosts,
                        personalNextWords = personalNext,
                        autoCorrectEnabled = prefs.autoCorrectEnabled,
                        twoWordsAgo = twoWordsAgo
                    )
                }

                GlossKeyTheme(spec = themeSpec) {
                    GlossKeyBoard(
                        prefs = prefs,
                        fontFamily = fontFamily,
                        suggestions = suggestions,
                        voiceState = voiceState,
                        voiceRms = voiceRms,
                        showEmojiDrawer = showEmojiDrawer,
                        showVoiceOverlay = showVoiceOverlay,
                        onCommitText = { text -> commitTextAndTrack(text) },
                        onBackspace = { handleBackspace() },
                        onDeleteWord = { handleDeleteWord() },
                        onEnter = { handleEnter() },
                        onMoveCursor = { delta -> handleCursorMove(delta) },
                        onSuggestionSelected = { word -> applySuggestion(word) },
                        onCycleLanguage = { cycleLanguage(prefs) },
                        onToggleDevanagariScript = {
                            serviceScope.launch {
                                prefsRepo.setDevanagariScriptMode(!prefs.devanagariScriptMode)
                            }
                        },
                        onToggleEmoji = {
                            showVoiceOverlay = false
                            voiceController.stop()
                            showEmojiDrawer = !showEmojiDrawer
                        },
                        onEmojiSelected = { glyph ->
                            currentInputConnection?.commitText(glyph, 1)
                            serviceScope.launch { prefsRepo.pushRecentEmoji(glyph) }
                        },
                        onStartVoice = {
                            showEmojiDrawer = false
                            showVoiceOverlay = true
                            val lang = SupportedLanguage.fromCode(prefs.activeLanguageCode)
                            voiceController.start(lang.speechLocale)
                        },
                        onStopVoice = {
                            voiceController.stop()
                            showVoiceOverlay = false
                        },
                        onPasteClipboard = { pasteSystemClipboard() },
                        onKeyFeedback = { kind ->
                            val lp = latestPrefs
                            if (lp.soundEnabled && lp.soundProfile != SoundProfile.SILENT) {
                                soundEngine.play(lp.soundProfile, lp.soundVolume)
                            }
                            hapticEngine.tick(lp.hapticProfile, lp.hapticDurationMs, lp.hapticStrength, kind)
                        },
                        isTypingWord = currentWord.isNotEmpty(),
                        isSearchAction = isSearchAction,
                        onCycleTheme = {
                            val all = GlossThemeId.entries
                            val next = all[(all.indexOf(prefs.themeId) + 1) % all.size]
                            serviceScope.launch { prefsRepo.setTheme(next) }
                        },
                        onOpenStudio = {
                            val intent = Intent(this@GlossKeyImeService, MainActivity::class.java).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            startActivity(intent)
                        },
                        isVisible = isKeyboardVisible,
                        visibilityTrigger = openAnimTrigger,
                        onDismissKeyboard = { requestHideSelf(0) },
                        modifier = Modifier.navigationBarsPadding()
                    )
                }
            }
        }

        // Make IME window translucent + blurred so the keyboard's glass opacity reveals frosted content behind it
        window?.window?.let { win ->
            win.setBackgroundDrawable(ColorDrawable(AndroidColor.TRANSPARENT))
            win.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            win.setDimAmount(0f)
            win.decorView.setBackgroundColor(AndroidColor.TRANSPARENT)
            win.decorView.setViewTreeLifecycleOwner(this)
            win.decorView.setViewTreeViewModelStoreOwner(this)
            win.decorView.setViewTreeSavedStateRegistryOwner(this)
            HighRefreshRateHelper.applyGlassWindowBlur(win, !latestPrefs.ecoModeEnabled)
        }
        return composeView
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        window?.window?.let { win ->
            win.setBackgroundDrawable(ColorDrawable(AndroidColor.TRANSPARENT))
            win.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            win.setDimAmount(0f)
            win.decorView.setBackgroundColor(AndroidColor.TRANSPARENT)
            win.decorView.findViewById<View>(android.R.id.content)?.setBackgroundColor(AndroidColor.TRANSPARENT)
        }
        HighRefreshRateHelper.applyMaxRefreshRate(window?.window)
        HighRefreshRateHelper.applyGlassWindowBlur(window?.window, !latestPrefs.ecoModeEnabled)
        isSearchAction = ((info?.imeOptions ?: 0) and EditorInfo.IME_MASK_ACTION) == EditorInfo.IME_ACTION_SEARCH
        syncWordBeforeCursor()
        isKeyboardVisible = true
        openAnimTrigger += 1
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        isKeyboardVisible = false
        voiceController.stop()
        showVoiceOverlay = false
        showEmojiDrawer = false
        super.onFinishInputView(finishingInput)
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN) {
            MultilingualDictionary.releaseInactive()
            FontImportManager.clearCache()
        }
    }

    override fun onDestroy() {
        voiceController.stop()
        soundEngine.release()
        serviceScope.cancel()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        store.clear()
        super.onDestroy()
    }

    private fun isCommitDelimiter(text: String): Boolean =
        text == " " || text == "\n" || text == "." || text == "।" || text == "," ||
            text == "!" || text == "?" || text == ";" || text == ":"

    private fun commitTextAndTrack(text: String) {
        val ic = currentInputConnection ?: return
        if (isCommitDelimiter(text)) {
            val lang = latestPrefs.activeLanguageCode
            val allowAuto = latestPrefs.autoCorrectEnabled &&
                lang == SupportedLanguage.ENGLISH.code &&
                currentWord.isNotEmpty()

            val corrected = if (allowAuto) {
                MultilingualDictionary.autoCorrectOnCommit(
                    code = lang,
                    currentWord = currentWord,
                    previousWord = previousWord,
                    userBoosts = userBoosts,
                    undoneRawWords = undoneAutoCorrections,
                    twoWordsAgo = twoWordsAgo
                )
            } else {
                null
            }

            val finalWord = corrected ?: currentWord
            val bridge = if (allowAuto && finalWord.lowercase() !in undoneAutoCorrections) {
                MultilingualDictionary.detectForgottenBridgeWord(
                    code = lang,
                    twoWordsAgo = twoWordsAgo,
                    previousWord = previousWord,
                    committedWord = finalWord
                )
            } else {
                null
            }

            if (corrected != null || bridge != null) {
                val replacement = if (bridge != null) "$bridge $finalWord$text" else "$finalWord$text"
                ic.deleteSurroundingText(currentWord.length, 0)
                ic.commitText(replacement, 1)
                lastAutoCorrection = AutoCorrectionRecord(
                    raw = currentWord,
                    corrected = if (bridge != null) "$bridge $finalWord" else finalWord,
                    delimiter = text
                )
                if (finalWord.isNotBlank()) {
                    PersonalTypingLearner.learnCommit(this, lang, finalWord, previousWord, twoWordsAgo)
                    userBoosts = PersonalTypingLearner.getBoosts(lang)
                }
                twoWordsAgo = bridge ?: previousWord
                previousWord = finalWord
                currentWord = ""
            } else {
                ic.commitText(text, 1)
                lastAutoCorrection = null
                if (currentWord.isNotBlank()) {
                    PersonalTypingLearner.learnCommit(this, lang, currentWord, previousWord, twoWordsAgo)
                    userBoosts = PersonalTypingLearner.getBoosts(lang)
                    twoWordsAgo = previousWord
                    previousWord = currentWord
                }
                currentWord = ""
            }
        } else {
            lastAutoCorrection = null
            ic.commitText(text, 1)
            currentWord += text
        }
    }

    private fun applySuggestion(word: String) {
        val ic = currentInputConnection ?: return
        lastAutoCorrection = null
        if (currentWord.isNotEmpty()) {
            ic.deleteSurroundingText(currentWord.length, 0)
        }
        ic.commitText("$word ", 1)
        val lang = latestPrefs.activeLanguageCode
        PersonalTypingLearner.learnCommit(this, lang, word, previousWord, twoWordsAgo)
        userBoosts = PersonalTypingLearner.getBoosts(lang)
        twoWordsAgo = previousWord
        previousWord = word
        currentWord = ""
    }

    private fun handleBackspace() {
        val ic = currentInputConnection ?: return
        val selected = ic.getSelectedText(0)
        if (!selected.isNullOrEmpty()) {
            lastAutoCorrection = null
            ic.commitText("", 1)
            syncWordBeforeCursor()
            return
        }

        val lastAuto = lastAutoCorrection
        if (lastAuto != null) {
            val replacedFull = lastAuto.corrected + lastAuto.delimiter
            val before = ic.getTextBeforeCursor(replacedFull.length, 0)?.toString()
            if (before == replacedFull) {
                ic.deleteSurroundingText(replacedFull.length, 0)
                ic.commitText(lastAuto.raw, 1)
                if (undoneAutoCorrections.size >= 32) {
                    undoneAutoCorrections.clear()
                }
                undoneAutoCorrections.add(lastAuto.raw.lowercase())
                currentWord = lastAuto.raw
                lastAutoCorrection = null
                return
            }
            lastAutoCorrection = null
        }

        ic.deleteSurroundingText(1, 0)
        if (currentWord.isNotEmpty()) {
            currentWord = currentWord.dropLast(1)
        } else {
            syncWordBeforeCursor()
        }
    }

    private fun handleDeleteWord() {
        val ic = currentInputConnection ?: return
        lastAutoCorrection = null
        val before = ic.getTextBeforeCursor(32, 0)?.toString().orEmpty()
        val trimmedLen = before.trimEnd().length
        val lastSpace = before.substring(0, trimmedLen).lastIndexOf(' ')
        val count = if (lastSpace >= 0) before.length - lastSpace - 1 else before.length
        if (count > 0) ic.deleteSurroundingText(count, 0)
        currentWord = ""
    }

    private fun handleEnter() {
        val ic = currentInputConnection ?: return
        lastAutoCorrection = null
        if (
            latestPrefs.autoCorrectEnabled &&
            latestPrefs.activeLanguageCode == SupportedLanguage.ENGLISH.code &&
            currentWord.isNotEmpty()
        ) {
            val corrected = MultilingualDictionary.autoCorrectOnCommit(
                code = latestPrefs.activeLanguageCode,
                currentWord = currentWord,
                previousWord = previousWord,
                userBoosts = userBoosts,
                undoneRawWords = undoneAutoCorrections,
                twoWordsAgo = twoWordsAgo
            )
            if (corrected != null) {
                ic.deleteSurroundingText(currentWord.length, 0)
                ic.commitText(corrected, 1)
                currentWord = corrected
            }
        }
        val action = currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION)
            ?: EditorInfo.IME_ACTION_NONE
        if (action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
            ic.performEditorAction(action)
        } else {
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
        }
        if (currentWord.isNotBlank()) {
            val lang = latestPrefs.activeLanguageCode
            PersonalTypingLearner.learnCommit(this, lang, currentWord, previousWord, twoWordsAgo)
            userBoosts = PersonalTypingLearner.getBoosts(lang)
            twoWordsAgo = previousWord
            previousWord = currentWord
        }
        currentWord = ""
    }

    private fun handleCursorMove(delta: Int) {
        val ic = currentInputConnection ?: return
        lastAutoCorrection = null
        val extracted = ic.getExtractedText(ExtractedTextRequest(), 0) ?: return
        val target = (extracted.selectionStart + delta).coerceIn(0, extracted.text.length)
        ic.setSelection(target, target)
    }

    private fun pasteSystemClipboard() {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        val text = cm.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString()
        if (!text.isNullOrEmpty()) {
            currentInputConnection?.commitText(text, 1)
        }
    }

    private fun cycleLanguage(prefs: KeyboardPreferences) {
        val enabled = prefs.enabledLanguageCodes
        if (enabled.size <= 1) return
        val idx = enabled.indexOf(prefs.activeLanguageCode)
        val next = enabled[(idx + 1) % enabled.size]
        serviceScope.launch { prefsRepo.setActiveLanguage(next) }
    }

    private fun syncWordBeforeCursor() {
        val before = currentInputConnection?.getTextBeforeCursor(64, 0)?.toString().orEmpty()
        val trailingActive = before.substringAfterLast(' ').substringAfterLast('\n')
        currentWord = trailingActive
        val prior = if (trailingActive.isNotEmpty()) {
            before.dropLast(trailingActive.length).trimEnd()
        } else {
            before.trimEnd()
        }
        val tokens = prior.split(Regex("\\s+")).filter { it.isNotBlank() }
        previousWord = tokens.lastOrNull().orEmpty()
        twoWordsAgo = if (tokens.size >= 2) tokens[tokens.size - 2] else ""
    }
}
