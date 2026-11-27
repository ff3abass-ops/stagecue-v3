package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AdvisorMessage
import com.example.model.AdvisorRecommendation
import com.example.model.AppLanguage
import com.example.model.CueBehavior
import com.example.ui.theme.StageAmberContainer
import com.example.ui.theme.StageAmberPrimary
import com.example.ui.theme.StageBorderSubtle
import com.example.ui.theme.StageCardElevated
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

private data class QuickScenePrompt(val label: String, val prompt: String)

private fun quickPromptsForLanguage(language: AppLanguage): List<QuickScenePrompt> = when (language) {
    AppLanguage.FR -> listOf(
        QuickScenePrompt("Ouverture calme", "Une ouverture calme sous une lumière tamisée"),
        QuickScenePrompt("Suspense", "Scène de suspense et horloge qui tourne dans le noir"),
        QuickScenePrompt("Tristesse", "Adieu triste sous une pluie fine"),
        QuickScenePrompt("Choc soudain", "Choc soudain et coup de tonnerre"),
        QuickScenePrompt("Bataille", "Scène de bataille et duel à l'épée"),
        QuickScenePrompt("Désert", "Voyage dans le désert sous les étoiles"),
        QuickScenePrompt("Espoir final", "Fin pleine d'espoir et grand final")
    )

    AppLanguage.AR -> listOf(
        QuickScenePrompt("افتتاحية هادئة", "افتتاحية هادئة تحت أضواء المسرح الدافئة"),
        QuickScenePrompt("غموض وتوتر", "مشهد غامض ومليء بالتوتر قبل كشف الحقيقة"),
        QuickScenePrompt("حزن ومطر", "وداع حزين تحت المطر"),
        QuickScenePrompt("صدمة مفاجئة", "صدمة مفاجئة ورعد قوي"),
        QuickScenePrompt("صحراء وتراث", "مشهد صحراوي تراثي مهيب"),
        QuickScenePrompt("نهاية مشرقة", "نهاية مفعمة بالأمل والانتصار")
    )

    AppLanguage.ES -> listOf(
        QuickScenePrompt("Apertura calma", "Apertura tranquila bajo luces suaves"),
        QuickScenePrompt("Suspenso", "Escena de suspenso y misterio en la oscuridad"),
        QuickScenePrompt("Tristeza", "Despedida con tristeza bajo la lluvia"),
        QuickScenePrompt("Choque súbito", "Giro dramático con choque y trueno"),
        QuickScenePrompt("Batalla", "Escena de batalla y duelo de espadas"),
        QuickScenePrompt("Final feliz", "Final lleno de esperanza y victoria")
    )

    AppLanguage.EN -> listOf(
        QuickScenePrompt("Calm Opening", "Calm opening monologue under warm stage lights"),
        QuickScenePrompt("Suspense", "High suspense confrontation with ticking clock"),
        QuickScenePrompt("Sorrow", "Deep sorrow and quiet farewell in the rain"),
        QuickScenePrompt("Sudden Shock", "Sudden shock plot twist and thunder blackout"),
        QuickScenePrompt("Desert Epic", "Ancient desert caravan journey at twilight"),
        QuickScenePrompt("Sci-Fi Bridge", "Spaceship bridge tension before warp jump"),
        QuickScenePrompt("Hopeful Ending", "Hopeful uplifting dawn finale and applause")
    )
}

