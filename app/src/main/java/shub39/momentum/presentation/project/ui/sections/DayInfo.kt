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
package shub39.momentum.presentation.project.ui.sections

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import io.github.vinceglb.filekit.path
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import shub39.momentum.R
import shub39.momentum.core.data_classes.Day
import shub39.momentum.core.data_classes.Theme
import shub39.momentum.core.data_classes.isValid
import shub39.momentum.core.enums.AppTheme
import shub39.momentum.presentation.project.ProjectAction
import shub39.momentum.presentation.project.ProjectState
import shub39.momentum.presentation.project.ui.component.ImageSourcePicker
import shub39.momentum.presentation.shared.ExpressiveTopBar
import shub39.momentum.presentation.shared.MomentumTheme
import shub39.momentum.presentation.shared.flexFontRounded

private val FullDateFormatter: DateTimeFormatter =
    DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)

@Composable
fun DayInfo(
    selectedDate: Long,
    state: ProjectState,
    onAction: (ProjectAction) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToCamera: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val today = remember { LocalDate.now().toEpochDay() }
    val range =
        remember(state.days, selectedDate, today) {
            dayInfoDateRange(days = state.days, selectedDate = selectedDate, today = today)
        }

    // Index the days once per data change instead of scanning the list for every pager page.
    val daysByDate = remember(state.days) { state.days.associateBy(Day::date) }

    val pagerState =
        key(range.first, range.last) {
            rememberPagerState(initialPage = (selectedDate - range.first).toInt()) {
                (range.last - range.first).toInt() + 1
            }
        }

    HorizontalPager(
        state = pagerState,
        modifier = modifier,
        pageSpacing = 4.dp,
        beyondViewportPageCount = 1,
        key = { page -> range.first + page },
    ) { page ->
        val date = range.first + page

        DayInfoPage(
            selectedDate = date,
            day = daysByDate[date],
            state = state,
            onAction = onAction,
            onNavigateBack = onNavigateBack,
            onNavigateToCamera = { onNavigateToCamera(date) },
        )
    }
}

/**
 * Days that can be swiped through in [DayInfo]: every date from the earliest recorded day (never
 * later than [selectedDate]) up to [today], so a user can also land on an empty day and add a photo
 * to it.
 */
internal fun dayInfoDateRange(days: List<Day>, selectedDate: Long, today: Long): LongRange {
    val first = days.minOfOrNull { it.date }?.coerceAtMost(selectedDate) ?: selectedDate

    return first..maxOf(today, selectedDate)
}

@Composable
private fun DayInfoPage(
    selectedDate: Long,
    day: Day?,
    state: ProjectState,
    onAction: (ProjectAction) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToCamera: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var imageFile: PlatformFile? by
        remember(day) { mutableStateOf(day?.let { PlatformFile(it.image) }) }
    var isFavorite by remember(day) { mutableStateOf(day?.isFavorite ?: false) }
    var comment by remember(day) { mutableStateOf(day?.comment ?: "") }

    var showImageSourceSheet by remember { mutableStateOf(false) }

    val imagePicker =
        rememberFilePickerLauncher(type = FileKitType.Image) { image ->
            if (image != null) {
                imageFile = image

                onAction(
                    ProjectAction.OnUpsertDay(
                        day =
                            day?.copy(image = image.path)
                                ?: Day(
                                    projectId = state.project?.id!!,
                                    image = image.path,
                                    comment = comment,
                                    date = selectedDate,
                                    isFavorite = isFavorite,
                                ),
                        isNewImage = true,
                    )
                )
            }
        }

    if (showImageSourceSheet) {
        ImageSourcePicker(
            onOpenCamera = onNavigateToCamera,
            onOpenGallery = { imagePicker.launch() },
            onDismissRequest = { showImageSourceSheet = false },
        )
    }

    DayInfoContent(
        modifier = modifier,
        day = day,
        imageFile = imageFile,
        onLaunchImageSourcePicker = {
            if (selectedDate != LocalDate.now().toEpochDay()) {
                imagePicker.launch()
                return@DayInfoContent
            }
            showImageSourceSheet = true
        },
        selectedDate = selectedDate,
        onAction = onAction,
        isFavorite = isFavorite,
        comment = comment,
        onNavigateBack = onNavigateBack,
        onUpdateComment = { comment = it },
        onUpdateFavorite = {
            isFavorite = it

            day?.let { day -> onAction(ProjectAction.OnUpsertDay(day.copy(isFavorite = it))) }
        },
    )
}

