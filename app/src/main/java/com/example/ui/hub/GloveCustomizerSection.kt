package com.example.ui.hub

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsMma
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.BoxerSkinOption
import com.example.model.GloveCustomCatalog
import com.example.model.GloveCustomization
import com.example.model.GloveItem
import com.example.model.GloveLogo
import com.example.ui.components.GlovePreviewBadge
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaCard
import com.example.ui.theme.ArenaCardElevated
import com.example.ui.theme.ArenaObsidian
import com.example.ui.theme.ChalkWhite
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.StaminaEmerald

@Composable
fun GloveCustomizerSection(
    equippedGlove: GloveItem,
    customization: GloveCustomization,
    onUpdateCustomization: (GloveCustomization) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Live Glove Spotlight Preview Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ArenaCard),
                border = BorderStroke(1.5.dp, ChampionshipGold.copy(alpha = 0.65f)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ESTUDIO DE GUANTES",
                                style = MaterialTheme.typography.titleMedium,
                                color = ChampionshipGold
                            )
                            Text(
                                text = "Base equipada: ${equippedGlove.name}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSteel,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        OutlinedButton(
                            onClick = { onUpdateCustomization(GloveCustomization()) },
                            border = BorderStroke(1.dp, ArenaBorder),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("glove_reset_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Restablecer guantes",
                                tint = ChalkWhite,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("RESET", style = MaterialTheme.typography.labelMedium, color = ChalkWhite)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(166.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        customization.resolvedPrimaryColor(equippedGlove).copy(alpha = 0.20f),
                                        ArenaObsidian
                                    )
                                )
                            )
                            .border(1.dp, ArenaBorder, RoundedCornerShape(14.dp))
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GlovePreviewBadge(
                                glove = equippedGlove,
                                size = 128.dp,
                                customization = customization
                            )
                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                Surface(
                                    color = ArenaCardElevated,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "LOGO: ${customization.logo.label.uppercase()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ChampionshipGold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Surface(
                                    color = ArenaCardElevated,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    val txt = customization.cleanText().ifBlank { "SIN TEXTO" }
                                    Text(
                                        text = "TEXTO: $txt",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (customization.cleanText().isBlank()) MutedSteel else ChalkWhite,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = "Visible en el ring y en 1v1",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StaminaEmerald
                                )
                            }
                        }
                    }
                }
            }
        }

        // Custom Colors Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ArenaCard),
                border = BorderStroke(1.dp, ArenaBorder),
                shape = RoundedCornerShape(16.dp),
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "COLORES PERSONALIZADOS",
                                style = MaterialTheme.typography.titleMedium,
                                color = ChalkWhite
                            )
                            Text(
                                text = if (customization.useCustomColors) {
                                    "Usando tus colores elegidos"
                                } else {
                                    "Usando colores de ${equippedGlove.name}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSteel
                            )
                        }
                        Switch(
                            checked = customization.useCustomColors,
                            onCheckedChange = { enabled ->
                                onUpdateCustomization(customization.copy(useCustomColors = enabled))
                            },
                            modifier = Modifier.testTag("glove_custom_colors_switch")
                        )
                    }

                    GloveColorRow(
                        title = "COLOR DEL CUERO",
                        options = GloveCustomCatalog.primaryColors,
                        selectedIndex = customization.primaryColorIndex,
                        enabled = customization.useCustomColors,
                        tagPrefix = "glove_primary_color",
                        onSelect = { idx ->
                            onUpdateCustomization(
                                customization.copy(useCustomColors = true, primaryColorIndex = idx)
                            )
                        }
                    )

                    GloveColorRow(
                        title = "COLOR DE MUÑECA / DETALLE",
                        options = GloveCustomCatalog.trimColors,
                        selectedIndex = customization.trimColorIndex,
                        enabled = customization.useCustomColors,
                        tagPrefix = "glove_trim_color",
                        onSelect = { idx ->
                            onUpdateCustomization(
                                customization.copy(useCustomColors = true, trimColorIndex = idx)
                            )
                        }
                    )
                }
            }
        }

        // Logo Picker Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ArenaCard),
                border = BorderStroke(1.dp, ArenaBorder),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "LOGO EN EL GUANTE",
                            style = MaterialTheme.typography.titleMedium,
                            color = ChalkWhite
                        )
                        Text(
                            text = customization.logo.label.uppercase(),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = ChampionshipGold
                        )
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(GloveLogo.entries, key = { it.id }) { logo ->
                            val selected = customization.logo == logo
                            Surface(
                                color = if (selected) ChampionshipGold.copy(alpha = 0.20f) else ArenaCardElevated,
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) ChampionshipGold else ArenaBorder
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(52.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onUpdateCustomization(customization.copy(logo = logo))
                                    }
                                    .testTag("glove_logo_${logo.id}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                ) {
                                    Icon(
                                        imageVector = logoIcon(logo),
                                        contentDescription = logo.label,
                                        tint = if (selected) ChampionshipGold else ChalkWhite,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = logo.label,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (selected) ChampionshipGold else ChalkWhite
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Custom Text Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ArenaCard),
                border = BorderStroke(1.dp, ArenaBorder),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "TEXTO EN EL GUANTE",
                            style = MaterialTheme.typography.titleMedium,
                            color = ChalkWhite
                        )
                        Text(
                            text = "${customization.customText.length}/10",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSteel
                        )
                    }

                    OutlinedTextField(
                        value = customization.customText,
                        onValueChange = { raw ->
                            val filtered = raw.uppercase().take(10)
                            onUpdateCustomization(customization.copy(customText = filtered))
                        },
                        singleLine = true,
                        placeholder = { Text("Ej. CAMPEÓN, KO, EL REY", color = MutedSteel) },
                        trailingIcon = {
                            if (customization.customText.isNotEmpty()) {
                                IconButton(
                                    onClick = { onUpdateCustomization(customization.copy(customText = "")) },
                                    modifier = Modifier.testTag("glove_clear_text_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Borrar texto",
                                        tint = MutedSteel
                                    )
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChampionshipGold,
                            unfocusedBorderColor = ArenaBorder,
                            focusedTextColor = ChalkWhite,
                            unfocusedTextColor = ChalkWhite,
                            cursorColor = ChampionshipGold
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("glove_text_input")
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val suggestions = listOf("KO", "CMB", "REY", "CAMPEÓN", "TITÁN", "LEYENDA")
                        items(suggestions) { tag ->
                            val active = customization.cleanText() == tag
                            Surface(
                                color = if (active) ChampionshipGold.copy(alpha = 0.2f) else ArenaCardElevated,
                                border = BorderStroke(1.dp, if (active) ChampionshipGold else ArenaBorder),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable {
                                        onUpdateCustomization(customization.copy(customText = tag))
                                    }
                                    .testTag("glove_text_preset_$tag")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp)
                                ) {
                                    Text(
                                        text = tag,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (active) ChampionshipGold else ChalkWhite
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
private fun GloveColorRow(
    title: String,
    options: List<BoxerSkinOption>,
    selectedIndex: Int,
    enabled: Boolean,
    tagPrefix: String,
    onSelect: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = if (enabled) ChalkWhite else MutedSteel
            )
            Text(
                text = options.getOrNull(selectedIndex)?.name ?: "",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (enabled) ChampionshipGold else MutedSteel
            )
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            itemsIndexed(options) { idx, option ->
                val selected = enabled && idx == selectedIndex
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelect(idx) }
                        .padding(3.dp)
                        .testTag("${tagPrefix}_$idx")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(option.color.copy(alpha = if (enabled) 1f else 0.55f))
                            .border(
                                width = if (selected) 3.dp else 1.5.dp,
                                color = if (selected) ChampionshipGold else ArenaBorder,
                                shape = CircleShape
                            )
                    ) {
                        if (selected) {
                            val checkTint = if (
                                option.color.red * 0.299f +
                                option.color.green * 0.587f +
                                option.color.blue * 0.114f > 0.6f
                            ) ArenaObsidian else ChalkWhite
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = option.name,
                                tint = checkTint,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = option.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) ChampionshipGold else MutedSteel
                    )
                }
            }
        }
    }
}

private fun logoIcon(logo: GloveLogo): ImageVector = when (logo) {
    GloveLogo.NONE -> Icons.Default.SportsMma
    GloveLogo.STAR -> Icons.Default.Star
    GloveLogo.LIGHTNING -> Icons.Default.Bolt
    GloveLogo.CROWN -> Icons.Default.EmojiEvents
    GloveLogo.SHIELD -> Icons.Default.Shield
    GloveLogo.CMB -> Icons.Default.AutoAwesome
    GloveLogo.FLAME -> Icons.Default.LocalFireDepartment
}
