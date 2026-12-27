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
package shub39.momentum.presentation.project.ui.component

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import shub39.momentum.R
import shub39.momentum.core.data_classes.Day
import shub39.momentum.core.data_classes.MontageConfig
import shub39.momentum.presentation.project.ProjectAction
import shub39.momentum.presentation.project.ProjectState
import shub39.momentum.presentation.shared.ColorPickerDialog
import shub39.momentum.presentation.shared.flexFontRounded

@Composable
fun MontageEditSheet(
    state: ProjectState,
    onAction: (ProjectAction) -> Unit,
    onDismissRequest: () -> Unit,
    buttonEnabled: Boolean,
    isPlusUser: Boolean,
    onNavigateToPaywall: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState =
        rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Expanded, SheetValue.Hidden),
        ),
) {
    var showColorPicker by remember { mutableStateOf(false) }

    if (showColorPicker) {
        ColorPickerDialog(
            initialColor = state.montageConfig.backgroundColor,
            onSelect = { color ->
                onAction(
                    ProjectAction.OnEditMontageConfig(
                        config = state.montageConfig.copy(backgroundColor = color)
                    )
                )
            },
            onDismiss = { showColorPicker = false },
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetGesturesEnabled = false,
        sheetState = sheetState,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.edit_montage),
                style =
                    MaterialTheme.typography.headlineMedium.copy(fontFamily = flexFontRounded()),
                modifier = Modifier.weight(1f),
            )

            IconButton(onClick = { onAction(ProjectAction.OnResetMontagePrefs) }) {
                Icon(painter = painterResource(R.drawable.sync), contentDescription = "Reset")
            }

            Button(
                onClick = {
                    onAction(ProjectAction.OnCreateMontage(state.days))
                    onDismissRequest()
                },
                enabled = buttonEnabled,
            ) {
                Text(text = stringResource(R.string.remake))
            }
        }

        MontageEditSheetContent(
            state = state,
            isPlusUser = isPlusUser,
            onAction = onAction,
            onNavigateToPaywall = onNavigateToPaywall,
            onShowColorPicker = { showColorPicker = true },
            modifier =
                modifier
                    .animateContentSize()
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(16.dp)),
        )
    }
}

@Composable
@Preview
private fun Preview() {
    MontageEditSheet(
        state =
            ProjectState(
                days =
                    listOf(
                        Day(
                            id = 1,
                            projectId = 1,
                            image = "",
                            comment = "",
                            date = 1,
                            isFavorite = false,
                        )
                    ),
                montageConfig = MontageConfig(stabilizeFaces = true),
            ),
        onAction = {},
        buttonEnabled = false,
        onDismissRequest = {},
        sheetState = rememberBottomSheetState(initialValue = SheetValue.Expanded),
        isPlusUser = false,
        onNavigateToPaywall = {},
    )
}