@Composable
private fun DayInfoContent(
    day: Day?,
    imageFile: PlatformFile?,
    isFavorite: Boolean,
    comment: String,
    onUpdateComment: (String) -> Unit,
    onUpdateFavorite: (Boolean) -> Unit,
    onLaunchImageSourcePicker: () -> Unit,
    selectedDate: Long,
    onAction: (ProjectAction) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showCommentModal by remember { mutableStateOf(false) }
    var highlightFace by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            ExpressiveTopBar(
                title = {
                    Text(
                        text =
                            remember(selectedDate) {
                                LocalDate.ofEpochDay(selectedDate).format(FullDateFormatter)
                            },
                        maxLines = 1,
                        fontFamily = flexFontRounded(),
                        modifier = Modifier.basicMarquee(),
                    )
                },
                navigationIcon = {
                    FilledTonalIconButton(onClick = onNavigateBack) {
                        Icon(
                            painter = painterResource(R.drawable.nav_arrow_back),
                            contentDescription = null,
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            HorizontalFloatingToolbar(
                expanded = true,
                floatingActionButton = {
                    FloatingActionButton(
                        onClick = {
                            onLaunchImageSourcePicker()
                            highlightFace = false
                        }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.add_photo),
                            contentDescription = null,
                        )
                    }
                },
            ) {
                IconButton(
                    onClick = {
                        day?.let { onAction(ProjectAction.OnDeleteDay(it)) }
                        onNavigateBack()
                    },
                    enabled = day != null,
                ) {
                    Icon(painter = painterResource(R.drawable.delete), contentDescription = null)
                }

                IconToggleButton(
                    checked = highlightFace,
                    onCheckedChange = { highlightFace = !highlightFace },
                    enabled = day?.faceData.isValid(),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.detect_face),
                        contentDescription = null,
                    )
                }

                IconButton(onClick = { showCommentModal = true }, enabled = day != null) {
                    Icon(painter = painterResource(R.drawable.comment), contentDescription = null)
                }

                IconToggleButton(
                    checked = isFavorite,
                    onCheckedChange = { onUpdateFavorite(it) },
                    enabled = day != null,
                ) {
                    Icon(
                        painter =
                            painterResource(
                                if (isFavorite) {
                                    R.drawable.favorite
                                } else {
                                    R.drawable.favorite_border
                                }
                            ),
                        contentDescription = "Set Favorite",
                    )
                }
            }
        },
        floatingActionButtonPosition = FabPosition.Center,
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (imageFile != null) {
                DayInfoImage(day = day, imageFile = imageFile, highlightFace = highlightFace)
            } else {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier =
                            Modifier.size(200.dp)
                                .background(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = MaterialShapes.VerySunny.toShape(),
                                ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.add_photo),
                            contentDescription = "Placeholder",
                            modifier = Modifier.size(100.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = onLaunchImageSourcePicker,
                        modifier = Modifier.height(ButtonDefaults.MediumContainerHeight),
                    ) {
                        Text(
                            text = stringResource(R.string.select_image),
                            style =
                                ButtonDefaults.textStyleFor(ButtonDefaults.MediumContainerHeight),
                        )
                    }
                }
            }

            if (showCommentModal) {
                ModalBottomSheet(onDismissRequest = { showCommentModal = false }) {
                    val keyboardController = LocalSoftwareKeyboardController.current
                    val focusRequester = remember { FocusRequester() }

                    LaunchedEffect(Unit) {
                        delay(200.milliseconds)
                        focusRequester.requestFocus()
                        keyboardController?.show()
                    }

                    OutlinedTextField(
                        value = comment,
                        onValueChange = { if (it.length <= 50) onUpdateComment(it) },
                        enabled = imageFile != null,
                        singleLine = true,
                        isError = comment.length > 100,
                        label = { Text(text = stringResource(R.string.add_comment)) },
                        shape = MaterialTheme.shapes.large,
                        modifier =
                            Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)
                                .focusRequester(focusRequester)
                                .fillMaxWidth()
                                .imePadding(),
                    )

                    Button(
                        onClick = {
                            showCommentModal = false

                            day?.let { day ->
                                onAction(ProjectAction.OnUpsertDay(day.copy(comment = comment)))
                            }
                        },
                        modifier =
                            Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp, top = 8.dp)
                                .fillMaxWidth(),
                    ) {
                        Text(text = stringResource(R.string.done))
                    }
                }
            }
        }
    }
}

@Composable
@Preview
private fun Preview() {
    MomentumTheme(theme = Theme(appTheme = AppTheme.DARK)) {
        DayInfoContent(
            modifier = Modifier,
            day = null,
            imageFile = null,
            onLaunchImageSourcePicker = {},
            selectedDate = 0,
            onAction = {},
            onNavigateBack = {},
            isFavorite = true,
            comment = "",
            onUpdateComment = {},
            onUpdateFavorite = {},
        )
    }
}

@Composable
@Preview
private fun DayInfoPagerPreview() {
    MomentumTheme(theme = Theme(appTheme = AppTheme.DARK)) {
        DayInfo(
            selectedDate = LocalDate.now().toEpochDay(),
            state =
                ProjectState(
                    days =
                        (0..2).map {
                            Day(
                                projectId = 1,
                                image = "",
                                comment = null,
                                date = LocalDate.now().minusDays(it.toLong()).toEpochDay(),
                                isFavorite = false,
                            )
                        }
                ),
            onAction = {},
            onNavigateBack = {},
            onNavigateToCamera = {},
        )
    }
}
