package com.example.engine

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.compose.runtime.Immutable
import com.example.ime.GlossKeyImeService

@Immutable
data class ImeStatus(
    val isEnabled: Boolean = false,
    val isSelected: Boolean = false
)

object ImeStatusHelper {

    fun checkStatus(context: Context): ImeStatus {
        return try {
            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            val myComponent = ComponentName(context, GlossKeyImeService::class.java).flattenToShortString()
            val myFull = ComponentName(context, GlossKeyImeService::class.java).flattenToString()

            val enabled = imm?.enabledInputMethodList?.any {
                it.packageName == context.packageName &&
                    (it.id == myComponent || it.id == myFull || it.serviceName == GlossKeyImeService::class.java.name)
            } ?: false

            val defaultId = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.DEFAULT_INPUT_METHOD
            ).orEmpty()
            val selected = defaultId == myComponent ||
                defaultId == myFull ||
                defaultId.startsWith("${context.packageName}/")

            ImeStatus(isEnabled = enabled, isSelected = selected)
        } catch (_: Exception) {
            ImeStatus(isEnabled = false, isSelected = false)
        }
    }

    fun openInputMethodSettings(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            // Safe no-op on restricted devices
        }
    }

    fun showInputMethodPicker(context: Context) {
        try {
            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            imm?.showInputMethodPicker()
        } catch (_: Exception) {
            // Safe no-op
        }
    }
}
