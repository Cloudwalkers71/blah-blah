package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.engine.ImeStatus
import com.example.ui.theme.LocalGlossTheme

@Composable
fun SetDefaultKeyboardDialog(
    imeStatus: ImeStatus,
    onEnableClick: () -> Unit,
    onSwitchDefaultClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val theme = LocalGlossTheme.current

    val hairline = theme.textSecondary.copy(alpha = if (theme.isLight) 0.14f else 0.18f)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = theme.surfaceElevated,
        shape = RoundedCornerShape(22.dp),
        icon = {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(theme.primary.copy(alpha = if (theme.isLight) 0.12f else 0.16f))
                    .border(0.75.dp, hairline, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Keyboard,
                    contentDescription = null,
                    tint = theme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
        },
        title = {
            Text(
                text = "Set GlossKey as Default",
                style = MaterialTheme.typography.titleLarge,
                color = theme.textPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Enable GlossKey and pick it as your default keyboard so you can use it in every app.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = theme.textSecondary
                )

                // Step 1: Enable in Settings
                if (imeStatus.isEnabled) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(theme.success.copy(alpha = 0.14f))
                            .border(1.dp, theme.success.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = theme.success,
                            modifier = Modifier.size(19.dp)
                        )
                        Text(
                            text = "1. GlossKey Enabled",
                            style = MaterialTheme.typography.labelLarge,
                            color = theme.success
                        )
                    }
                } else {
                    Button(
                        onClick = onEnableClick,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = theme.primary,
                            contentColor = theme.onPrimary
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("dialog_enable_ime_button")
                    ) {
                        Icon(Icons.Filled.Settings, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("1. Enable GlossKey")
                    }
                }

                // Step 2: Set as Default (Input Method Picker)
                if (imeStatus.isEnabled) {
                    Button(
                        onClick = onSwitchDefaultClick,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = theme.primary,
                            contentColor = theme.onPrimary
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("dialog_set_default_ime_button")
                    ) {
                        Icon(Icons.Filled.SwapHoriz, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("2. Set as Default Keyboard")
                    }
                } else {
                    OutlinedButton(
                        onClick = onSwitchDefaultClick,
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(0.75.dp, hairline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("dialog_set_default_ime_button")
                    ) {
                        Icon(
                            Icons.Filled.SwapHoriz,
                            null,
                            tint = theme.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "2. Set as Default Keyboard",
                            color = theme.textSecondary
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("dialog_default_dismiss_button")
            ) {
                Text(
                    text = if (imeStatus.isSelected) "Done" else "Not now",
                    color = theme.textSecondary,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    )
}
