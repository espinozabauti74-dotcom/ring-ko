package com.example.online

import androidx.activity.compose.BackHandler
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CalloutTone
import com.example.model.PunchType
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaCard
import com.example.ui.theme.ArenaCardElevated
import com.example.ui.theme.ArenaObsidian
import com.example.ui.theme.ArenaSlate
import com.example.ui.theme.ChalkWhite
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.CobaltGlow
import com.example.ui.theme.CrimsonCorner
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.StaminaEmerald
import com.example.ui.theme.WarningAmber
import kotlin.math.abs

@Composable
fun OnlineFightScreen(
    state: OnlineFightUiState,
    onMove: (Float) -> Unit,
    onSetGuard: (Boolean) -> Unit,
    onDodge: () -> Unit,
    onThrowPunch: (PunchType) -> Unit,
    onSkipPresentation: () -> Unit,
    onExit: () -> Unit
) {
    BackHandler { onExit() }
    var dodgeSwaySign by remember { mutableFloatStateOf(-1f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ArenaObsidian)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top HUD
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ArenaSlate.copy(alpha = 0.94f))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(
                        onClick = onExit,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(ArenaCard)
                            .testTag("online_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Salir",
                            tint = ChalkWhite
                        )
                    }

                    Surface(
                        color = ArenaCard,
                        border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.65f)),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        val secs = (state.roundTimeMs / 1000L).toInt().coerceAtLeast(0)
                        val roomLabel = if (state.isWifiLocal) "WI-FI LOCAL" else "SALA ${state.matchId}"
                        Text(
                            text = "$roomLabel • R${state.currentRound}/${state.maxRounds} • ${String.format("%02d:%02d", secs / 60, secs % 60)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = ChampionshipGold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.myName.uppercase(),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = CrimsonCorner,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        LinearProgressIndicator(
                            progress = { (state.myHp / state.myMaxHp).coerceIn(0f, 1f) },
                            color = CrimsonCorner,
                            trackColor = ArenaObsidian,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { (state.myStamina / 100f).coerceIn(0f, 1f) },
                            color = StaminaEmerald,
                            trackColor = ArenaObsidian,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = state.oppName.uppercase(),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = CobaltGlow,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        LinearProgressIndicator(
                            progress = { (state.oppHp / state.oppMaxHp).coerceIn(0f, 1f) },
                            color = CobaltGlow,
                            trackColor = ArenaObsidian,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { (state.oppStamina / 100f).coerceIn(0f, 1f) },
                            color = WarningAmber,
                            trackColor = ArenaObsidian,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                    }
                }
            }

            // First-Person Ring Arena (same perspective on both devices)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                var dragX by remember { mutableFloatStateOf(0f) }
                var dragY by remember { mutableFloatStateOf(0f) }
                var swipeHandled by remember { mutableStateOf(false) }

                OnlineFirstPersonRingCanvas(
                    state = state,
                    dodgeSwaySign = dodgeSwaySign,
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(state.phase) {
                            if (state.phase != OnlineBoutPhase.FIGHTING) return@pointerInput
                            detectTapGestures { offset ->
                                if (offset.x < size.width * 0.5f) {
                                    onThrowPunch(PunchType.JAB)
                                } else {
                                    onThrowPunch(PunchType.CROSS)
                                }
                            }
                        }
                        .pointerInput(state.phase) {
                            if (state.phase != OnlineBoutPhase.FIGHTING) return@pointerInput
                            detectDragGestures(
                                onDragStart = {
                                    dragX = 0f
                                    dragY = 0f
                                    swipeHandled = false
                                },
                                onDrag = { _, dragAmount ->
                                    if (swipeHandled) return@detectDragGestures
                                    dragX += dragAmount.x
                                    dragY += dragAmount.y
                                    val threshold = 48f
                                    if (abs(dragX) > threshold && abs(dragX) > abs(dragY)) {
                                        swipeHandled = true
                                        dodgeSwaySign = if (dragX < 0f) 1f else -1f
                                        onDodge()
                                    } else if (dragY < -threshold && abs(dragY) > abs(dragX)) {
                                        swipeHandled = true
                                        onThrowPunch(PunchType.UPPERCUT)
                                    }
                                }
                            )
                        }
                )

                if (state.phase == OnlineBoutPhase.FIGHTING) {
                    val rawDist = abs(state.myPosX - state.oppPosX)
                    val distLabel = when {
                        rawDist <= 0.45f -> "DISTANCIA: CORTA (+CERCA)"
                        rawDist >= 0.85f -> "DISTANCIA: LEJOS (+ENERGÍA)"
                        else -> "DISTANCIA: MEDIA"
                    }
                    val distColor = when {
                        rawDist <= 0.45f -> CrimsonCorner
                        rawDist >= 0.85f -> StaminaEmerald
                        else -> MutedSteel
                    }
                    Surface(
                        color = ArenaObsidian.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, ArenaBorder),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = 10.dp, top = 8.dp)
                    ) {
                        Text(
                            text = distLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = distColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = state.calloutText.isNotEmpty(),
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 34.dp)
                ) {
                    val badgeColor = when (state.calloutTone) {
                        CalloutTone.EMERALD -> StaminaEmerald
                        CalloutTone.GOLD -> ChampionshipGold
                        CalloutTone.CRIMSON -> CrimsonCorner
                        CalloutTone.COBALT -> CobaltGlow
                        CalloutTone.WHITE -> ChalkWhite
                    }
                    Surface(
                        color = ArenaObsidian.copy(alpha = 0.85f),
                        border = BorderStroke(1.5.dp, badgeColor),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = state.calloutText,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = badgeColor,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            // First-Person Controls (Approach/Retreat + Dodge L/R + Guard + 4 Punches)
            val forwardDir = if (state.myPosX <= state.oppPosX) 1f else -1f
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ArenaSlate)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    HoldControlButton(
                        label = "▲ ENTRAR",
                        accent = CrimsonCorner,
                        onHoldChange = { held -> onMove(if (held) forwardDir else 0f) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    )
                    HoldControlButton(
                        label = "▼ SALIR",
                        accent = StaminaEmerald,
                        onHoldChange = { held -> onMove(if (held) -forwardDir else 0f) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = {
                            dodgeSwaySign = 1f
                            onDodge()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ArenaCardElevated,
                            contentColor = ChampionshipGold
                        ),
                        border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("← ESQ", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                    HoldControlButton(
                        label = "GUARDIA",
                        accent = StaminaEmerald,
                        onHoldChange = onSetGuard,
                        modifier = Modifier
                            .weight(1.35f)
                            .height(48.dp)
                    )
                    Button(
                        onClick = {
                            dodgeSwaySign = -1f
                            onDodge()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ArenaCardElevated,
                            contentColor = ChampionshipGold
                        ),
                        border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("ESQ →", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf(
                        PunchType.JAB to "JAB",
                        PunchType.HOOK to "GANCHO",
                        PunchType.UPPERCUT to "UPPER",
                        PunchType.CROSS to "RECTO"
                    ).forEach { (punch, label) ->
                        Button(
                            onClick = { onThrowPunch(punch) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CrimsonCorner,
                                contentColor = ChalkWhite
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("online_punch_${punch.name}")
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Loading / Waiting / Presentation / Error / Finished Overlays
        when (state.phase) {
            OnlineBoutPhase.LOADING -> {
                OverlayCard {
                    CircularProgressIndicator(color = ChampionshipGold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("CONECTANDO AL RING...", style = MaterialTheme.typography.titleLarge, color = ChalkWhite)
                }
            }

            OnlineBoutPhase.WAITING_OPPONENT -> {
                OverlayCard {
                    Text(
                        text = if (state.isWifiLocal) "ESPERANDO RIVAL EN WI-FI" else "ESPERANDO RIVAL ONLINE",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ChampionshipGold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (state.isWifiLocal) {
                            "El otro celular debe estar en el mismo Wi-Fi o Zona Wi-Fi y tocar tu sala, o ingresar esta dirección:"
                        } else {
                            "Comparte este código para que tu oponente se una a la pelea:"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSteel,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = ArenaObsidian,
                        border = BorderStroke(2.dp, ChampionshipGold),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        val displayCode = if (state.isWifiLocal && state.wifiAddressHint.isNotBlank()) {
                            state.wifiAddressHint
                        } else {
                            state.matchId
                        }
                        Text(
                            text = displayCode,
                            style = if (state.isWifiLocal) {
                                MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                            } else {
                                MaterialTheme.typography.displayLarge.copy(letterSpacing = 6.sp)
                            },
                            color = ChampionshipGold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    CircularProgressIndicator(color = ChampionshipGold, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedButton(
                        onClick = onExit,
                        border = BorderStroke(1.dp, CrimsonCorner),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("CANCELAR SALA", color = CrimsonCorner)
                    }
                }
            }

            OnlineBoutPhase.PRESENTATION -> {
                OverlayCard {
                    Text(
                        text = if (state.isWifiLocal) "¡COMBATE WI-FI!" else "¡COMBATE ONLINE!",
                        style = MaterialTheme.typography.headlineLarge,
                        color = ChampionshipGold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${state.myName}  VS  ${state.oppName}",
                        style = MaterialTheme.typography.titleLarge,
                        color = ChalkWhite,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${state.maxRounds} ROUNDS • RING EN VIVO",
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedSteel
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = onSkipPresentation,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChampionshipGold,
                            contentColor = ArenaObsidian
                        ),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("¡EMPEZAR YA!", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            OnlineBoutPhase.FINISHED -> {
                val won = state.winnerIsMe == true
                OverlayCard {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = if (won) ChampionshipGold else MutedSteel,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (won) (if (state.isWifiLocal) "¡VICTORIA WI-FI!" else "¡VICTORIA ONLINE!") else "DERROTA",
                        style = MaterialTheme.typography.displaySmall,
                        color = if (won) ChampionshipGold else CrimsonCorner,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Por ${state.winMethod ?: "KO"} • ${state.myName} vs ${state.oppName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ChalkWhite,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onExit,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChampionshipGold,
                            contentColor = ArenaObsidian
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("online_finish_exit_button")
                    ) {
                        Text("VOLVER AL MENÚ", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            OnlineBoutPhase.ERROR -> {
                OverlayCard {
                    Text(
                        text = "AVISO DE SALA",
                        style = MaterialTheme.typography.headlineMedium,
                        color = CrimsonCorner
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = state.errorMessage ?: "Se perdió la conexión con la sala.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ChalkWhite,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = onExit,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChampionshipGold,
                            contentColor = ArenaObsidian
                        ),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("VOLVER AL MENÚ", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            OnlineBoutPhase.FIGHTING -> Unit
        }
    }
}

@Composable
private fun OverlayCard(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ArenaObsidian.copy(alpha = 0.72f)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = ArenaCard),
            border = BorderStroke(2.dp, ChampionshipGold),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .padding(24.dp)
                .widthIn(max = 420.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(24.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
private fun HoldControlButton(
    label: String,
    accent: Color,
    onHoldChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var pressed by remember { mutableStateOf(false) }
    Surface(
        color = if (pressed) accent.copy(alpha = 0.28f) else ArenaCardElevated,
        border = BorderStroke(1.5.dp, if (pressed) accent else ArenaBorder),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier.pointerInput(Unit) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false)
                pressed = true
                onHoldChange(true)
                waitForUpOrCancellation()
                pressed = false
                onHoldChange(false)
            }
        }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (pressed) ChalkWhite else accent,
                maxLines = 1
            )
        }
    }
}
