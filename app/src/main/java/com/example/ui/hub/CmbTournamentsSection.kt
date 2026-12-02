package com.example.ui.hub

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsMma
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CmbBeltTier
import com.example.model.CmbTournamentCatalog
import com.example.model.CmbTournamentProgress
import com.example.model.CmbTournamentSpec
import com.example.model.FighterRoster
import com.example.ui.components.CmbBeltGraphic
import com.example.ui.components.FighterAvatarBadge
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaCard
import com.example.ui.theme.ArenaCardElevated
import com.example.ui.theme.ArenaObsidian
import com.example.ui.theme.ChalkWhite
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.CrimsonCorner
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.StaminaEmerald

@Composable
fun CmbTournamentsSection(
    progress: CmbTournamentProgress,
    onStartTournamentBout: (tournamentId: String, forceRestart: Boolean) -> Unit,
    onResetTournament: (tournamentId: String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // CMB Championship Belt Trophy Case
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ArenaCard),
                border = BorderStroke(1.5.dp, Color(0xFF10B981).copy(alpha = 0.65f)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = ChampionshipGold,
                                modifier = Modifier.size(22.dp)
                            )
                            Column {
                                Text(
                                    text = "VITRINA DE CINTURONES CMB",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ChampionshipGold
                                )
                                Text(
                                    text = "Gana 3 combates seguidos en cada llave oficial.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedSteel
                                )
                            }
                        }

                        Surface(
                            color = Color(0xFF0A6E35).copy(alpha = 0.25f),
                            border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = "${progress.earnedBeltIds.size}/3",
                                style = MaterialTheme.typography.labelLarge,
                                color = StaminaEmerald,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CmbBeltTier.entries.forEach { tier ->
                            val unlocked = progress.earnedBeltIds.contains(tier.id)
                            Surface(
                                color = if (unlocked) ArenaCardElevated else ArenaObsidian.copy(alpha = 0.65f),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (unlocked) tier.platePrimary.copy(alpha = 0.8f) else ArenaBorder
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("belt_showcase_${tier.id}")
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(8.dp)
                                ) {
                                    CmbBeltGraphic(
                                        tier = tier,
                                        unlocked = unlocked,
                                        width = 88.dp,
                                        height = 38.dp
                                    )
                                    Text(
                                        text = tier.shortTitle,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (unlocked) ChalkWhite else MutedSteel,
                                        maxLines = 1
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (unlocked) Icons.Default.CheckCircle else Icons.Default.Lock,
                                            contentDescription = null,
                                            tint = if (unlocked) StaminaEmerald else MutedSteel,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = if (unlocked) "TUYO" else "BLOQ.",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = if (unlocked) StaminaEmerald else MutedSteel
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Individual Tournament Bracket Cards
        items(CmbTournamentCatalog.tournaments, key = { it.id }) { spec ->
            CmbTournamentCard(
                spec = spec,
                progress = progress,
                onStartBout = { forceRestart -> onStartTournamentBout(spec.id, forceRestart) },
                onReset = { onResetTournament(spec.id) }
            )
        }
    }
}

@Composable
private fun CmbTournamentCard(
    spec: CmbTournamentSpec,
    progress: CmbTournamentProgress,
    onStartBout: (forceRestart: Boolean) -> Unit,
    onReset: () -> Unit
) {
    val isEarned = progress.earnedBeltIds.contains(spec.id)
    val isActiveRun = progress.activeTournamentId == spec.id
    val isEliminated = isActiveRun && progress.eliminated
    val activeStage = if (isActiveRun) progress.currentStageIndex.coerceIn(0, 2) else 0
    val borderColor = when {
        isActiveRun && !isEliminated -> ChampionshipGold
        isEarned -> Color(0xFF10B981)
        else -> ArenaBorder
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isActiveRun) ArenaCardElevated else ArenaCard
        ),
        border = BorderStroke(if (isActiveRun || isEarned) 1.5.dp else 1.dp, borderColor),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tournament_card_${spec.id}")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                CmbBeltGraphic(
                    tier = spec.tier,
                    unlocked = true,
                    width = 96.dp,
                    height = 44.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = Color(0xFF0A6E35).copy(alpha = 0.28f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = spec.difficultyLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = StaminaEmerald,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Surface(
                            color = ChampionshipGold.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MonetizationOn,
                                    contentDescription = null,
                                    tint = ChampionshipGold,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "+${spec.prizeCoins}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampionshipGold
                                )
                            }
                        }
                        if (isEarned) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Cinturón ganado",
                                tint = StaminaEmerald,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = spec.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = ChalkWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = spec.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = spec.tier.platePrimary
                    )
                }
            }

            Text(
                text = spec.description,
                style = MaterialTheme.typography.bodyMedium,
                color = ChalkWhite.copy(alpha = 0.85f)
            )

            HorizontalDivider(color = ArenaBorder)

            // 3-Stage Bracket Stepper
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                spec.opponentIds.forEachIndexed { idx, oppId ->
                    val fighter = FighterRoster.byId(oppId)
                    val rounds = spec.stageRounds.getOrElse(idx) { 3 }
                    val completedInRun = isActiveRun && idx < activeStage
                    val isCurrentStage = isActiveRun && !isEliminated && idx == activeStage
                    val stageTag = when (idx) {
                        0 -> "CUARTOS"
                        1 -> "SEMIS"
                        else -> "FINAL"
                    }
                    val stageBorder = when {
                        completedInRun -> StaminaEmerald
                        isCurrentStage -> ChampionshipGold
                        isActiveRun && isEliminated && idx == activeStage -> CrimsonCorner
                        else -> ArenaBorder
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ArenaObsidian.copy(alpha = 0.65f))
                            .border(1.dp, stageBorder, RoundedCornerShape(12.dp))
                            .padding(8.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "${idx + 1}. $stageTag • ${rounds}R",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                color = when {
                                    completedInRun -> StaminaEmerald
                                    isCurrentStage -> ChampionshipGold
                                    else -> MutedSteel
                                },
                                maxLines = 1
                            )
                            FighterAvatarBadge(fighter = fighter, size = 36.dp)
                            Text(
                                text = fighter.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = ChalkWhite,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (completedInRun) {
                                Text(
                                    text = "SUPERADO",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = StaminaEmerald
                                )
                            } else if (isActiveRun && isEliminated && idx == activeStage) {
                                Text(
                                    text = "ELIMINADO",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = CrimsonCorner
                                )
                            }
                        }
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = { onStartBout(isEliminated) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isEliminated) CrimsonCorner else ChampionshipGold,
                        contentColor = if (isEliminated) ChalkWhite else ArenaObsidian
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("start_tournament_${spec.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.SportsMma,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    val btnLabel = when {
                        isEliminated -> "REINTENTAR TORNEO"
                        isActiveRun && activeStage > 0 -> "PELEAR ${CmbTournamentCatalog.stageLabels[activeStage]}"
                        isEarned -> "DEFENDER CINTURÓN"
                        else -> "INICIAR TORNEO CMB"
                    }
                    Text(
                        text = btnLabel,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (isActiveRun && (activeStage > 0 || isEliminated)) {
                    OutlinedButton(
                        onClick = onReset,
                        border = BorderStroke(1.dp, ArenaBorder),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("reset_tournament_${spec.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reiniciar llave",
                            tint = ChalkWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
