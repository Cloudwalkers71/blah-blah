package com.example.ui.screens

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ClipboardItem
import com.example.data.CloudClipboardRepository
import com.example.data.GlossKeyLocalDatabase
import com.example.data.GuestClipboardEntity
import com.example.data.HapticProfile
import com.example.data.KeyboardPreferences
import com.example.data.PreferencesRepository
import com.example.data.SoundProfile
import com.example.data.SupportedLanguage
import com.example.data.UiState
import com.example.data.UserWordEntity
import com.example.engine.FontImportManager
import com.example.engine.HapticKeyKind
import com.example.engine.ImeStatus
import com.example.engine.ImeStatusHelper
import com.example.engine.KeyHapticEngine
import com.example.engine.KeySoundEngine
import com.example.engine.MultilingualDictionary
import com.example.engine.PersonalTypingLearner
import com.example.engine.VoiceTypingController
import com.example.ui.theme.GlossThemeId
import com.example.ui.theme.KeyboardFontId
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

enum class StudioTab(val label: String) {
    TRY("Try"),
    STUDIO("Studio"),
    CLIPBOARD("Clipboard")
}

@OptIn(ExperimentalCoroutinesApi::class)
class StudioViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    private val appCtx = application.applicationContext
    private val prefsRepo = PreferencesRepository(appCtx)
    private val localDb = GlossKeyLocalDatabase.getInstance(appCtx)
    private val guestDao = localDb.guestClipboardDao()
    private val userWordDao = localDb.userWordDao()

    val soundEngine = KeySoundEngine(appCtx)
    val hapticEngine = KeyHapticEngine(appCtx)

    private var cloudRepo: CloudClipboardRepository? = null

    private val _signedInUid = MutableStateFlow(Firebase.auth.currentUser?.uid)
    val signedInUid: StateFlow<String?> = _signedInUid.asStateFlow()

    private val _signedInEmail = MutableStateFlow(Firebase.auth.currentUser?.email)
    val signedInEmail: StateFlow<String?> = _signedInEmail.asStateFlow()

    private val _activeTab = MutableStateFlow(StudioTab.TRY)
    val activeTab: StateFlow<StudioTab> = _activeTab.asStateFlow()

    private val _imeStatus = MutableStateFlow(ImeStatusHelper.checkStatus(appCtx))
    val imeStatus: StateFlow<ImeStatus> = _imeStatus.asStateFlow()

    private val _prefsLoaded = MutableStateFlow(false)
    val prefsLoaded: StateFlow<Boolean> = _prefsLoaded.asStateFlow()

    private val _showSetupGuide = MutableStateFlow(false)
    val showSetupGuide: StateFlow<Boolean> = _showSetupGuide.asStateFlow()

    private val _snackbar = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbar: SharedFlow<String> = _snackbar.asSharedFlow()

    // Try bar editor state
    private val _testText = MutableStateFlow("Tap or swipe here to test GlossKey ✨")
    val testText: StateFlow<String> = _testText.asStateFlow()

    private val _cursorPos = MutableStateFlow(_testText.value.length)
    val cursorPos: StateFlow<Int> = _cursorPos.asStateFlow()

    private val _showEmojiDrawer = MutableStateFlow(false)
    val showEmojiDrawer: StateFlow<Boolean> = _showEmojiDrawer.asStateFlow()

    private val _showVoiceOverlay = MutableStateFlow(false)
    val showVoiceOverlay: StateFlow<Boolean> = _showVoiceOverlay.asStateFlow()

    private data class AutoCorrectionRecord(
        val raw: String,
        val corrected: String,
        val delimiter: String,
        val startOffset: Int
    )

    private var lastTestAutoCorrection: AutoCorrectionRecord? = null
    private val undoneTestWords = LinkedHashSet<String>()

    private val _userBoosts = PersonalTypingLearner.activeBoosts
    val userBoosts: StateFlow<Map<String, Int>> = _userBoosts

    val voiceController = VoiceTypingController(appCtx) { spoken ->
        insertIntoTestBar("$spoken ")
        _showVoiceOverlay.value = false
    }

    val prefs: StateFlow<KeyboardPreferences> = prefsRepo.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = KeyboardPreferences()
    )

    val guestClips: StateFlow<List<ClipboardItem>> = guestDao.observeAll()
        .map { entities ->
            entities.map {
                ClipboardItem(
                    id = it.id,
                    text = it.text,
                    pinned = it.pinned,
                    sourceDevice = it.sourceDevice,
                    updatedAtMs = it.updatedAtMs,
                    isSynced = false
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val cloudClipsState: StateFlow<UiState<List<ClipboardItem>>> = _signedInUid
        .flatMapLatest { uid ->
            if (uid.isNullOrBlank()) {
                cloudRepo = null
                flowOf<UiState<List<ClipboardItem>>>(UiState.Success(emptyList()))
            } else {
                val repo = cloudRepo ?: CloudClipboardRepository(appCtx).also { cloudRepo = it }
                repo.observeClips(uid)
                    .map<List<ClipboardItem>, UiState<List<ClipboardItem>>> { UiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val rootError = firestoreError ?: error
                        emit(UiState.Error(rootError.message ?: "Failed to sync cloud clipboard"))
                    }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    init {
        viewModelScope.launch {
            prefsRepo.preferencesFlow.collect { p ->
                _prefsLoaded.value = true
                if (p.soundEnabled) soundEngine.warmUp()
                MultilingualDictionary.ensureLoaded(p.activeLanguageCode)
                loadUserBoosts(p.activeLanguageCode)
            }
        }
    }

    private suspend fun loadUserBoosts(langCode: String) {
        PersonalTypingLearner.loadForLanguage(appCtx, langCode)
    }

    fun onAuthStateChanged() {
        val user = Firebase.auth.currentUser
        _signedInUid.value = user?.uid
        _signedInEmail.value = user?.email
        if (user == null) {
            cloudRepo = null
        }
    }

    fun prepareSignOut() {
        cloudRepo = null
        _signedInUid.value = null
        _signedInEmail.value = null
    }

    fun refreshSystemStatus() {
        _imeStatus.value = ImeStatusHelper.checkStatus(appCtx)
    }

    fun openSetupGuide() {
        _showSetupGuide.value = true
    }

    fun completeOnboarding(privacyAccepted: Boolean) {
        _showSetupGuide.value = false
        viewModelScope.launch {
            prefsRepo.setOnboardingCompleted(completed = true, privacyAccepted = privacyAccepted)
        }
    }

    fun selectTab(tab: StudioTab) {
        _activeTab.value = tab
        if (tab != StudioTab.TRY) {
            voiceController.stop()
            _showVoiceOverlay.value = false
        }
    }

    // --- Try bar editing ---
    fun setTestText(value: String, cursor: Int = value.length) {
        lastTestAutoCorrection = null
        _testText.value = value
        _cursorPos.value = cursor.coerceIn(0, value.length)
    }

    fun clearTestText() {
        lastTestAutoCorrection = null
        _testText.value = ""
        _cursorPos.value = 0
    }

    private fun isCommitDelimiter(text: String): Boolean =
        text == " " || text == "\n" || text == "." || text == "," ||
            text == "!" || text == "?" || text == ";" || text == ":"

    fun insertIntoTestBar(text: String) {
        val current = _testText.value
        val pos = _cursorPos.value.coerceIn(0, current.length)
        val p = prefs.value

        if (isCommitDelimiter(text)) {
            val activeWord = currentWordBeforeCursor()
            val prevWord = previousWordBeforeCursor()
            val twoAgo = twoWordsBeforeCursor()
            val allowAuto = p.autoCorrectEnabled &&
                p.activeLanguageCode == SupportedLanguage.ENGLISH.code &&
                activeWord.isNotEmpty()

            val corrected = if (allowAuto) {
                MultilingualDictionary.autoCorrectOnCommit(
                    code = p.activeLanguageCode,
                    currentWord = activeWord,
                    previousWord = prevWord,
                    userBoosts = _userBoosts.value,
                    undoneRawWords = undoneTestWords,
                    twoWordsAgo = twoAgo
                )
            } else {
                null
            }

            val finalWord = corrected ?: activeWord
            val bridge = if (allowAuto && finalWord.lowercase() !in undoneTestWords) {
                MultilingualDictionary.detectForgottenBridgeWord(
                    code = p.activeLanguageCode,
                    twoWordsAgo = twoAgo,
                    previousWord = prevWord,
                    committedWord = finalWord
                )
            } else {
                null
            }

            if (corrected != null || bridge != null) {
                val start = (pos - activeWord.length).coerceAtLeast(0)
                val insertedBody = if (bridge != null) "$bridge $finalWord" else finalWord
                val replacement = insertedBody + text
                val updated = current.substring(0, start) + replacement + current.substring(pos)
                _testText.value = updated
                _cursorPos.value = start + replacement.length
                lastTestAutoCorrection = AutoCorrectionRecord(
                    raw = activeWord,
                    corrected = insertedBody,
                    delimiter = text,
                    startOffset = start
                )
                recordLearnedWord(finalWord, prevWord, twoAgo)
                return
            }

            lastTestAutoCorrection = null
            val updated = current.substring(0, pos) + text + current.substring(pos)
            _testText.value = updated
            _cursorPos.value = pos + text.length
            if (activeWord.isNotBlank()) {
                recordLearnedWord(activeWord, prevWord, twoAgo)
            }
        } else {
            lastTestAutoCorrection = null
            val updated = current.substring(0, pos) + text + current.substring(pos)
            _testText.value = updated
            _cursorPos.value = pos + text.length
        }
    }

    fun backspaceTestBar() {
        val current = _testText.value
        val pos = _cursorPos.value.coerceIn(0, current.length)
        if (pos <= 0 || current.isEmpty()) {
            lastTestAutoCorrection = null
            return
        }

        val lastAuto = lastTestAutoCorrection
        if (lastAuto != null) {
            val replacedFull = lastAuto.corrected + lastAuto.delimiter
            val expectedEnd = lastAuto.startOffset + replacedFull.length
            if (pos == expectedEnd &&
                lastAuto.startOffset >= 0 &&
                expectedEnd <= current.length &&
                current.substring(lastAuto.startOffset, expectedEnd) == replacedFull
            ) {
                val updated = current.substring(0, lastAuto.startOffset) +
                    lastAuto.raw +
                    current.substring(expectedEnd)
                _testText.value = updated
                _cursorPos.value = lastAuto.startOffset + lastAuto.raw.length
                if (undoneTestWords.size >= 32) undoneTestWords.clear()
                undoneTestWords.add(lastAuto.raw.lowercase())
                lastTestAutoCorrection = null
                return
            }
            lastTestAutoCorrection = null
        }

        val updated = current.substring(0, pos - 1) + current.substring(pos)
        _testText.value = updated
        _cursorPos.value = (pos - 1).coerceAtLeast(0)
    }

    fun deleteWordTestBar() {
        lastTestAutoCorrection = null
        val current = _testText.value
        val pos = _cursorPos.value.coerceIn(0, current.length)
        if (pos <= 0) return
        val before = current.substring(0, pos).trimEnd()
        val lastSpace = before.lastIndexOf(' ')
        val newStart = if (lastSpace >= 0) lastSpace + 1 else 0
        _testText.value = current.substring(0, newStart) + current.substring(pos)
        _cursorPos.value = newStart
    }

    fun moveCursorTestBar(delta: Int) {
        lastTestAutoCorrection = null
        _cursorPos.value = (_cursorPos.value + delta).coerceIn(0, _testText.value.length)
    }

    fun currentWordBeforeCursor(): String {
        val before = _testText.value.substring(0, _cursorPos.value.coerceIn(0, _testText.value.length))
        return before.substringAfterLast(' ').substringAfterLast('\n')
    }

    fun previousWordBeforeCursor(): String {
        val rawBefore = _testText.value.substring(0, _cursorPos.value.coerceIn(0, _testText.value.length))
        val active = currentWordBeforeCursor()
        val beforeActive = if (active.isNotEmpty()) {
            rawBefore.dropLast(active.length).trimEnd()
        } else {
            rawBefore.trimEnd()
        }
        return beforeActive.substringAfterLast(' ').substringAfterLast('\n')
    }

    fun twoWordsBeforeCursor(): String {
        val rawBefore = _testText.value.substring(0, _cursorPos.value.coerceIn(0, _testText.value.length))
        val active = currentWordBeforeCursor()
        val beforeActive = if (active.isNotEmpty()) {
            rawBefore.dropLast(active.length).trimEnd()
        } else {
            rawBefore.trimEnd()
        }
        val prev = beforeActive.substringAfterLast(' ').substringAfterLast('\n')
        if (prev.isEmpty()) return ""
        val beforePrev = beforeActive.dropLast(prev.length).trimEnd()
        return beforePrev.substringAfterLast(' ').substringAfterLast('\n')
    }

    fun applySuggestionToTestBar(word: String) {
        lastTestAutoCorrection = null
        val prevWord = previousWordBeforeCursor()
        val twoAgo = twoWordsBeforeCursor()
        val current = _testText.value
        val pos = _cursorPos.value.coerceIn(0, current.length)
        val activeWord = currentWordBeforeCursor()
        val start = (pos - activeWord.length).coerceAtLeast(0)
        val updated = current.substring(0, start) + "$word " + current.substring(pos)
        _testText.value = updated
        _cursorPos.value = start + word.length + 1
        recordLearnedWord(word, prevWord, twoAgo)
    }

    val typingStyleSummary = PersonalTypingLearner.styleSummary

    fun resetLearnedTypingData() {
        val lang = prefs.value.activeLanguageCode
        viewModelScope.launch {
            PersonalTypingLearner.clearLearnedData(appCtx, lang)
            emitMessage("Learned typing style cleared")
        }
    }

    private fun recordLearnedWord(word: String, previousWord: String = "", twoWordsAgo: String = "") {
        val lang = prefs.value.activeLanguageCode
        PersonalTypingLearner.learnCommit(appCtx, lang, word, previousWord, twoWordsAgo)
    }

    fun toggleEmojiDrawer() {
        _showVoiceOverlay.value = false
        voiceController.stop()
        _showEmojiDrawer.value = !_showEmojiDrawer.value
    }

    fun startVoiceTyping() {
        _showEmojiDrawer.value = false
        _showVoiceOverlay.value = true
        val lang = SupportedLanguage.fromCode(prefs.value.activeLanguageCode)
        voiceController.start(lang.speechLocale)
    }

    fun stopVoiceTyping() {
        voiceController.stop()
        _showVoiceOverlay.value = false
    }

    fun pushRecentEmoji(glyph: String) {
        viewModelScope.launch { prefsRepo.pushRecentEmoji(glyph) }
    }

    // --- Keyboard Customization ---
    fun setTheme(id: GlossThemeId) { viewModelScope.launch { prefsRepo.setTheme(id) } }
    fun setKeyboardOpacity(value: Float) { viewModelScope.launch { prefsRepo.setKeyboardOpacity(value) } }
    fun cycleTheme() {
        val all = GlossThemeId.entries
        val idx = all.indexOf(prefs.value.themeId)
        val next = all[(idx + 1) % all.size]
        setTheme(next)
        emitMessage("Theme: ${next.displayName}")
    }
    fun setTintStrength(v: Float) { viewModelScope.launch { prefsRepo.setTintStrength(v) } }
    fun setGlossIntensity(v: Float) { viewModelScope.launch { prefsRepo.setGlossIntensity(v) } }
    fun setRimGlow(enabled: Boolean) { viewModelScope.launch { prefsRepo.setRimGlow(enabled) } }
    fun setShowNumberRow(enabled: Boolean) { viewModelScope.launch { prefsRepo.setShowNumberRow(enabled) } }
    fun setShowNumericHints(enabled: Boolean) { viewModelScope.launch { prefsRepo.setShowNumericHints(enabled) } }
    fun setKeyPopupEnabled(enabled: Boolean) { viewModelScope.launch { prefsRepo.setKeyPopupEnabled(enabled) } }
    fun setTypingRipples(enabled: Boolean) { viewModelScope.launch { prefsRepo.setTypingRipples(enabled) } }
    fun setCornerRadius(dp: Float) { viewModelScope.launch { prefsRepo.setCornerRadius(dp) } }
    fun setKeyHeight(dp: Float) { viewModelScope.launch { prefsRepo.setKeyHeight(dp) } }
    fun setEcoMode(enabled: Boolean) { viewModelScope.launch { prefsRepo.setEcoMode(enabled) } }
    fun setAutoCorrect(enabled: Boolean) { viewModelScope.launch { prefsRepo.setAutoCorrect(enabled) } }
    fun setGestureTyping(enabled: Boolean) { viewModelScope.launch { prefsRepo.setGestureTyping(enabled) } }
    fun setDevanagariScriptMode(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDevanagariScriptMode(enabled) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setSoundEnabled(enabled) }
        if (enabled) {
            soundEngine.warmUp()
            soundEngine.play(prefs.value.soundProfile, prefs.value.soundVolume)
        }
    }

    fun setSoundProfile(profile: SoundProfile) {
        viewModelScope.launch { prefsRepo.setSoundProfile(profile) }
        if (prefs.value.soundEnabled && profile != SoundProfile.SILENT) {
            soundEngine.play(profile, prefs.value.soundVolume)
        }
    }

    fun setSoundVolume(vol: Float) {
        viewModelScope.launch { prefsRepo.setSoundVolume(vol) }
    }

    fun previewSound() {
        val p = prefs.value
        if (!p.soundEnabled) {
            viewModelScope.launch { prefsRepo.setSoundEnabled(true) }
        }
        soundEngine.warmUp()
        soundEngine.play(p.soundProfile, p.soundVolume)
    }

    fun setHapticProfile(profile: HapticProfile) {
        viewModelScope.launch { prefsRepo.setHapticProfile(profile) }
        hapticEngine.tick(profile, prefs.value.hapticDurationMs, prefs.value.hapticStrength, HapticKeyKind.CONFIRM)
    }

    fun setHapticDuration(ms: Int) {
        viewModelScope.launch { prefsRepo.setHapticDuration(ms) }
    }

    fun setHapticStrength(value: Float) {
        viewModelScope.launch { prefsRepo.setHapticStrength(value) }
    }

    fun previewHaptic() {
        val p = prefs.value
        hapticEngine.tick(p.hapticProfile, p.hapticDurationMs, p.hapticStrength, HapticKeyKind.CONFIRM)
    }

    fun triggerKeyFeedback(kind: HapticKeyKind = HapticKeyKind.CHAR) {
        val p = prefs.value
        if (p.soundEnabled && p.soundProfile != SoundProfile.SILENT) {
            soundEngine.play(p.soundProfile, p.soundVolume)
        }
        hapticEngine.tick(p.hapticProfile, p.hapticDurationMs, p.hapticStrength, kind)
    }

    fun setFont(id: KeyboardFontId) {
        viewModelScope.launch { prefsRepo.setFont(id) }
    }

    fun importCustomFont(uri: Uri) {
        viewModelScope.launch {
            val result = FontImportManager.importFont(appCtx, uri)
            result.onSuccess { imported ->
                prefsRepo.setCustomFont(imported.path, imported.displayName)
                emitMessage("Applied font: ${imported.displayName}")
            }.onFailure { err ->
                emitMessage(err.message ?: "Invalid font file.")
            }
        }
    }

    fun setActiveLanguage(code: String) {
        viewModelScope.launch { prefsRepo.setActiveLanguage(code) }
    }

    fun cycleLanguage() {
        val p = prefs.value
        val list = p.enabledLanguageCodes
        if (list.size <= 1) return
        val idx = list.indexOf(p.activeLanguageCode)
        val next = list[(idx + 1) % list.size]
        setActiveLanguage(next)
        val lang = SupportedLanguage.fromCode(next)
        emitMessage("Language: ${lang.displayName} (${lang.nativeName})")
    }

    fun toggleLanguageEnabled(code: String) {
        viewModelScope.launch { prefsRepo.toggleLanguageEnabled(code) }
    }

    fun dismissActivationBanner() {
        viewModelScope.launch { prefsRepo.setActivationBannerDismissed(true) }
    }

    // --- Clipboard Actions (Guest Room OR Authenticated Cloud Firestore) ---
    fun saveClip(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val uid = _signedInUid.value
        viewModelScope.launch {
            if (!uid.isNullOrBlank()) {
                val repo = cloudRepo ?: CloudClipboardRepository(appCtx).also { cloudRepo = it }
                repo.addClip(trimmed)
                    .onSuccess { emitMessage("Saved & synced to Cloud Clipboard") }
                    .onFailure { emitMessage(it.message ?: "Cloud save failed") }
            } else {
                val now = System.currentTimeMillis()
                guestDao.upsert(
                    GuestClipboardEntity(
                        id = "guest_${UUID.randomUUID().toString().replace("-", "").take(16)}",
                        text = trimmed.take(10000),
                        pinned = false,
                        sourceDevice = "This device (Local)",
                        createdAtMs = now,
                        updatedAtMs = now
                    )
                )
                emitMessage("Saved locally (Guest Mode)")
            }
        }
    }

    fun togglePin(item: ClipboardItem) {
        val uid = _signedInUid.value
        viewModelScope.launch {
            if (!uid.isNullOrBlank() && item.isSynced) {
                val repo = cloudRepo ?: CloudClipboardRepository(appCtx).also { cloudRepo = it }
                repo.togglePin(item.id, !item.pinned)
                    .onFailure { emitMessage(it.message ?: "Could not update pin") }
            } else {
                guestDao.updatePin(item.id, !item.pinned, System.currentTimeMillis())
            }
        }
    }

    fun deleteClip(item: ClipboardItem) {
        val uid = _signedInUid.value
        viewModelScope.launch {
            if (!uid.isNullOrBlank() && item.isSynced) {
                val repo = cloudRepo ?: CloudClipboardRepository(appCtx).also { cloudRepo = it }
                repo.deleteClip(item.id)
                    .onSuccess { emitMessage("Deleted cloud clip") }
                    .onFailure { emitMessage(it.message ?: "Could not delete clip") }
            } else {
                guestDao.deleteById(item.id)
                emitMessage("Deleted local clip")
            }
        }
    }

    fun uploadGuestClipsToCloud() {
        val uid = _signedInUid.value ?: return
        viewModelScope.launch {
            val localItems = guestDao.getAllOnce()
            if (localItems.isEmpty()) {
                emitMessage("No local clips to upload")
                return@launch
            }
            val repo = cloudRepo ?: CloudClipboardRepository(appCtx).also { cloudRepo = it }
            repo.importGuestClips(localItems)
                .onSuccess { count ->
                    guestDao.clearAll()
                    emitMessage("Synced $count local clip(s) to Cloud")
                }
                .onFailure { err ->
                    emitMessage(err.message ?: "Sync failed")
                }
        }
    }

    fun pasteLatestClipboardIntoTestBar() {
        val cm = appCtx.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val sysClip = cm?.primaryClip?.getItemAt(0)?.coerceToText(appCtx)?.toString()
        val fallback = (cloudClipsState.value as? UiState.Success)?.data?.firstOrNull()?.text
            ?: guestClips.value.firstOrNull()?.text
        val toPaste = sysClip?.takeIf { it.isNotBlank() } ?: fallback
        if (!toPaste.isNullOrEmpty()) {
            insertIntoTestBar(toPaste)
            emitMessage("Pasted clip into test bar")
        } else {
            emitMessage("Clipboard is empty")
        }
    }

    fun copyToSystemClipboard(text: String) {
        val cm = appCtx.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        cm.setPrimaryClip(ClipData.newPlainText("GlossKey", text))
        emitMessage("Copied to device clipboard")
    }

    fun emitMessage(msg: String) {
        _snackbar.tryEmit(msg)
    }

    override fun onCleared() {
        voiceController.stop()
        soundEngine.release()
        super.onCleared()
    }
}