@Composable
fun MusicAdvisorScreen(
    messages: List<AdvisorMessage>,
    isThinking: Boolean,
    appLanguage: AppLanguage,
    onSendPrompt: (String) -> Unit,
    onAddRecommendation: (String, AdvisorRecommendation) -> Unit,
    onOpenSoundboard: () -> Unit,
    onClearChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    var inputText by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()
    val quickPrompts = quickPromptsForLanguage(appLanguage)

    LaunchedEffect(messages.size, isThinking) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(StageObsidian)
    ) {
        Surface(
            color = StageCardSurface,
            modifier = Modifier
                .fillMaxWidth()
                .border(width = 0.5.dp, color = StageBorderSubtle)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = StageCyanSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(R.string.advisor_notice_banner),
                        style = MaterialTheme.typography.bodyMedium,
                        color = StageTextSecondary
                    )
                }
                IconButton(
                    onClick = onClearChat,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("clear_chat_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteSweep,
                        contentDescription = stringResource(R.string.advisor_clear_chat),
                        tint = StageTextSecondary
                    )
                }
            }
        }

        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            items(messages, key = { it.id }) { message ->
                AdvisorMessageItem(
                    message = message,
                    onAddRecommendation = { rec -> onAddRecommendation(message.id, rec) },
                    onOpenSoundboard = onOpenSoundboard
                )
            }

            if (isThinking) {
                item(key = "thinking_indicator") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .padding(vertical = 4.dp)
                            .background(StageCardSurface, RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = StageAmberPrimary
                        )
                        Text(
                            text = "…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = StageTextSecondary
                        )
                    }
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(quickPrompts, key = { it.label }) { item ->
                AssistChip(
                    onClick = { onSendPrompt(item.prompt) },
                    label = {
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                            tint = StageAmberPrimary
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = StageCardSurface,
                        labelColor = StageTextPrimary
                    ),
                    border = AssistChipDefaults.assistChipBorder(
                        enabled = true,
                        borderColor = StageBorderSubtle
                    ),
                    modifier = Modifier.height(40.dp)
                )
            }
        }

        Surface(
            color = StageConsoleSurface,
            modifier = Modifier
                .fillMaxWidth()
                .border(width = 1.dp, color = StageBorderSubtle)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.advisor_input_placeholder),
                            style = MaterialTheme.typography.bodyMedium,
                            color = StageTextSecondary
                        )
                    },
                    maxLines = 3,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (inputText.isNotBlank()) {
                                onSendPrompt(inputText)
                                inputText = ""
                            }
                        }
                    ),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = StageCardSurface,
                        unfocusedContainerColor = StageCardSurface,
                        focusedBorderColor = StageAmberPrimary,
                        unfocusedBorderColor = StageBorderSubtle,
                        focusedTextColor = StageTextPrimary,
                        unfocusedTextColor = StageTextPrimary,
                        cursorColor = StageAmberPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("advisor_prompt_input")
                )

                Button(
                    onClick = {
                        if (inputText.isNotBlank()) {
                            onSendPrompt(inputText)
                            inputText = ""
                        }
                    },
                    enabled = inputText.isNotBlank() && !isThinking,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StageAmberPrimary,
                        contentColor = StageObsidian,
                        disabledContainerColor = StageCardElevated,
                        disabledContentColor = StageTextSecondary
                    ),
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .size(52.dp)
                        .testTag("advisor_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = stringResource(R.string.advisor_send),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AdvisorMessageItem(
    message: AdvisorMessage,
    onAddRecommendation: (AdvisorRecommendation) -> Unit,
    onOpenSoundboard: () -> Unit
) {
    val horizontalAlignment = if (message.isFromUser) Alignment.End else Alignment.Start

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = horizontalAlignment
    ) {
        if (message.isFromUser) {
            Surface(
                color = StageAmberContainer,
                shape = RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp),
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .border(
                        1.dp,
                        StageAmberPrimary.copy(alpha = 0.45f),
                        RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp)
                    )
            ) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = StageTextPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
        } else {
            Surface(
                color = StageCardSurface,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .widthIn(max = 580.dp)
                    .border(1.dp, StageBorderSubtle, RoundedCornerShape(18.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = StageTextPrimary
                    )

                    message.recommendation?.let { rec ->
                        Surface(
                            color = StageConsoleSurface,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, StageBorderSubtle, RoundedCornerShape(14.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                            text = rec.detectedMood,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = StageVioletMood,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }

                                    Surface(
                                        color = StageCyanContainer,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = stringResource(
                                                if (rec.behavior == CueBehavior.LOOP) R.string.loop_badge else R.string.sfx_badge
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = StageCyanSecondary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MusicNote,
                                        contentDescription = null,
                                        tint = StageAmberPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = rec.musicalStyle,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = StageTextPrimary
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Speed,
                                        contentDescription = null,
                                        tint = StageCyanSecondary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = rec.bpmRange,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = StageCyanSecondary
                                    )
                                }

                                Text(
                                    text = rec.dramaticReasoning,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = StageTextSecondary
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Button(
                                        onClick = { onAddRecommendation(rec) },
                                        enabled = !message.isAddedToBoard,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (message.isAddedToBoard) StageEmeraldContainer else StageAmberPrimary,
                                            contentColor = if (message.isAddedToBoard) StageEmeraldLive else StageObsidian,
                                            disabledContainerColor = StageEmeraldContainer,
                                            disabledContentColor = StageEmeraldLive
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("add_recommended_cue_button_${message.id}")
                                    ) {
                                        Icon(
                                            imageVector = if (message.isAddedToBoard) {
                                                Icons.Rounded.CheckCircle
                                            } else {
                                                Icons.Rounded.AddCircle
                                            },
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (message.isAddedToBoard) {
                                                stringResource(R.string.advisor_added_to_board)
                                            } else {
                                                "${stringResource(R.string.advisor_add_to_board)}: ${rec.cueTitle}"
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    if (message.isAddedToBoard) {
                                        TextButton(
                                            onClick = onOpenSoundboard,
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Text(
                                                text = stringResource(R.string.tab_soundboard),
                                                color = StageAmberPrimary,
                                                style = MaterialTheme.typography.labelLarge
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
    }
}
