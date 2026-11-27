package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CueBehavior
import com.example.model.SceneCue
import com.example.model.SoundboardFilter
import com.example.ui.theme.StageAmberContainer
import com.example.ui.theme.StageAmberPrimary
import com.example.ui.theme.StageBorderSubtle
import com.example.ui.theme.StageCardElevated
import com.example.ui.theme.StageCardSurface
import com.example.ui.theme.StageCyanContainer
import com.example.ui.theme.StageCyanSecondary
import com.example.ui.theme.StageEmeraldContainer
import com.example.ui.theme.StageEmeraldLive
import com.example.ui.theme.StageObsidian
import com.example.ui.theme.StageTextPrimary
import com.example.ui.theme.StageTextSecondary
import kotlin.math.roundToInt

@Composable
fun SoundboardScreen(
    cues: List<SceneCue>,
    activeCueIds: Set<String>,
    selectedFilter: SoundboardFilter,
    searchQuery: String,
    onSelectFilter: (SoundboardFilter) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleCue: (SceneCue) -> Unit,
    onCueVolumeChange: (String, Float) -> Unit,
    onDeleteCue: (String) -> Unit,
    onOpenCreateModal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val byBehavior = when (selectedFilter) {
        SoundboardFilter.ALL -> cues
        SoundboardFilter.LOOPS -> cues.filter { it.behavior == CueBehavior.LOOP }
        SoundboardFilter.SFX -> cues.filter { it.behavior == CueBehavior.SFX }
    }
    val q = searchQuery.trim().lowercase()
    val filteredCues = if (q.isEmpty()) {
        byBehavior
    } else {
        byBehavior.filter {
            it.title.lowercase().contains(q) ||
                it.description.lowercase().contains(q) ||
                it.bpmHint.lowercase().contains(q)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(StageObsidian)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                singleLine = true,
                placeholder = {
                    Text(
                        text = stringResource(R.string.search_cues_placeholder),
                        style = MaterialTheme.typography.bodyMedium,
                        color = StageTextSecondary
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = StageTextSecondary
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = StageTextSecondary
                            )
                        }
                    }
                },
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
                    .padding(start = 16.dp, end = 16.dp, top = 10.dp)
                    .testTag("soundboard_search_input")
            )

            // Filter Chips Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SoundboardFilterChip(
                    selected = selectedFilter == SoundboardFilter.ALL,
                    label = "${stringResource(R.string.filter_all)} (${cues.size})",
                    onClick = { onSelectFilter(SoundboardFilter.ALL) },
                    testTag = "filter_all_chip"
                )
                SoundboardFilterChip(
                    selected = selectedFilter == SoundboardFilter.LOOPS,
                    label = "${stringResource(R.string.filter_loops)} (${cues.count { it.behavior == CueBehavior.LOOP }})",
                    onClick = { onSelectFilter(SoundboardFilter.LOOPS) },
                    testTag = "filter_loops_chip"
                )
                SoundboardFilterChip(
                    selected = selectedFilter == SoundboardFilter.SFX,
                    label = "${stringResource(R.string.filter_sfx)} (${cues.count { it.behavior == CueBehavior.SFX }})",
                    onClick = { onSelectFilter(SoundboardFilter.SFX) },
                    testTag = "filter_sfx_chip"
                )
            }

            if (filteredCues.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = StageAmberPrimary,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = stringResource(R.string.empty_soundboard_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = StageTextPrimary
                        )
                        Text(
                            text = stringResource(R.string.empty_soundboard_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = StageTextSecondary
                        )
                    }
                }
            } else {
                BoxWithConstraints(modifier = Modifier.weight(1f)) {
                    val columns = when {
                        maxWidth >= 840.dp -> 3
                        maxWidth >= 520.dp -> 2
                        else -> 1
                    }
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(columns),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 4.dp,
                            bottom = 96.dp
                        ),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredCues, key = { it.id }) { cue ->
                            CueCard(
                                cue = cue,
                                isPlaying = activeCueIds.contains(cue.id),
                                onTogglePlay = { onToggleCue(cue) },
                                onVolumeChange = { vol -> onCueVolumeChange(cue.id, vol) },
                                onDelete = { onDeleteCue(cue.id) }
                            )
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onOpenCreateModal,
            containerColor = StageAmberPrimary,
            contentColor = StageObsidian,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("new_cue_fab")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.new_cue_button)
                )
                Text(
                    text = stringResource(R.string.new_cue_button),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun SoundboardFilterChip(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
    testTag: String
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
            selectedContainerColor = StageAmberContainer,
            selectedLabelColor = StageAmberPrimary,
            containerColor = StageCardSurface,
            labelColor = StageTextSecondary
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = StageBorderSubtle,
            selectedBorderColor = StageAmberPrimary
        ),
        modifier = Modifier
            .height(40.dp)
            .testTag(testTag)
    )
}

