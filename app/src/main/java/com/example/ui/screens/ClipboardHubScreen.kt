package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPasteGo
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.ClipboardItem
import com.example.data.UiState
import com.example.data.onGoogleSignInClicked
import com.example.data.signOutWithCleanup
import com.example.ui.theme.LocalGlossTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ClipboardHubScreen(
    viewModel: StudioViewModel,
    onInsertedIntoTryBar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalGlossTheme.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val uid by viewModel.signedInUid.collectAsStateWithLifecycle()
    val email by viewModel.signedInEmail.collectAsStateWithLifecycle()
    val guestClips by viewModel.guestClips.collectAsStateWithLifecycle()
    val cloudState by viewModel.cloudClipsState.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var newClipText by remember { mutableStateOf("") }
    var authLoading by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    val isSignedIn = !uid.isNullOrBlank()
    val cloudClips = (cloudState as? UiState.Success)?.data.orEmpty()
    val allClips = if (isSignedIn) cloudClips else guestClips

    val filtered = remember(allClips, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) allClips
        else allClips.filter { it.text.lowercase().contains(q) }
    }

    val hairline = theme.textSecondary.copy(alpha = if (theme.isLight) 0.14f else 0.16f)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 620.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Clipboard",
                style = MaterialTheme.typography.displayLarge,
                color = theme.textPrimary
            )
        }

        // Auth / Sync Status Card
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(theme.surfaceElevated)
                    .border(0.75.dp, hairline, RoundedCornerShape(18.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (isSignedIn) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
                        contentDescription = null,
                        tint = if (isSignedIn) theme.success else theme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isSignedIn) "Cloud Sync Active" else stringResource(R.string.guest_mode_label),
                            style = MaterialTheme.typography.titleMedium,
                            color = theme.textPrimary
                        )
                        Text(
                            text = if (isSignedIn) email ?: "Signed in with Google"
                            else "Clips stay safely on this device until you sign in.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = theme.textSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (authError != null) {
                    Text(
                        text = authError!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = theme.danger
                    )
                }

                if (isSignedIn) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (guestClips.isNotEmpty()) {
                            Button(
                                onClick = { viewModel.uploadGuestClipsToCloud() },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = theme.primary,
                                    contentColor = theme.onPrimary
                                ),
                                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("sync_guest_clips_button")
                            ) {
                                Icon(Icons.Filled.CloudUpload, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Upload (${guestClips.size})", maxLines = 1)
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                signOutWithCleanup(
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    beforeSignOut = { viewModel.prepareSignOut() },
                                    onComplete = {
                                        viewModel.onAuthStateChanged()
                                        viewModel.emitMessage("Switched to Guest Mode")
                                    }
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(0.75.dp, hairline),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("sign_out_button")
                        ) {
                            Icon(Icons.Filled.Logout, null, tint = theme.textPrimary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.auth_sign_out), color = theme.textPrimary)
                        }
                    }
                } else {
                    Button(
                        onClick = {
                            authError = null
                            authLoading = true
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                scope = scope,
                                onAuthSuccess = {
                                    authLoading = false
                                    viewModel.onAuthStateChanged()
                                    viewModel.emitMessage("Signed in · Cloud clipboard enabled")
                                },
                                onAuthError = { msg ->
                                    authLoading = false
                                    authError = msg
                                },
                                onAuthCancelled = {
                                    authLoading = false
                                }
                            )
                        },
                        enabled = !authLoading,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = theme.primary,
                            contentColor = theme.onPrimary
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("google_sign_in_button")
                    ) {
                        if (authLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = theme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(stringResource(R.string.auth_google_button))
                        }
                    }
                }
            }
        }

        // Add Clip Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(theme.surfaceElevated)
                        .border(0.75.dp, hairline, RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (newClipText.isEmpty()) {
                        Text(
                            text = "Add a quick snippet…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = theme.textSecondary.copy(alpha = 0.65f)
                        )
                    }
                    BasicTextField(
                        value = newClipText,
                        onValueChange = { newClipText = it },
                        singleLine = true,
                        textStyle = TextStyle(color = theme.textPrimary, fontSize = 14.sp),
                        cursorBrush = SolidColor(theme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_clip_input")
                    )
                }
                Button(
                    onClick = {
                        if (newClipText.isNotBlank()) {
                            viewModel.saveClip(newClipText)
                            newClipText = ""
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = theme.primary,
                        contentColor = theme.onPrimary
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("add_clip_button")
                ) {
                    Icon(Icons.Filled.Add, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Save")
                }
            }
        }

        // Search Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(theme.surfaceElevated)
                    .border(0.75.dp, hairline, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Search, null, tint = theme.textSecondary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Search clips…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = theme.textSecondary.copy(alpha = 0.65f)
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = TextStyle(color = theme.textPrimary, fontSize = 14.sp),
                        cursorBrush = SolidColor(theme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("clip_search_input")
                    )
                }
            }
        }

        // Loading / Error States for Cloud
        if (isSignedIn && cloudState is UiState.Loading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = theme.primary)
                }
            }
        } else if (isSignedIn && cloudState is UiState.Error) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(theme.danger.copy(alpha = 0.14f))
                        .border(1.dp, theme.danger.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Text(
                        text = (cloudState as UiState.Error).message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = theme.danger
                    )
                }
            }
        }

        // Empty State
        if (filtered.isEmpty() && !(isSignedIn && cloudState is UiState.Loading)) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(theme.surfaceElevated)
                        .border(0.75.dp, hairline, RoundedCornerShape(18.dp))
                        .padding(vertical = 32.dp, horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ContentCopy,
                        contentDescription = null,
                        tint = theme.textSecondary.copy(alpha = 0.55f),
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = if (searchQuery.isNotBlank()) "No matching clips" else "No clips saved yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = theme.textPrimary
                    )
                    Text(
                        text = "Save text from Try or type a snippet above.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = theme.textSecondary
                    )
                }
            }
        }

        items(filtered, key = { "${it.isSynced}_${it.id}" }) { clip ->
            ClipCard(
                item = clip,
                onPinToggle = { viewModel.togglePin(clip) },
                onCopy = { viewModel.copyToSystemClipboard(clip.text) },
                onInsert = {
                    viewModel.insertIntoTestBar(clip.text)
                    viewModel.selectTab(StudioTab.TRY)
                    onInsertedIntoTryBar()
                },
                onDelete = { viewModel.deleteClip(clip) }
            )
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
    }
}

