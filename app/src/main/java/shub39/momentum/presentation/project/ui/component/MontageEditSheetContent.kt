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

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt
import shub39.momentum.R
import shub39.momentum.core.enums.DateStyle
import shub39.momentum.core.enums.Fonts
import shub39.momentum.core.enums.VideoQuality
import shub39.momentum.core.toFormatStyle
import shub39.momentum.presentation.project.ProjectAction
import shub39.momentum.presentation.project.ProjectState
import shub39.momentum.presentation.shared.ExpressiveSwitch
import shub39.momentum.presentation.shared.ListSelect
import shub39.momentum.presentation.shared.SettingSlider
import shub39.momentum.presentation.shared.detachedItemShape
import shub39.momentum.presentation.shared.endItemShape
import shub39.momentum.presentation.shared.leadingItemShape
import shub39.momentum.presentation.shared.middleItemShape
import shub39.momentum.presentation.toDisplayString

@Composable
internal fun MontageEditSheetContent(
    state: ProjectState,
    isPlusUser: Boolean,
    onAction: (ProjectAction) -> Unit,
    onNavigateToPaywall: () -> Unit,
    onShowColorPicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier =
            modifier
                .animateContentSize()
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(16.dp))
                .heightIn(max = 400.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Card(shape = leadingItemShape()) {
                SettingSlider(
                    title = stringResource(R.string.frames_per_image),
                    value = state.montageConfig.framesPerImage.toFloat(),
                    onValueChange = {
                        onAction(
                            ProjectAction.OnEditMontageConfig(
                                state.montageConfig.copy(framesPerImage = it.roundToInt())
                            )
                        )
                    },
                    valueRange = 1f..10f,
                    steps = 8,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }

        item {
            Card(shape = endItemShape()) {
                SettingSlider(
                    title = stringResource(R.string.frames_per_sec),
                    value = state.montageConfig.framesPerSecond,
                    onValueChange = {
                        onAction(
                            ProjectAction.OnEditMontageConfig(
                                state.montageConfig.copy(framesPerSecond = it)
                            )
                        )
                    },
                    valueRange = 1f..10f,
                    steps = 8,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }

        item {
            Card(shape = leadingItemShape()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SwitchRow(
                        title = stringResource(R.string.show_date),
                        checked = state.montageConfig.showDate,
                        onCheckedChange = {
                            onAction(
                                ProjectAction.OnEditMontageConfig(
                                    state.montageConfig.copy(showDate = it)
                                )
                            )
                        },
                    )

                    AnimatedVisibility(visible = state.montageConfig.showDate) {
                        val dateFormatters = remember {
                            DateStyle.entries.associateWith { style ->
                                DateTimeFormatter.ofLocalizedDate(style.toFormatStyle())
                            }
                        }
                        val today = remember { LocalDate.now() }
                        val dateLabels =
                            remember(today, dateFormatters) {
                                DateStyle.entries.associateWith { style ->
                                    today.format(dateFormatters.getValue(style))
                                }
                            }

                        ListSelect(
                            title = null,
                            modifier = Modifier.padding(top = 8.dp),
                            options = DateStyle.entries.toList(),
                            selected = state.montageConfig.dateStyle,
                            onSelectedChange = {
                                onAction(
                                    ProjectAction.OnEditMontageConfig(
                                        state.montageConfig.copy(dateStyle = it)
                                    )
                                )
                            },
                            labelProvider = { dateStyle ->
                                Text(text = dateLabels.getValue(dateStyle))
                            },
                        )
                    }
                }
            }
        }

        item {
            Card(shape = endItemShape()) {
                SwitchRow(
                    title = stringResource(R.string.show_message),
                    checked = state.montageConfig.showMessage,
                    modifier = Modifier.padding(16.dp),
                    onCheckedChange = {
                        onAction(
                            ProjectAction.OnEditMontageConfig(
                                state.montageConfig.copy(showMessage = it)
                            )
                        )
                    },
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Card(
                    shape =
                        if (state.montageConfig.stabilizeFaces) {
                            leadingItemShape()
                        } else {
                            detachedItemShape()
                        }
                ) {
                    SwitchRow(
                        title = stringResource(R.string.stabilize_faces),
                        checked = state.montageConfig.stabilizeFaces,
                        modifier = Modifier.padding(16.dp),
                        onCheckedChange = { checked ->
                            if (isPlusUser) {
                                onAction(
                                    ProjectAction.OnEditMontageConfig(
                                        state.montageConfig.copy(stabilizeFaces = checked)
                                    )
                                )
                            } else {
                                onNavigateToPaywall()
                            }
                        },
                    )
                }

                AnimatedVisibility(
                    visible = state.montageConfig.stabilizeFaces,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Card(shape = endItemShape()) {
                        SwitchRow(
                            title = stringResource(R.string.censor_faces),
                            checked = state.montageConfig.censorFaces,
                            modifier = Modifier.padding(16.dp),
                            enabled = state.montageConfig.stabilizeFaces,
                            onCheckedChange = { checked ->
                                if (isPlusUser) {
                                    onAction(
                                        ProjectAction.OnEditMontageConfig(
                                            state.montageConfig.copy(censorFaces = checked)
                                        )
                                    )
                                } else {
                                    onNavigateToPaywall()
                                }
                            },
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }

        if (!isPlusUser) {
            item {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxWidth().height(100.dp),
                ) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onNavigateToPaywall) {
                        Text(text = stringResource(R.string.unlock_more_pro))
                    }
                }
            }
        }

        item {
            Card(shape = leadingItemShape()) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.video_quality),
                        style = MaterialTheme.typography.titleLarge,
                    )

                    Spacer(modifier = Modifier.size(44.dp))
                }

                Row(
                    modifier =
                        Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ListSelect(
                        title = null,
                        options = VideoQuality.entries.toList(),
                        selected = state.montageConfig.videoQuality,
                        onSelectedChange = {
                            onAction(
                                ProjectAction.OnEditMontageConfig(
                                    state.montageConfig.copy(videoQuality = it)
                                )
                            )
                        },
                        enabled = isPlusUser,
                        labelProvider = { Text(text = it.name) },
                    )
                }
            }
        }

        item {
            Card(shape = middleItemShape()) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.video_font),
                        style = MaterialTheme.typography.titleLarge,
                    )

                    Spacer(modifier = Modifier.size(44.dp))
                }

                FlowRow(
                    modifier =
                        Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ListSelect(
                        title = null,
                        options = Fonts.entries.toList(),
                        selected = state.montageConfig.font,
                        onSelectedChange = {
                            onAction(
                                ProjectAction.OnEditMontageConfig(
                                    state.montageConfig.copy(font = it)
                                )
                            )
                        },
                        enabled = isPlusUser,
                        labelProvider = { Text(text = it.toDisplayString()) },
                    )
                }
            }
        }

        item {
            Card(shape = middleItemShape()) {
                SwitchRow(
                    title = stringResource(R.string.show_watermark),
                    checked = state.montageConfig.waterMark,
                    modifier = Modifier.padding(16.dp),
                    enabled = isPlusUser,
                    onCheckedChange = { checked ->
                        if (isPlusUser) {
                            onAction(
                                ProjectAction.OnEditMontageConfig(
                                    state.montageConfig.copy(waterMark = checked)
                                )
                            )
                        } else {
                            onNavigateToPaywall()
                        }
                    },
                )
            }
        }

        item {
            Card(shape = endItemShape()) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.background_color),
                        style = MaterialTheme.typography.titleLarge,
                    )

                    IconButton(
                        onClick = {
                            if (isPlusUser) {
                                onShowColorPicker()
                            } else {
                                onNavigateToPaywall()
                            }
                        },
                        enabled = isPlusUser,
                        colors =
                            IconButtonDefaults.iconButtonColors(
                                containerColor = state.montageConfig.backgroundColor,
                                contentColor = contentColorFor(state.montageConfig.backgroundColor),
                            ),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.edit),
                            contentDescription = "Pick color",
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = title, style = MaterialTheme.typography.titleLarge)

        ExpressiveSwitch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
    }
}
