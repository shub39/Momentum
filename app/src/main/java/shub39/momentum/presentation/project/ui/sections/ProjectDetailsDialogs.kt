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

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import shub39.momentum.R
import shub39.momentum.presentation.project.ProjectAction
import shub39.momentum.presentation.project.ScanState
import shub39.momentum.presentation.shared.MomentumDialog
import shub39.momentum.presentation.shared.flexFontEmphasis

@Composable
internal fun RescanFacesDialog(
    scanState: ScanState,
    onAction: (ProjectAction) -> Unit,
    onDismissRequest: () -> Unit,
) {
    MomentumDialog(
        onDismissRequest = {
            if (scanState !is ScanState.Processing) {
                onDismissRequest()
            }
        }
    ) {
        Column {
            DialogBadge(iconRes = R.drawable.detect_face)

            Text(
                text = stringResource(R.string.rescan_faces),
                style = MaterialTheme.typography.headlineSmall.copy(fontFamily = flexFontEmphasis()),
            )

            Text(
                text = stringResource(R.string.rescan_faces_desc),
                style = MaterialTheme.typography.bodyLarge,
            )

            AnimatedVisibility(visible = scanState is ScanState.Processing) {
                LinearWavyProgressIndicator(
                    progress = { (scanState as? ScanState.Processing)?.progress ?: 0f },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(
                    onClick = { onAction(ProjectAction.OnStartFaceScan) },
                    enabled = scanState is ScanState.Idle,
                ) {
                    Text(text = stringResource(R.string.start_scan))
                }

                Spacer(modifier = Modifier.widthIn(4.dp))

                Button(
                    onClick = {
                        onAction(ProjectAction.OnResetScanState)
                        onDismissRequest()
                    },
                    enabled = scanState is ScanState.Done,
                ) {
                    Text(text = stringResource(R.string.done))
                }
            }
        }
    }
}

@Composable
internal fun DeleteProjectDialog(onDelete: () -> Unit, onDismissRequest: () -> Unit) {
    MomentumDialog(onDismissRequest = onDismissRequest) {
        Column {
            DialogBadge(iconRes = R.drawable.warning)

            Text(
                text = stringResource(R.string.delete_project),
                style = MaterialTheme.typography.headlineSmall.copy(fontFamily = flexFontEmphasis()),
            )

            Text(
                text = stringResource(R.string.delete_project_caution),
                style = MaterialTheme.typography.bodyLarge,
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(onClick = onDismissRequest) {
                    Text(text = stringResource(R.string.cancel))
                }

                TextButton(onClick = onDelete) { Text(text = stringResource(R.string.delete)) }
            }
        }
    }
}

@Composable
private fun DialogBadge(iconRes: Int) {
    Box(
        contentAlignment = Alignment.Center,
        modifier =
            Modifier.size(48.dp)
                .background(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = MaterialShapes.Pill.toShape(),
                ),
    ) {
        Icon(painter = painterResource(iconRes), contentDescription = "Caution")
    }
}
