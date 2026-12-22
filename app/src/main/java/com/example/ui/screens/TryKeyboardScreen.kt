package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.KeyboardPreferences
import com.example.data.SupportedLanguage
import com.example.engine.FontImportManager
import com.example.engine.HighRefreshRateHelper
import com.example.engine.ImeStatus
import com.example.engine.ImeStatusHelper
import android.os.Build
import androidx.compose.ui.draw.blur
import com.example.engine.MultilingualDictionary
import com.example.engine.PersonalTypingLearner
import com.example.ui.keyboard.GlossKeyBoard
import com.example.ui.theme.LocalGlossTheme
import com.example.ui.theme.NotoSansDevanagariFontFamily

@Composable
fun TryKeyboardScreen(
    viewModel: StudioViewModel,
    prefs: KeyboardPreferences,
    imeStatus: ImeStatus,
    onRequestMicAndStartVoice: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalGlossTheme.current
    val context = LocalContext.current

    val testText by viewModel.testText.collectAsStateWithLifecycle()
    val cursorPos by viewModel.cursorPos.collectAsStateWithLifecycle()
    val showEmoji by viewModel.showEmojiDrawer.collectAsStateWithLifecycle()
    val showVoice by viewModel.showVoiceOverlay.collectAsStateWithLifecycle()
    val userBoosts by viewModel.userBoosts.collectAsStateWithLifecycle()
    val voiceState by viewModel.voiceController.state.collectAsStateWithLifecycle()
    val voiceRms by viewModel.voiceController.rmsLevel.collectAsStateWithLifecycle()

    val fontFamily = remember(prefs.fontId, prefs.customFontPath) {
        FontImportManager.resolveFontFamily(prefs.fontId, prefs.customFontPath)
    }
    val activeLang = remember(prefs.activeLanguageCode) {
        SupportedLanguage.fromCode(prefs.activeLanguageCode)
    }
    val suggestions = remember(
        prefs.activeLanguageCode,
        prefs.autoCorrectEnabled,
        testText,
        cursorPos,
        userBoosts
    ) {
        val prevWord = viewModel.previousWordBeforeCursor()
        val twoAgo = viewModel.twoWordsBeforeCursor()
        val personalNext = PersonalTypingLearner.getLearnedNextWords(
            langCode = prefs.activeLanguageCode,
            previousWord = prevWord,
            twoWordsAgo = twoAgo
        )
        MultilingualDictionary.suggest(
            code = prefs.activeLanguageCode,
            currentWord = viewModel.currentWordBeforeCursor(),
            previousWord = prevWord,
            userBoosts = userBoosts,
            personalNextWords = personalNext,
            autoCorrectEnabled = prefs.autoCorrectEnabled,
            twoWordsAgo = twoAgo
        )
    }
    val hairline = theme.textSecondary.copy(alpha = if (theme.isLight) 0.14f else 0.16f)

    Column(modifier = modifier.fillMaxSize()) {
        // Calm, spacious composer area
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Minimal Editorial Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "GlossKey",
                            style = MaterialTheme.typography.headlineLarge,
                            color = theme.textPrimary
                        )
                        Text(
                            text = "${prefs.themeId.displayName} · ${activeLang.nativeName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = theme.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { HighRefreshRateHelper.openCloudwalkersHome(context) }
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                            .testTag("hero_cloudwalkers_logo")
                    ) {
                        Text(
                            text = "Made by",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = theme.textSecondary.copy(alpha = 0.78f),
                            maxLines = 1
                        )
                        Image(
                            painter = painterResource(R.drawable.cloudwalkers_logo),
                            contentDescription = "Made by Cloudwalkers logo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.height(17.dp)
                        )
                    }
                }

                // Quiet Activation Strip (shown only if not yet set as default)
                AnimatedVisibility(visible = !imeStatus.isSelected && !prefs.activationBannerDismissed) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(theme.surfaceElevated)
                            .border(0.75.dp, hairline, RoundedCornerShape(18.dp))
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Use GlossKey everywhere",
                                style = MaterialTheme.typography.titleMedium,
                                color = theme.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { viewModel.dismissActivationBanner() },
                                modifier = Modifier.testTag("activation_dismiss_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = stringResource(R.string.cd_close_panel),
                                    tint = theme.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (imeStatus.isEnabled) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(theme.success.copy(alpha = 0.12f))
                                        .padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(Icons.Filled.CheckCircle, null, tint = theme.success, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Enabled", color = theme.success, style = MaterialTheme.typography.labelLarge)
                                }
                            } else {
                                Button(
                                    onClick = { ImeStatusHelper.openInputMethodSettings(context) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = theme.primary,
                                        contentColor = theme.onPrimary
                                    ),
                                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("enable_keyboard_button")
                                ) {
                                    Text("Enable", maxLines = 1)
                                }
                            }
                            OutlinedButton(
                                onClick = { ImeStatusHelper.showInputMethodPicker(context) },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    0.75.dp,
                                    if (imeStatus.isEnabled) theme.primary else hairline
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("switch_keyboard_button")
                            ) {
                                Text(
                                    text = "Set Default",
                                    color = if (imeStatus.isEnabled) theme.primary else theme.textPrimary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Minimal Composer Canvas
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(theme.surfaceElevated)
                        .border(0.75.dp, hairline, RoundedCornerShape(20.dp))
                ) {
                    val displayText = remember(testText, cursorPos) {
                        val safePos = cursorPos.coerceIn(0, testText.length)
                        testText.substring(0, safePos) + "│" + testText.substring(safePos)
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(106.dp)
                            .padding(horizontal = 18.dp, vertical = 16.dp)
                            .testTag("try_text_display")
                    ) {
                        Text(
                            text = if (testText.isEmpty()) "Type, glide, or speak to test…" else displayText,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = if (activeLang.isDevanagari) NotoSansDevanagariFontFamily else fontFamily,
                                fontSize = 17.sp,
                                lineHeight = 24.sp
                            ),
                            color = if (testText.isEmpty()) theme.textSecondary.copy(alpha = 0.55f) else theme.textPrimary,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    HorizontalDivider(thickness = 0.5.dp, color = hairline)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MinimalLangChip("EN", activeLang.code == "en") {
                                viewModel.setActiveLanguage("en")
                                viewModel.setTestText("hell")
                            }
                            MinimalLangChip("नेपाली", activeLang.code == "ne") {
                                viewModel.setActiveLanguage("ne")
                                viewModel.setTestText("namaste")
                            }
                            MinimalLangChip("हिन्दी", activeLang.code == "hi") {
                                viewModel.setActiveLanguage("hi")
                                viewModel.setTestText("shukriya")
                            }
                            MinimalLangChip("ES", activeLang.code == "es") {
                                viewModel.setActiveLanguage("es")
                                viewModel.setTestText("buenos ")
                            }
                            MinimalLangChip("FR", activeLang.code == "fr") {
                                viewModel.setActiveLanguage("fr")
                                viewModel.setTestText("bonjour ")
                            }
                            MinimalLangChip("DE", activeLang.code == "de") {
                                viewModel.setActiveLanguage("de")
                                viewModel.setTestText("guten ")
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { if (testText.isNotBlank()) viewModel.saveClip(testText) },
                                modifier = Modifier.testTag("try_save_clip_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.BookmarkAdd,
                                    contentDescription = "Save text to clipboard",
                                    tint = theme.textSecondary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            IconButton(
                                onClick = { viewModel.clearTestText() },
                                modifier = Modifier.testTag("try_clear_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Clear,
                                    contentDescription = stringResource(R.string.cd_clear_test),
                                    tint = theme.textSecondary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }

                // Quiet active status note
                if (imeStatus.isSelected) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(RoundedCornerShape(50))
                                .background(theme.success)
                        )
                        Text(
                            text = "Active default keyboard",
                            style = MaterialTheme.typography.bodySmall,
                            color = theme.textSecondary
                        )
                    }
                }
            }
        }

        // Docked Live Interactive GlossKey Keyboard over frosted blurred backdrop
        Box(modifier = Modifier.fillMaxWidth()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !prefs.ecoModeEnabled) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .blur(26.dp)
                        .background(
                            androidx.compose.ui.graphics.Brush.verticalGradient(
                                listOf(
                                    theme.ambientOrb1.copy(alpha = 0.28f),
                                    theme.ambientOrb2.copy(alpha = 0.22f),
                                    theme.keyboardDeckBottom.copy(alpha = 0.36f)
                                )
                            )
                        )
                )
            }
            GlossKeyBoard(
                prefs = prefs,
                fontFamily = fontFamily,
                suggestions = suggestions,
                voiceState = voiceState,
                voiceRms = voiceRms,
                showEmojiDrawer = showEmoji,
                showVoiceOverlay = showVoice,
                onCommitText = { viewModel.insertIntoTestBar(it) },
                onBackspace = { viewModel.backspaceTestBar() },
                onDeleteWord = { viewModel.deleteWordTestBar() },
                onEnter = { viewModel.insertIntoTestBar("\n") },
                onMoveCursor = { viewModel.moveCursorTestBar(it) },
                onSuggestionSelected = { viewModel.applySuggestionToTestBar(it) },
                onCycleLanguage = { viewModel.cycleLanguage() },
                onToggleDevanagariScript = {
                    viewModel.setDevanagariScriptMode(!prefs.devanagariScriptMode)
                },
                onToggleEmoji = { viewModel.toggleEmojiDrawer() },
                onEmojiSelected = { glyph ->
                    viewModel.insertIntoTestBar(glyph)
                    viewModel.pushRecentEmoji(glyph)
                },
                onStartVoice = onRequestMicAndStartVoice,
                onStopVoice = { viewModel.stopVoiceTyping() },
                onPasteClipboard = { viewModel.pasteLatestClipboardIntoTestBar() },
                onKeyFeedback = { kind -> viewModel.triggerKeyFeedback(kind) },
                isTypingWord = testText.substring(0, cursorPos.coerceIn(0, testText.length))
                    .substringAfterLast(' ')
                    .substringAfterLast('\n')
                    .isNotEmpty(),
                onCycleTheme = { viewModel.cycleTheme() },
                onOpenStudio = { viewModel.selectTab(StudioTab.STUDIO) }
            )
        }
    }
}

@Composable
private fun MinimalLangChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    val theme = LocalGlossTheme.current
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (active) theme.primary.copy(alpha = if (theme.isLight) 0.14f else 0.18f)
                else Color.Transparent
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
            color = if (active) theme.primary else theme.textSecondary,
            maxLines = 1
        )
    }
}
