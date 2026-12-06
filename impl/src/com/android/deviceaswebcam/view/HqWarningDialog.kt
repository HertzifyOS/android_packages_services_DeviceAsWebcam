/*
 * Copyright (C) 2026 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.deviceaswebcam.view

import android.app.AlertDialog
import android.content.Context
import android.content.res.Configuration
import android.graphics.Typeface
import android.text.Spanned
import android.text.style.StyleSpan
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.android.DeviceAsWebcam.R
import com.android.deviceaswebcam.utils.UserPrefs

/** Dialog to warn the user about battery and thermal implications of High Quality mode. */
class HqWarningDialog(
    private val context: Context,
    private val userPrefs: UserPrefs,
    private val onEnable: Runnable,
    private val onCancel: Runnable,
) {
    private var dialog: AlertDialog? = null

    /** Shows the warning dialog. */
    fun show() {
        if (dialog == null) {
            val lifecycleOwner = context as? LifecycleOwner
            val savedStateRegistryOwner = context as? SavedStateRegistryOwner
            val viewModelStoreOwner = context as? ViewModelStoreOwner

            val composeView =
                ComposeView(context).apply {
                    lifecycleOwner?.let { setViewTreeLifecycleOwner(it) }
                    savedStateRegistryOwner?.let { setViewTreeSavedStateRegistryOwner(it) }
                    viewModelStoreOwner?.let { setViewTreeViewModelStoreOwner(it) }
                    setViewCompositionStrategy(
                        ViewCompositionStrategy.DisposeOnDetachedFromWindowOrReleasedFromPool
                    )
                    setContent {
                        Content(
                            userPrefs = userPrefs,
                            onEnable = {
                                dismiss()
                                onEnable.run()
                            },
                            onCancel = {
                                dismiss()
                                onCancel.run()
                            },
                        )
                    }
                }

            dialog =
                AlertDialog.Builder(context)
                    .setCancelable(false)
                    .setView(composeView)
                    .create()
                    .apply {
                        window?.let { win ->
                            win.setBackgroundDrawableResource(android.R.color.transparent)
                            lifecycleOwner?.let { win.decorView.setViewTreeLifecycleOwner(it) }
                            savedStateRegistryOwner?.let {
                                win.decorView.setViewTreeSavedStateRegistryOwner(it)
                            }
                            viewModelStoreOwner?.let {
                                win.decorView.setViewTreeViewModelStoreOwner(it)
                            }
                        }
                    }
        }
        dialog?.show()
    }

    /** Returns true if the dialog is currently showing. */
    fun isShowing(): Boolean = dialog?.isShowing == true

    /** Dismisses the dialog. */
    fun dismiss() {
        dialog?.dismiss()
        dialog = null
    }
}

@Composable
fun Content(userPrefs: UserPrefs, onEnable: () -> Unit, onCancel: () -> Unit) {
    var dontShowAgain by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val messageSpanned =
        remember(context) { context.getText(R.string.hq_warning_dialog_content_1) as? Spanned }
    val warningSpan = TextStyles.warningSpan
    val annotatedMessage =
        remember(messageSpanned, warningSpan) {
            messageSpanned?.toAnnotatedString(warningSpan)
                ?: AnnotatedString(context.getString(R.string.hq_warning_dialog_content_1))
        }

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = colorResource(android.R.color.system_neutral1_800),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_high_quality_warning),
                contentDescription = null,
                tint = colorResource(android.R.color.system_accent1_300),
                modifier = Modifier.size(32.dp),
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.hq_warning_dialog_title),
                style = TextStyles.headlineSmall,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = annotatedMessage,
                style = TextStyles.bodyMedium,
                modifier = Modifier.fillMaxWidth(),
            )
            BottomBar(
                dontShowAgain = dontShowAgain,
                onDontShowAgainChanged = { checked -> dontShowAgain = checked },
                onCancel = onCancel,
                onEnable = {
                    if (dontShowAgain) {
                        userPrefs.storeHighQualityWarningEnabled(false)
                    }
                    onEnable()
                },
            )
        }
    }
}

@Composable
fun BottomBar(
    dontShowAgain: Boolean,
    onDontShowAgainChanged: (Boolean) -> Unit,
    onCancel: () -> Unit,
    onEnable: () -> Unit,
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val isLargeFont = configuration.fontScale > 1.3f

    if (isLargeFont) {
        BottomBarLargeFont(
            dontShowAgain = dontShowAgain,
            onDontShowAgainChanged = onDontShowAgainChanged,
            onCancel = onCancel,
            onEnable = onEnable,
        )
    } else if (isLandscape) {
        BottomBarLandscape(
            dontShowAgain = dontShowAgain,
            onDontShowAgainChanged = onDontShowAgainChanged,
            onCancel = onCancel,
            onEnable = onEnable,
        )
    } else {
        BottomBarPortrait(
            dontShowAgain = dontShowAgain,
            onDontShowAgainChanged = onDontShowAgainChanged,
            onCancel = onCancel,
            onEnable = onEnable,
        )
    }
}