@Composable
private fun ClipCard(
    item: ClipboardItem,
    onPinToggle: () -> Unit,
    onCopy: () -> Unit,
    onInsert: () -> Unit,
    onDelete: () -> Unit
) {
    val theme = LocalGlossTheme.current
    val timeLabel = remember(item.updatedAtMs) {
        SimpleDateFormat("MMM d · HH:mm", Locale.getDefault()).format(Date(item.updatedAtMs))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(theme.surfaceElevated)
            .border(
                width = if (item.pinned) 1.2.dp else 0.75.dp,
                color = if (item.pinned) theme.primary.copy(alpha = 0.6f)
                else theme.textSecondary.copy(alpha = 0.18f),
                shape = RoundedCornerShape(18.dp)
            )
            .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 6.dp)
    ) {
        Text(
            text = item.text,
            style = MaterialTheme.typography.bodyLarge,
            color = theme.textPrimary,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${item.sourceDevice} · $timeLabel",
                style = MaterialTheme.typography.labelSmall,
                color = if (item.isSynced) theme.success else theme.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onPinToggle) {
                Icon(
                    imageVector = if (item.pinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                    contentDescription = stringResource(R.string.cd_pin_clip),
                    tint = if (item.pinned) theme.primary else theme.textSecondary,
                    modifier = Modifier.size(19.dp)
                )
            }
            IconButton(onClick = onInsert) {
                Icon(
                    imageVector = Icons.Filled.ContentPasteGo,
                    contentDescription = stringResource(R.string.cd_insert_clip),
                    tint = theme.primary,
                    modifier = Modifier.size(19.dp)
                )
            }
            IconButton(onClick = onCopy) {
                Icon(
                    imageVector = Icons.Filled.ContentCopy,
                    contentDescription = stringResource(R.string.cd_copy_clip),
                    tint = theme.textPrimary,
                    modifier = Modifier.size(19.dp)
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = stringResource(R.string.cd_delete_clip),
                    tint = theme.danger.copy(alpha = 0.85f),
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}
