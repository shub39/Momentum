/*
 * Copyright (C) 2026  Shubham Gorai
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package shub39.momentum.presentation.shared

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.tooling.preview.Preview
import shub39.momentum.core.R

val TYPOGRAPHY = Typography()

/**
 * Flex fonts are cached per call site. These are used by top bars that recompose while the content
 * scrolls, and a fresh [FontFamily] instance forced every dependent `Text` to re-run its text
 * layout, so the allocation and the identity both matter here.
 */
@OptIn(ExperimentalTextApi::class)
@Composable
fun flexFontEmphasis(slant: Float = 0f): FontFamily =
    remember(slant) {
        FontFamily(
            Font(
                resId = R.font.google_sans_flex,
                variationSettings =
                    FontVariation.Settings(
                        FontVariation.weight(1000),
                        FontVariation.slant(slant),
                        FontVariation.width(120f),
                    ),
            )
        )
    }

@OptIn(ExperimentalTextApi::class)
@Composable
fun flexFontRounded(): FontFamily = remember {
    FontFamily(
        Font(
            resId = R.font.google_sans_flex,
            variationSettings =
                FontVariation.Settings(
                    FontVariation.weight(800),
                    FontVariation.Setting("ROND", 100f),
                ),
        )
    )
}

/**
 * The app [Typography]. Remembered on the font resource: rebuilding it on every recomposition of
 * `MomentumTheme` replaced the `LocalTypography` value and invalidated every `Text` in the app.
 */
@Composable
fun provideTypography(font: Int? = R.font.poppins): Typography =
    remember(font) {
        val selectedFont = font?.let { FontFamily(Font(it)) } ?: FontFamily.Default

        Typography(
            displayLarge = TYPOGRAPHY.displayLarge.copy(fontFamily = selectedFont),
            displayMedium = TYPOGRAPHY.displayMedium.copy(fontFamily = selectedFont),
            displaySmall = TYPOGRAPHY.displaySmall.copy(fontFamily = selectedFont),
            headlineLarge = TYPOGRAPHY.headlineLarge.copy(fontFamily = selectedFont),
            headlineMedium = TYPOGRAPHY.headlineMedium.copy(fontFamily = selectedFont),
            headlineSmall = TYPOGRAPHY.headlineSmall.copy(fontFamily = selectedFont),
            titleLarge = TYPOGRAPHY.titleLarge.copy(fontFamily = selectedFont),
            titleMedium = TYPOGRAPHY.titleMedium.copy(fontFamily = selectedFont),
            titleSmall = TYPOGRAPHY.titleSmall.copy(fontFamily = selectedFont),
            bodyLarge = TYPOGRAPHY.bodyLarge.copy(fontFamily = selectedFont),
            bodyMedium = TYPOGRAPHY.bodyMedium.copy(fontFamily = selectedFont),
            bodySmall = TYPOGRAPHY.bodySmall.copy(fontFamily = selectedFont),
            labelLarge = TYPOGRAPHY.labelLarge.copy(fontFamily = selectedFont),
            labelMedium = TYPOGRAPHY.labelMedium.copy(fontFamily = selectedFont),
            labelSmall = TYPOGRAPHY.labelSmall.copy(fontFamily = selectedFont),
        )
    }

@Preview(showBackground = true, backgroundColor = 0xFFFFFF)
@Composable
private fun TypographyPreview() {
    val typography = provideTypography()
    Column {
        Text("Flex Font Emphasis", fontFamily = flexFontEmphasis())
        Text("Flex Font Rounded", fontFamily = flexFontRounded())

        Text("Display Large", style = typography.displayLarge)
        Text("Display Medium", style = typography.displayMedium)
        Text("Display Small", style = typography.displaySmall)
        Text("Headline Large", style = typography.headlineLarge)
        Text("Headline Medium", style = typography.headlineMedium)
        Text("Headline Small", style = typography.headlineSmall)
        Text("Title Large", style = typography.titleLarge)
        Text("Title Medium", style = typography.titleMedium)
        Text("Title Small", style = typography.titleSmall)
        Text("Body Large", style = typography.bodyLarge)
        Text("Body Medium", style = typography.bodyMedium)
        Text("Body Small", style = typography.bodySmall)
        Text("Label Large", style = typography.labelLarge)
        Text("Label Medium", style = typography.labelMedium)
        Text("Label Small", style = typography.labelSmall)
    }
}
