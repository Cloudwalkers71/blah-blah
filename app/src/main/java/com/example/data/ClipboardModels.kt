package com.example.data

import androidx.annotation.Keep
import androidx.compose.runtime.Immutable
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Immutable
data class ClipboardItem(
    val id: String,
    val text: String,
    val pinned: Boolean,
    val sourceDevice: String,
    val updatedAtMs: Long,
    val isSynced: Boolean
)

@Keep
@IgnoreExtraProperties
data class FirestoreClipboardDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val text: String = "",
    val pinned: Boolean = false,
    val sourceDevice: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toUiModel(): ClipboardItem = ClipboardItem(
        id = id,
        text = text,
        pinned = pinned,
        sourceDevice = sourceDevice,
        updatedAtMs = (updatedAt ?: createdAt)?.toDate()?.time ?: System.currentTimeMillis(),
        isSynced = true
    )
}