@Composable
fun BottomBarLargeFont(
    dontShowAgain: Boolean,
    onDontShowAgainChanged: (Boolean) -> Unit,
    onCancel: () -> Unit,
    onEnable: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            DoNotShowAgainCheckbox(dontShowAgain, onDontShowAgainChanged)
        }
        Column(modifier = Modifier.fillMaxWidth()) {
            CancelButton(onClick = onCancel, modifier = Modifier.fillMaxWidth())
            Spacer(
                modifier =
                    Modifier.height(dimensionResource(R.dimen.hq_warning_dialog_button_margin))
            )
            EnableButton(onClick = onEnable, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun BottomBarLandscape(
    dontShowAgain: Boolean,
    onDontShowAgainChanged: (Boolean) -> Unit,
    onCancel: () -> Unit,
    onEnable: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            DoNotShowAgainCheckbox(dontShowAgain, onDontShowAgainChanged)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Row(
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CancelButton(onClick = onCancel)
            Spacer(
                modifier =
                    Modifier.width(dimensionResource(R.dimen.hq_warning_dialog_button_margin))
            )
            EnableButton(onClick = onEnable)
        }
    }
}

@Composable
fun BottomBarPortrait(
    dontShowAgain: Boolean,
    onDontShowAgainChanged: (Boolean) -> Unit,
    onCancel: () -> Unit,
    onEnable: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            DoNotShowAgainCheckbox(dontShowAgain, onDontShowAgainChanged)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CancelButton(onClick = onCancel)
            Spacer(
                modifier =
                    Modifier.width(dimensionResource(R.dimen.hq_warning_dialog_button_margin))
            )
            EnableButton(onClick = onEnable)
        }
    }
}

@Composable
private fun DoNotShowAgainCheckbox(
    dontShowAgain: Boolean,
    onDontShowAgainChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            modifier.toggleable(
                value = dontShowAgain,
                role = Role.Checkbox,
                onValueChange = onDontShowAgainChanged,
            ),
    ) {
        Checkbox(
            checked = dontShowAgain,
            onCheckedChange = null,
            colors =
                CheckboxDefaults.colors(
                    checkedColor = colorResource(android.R.color.system_accent1_300),
                    checkmarkColor = colorResource(android.R.color.system_neutral1_900),
                    uncheckedColor = colorResource(android.R.color.system_accent1_300),
                ),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.hq_warning_dialog_dont_show_again),
            style = TextStyles.checkboxLabel,
        )
    }
}

@Composable
private fun CancelButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val buttonHeight = dimensionResource(R.dimen.hq_warning_dialog_button_height)
    val buttonRadius = dimensionResource(R.dimen.hq_warning_dialog_button_corner_radius)
    Button(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = buttonHeight),
        shape = RoundedCornerShape(buttonRadius),
        colors =
            ButtonDefaults.buttonColors(
                containerColor = colorResource(android.R.color.system_neutral1_800),
                contentColor = colorResource(android.R.color.system_accent1_300),
            ),
    ) {
        Text(
            text = stringResource(R.string.hq_warning_dialog_button_cancel),
            style = TextStyles.cancelButtonLabel,
        )
    }
}

@Composable
private fun EnableButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val buttonHeight = dimensionResource(R.dimen.hq_warning_dialog_button_height)
    val buttonRadius = dimensionResource(R.dimen.hq_warning_dialog_button_corner_radius)
    Button(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = buttonHeight),
        shape = RoundedCornerShape(buttonRadius),
        colors =
            ButtonDefaults.buttonColors(
                containerColor = colorResource(android.R.color.system_accent1_300),
                contentColor = colorResource(android.R.color.system_neutral1_900),
            ),
    ) {
        Text(
            text = stringResource(R.string.hq_warning_dialog_button_enable),
            style = TextStyles.enableButtonLabel,
        )
    }
}

/** Converts a Spanned CharSequence to an AnnotatedString preserving bold styling. */
private fun Spanned.toAnnotatedString(warningSpan: SpanStyle): AnnotatedString {
    val builder = AnnotatedString.Builder(this.toString())
    val styleSpans = getSpans(0, length, StyleSpan::class.java)
    for (span in styleSpans) {
        val start = getSpanStart(span)
        val end = getSpanEnd(span)
        if (span.style == Typeface.BOLD) {
            builder.addStyle(warningSpan, start, end)
        }
    }
    return builder.toAnnotatedString()
}
