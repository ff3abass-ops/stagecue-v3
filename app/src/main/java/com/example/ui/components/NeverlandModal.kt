package com.example.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TheaterComedy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.neverland.NeverlandSceneCueSpec
import com.example.data.neverland.NeverlandShowPack
import com.example.model.AppLanguage
import com.example.model.CueBehavior
import com.example.ui.theme.StageAmberContainer
import com.example.ui.theme.StageAmberPrimary
import com.example.ui.theme.StageBorderSubtle
import com.example.ui.theme.StageCardSurface
import com.example.ui.theme.StageConsoleSurface
import com.example.ui.theme.StageCyanContainer
import com.example.ui.theme.StageCyanSecondary
import com.example.ui.theme.StageEmeraldContainer
import com.example.ui.theme.StageEmeraldLive
import com.example.ui.theme.StageObsidian
import com.example.ui.theme.StageTextPrimary
import com.example.ui.theme.StageTextSecondary
import com.example.ui.theme.StageVioletMood

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NeverlandModal(
    appLanguage: AppLanguage,
    existingCueIds: Set<String>,
    activeCueIds: Set<String>,
    onDismiss: () -> Unit,
    onPreviewCue: (NeverlandSceneCueSpec) -> Unit,
    onStopPreview: (NeverlandSceneCueSpec) -> Unit,
    onAddCue: (NeverlandSceneCueSpec) -> Unit,
    onLoadAllCues: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedAct by rememberSaveable { mutableStateOf<Int?>(null) }

    val visibleCues = if (selectedAct == null) {
        NeverlandShowPack.cues
    } else {
        NeverlandShowPack.cues.filter { it.actNumber == selectedAct }
    }
    val loadedToast = stringResource(R.string.neverland_loaded_toast)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = StageConsoleSurface,
        contentColor = StageTextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = StageVioletMood.copy(alpha = 0.20f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TheaterComedy,
                        contentDescription = null,
                        tint = StageVioletMood,
                        modifier = Modifier
                            .padding(10.dp)
                            .size(24.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.neverland_modal_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = StageTextPrimary
                    )
                    Text(
                        text = stringResource(R.string.neverland_modal_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = StageTextSecondary
                    )
                }
            }

            // One-click load all 12 show cues onto Soundboard
            Button(
                onClick = { onLoadAllCues(loadedToast) },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = StageAmberPrimary,
                    contentColor = StageObsidian
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("neverland_load_all_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlaylistAdd,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.neverland_load_all),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            // Act 1 - 5 Filter Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item(key = "act_all") {
                    ActChip(
                        selected = selectedAct == null,
                        label = stringResource(R.string.filter_all),
                        onClick = { selectedAct = null }
                    )
                }
                items((1..5).toList(), key = { it }) { act ->
                    val actLabel = when (appLanguage) {
                        AppLanguage.FR -> "Acte $act"
                        AppLanguage.AR -> "الفصل $act"
                        AppLanguage.ES -> "Acto $act"
                        AppLanguage.EN -> "Act $act"
                    }
                    ActChip(
                        selected = selectedAct == act,
                        label = actLabel,
                        onClick = { selectedAct = act }
                    )
                }
            }

            // Scene-by-scene Play Cues
            LazyColumn(
                contentPadding = PaddingValues(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
            ) {
                items(visibleCues, key = { it.id }) { spec ->
                    val previewId = "__neverland_${spec.id}__"
                    val isPreviewing = activeCueIds.contains(previewId)
                    val isAlreadyOnBoard = existingCueIds.contains(spec.id)

                    Surface(
                        color = StageCardSurface,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (isPreviewing) 1.5.dp else 1.dp,
                                color = if (isPreviewing) StageEmeraldLive else StageBorderSubtle,
                                shape = RoundedCornerShape(16.dp)
                            )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = StageVioletMood.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = spec.localizedActScene(appLanguage),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = StageVioletMood,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }

                                Surface(
                                    color = if (spec.behavior == CueBehavior.LOOP) {
                                        StageCyanContainer
                                    } else {
                                        StageAmberContainer
                                    },
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (spec.behavior == CueBehavior.LOOP) {
                                                Icons.Rounded.Loop
                                            } else {
                                                Icons.Rounded.Bolt
                                            },
                                            contentDescription = null,
                                            tint = if (spec.behavior == CueBehavior.LOOP) {
                                                StageCyanSecondary
                                            } else {
                                                StageAmberPrimary
                                            },
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = stringResource(
                                                if (spec.behavior == CueBehavior.LOOP) {
                                                    R.string.loop_badge
                                                } else {
                                                    R.string.sfx_badge
                                                }
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (spec.behavior == CueBehavior.LOOP) {
                                                StageCyanSecondary
                                            } else {
                                                StageAmberPrimary
                                            }
                                        )
                                    }
                                }
                            }

                            Text(
                                text = spec.localizedTitle(appLanguage),
                                style = MaterialTheme.typography.titleMedium,
                                color = StageTextPrimary
                            )
                            Text(
                                text = spec.localizedNote(appLanguage),
                                style = MaterialTheme.typography.bodyMedium,
                                color = StageTextSecondary
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        if (isPreviewing) onStopPreview(spec) else onPreviewCue(spec)
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isPreviewing) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        tint = if (isPreviewing) StageEmeraldLive else StageTextPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = stringResource(
                                            if (isPreviewing) R.string.modal_stop_preview else R.string.modal_preview
                                        ),
                                        color = if (isPreviewing) StageEmeraldLive else StageTextPrimary
                                    )
                                }

                                Button(
                                    onClick = { onAddCue(spec) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isAlreadyOnBoard) StageEmeraldContainer else StageAmberPrimary,
                                        contentColor = if (isAlreadyOnBoard) StageEmeraldLive else StageObsidian
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isAlreadyOnBoard) {
                                            Icons.Rounded.CheckCircle
                                        } else {
                                            Icons.Rounded.AddCircle
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = stringResource(R.string.library_add_cue),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActChip(
    selected: Boolean,
    label: String,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = StageVioletMood.copy(alpha = 0.22f),
            selectedLabelColor = StageVioletMood,
            containerColor = StageCardSurface,
            labelColor = StageTextSecondary
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = StageBorderSubtle,
            selectedBorderColor = StageVioletMood
        ),
        modifier = Modifier.height(38.dp)
    )
}
