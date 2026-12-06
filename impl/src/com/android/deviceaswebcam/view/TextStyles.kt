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

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.DeviceFontFamilyName
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp

/** Custom typography styles for DeviceAsWebcam UI. */
object TextStyles {
    val googleSansFlex =
        FontFamily(
            Font(DeviceFontFamilyName("google-sans-flex")),
            Font(DeviceFontFamilyName("sans-serif")),
        )

    private val defaultLineHeightStyle =
        LineHeightStyle(
            alignment = LineHeightStyle.Alignment.Center,
            trim = LineHeightStyle.Trim.Both,
        )

    private val defaultPlatformTextStyle = PlatformTextStyle(includeFontPadding = false)

    val headlineSmall: TextStyle
        @Composable
        get() =
            TextStyle(
                fontSize = 24.sp,
                lineHeight = 32.sp,
                lineHeightStyle = defaultLineHeightStyle,
                platformStyle = defaultPlatformTextStyle,
                fontFamily = googleSansFlex,
                fontWeight = FontWeight(400),
                fontStyle = FontStyle.Normal,
                color = colorResource(android.R.color.system_neutral1_100),
                textAlign = TextAlign.Center,
                letterSpacing = 0.sp,
            )

    val bodyMedium: TextStyle
        @Composable
        get() =
            TextStyle(
                fontSize = 14.sp,
                lineHeight = 20.sp,
                lineHeightStyle = defaultLineHeightStyle,
                platformStyle = defaultPlatformTextStyle,
                fontFamily = googleSansFlex,
                fontWeight = FontWeight(400),
                fontStyle = FontStyle.Normal,
                color = colorResource(android.R.color.system_neutral2_300),
                letterSpacing = 0.sp,
            )

    val warningSpan: SpanStyle
        @Composable
        get() =
            SpanStyle(
                fontSize = 14.sp,
                fontFamily = googleSansFlex,
                fontWeight = FontWeight(700),
                fontStyle = FontStyle.Normal,
                color = colorResource(android.R.color.system_neutral2_300),
                letterSpacing = 0.sp,
            )

    val checkboxLabel: TextStyle
        @Composable
        get() =
            TextStyle(
                fontSize = 14.sp,
                lineHeight = 20.sp,
                lineHeightStyle = defaultLineHeightStyle,
                platformStyle = defaultPlatformTextStyle,
                fontFamily = googleSansFlex,
                fontWeight = FontWeight(500),
                fontStyle = FontStyle.Normal,
                color = colorResource(android.R.color.system_accent1_300),
                letterSpacing = 0.sp,
            )

    val buttonLabelLarge: TextStyle
        @Composable
        get() =
            TextStyle(
                fontSize = 14.sp,
                lineHeight = 20.sp,
                lineHeightStyle = defaultLineHeightStyle,
                platformStyle = defaultPlatformTextStyle,
                fontFamily = googleSansFlex,
                fontWeight = FontWeight(500),
                fontStyle = FontStyle.Normal,
                textAlign = TextAlign.Center,
                letterSpacing = 0.sp,
            )

    val cancelButtonLabel: TextStyle
        @Composable
        get() = buttonLabelLarge.copy(color = colorResource(android.R.color.system_accent1_300))

    val enableButtonLabel: TextStyle
        @Composable
        get() = buttonLabelLarge.copy(color = colorResource(android.R.color.system_neutral1_900))
}
