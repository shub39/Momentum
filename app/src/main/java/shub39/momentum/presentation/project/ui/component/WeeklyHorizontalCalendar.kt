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

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kizitonwose.calendar.compose.WeekCalendar
import com.kizitonwose.calendar.compose.weekcalendar.WeekCalendarState
import com.kizitonwose.calendar.compose.weekcalendar.rememberWeekCalendarState
import com.skydoves.landscapist.coil3.CoilImage
import java.time.LocalDate
import shub39.momentum.R
import shub39.momentum.core.data_classes.Day
import shub39.momentum.core.data_classes.Theme
import shub39.momentum.core.enums.AppTheme
import shub39.momentum.data.placeholderPainter
import shub39.momentum.presentation.shared.MomentumTheme
import shub39.momentum.presentation.shared.flexFontRounded
import shub39.momentum.presentation.shared.photoEdgeBlur
import shub39.momentum.presentation.shared.rememberPhotoEdgeBlurSpec

@Composable
fun WeeklyHorizontalCalendar(
    onNavigateToCalendar: () -> Unit,
    weekState: WeekCalendarState,
    days: List<Day>,
    onNavigateToDayInfo: (Long) -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.medium,
) {
    Card(modifier = modifier.fillMaxWidth(), shape = shape, onClick = onNavigateToCalendar) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
        ) {
            Text(
                text = stringResource(R.string.calendar),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            )

            Spacer(modifier = Modifier.weight(1f))

            Icon(
                painter = painterResource(R.drawable.arrow_forward),
                contentDescription = "Calendar",
            )
        }

        val today = remember { LocalDate.now() }
        // Index the days once per data change: the previous code ran three linear scans per day
        // cell over a list that grows by one entry every day.
        val daysByDate = remember(days) { days.associateBy(Day::date) }
        // Resolved once for the whole week strip instead of once per day cell.
        val edgeBlurSpec = rememberPhotoEdgeBlurSpec(4.dp)
        val fadeColor = colorScheme.secondaryContainer
        val photoFade =
            remember(fadeColor) {
                Brush.verticalGradient(0f to Color.Transparent, 1f to fadeColor)
            }
        WeekCalendar(
            state = weekState,
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 8.dp),
            dayContent = { weekDay ->
                val epochDay = weekDay.date.toEpochDay()
                val possibleDay = weekDay.date <= today
                val day = daysByDate[epochDay]

                Box(
                    modifier = Modifier.height(100.dp).fillMaxWidth().padding(2.dp),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    day?.let { validDay ->
                        val donePrevious = daysByDate.containsKey(epochDay - 1)
                        val doneAfter = daysByDate.containsKey(epochDay + 1)
                        val dayShape =
                            when {
                                donePrevious && doneAfter -> RoundedCornerShape(4.dp)

                                donePrevious ->
                                    RoundedCornerShape(
                                        topEnd = 20.dp,
                                        bottomEnd = 20.dp,
                                        bottomStart = 4.dp,
                                        topStart = 4.dp,
                                    )

                                doneAfter ->
                                    RoundedCornerShape(
                                        topStart = 20.dp,
                                        bottomStart = 20.dp,
                                        topEnd = 4.dp,
                                        bottomEnd = 4.dp,
                                    )

                                else -> RoundedCornerShape(20.dp)
                            }

                        CoilImage(
                            imageModel = { validDay.image },
                            previewPlaceholder = placeholderPainter,
                            failure = {
                                Box(
                                    modifier =
                                        Modifier.matchParentSize()
                                            .border(
                                                width = 2.dp,
                                                color = colorScheme.error,
                                                shape = dayShape,
                                            )
                                )
                            },
                            modifier =
                                Modifier.matchParentSize()
                                    .clip(dayShape)
                                    .photoEdgeBlur(edgeBlurSpec),
                        )

                        Box(
                            modifier =
                                Modifier.matchParentSize()
                                    .background(brush = photoFade, shape = dayShape)
                                    .clip(dayShape)
                        )
                    }
                        ?: Box(
                            modifier =
                                Modifier.matchParentSize()
                                    .background(
                                        color = colorScheme.surfaceContainer,
                                        shape = RoundedCornerShape(20.dp),
                                    )
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable(enabled = possibleDay) {
                                        onNavigateToDayInfo(weekDay.date.toEpochDay())
                                    }
                        )

                    Column(
                        modifier = Modifier.padding(4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = weekDay.date.dayOfMonth.toString(),
                            style =
                                MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = flexFontRounded()
                                ),
                            color =
                                if (possibleDay) {
                                    colorScheme.onSecondaryContainer
                                } else {
                                    colorScheme.onSecondaryContainer.copy(alpha = 0.5f)
                                },
                        )

                        Text(
                            text = weekDay.date.dayOfWeek.toString().take(3),
                            color =
                                if (possibleDay) {
                                    colorScheme.onSecondaryContainer
                                } else {
                                    colorScheme.onSecondaryContainer.copy(alpha = 0.5f)
                                },
                            style =
                                MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = flexFontRounded()
                                ),
                        )

                        Spacer(modifier = Modifier.height(2.dp))
                    }
                }
            },
        )

        if (days.size < 5) {
            Row(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
                Text(
                    text =
                        if (days.isEmpty()) {
                            stringResource(R.string.guide_text)
                        } else {
                            val leftDays = 5 - days.size

                            pluralStringResource(
                                id = R.plurals.add_more_days,
                                count = leftDays,
                                formatArgs = arrayOf(leftDays),
                            )
                        },
                    modifier = Modifier.fillMaxWidth(),
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.primary,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Preview
@Composable
private fun Preview() {
    MomentumTheme(theme = Theme(appTheme = AppTheme.LIGHT)) {
        WeeklyHorizontalCalendar(
            onNavigateToCalendar = {},
            weekState = rememberWeekCalendarState(),
            days =
                (0..2).map {
                    Day(
                        id = it.toLong(),
                        projectId = 1,
                        image = "",
                        comment = it.toString(),
                        date = LocalDate.now().minusDays(it.toLong()).toEpochDay(),
                        isFavorite = true,
                    )
                },
            onNavigateToDayInfo = {},
        )
    }
}