@Composable
private fun CueCard(
    cue: SceneCue,
    isPlaying: Boolean,
    onTogglePlay: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onDelete: () -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = if (isPlaying) StageEmeraldLive else StageBorderSubtle,
        label = "cue_border"
    )
    val containerColor by animateColorAsState(
        targetValue = if (isPlaying) StageCardElevated else StageCardSurface,
        label = "cue_bg"
    )

    val pulseAlpha = if (isPlaying) {
        val transition = rememberInfiniteTransition(label = "live_pulse")
        val value by transition.animateFloat(
            initialValue = 0.4f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(650),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse_alpha"
        )
        value
    } else {
        1f
    }

    Surface(
        color = containerColor,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isPlaying) 1.5.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(18.dp)
            )
            .testTag("cue_card_${cue.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = if (isPlaying) StageEmeraldContainer else StageObsidian,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .alpha(pulseAlpha)
                                    .clip(CircleShape)
                                    .background(if (isPlaying) StageEmeraldLive else StageTextSecondary)
                            )
                            Text(
                                text = stringResource(
                                    if (isPlaying) R.string.playing_status else R.string.idle_status
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isPlaying) StageEmeraldLive else StageTextSecondary
                            )
                        }
                    }

                    Surface(
                        color = if (cue.behavior == CueBehavior.LOOP) StageCyanContainer else StageAmberContainer,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (cue.behavior == CueBehavior.LOOP) {
                                    Icons.Rounded.Loop
                                } else {
                                    Icons.Rounded.Bolt
                                },
                                contentDescription = null,
                                tint = if (cue.behavior == CueBehavior.LOOP) StageCyanSecondary else StageAmberPrimary,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = stringResource(
                                    if (cue.behavior == CueBehavior.LOOP) R.string.loop_badge else R.string.sfx_badge
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (cue.behavior == CueBehavior.LOOP) StageCyanSecondary else StageAmberPrimary
                            )
                        }
                    }

                    if (cue.isCustomFile) {
                        Surface(
                            color = StageObsidian,
                            shape = RoundedCornerShape(50)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AudioFile,
                                contentDescription = "Custom Audio File",
                                tint = StageAmberPrimary,
                                modifier = Modifier
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                                    .size(13.dp)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("delete_cue_button_${cue.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.delete_cue),
                        tint = StageTextSecondary
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = cue.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = StageTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = cue.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = StageTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Per-cue trim volume slider for live stage mixing
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeDown,
                    contentDescription = stringResource(R.string.cue_volume_label),
                    tint = StageTextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Slider(
                    value = cue.volume,
                    onValueChange = onVolumeChange,
                    valueRange = 0.1f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = if (isPlaying) StageEmeraldLive else StageCyanSecondary,
                        activeTrackColor = if (isPlaying) StageEmeraldLive else StageCyanSecondary,
                        inactiveTrackColor = StageObsidian
                    ),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${(cue.volume * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = StageTextSecondary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (cue.bpmHint.isNotBlank()) {
                    Surface(
                        color = StageObsidian,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = cue.bpmHint,
                            style = MaterialTheme.typography.labelMedium,
                            color = StageTextSecondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                }

                Button(
                    onClick = onTogglePlay,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPlaying) StageEmeraldLive else StageAmberPrimary,
                        contentColor = StageObsidian
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("play_cue_button_${cue.id}")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            isPlaying -> stringResource(R.string.stop_cue)
                            cue.behavior == CueBehavior.SFX -> stringResource(R.string.trigger_sfx)
                            else -> stringResource(R.string.play_cue)
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
