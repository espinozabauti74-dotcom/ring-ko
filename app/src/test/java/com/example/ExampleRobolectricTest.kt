package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Ring KO", appName)
  }

  @Test
  fun `fighter roster has five unique contenders including brandon`() {
    val fighters = com.example.model.FighterRoster.fighters
    assertEquals(5, fighters.size)
    assertEquals(5, fighters.map { it.id }.toSet().size)
    val brandon = com.example.model.FighterRoster.byId("brandon")
    assertEquals("Brandon", brandon.name)
    assertEquals("La gran muralla", brandon.nickname)
    val mateo = com.example.model.FighterRoster.byId("mateo")
    assertEquals("El Rulos", mateo.nickname)
    assertEquals("DIFÍCIL", mateo.difficultyLabel)
    val benja = com.example.model.FighterRoster.byId("bruno")
    assertEquals("Benja Rodríguez", benja.name)
    assertEquals("El Black", benja.nickname)
    assertEquals("CAMPEÓN", benja.difficultyLabel)
    assertEquals(androidx.compose.ui.graphics.Color(0xFF141418), benja.gloveColor)
    val bautista = com.example.model.FighterRoster.byId("diego")
    assertEquals("Bautista Espinoza", bautista.name)
    assertEquals("LEYENDA", bautista.difficultyLabel)
  }

  @Test
  fun `glove shop catalog, skins, and 10 rounds are configured`() {
    val gloves = com.example.model.GloveShopCatalog.gloves
    assertEquals(5, gloves.size)
    assertEquals(0, gloves.first().priceCoins)
    val initialState = com.example.model.FightUiState()
    assertEquals(10, initialState.maxRounds)
    assertEquals(com.example.model.FightPhase.PRESENTATION, initialState.phase)
    assertEquals(6, com.example.model.BoxerSkinCatalog.presets.size)
    val customSkin = com.example.model.BoxerAppearance(skinToneIndex = 3, hairColorIndex = 2, trunksColorIndex = 4)
    assertEquals(com.example.model.BoxerSkinCatalog.skinTones[3].color, customSkin.resolvedSkinColor())
    assertEquals(com.example.model.BoxerSkinCatalog.hairColors[2].color, customSkin.resolvedHairColor())
    assertEquals(com.example.model.BoxerSkinCatalog.trunksColors[4].color, customSkin.resolvedTrunksColor())
  }

  @Test
  fun `sound engine handles punch block dodge and referee announcements safely`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val soundEngine = com.example.audio.BoxingSoundEngine(context)
    soundEngine.soundEnabled = true
    soundEngine.hapticsEnabled = false
    soundEngine.playPresentationFanfare()
    soundEngine.playBell(doubleRing = true)
    soundEngine.playPunchThrow(com.example.model.PunchType.JAB)
    soundEngine.playPunchThrow(com.example.model.PunchType.UPPERCUT)
    soundEngine.playImpact(heavy = true, counter = true, punchType = com.example.model.PunchType.HOOK)
    soundEngine.playGuardUp()
    soundEngine.playBlock(perfectParry = true)
    soundEngine.playGuardBreak()
    soundEngine.playDodge(perfect = false)
    soundEngine.playDodge(perfect = true)
    soundEngine.announceReferee("¡Box!")
    soundEngine.announceRefereeCount(5)
    soundEngine.stopReferee()
    soundEngine.release()
  }

  @Test
  fun `mqtt codec encodes and decodes publish and connack packets accurately`() {
    val connectBytes = com.example.chat.MqttCodec.encodeConnect("ringko_test_1")
    assertEquals(0x10, connectBytes[0].toInt() and 0xFF)

    val subBytes = com.example.chat.MqttCodec.encodeSubscribe(7, "ringko/v1/room/ABC123")
    assertEquals(0x82, subBytes[0].toInt() and 0xFF)

    val pubBytes = com.example.chat.MqttCodec.encodePublish("ringko/v1/room/ABC123", "{\"type\":\"CHAT\",\"text\":\"Hola\"}")
    val connAck = byteArrayOf(0x20, 0x02, 0x00, 0x00)
    val combined = connAck + pubBytes

    // Verify partial buffer stops cleanly, then full buffer decodes both packets
    val (partialDecoded, partialConsumed) = com.example.chat.MqttCodec.decodePackets(combined.copyOf(combined.size - 3))
    assertEquals(1, partialDecoded.size)
    assertEquals(connAck.size, partialConsumed)

    val (fullDecoded, fullConsumed) = com.example.chat.MqttCodec.decodePackets(combined)
    assertEquals(combined.size, fullConsumed)
    assertEquals(2, fullDecoded.size)
    assertEquals(com.example.chat.MqttDecodedPacket.ConnAck(0), fullDecoded[0])
    val pub = fullDecoded[1] as com.example.chat.MqttDecodedPacket.Publish
    assertEquals("ringko/v1/room/ABC123", pub.topic)
    assertEquals("{\"type\":\"CHAT\",\"text\":\"Hola\"}", pub.payload)
  }

  @Test
  fun `chat arena viewmodel handles code normalization, incoming messages, and 1v1 challenge flow without account`() {
    val code = com.example.chat.ChatCodeGenerator.generateRoomCode()
    assertEquals(6, code.length)
    assertEquals("K7M2P9", com.example.chat.ChatCodeGenerator.normalizeCode(" k7m-2p9 "))

    val context = ApplicationProvider.getApplicationContext<Context>()
    val vm = com.example.chat.ChatArenaViewModel(
      soundEngine = com.example.audio.BoxingSoundEngine(context),
      soundEnabled = { false },
      hapticsEnabled = { false }
    )

    // Simulate incoming friend joining and sending a chat message
    vm.handleProtocolJson(
      org.json.JSONObject().apply {
        put("type", "JOIN")
        put("senderId", "friend_1")
        put("name", "Lucas")
        put("charId", "bruno")
        put("gloveId", "obsidian_king")
      }
    )
    vm.handleProtocolJson(
      org.json.JSONObject().apply {
        put("type", "CHAT")
        put("senderId", "friend_1")
        put("msgId", "m1")
        put("senderName", "Lucas")
        put("text", "¿Listo para pelear?")
        put("ts", 1000L)
      }
    )
    val stateAfterMsg = vm.chatState.value
    assertEquals(1, stateAfterMsg.members.size)
    assertEquals("Lucas", stateAfterMsg.members.first().name)
    assertEquals(true, stateAfterMsg.messages.any { it.text == "¿Listo para pelear?" })

    // Simulate incoming challenge & accepting into the ring
    vm.handleProtocolJson(
      org.json.JSONObject().apply {
        put("type", "CHALLENGE")
        put("senderId", "friend_1")
        put("challengeId", "ch_1")
        put("name", "Lucas")
        put("rounds", 3)
        put("charId", "bruno")
        put("gloveId", "obsidian_king")
      }
    )
    assertEquals("ch_1", vm.chatState.value.incomingChallenge?.challengeId)

    vm.acceptIncomingChallenge()
    assertEquals(null, vm.chatState.value.incomingChallenge)
    assertEquals(true, vm.chatState.value.activeBoutId != null)
    assertEquals(com.example.online.OnlineBoutPhase.PRESENTATION, vm.fightState.value.phase)
    assertEquals("Lucas", vm.fightState.value.oppName)
    assertEquals(com.example.model.FighterRoster.byId("bruno").hairStyle, vm.fightState.value.oppHairStyle)

    vm.exitFightToChat()
    assertEquals(null, vm.chatState.value.activeBoutId)
  }

  @Test
  fun `first person 1v1 movement keeps fighters face to face without clipping`() {
    // Host at -0.35 moving toward guest at +0.35 stops at +0.07 (0.28 min separation)
    val hostForward = com.example.online.clampOnlineStep(myPosX = -0.35f, oppPosX = 0.35f, moveStep = 1.5f)
    assertEquals(0.07f, hostForward, 0.001f)

    // Guest at +0.35 moving toward host at -0.35 stops at -0.07 (0.28 min separation)
    val guestForward = com.example.online.clampOnlineStep(myPosX = 0.35f, oppPosX = -0.35f, moveStep = -1.5f)
    assertEquals(-0.07f, guestForward, 0.001f)
  }

  @Test
  fun `glove customization resolves custom colors, logos, and uppercase 10-char text`() {
    val baseGlove = com.example.model.GloveShopCatalog.byId("cobalt_flash")
    val defaultCustom = com.example.model.GloveCustomization(
      useCustomColors = false,
      primaryColorIndex = 4,
      trimColorIndex = 1,
      logo = com.example.model.GloveLogo.CROWN,
      customText = "  mi texto largo 123  "
    )
    assertEquals(baseGlove.primaryColor, defaultCustom.resolvedPrimaryColor(baseGlove))
    assertEquals(baseGlove.trimColor, defaultCustom.resolvedTrimColor(baseGlove))
    assertEquals("MI TEXTO L", defaultCustom.cleanText())

    val customColorSpec = defaultCustom.copy(useCustomColors = true)
    assertEquals(com.example.model.GloveCustomCatalog.primaryColors[4].color, customColorSpec.resolvedPrimaryColor(baseGlove))
    assertEquals(com.example.model.GloveCustomCatalog.trimColors[1].color, customColorSpec.resolvedTrimColor(baseGlove))
    assertEquals(com.example.model.GloveLogo.CMB, com.example.model.GloveLogo.byId("cmb"))
    assertEquals(com.example.model.GloveLogo.NONE, com.example.model.GloveLogo.byId("unknown"))
  }

  @Test
  fun `cmb tournaments catalog exposes silver, diamond, and eternal belts with 3-bout brackets`() {
    val tournaments = com.example.model.CmbTournamentCatalog.tournaments
    assertEquals(3, tournaments.size)
    assertEquals(
      listOf(
        com.example.model.CmbBeltTier.SILVER,
        com.example.model.CmbBeltTier.DIAMOND,
        com.example.model.CmbBeltTier.ETERNAL
      ),
      tournaments.map { it.tier }
    )
    assertEquals(listOf("mateo", "viktor", "bruno"), com.example.model.CmbTournamentCatalog.byId("cmb_silver").opponentIds)
    assertEquals(listOf("viktor", "brandon", "bruno"), com.example.model.CmbTournamentCatalog.byId("cmb_diamond").opponentIds)
    assertEquals(listOf("brandon", "bruno", "diego"), com.example.model.CmbTournamentCatalog.byId("cmb_eternal").opponentIds)
    assertEquals(500, com.example.model.CmbTournamentCatalog.byId("cmb_silver").prizeCoins)
    assertEquals(1000, com.example.model.CmbTournamentCatalog.byId("cmb_diamond").prizeCoins)
    assertEquals(2000, com.example.model.CmbTournamentCatalog.byId("cmb_eternal").prizeCoins)
  }

  @Test
  fun `settings repository persists glove customization and cmb tournament progress`(): Unit = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = com.example.data.SettingsRepository(context)

    val savedGlove = com.example.model.GloveCustomization(
      useCustomColors = true,
      primaryColorIndex = 4,
      trimColorIndex = 1,
      logo = com.example.model.GloveLogo.CMB,
      customText = "CAMPEÓN"
    )
    repo.saveGloveCustomization(savedGlove)
    val loadedGlove = repo.gloveCustomizationFlow.first()
    assertEquals(true, loadedGlove.useCustomColors)
    assertEquals(4, loadedGlove.primaryColorIndex)
    assertEquals(1, loadedGlove.trimColorIndex)
    assertEquals(com.example.model.GloveLogo.CMB, loadedGlove.logo)
    assertEquals("CAMPEÓN", loadedGlove.customText)

    repo.startOrResetTournament("cmb_diamond")
    repo.advanceTournamentStage("cmb_diamond", 2)
    val midProgress = repo.tournamentProgressFlow.first()
    assertEquals("cmb_diamond", midProgress.activeTournamentId)
    assertEquals(2, midProgress.currentStageIndex)
    assertEquals(false, midProgress.eliminated)

    val initialCoins = repo.economyFlow.first().coins
    repo.completeTournamentAndUnlockBelt(com.example.model.CmbBeltTier.DIAMOND, bonusCoins = 1000)
    val finalProgress = repo.tournamentProgressFlow.first()
    val finalCoins = repo.economyFlow.first().coins
    assertEquals(true, finalProgress.earnedBeltIds.contains("cmb_diamond"))
    assertEquals(null, finalProgress.activeTournamentId)
    assertEquals(initialCoins + 1000, finalCoins)
  }

  @Test
  fun `chat arena syncs opponent custom glove logo and text into online fight state`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val vm = com.example.chat.ChatArenaViewModel(
      soundEngine = com.example.audio.BoxingSoundEngine(context),
      soundEnabled = { false },
      hapticsEnabled = { false }
    )

    vm.handleProtocolJson(
      org.json.JSONObject().apply {
        put("type", "CHALLENGE")
        put("senderId", "friend_custom")
        put("challengeId", "ch_custom")
        put("name", "Mateo")
        put("rounds", 3)
        put("charId", "mateo")
        put("gloveId", "classic_red")
        put("gloveArgb", 0xFF0A8A43.toInt())
        put("trimArgb", 0xFFFFB800.toInt())
        put("gloveLogo", "crown")
        put("gloveText", "EL REY")
      }
    )

    vm.acceptIncomingChallenge()
    val fight = vm.fightState.value
    assertEquals(com.example.model.GloveLogo.CROWN, fight.oppGloveLogo)
    assertEquals("EL REY", fight.oppGloveText)
  }
}
