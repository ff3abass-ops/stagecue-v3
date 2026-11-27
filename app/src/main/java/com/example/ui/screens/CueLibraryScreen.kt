package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CueBehavior
import com.example.model.PresetCategory
import com.example.model.SynthPreset
import com.example.ui.theme.StageAmberContainer
import com.example.ui.theme.StageAmberPrimary
import com.example.ui.theme.StageBorderSubtle
import com.example.ui.theme.StageCardSurface
import com.example.ui.theme.StageCyanContainer
import com.example.ui.theme.StageCyanSecondary
import com.example.ui.theme.StageEmeraldContainer
import com.example.ui.theme.StageEmeraldLive
import com.example.ui.theme.StageObsidian
import com.example.ui.theme.StageTextPrimary
import com.example.ui.theme.StageTextSecondary

@Composable
fun CueLibraryScreen(
    selectedPack: PresetCategory?,
    activeCueIds: Set<String>,
    onSelectPack: (PresetCategory?) -> Unit,
    onPreviewPreset: (SynthPreset) -> Unit,
    onStopPreview: (SynthPreset) -> Unit,
    onAddPresetToBoard: (SynthPreset) -> Unit,
    modifier: Modifier = Modifier
) {
    val presets = if (selectedPack == null) {
        SynthPreset.entries
    } else {
        SynthPreset.entries.filter { it.presetCategory == selectedPack }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(StageObsidian)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = stringResource(R.string.library_title),
                style = MaterialTheme.typography.headlineSmall,
                color = StageTextPrimary
            )
            Text(
                text = stringResource(R.string.library_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = StageTextSecondary
            )
        }

        // Pack Filter Row
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            item(key = "pack_all") {
                PackChip(
                    selected = selectedPack == null,
                    label = stringResource(R.string.pack_all),
                    onClick = { onSelectPack(null) }
                )
            }
            item(key = "pack_nature") {
                PackChip(
                    selected = selectedPack == PresetCategory.ATMOSPHERE_NATURE,
                    label = stringResource(R.string.pack_nature),
                    onClick = { onSelectPack(PresetCategory.ATMOSPHERE_NATURE) }
                )
            }
            item(key = "pack_drama") {
                PackChip(
                    selected = selectedPack == PresetCategory.DRAMA_TENSION,
                    label = stringResource(R.string.pack_drama),
                    onClick = { onSelectPack(PresetCategory.DRAMA_TENSION) }
                )
            }
            item(key = "pack_world") {
                PackChip(
                    selected = selectedPack == PresetCategory.WORLD_CULTURE,
                    label = stringResource(R.string.pack_world),
                    onClick = { onSelectPack(PresetCategory.WORLD_CULTURE) }
                )
            }
            item(key = "pack_scifi") {
                PackChip(
                    selected = selectedPack == PresetCategory.SCIFI_TECH,
                    label = stringResource(R.string.pack_scifi),
                    onClick = { onSelectPack(PresetCategory.SCIFI_TECH) }
                )
            }
            item(key = "pack_foley") {
                PackChip(
                    selected = selectedPack == PresetCategory.FOLEY_SFX,
                    label = stringResource(R.string.pack_foley),
                    onClick = { onSelectPack(PresetCategory.FOLEY_SFX) }
                )
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val columns = when {
                maxWidth >= 840.dp -> 3
                maxWidth >= 520.dp -> 2
                else -> 1
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(presets, key = { it.name }) { preset ->
                    val previewId = "__lib_${preset.name}__"
                    val isPreviewing = activeCueIds.contains(previewId)

                    Surface(
                        color = StageCardSurface,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (isPreviewing) 1.5.dp else 1.dp,
                                color = if (isPreviewing) StageEmeraldLive else StageBorderSubtle,
                                shape = RoundedCornerShape(18.dp)
                            )
                            .testTag("library_preset_${preset.name}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = if (preset.defaultBehavior == CueBehavior.LOOP) {
                                        StageCyanContainer
                                    } else {
                                        StageAmberContainer
                                    },
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (preset.defaultBehavior == CueBehavior.LOOP) {
                                                Icons.Rounded.Loop
                                            } else {
                                                Icons.Rounded.Bolt
                                            },
                                            contentDescription = null,
                                            tint = if (preset.defaultBehavior == CueBehavior.LOOP) {
                                                StageCyanSecondary
                                            } else {
                                                StageAmberPrimary
                                            },
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = stringResource(
                                                if (preset.defaultBehavior == CueBehavior.LOOP) {
                                                    R.string.loop_badge
                                                } else {
                                                    R.string.sfx_badge
                                                }
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (preset.defaultBehavior == CueBehavior.LOOP) {
                                                StageCyanSecondary
                                            } else {
                                                StageAmberPrimary
                                            }
                                        )
                                    }
                                }

                                Surface(
                                    color = StageObsidian,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = preset.defaultBpm,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = StageTextSecondary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = preset.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = StageTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = preset.summary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = StageTextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        if (isPreviewing) {
                                            onStopPreview(preset)
                                        } else {
                                            onPreviewPreset(preset)
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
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
                                    onClick = { onAddPresetToBoard(preset) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = StageAmberPrimary,
                                        contentColor = StageObsidian
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("add_library_preset_${preset.name}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AddCircle,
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
private fun PackChip(
    selected: Boolean,
    label: String,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = StageEmeraldContainer,
            selectedLabelColor = StageEmeraldLive,
            containerColor = StageCardSurface,
            labelColor = StageTextSecondary
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = StageBorderSubtle,
            selectedBorderColor = StageEmeraldLive
        ),
        modifier = Modifier.height(40.dp)
    )
}
