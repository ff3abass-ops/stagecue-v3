package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.local.ImportedAudioFile
import com.example.model.CueBehavior
import com.example.model.SynthPreset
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateCueModal(
    importedAudio: ImportedAudioFile?,
    isImportingAudio: Boolean,
    isPreviewPlaying: Boolean,
    onDismiss: () -> Unit,
    onImportAudioUri: (Uri) -> Unit,
    onClearImportedAudio: () -> Unit,
    onPreviewPreset: (SynthPreset, CueBehavior) -> Unit,
    onStopPreview: () -> Unit,
    onSaveCue: (
        title: String,
        description: String,
        behavior: CueBehavior,
        useCustomFile: Boolean,
        preset: SynthPreset
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var behavior by rememberSaveable { mutableStateOf(CueBehavior.LOOP) }
    var useCustomFile by rememberSaveable { mutableStateOf(false) }
    var selectedPreset by rememberSaveable { mutableStateOf(SynthPreset.AMBIENT_DRONE) }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            onImportAudioUri(uri)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = StageConsoleSurface,
        contentColor = StageTextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.modal_create_title),
                style = MaterialTheme.typography.headlineSmall,
                color = StageTextPrimary
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(stringResource(R.string.modal_scene_name)) },
                placeholder = { Text("e.g., Act II Courtyard Rain") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = StageCardSurface,
                    unfocusedContainerColor = StageCardSurface,
                    focusedBorderColor = StageAmberPrimary,
                    unfocusedBorderColor = StageBorderSubtle,
                    focusedTextColor = StageTextPrimary,
                    unfocusedTextColor = StageTextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("modal_cue_title_input")
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text(stringResource(R.string.modal_scene_desc)) },
                placeholder = { Text("Short dramatic note for the stage operator") },
                maxLines = 2,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = StageCardSurface,
                    unfocusedContainerColor = StageCardSurface,
                    focusedBorderColor = StageAmberPrimary,
                    unfocusedBorderColor = StageBorderSubtle,
                    focusedTextColor = StageTextPrimary,
                    unfocusedTextColor = StageTextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("modal_cue_desc_input")
            )

            // Playback Behavior: Loop vs One-Shot SFX
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.modal_behavior_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = StageTextSecondary
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = behavior == CueBehavior.LOOP,
                        onClick = { behavior = CueBehavior.LOOP },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = StageCyanContainer,
                            activeContentColor = StageCyanSecondary,
                            inactiveContainerColor = StageCardSurface,
                            inactiveContentColor = StageTextSecondary
                        ),
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.Loop,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    ) {
                        Text(stringResource(R.string.modal_behavior_loop))
                    }
                    SegmentedButton(
                        selected = behavior == CueBehavior.SFX,
                        onClick = { behavior = CueBehavior.SFX },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = StageAmberContainer,
                            activeContentColor = StageAmberPrimary,
                            inactiveContainerColor = StageCardSurface,
                            inactiveContentColor = StageTextSecondary
                        ),
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    ) {
                        Text(stringResource(R.string.modal_behavior_sfx))
                    }
                }
            }

            // Audio Source: Synthesizer Preset vs Local Audio File
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.modal_source_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = StageTextSecondary
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = !useCustomFile,
                        onClick = { useCustomFile = false },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = StageAmberContainer,
                            activeContentColor = StageAmberPrimary,
                            inactiveContainerColor = StageCardSurface,
                            inactiveContentColor = StageTextSecondary
                        )
                    ) {
                        Text(stringResource(R.string.modal_source_synth))
                    }
                    SegmentedButton(
                        selected = useCustomFile,
                        onClick = {
                            onStopPreview()
                            useCustomFile = true
                        },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = StageAmberContainer,
                            activeContentColor = StageAmberPrimary,
                            inactiveContainerColor = StageCardSurface,
                            inactiveContentColor = StageTextSecondary
                        )
                    ) {
                        Text(stringResource(R.string.modal_source_file))
                    }
                }
            }

            if (!useCustomFile) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SynthPreset.entries.forEach { preset ->
                        val isSelected = selectedPreset == preset
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedPreset = preset
                                behavior = preset.defaultBehavior
                                onStopPreview()
                            },
                            label = {
                                Text(
                                    text = preset.displayName,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = StageAmberContainer,
                                selectedLabelColor = StageAmberPrimary,
                                containerColor = StageCardSurface,
                                labelColor = StageTextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = StageBorderSubtle,
                                selectedBorderColor = StageAmberPrimary
                            )
                        )
                    }
                }

                // Live Synth Preview Row
                Surface(
                    color = StageCardSurface,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, StageBorderSubtle, RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedPreset.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = StageTextPrimary
                            )
                            Text(
                                text = selectedPreset.summary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = StageTextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        OutlinedButton(
                            onClick = {
                                if (isPreviewPlaying) {
                                    onStopPreview()
                                } else {
                                    onPreviewPreset(selectedPreset, behavior)
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(44.dp)
                        ) {
                            Icon(
                                imageVector = if (isPreviewPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = if (isPreviewPlaying) StageEmeraldLive else StageAmberPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(
                                    if (isPreviewPlaying) R.string.modal_stop_preview else R.string.modal_preview
                                ),
                                color = if (isPreviewPlaying) StageEmeraldLive else StageAmberPrimary
                            )
                        }
                    }
                }
            } else {
                Surface(
                    color = StageCardSurface,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, StageBorderSubtle, RoundedCornerShape(14.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (importedAudio != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AudioFile,
                                    contentDescription = null,
                                    tint = StageEmeraldLive
                                )
                                Text(
                                    text = importedAudio.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = StageEmeraldLive,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = onClearImportedAudio) {
                                    Text("Change")
                                }
                            }
                        } else {
                            Button(
                                onClick = {
                                    audioPickerLauncher.launch(arrayOf("audio/*"))
                                },
                                enabled = !isImportingAudio,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = StageEmeraldContainer,
                                    contentColor = StageEmeraldLive
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("pick_audio_file_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.UploadFile,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isImportingAudio) {
                                        "Importing audio…"
                                    } else {
                                        stringResource(R.string.modal_pick_audio)
                                    },
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Text(stringResource(R.string.modal_cancel), color = StageTextSecondary)
                }

                val canSave = title.isNotBlank() && (!useCustomFile || importedAudio != null)
                Button(
                    onClick = {
                        onSaveCue(title, description, behavior, useCustomFile, selectedPreset)
                    },
                    enabled = canSave,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StageAmberPrimary,
                        contentColor = StageObsidian
                    ),
                    modifier = Modifier
                        .weight(1.5f)
                        .height(50.dp)
                        .testTag("modal_save_cue_button")
                ) {
                    Text(
                        text = stringResource(R.string.modal_save_cue),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
