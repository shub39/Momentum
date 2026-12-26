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
package shub39.momentum.presentation.home.ui.sections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonShapes
import androidx.compose.material3.MediumFloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import shub39.momentum.R
import shub39.momentum.core.data_classes.Day
import shub39.momentum.core.data_classes.Project
import shub39.momentum.core.data_classes.ProjectListData
import shub39.momentum.core.data_classes.Theme
import shub39.momentum.core.enums.AppTheme
import shub39.momentum.core.enums.Fonts
import shub39.momentum.core.enums.PaletteStyle
import shub39.momentum.presentation.home.HomeAction
import shub39.momentum.presentation.home.HomeState
import shub39.momentum.presentation.home.ui.component.Empty
import shub39.momentum.presentation.home.ui.component.ProjectListItem
import shub39.momentum.presentation.shared.ExpressiveTopBar
import shub39.momentum.presentation.shared.ExpressiveTopBarStyle
import shub39.momentum.presentation.shared.MomentumTheme
import shub39.momentum.presentation.shared.flexFontEmphasis
import shub39.momentum.presentation.shared.flexFontRounded
import shub39.momentum.presentation.shared.pageContentPadding

@Composable
fun ProjectList(
    state: HomeState,
    onAction: (HomeAction) -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToProject: () -> Unit,
    onNavigateToNewProject: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            ExpressiveTopBar(
                style = ExpressiveTopBarStyle.LargeFlexible,
                scrollBehavior = scrollBehavior,
                title = {
                    Text(
                        text = "Momentum",
                        fontFamily = flexFontEmphasis(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                subtitle = {
                    Text(
                        text = "${state.projects.size} " + stringResource(R.string.projects),
                        fontFamily = flexFontRounded(),
                    )
                },
                actions = {
                    IconButton(
                        onClick = onNavigateToSettings,
                        shapes =
                            IconButtonShapes(
                                shape = CircleShape,
                                pressedShape = RoundedCornerShape(10.dp),
                            ),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.settings),
                            contentDescription = "Settings",
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            MediumFloatingActionButton(onClick = onNavigateToNewProject) {
                Icon(
                    painter = painterResource(R.drawable.add),
                    contentDescription = "Add New Project",
                    modifier = Modifier.size(FloatingActionButtonDefaults.MediumIconSize),
                )
            }
        },
    ) { padding ->
        if (state.projects.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = pageContentPadding(padding),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                itemsIndexed(
                    items = state.projects,
                    key = { _, it -> it.project.id },
                    contentType = { _, _ -> "project" },
                ) { index, projectListData ->
                    val shape =
                        when {
                            state.projects.size == 1 -> RoundedCornerShape(32.dp)
                            index == 0 ->
                                RoundedCornerShape(
                                    topStart = 32.dp,
                                    topEnd = 32.dp,
                                    bottomStart = 4.dp,
                                    bottomEnd = 4.dp,
                                )
                            index == state.projects.size - 1 ->
                                RoundedCornerShape(
                                    topStart = 4.dp,
                                    topEnd = 4.dp,
                                    bottomStart = 32.dp,
                                    bottomEnd = 32.dp,
                                )
                            else -> RoundedCornerShape(4.dp)
                        }

                    ProjectListItem(
                        projectListData = projectListData,
                        shape = shape,
                        onClick = {
                            onAction(HomeAction.OnChangeProject(projectListData.project.id))
                            onNavigateToProject()
                        },
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Empty()
            }
        }
    }
}

@Preview
@Composable
private fun Preview() {
    var state by remember {
        mutableStateOf(
            HomeState(
                projects =
                    (0..10).map {
                        ProjectListData(
                            project =
                                Project(
                                    id = it.toLong(),
                                    title = "Project $it",
                                    description = "Description for project $it",
                                ),
                            last10Days =
                                (0..10).map { it1 ->
                                    Day(
                                        id = it1.toLong(),
                                        projectId = it1.toLong(),
                                        image = "",
                                        comment = "",
                                        date = LocalDate.now().toEpochDay(),
                                        isFavorite = false,
                                    )
                                },
                        )
                    }
            )
        )
    }

    MomentumTheme(
        theme =
            Theme(
                seedColor = Color.Yellow,
                appTheme = AppTheme.DARK,
                font = Fonts.FIGTREE,
                paletteStyle = PaletteStyle.FIDELITY,
            )
    ) {
        ProjectList(
            state = state,
            onAction = {},
            onNavigateToSettings = {},
            onNavigateToProject = {},
            onNavigateToNewProject = {},
        )
    }
}
