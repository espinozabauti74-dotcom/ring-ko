package com.example.online

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.model.GloveLogo
import com.example.model.HairStyle
import com.example.model.HandSide
import com.example.model.PunchType
import com.example.ui.components.drawGloveLogoAndText
import com.example.ui.theme.ArenaObsidian
import com.example.ui.theme.ArenaSlate
import com.example.ui.theme.ChalkWhite
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.CobaltCorner
import com.example.ui.theme.CobaltGlow
import com.example.ui.theme.CrimsonCorner
import com.example.ui.theme.StaminaEmerald
import com.example.ui.theme.WarningAmber
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun OnlineFirstPersonRingCanvas(
    state: OnlineFightUiState,
    dodgeSwaySign: Float,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "online_fp_ring")
    val animPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "breath"
    )

    val dodgeSwayTarget = if (state.myDodging) dodgeSwaySign else 0f
    val cameraSway by animateFloatAsState(
        targetValue = dodgeSwayTarget,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
        label = "online_dodge_sway"
    )

    val guardAnim by animateFloatAsState(
        targetValue = if (state.myGuarding) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 520f),
        label = "online_guard_anim"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val breath = sin(animPhase)

        val rawDist = abs(state.myPosX - state.oppPosX)
        val relativeDist = (rawDist / 1.15f).coerceIn(0.18f, 1.0f)
        val distanceScale = (1.16f - relativeDist * 0.38f).coerceIn(0.76f, 1.18f)

        val shakeAmp = state.hitFlashAlpha * w * 0.022f
        val shakeX = sin(animPhase * 11f) * shakeAmp
        val shakeY = cos(animPhase * 13f) * shakeAmp

        val myLocalForward = if (state.isHost) state.myPosX else -state.myPosX
        val cameraPanX = -myLocalForward * w * 0.14f
        val worldOffsetX = cameraPanX + cameraSway * w * 0.085f + shakeX
        val worldOffsetY = shakeY

        val oppTrimColor = state.oppGloveTrimOverride ?: state.oppGlove.trimColor

        // 1. Arena backdrop & spotlight beams
        drawOnlineArenaBackdrop(
            w = w,
            h = h,
            counterActive = state.counterWindowMs > 0L,
            isPresentation = state.phase == OnlineBoutPhase.PRESENTATION,
            animPhase = animPhase
        )

        // 2. Animated cheering crowd
        drawOnlineAnimatedCrowd(
            w = w,
            h = h,
            parallaxX = worldOffsetX * 0.22f,
            excitement = state.crowdExcitement,
            animPhase = animPhase
        )

        // 3. Ring mat, emblem, turnbuckles & taut ropes
        drawOnlineRingEnvironment(
            w = w,
            h = h,
            offsetX = worldOffsetX * 0.70f,
            offsetY = worldOffsetY * 0.45f,
            accent = oppTrimColor
        )

        // 4. Opponent boxer facing YOUR first-person camera
        val oppDodgeOffsetX = if (state.oppDodging) sin(animPhase * 4.5f) * w * 0.11f else 0f
        drawOnlineOpponentFirstPerson(
            state = state,
            w = w,
            h = h,
            offsetX = cameraSway * w * 0.07f + shakeX * 0.45f + oppDodgeOffsetX,
            offsetY = worldOffsetY,
            distanceScale = distanceScale,
            breath = breath,
            animPhase = animPhase
        )

        // 5. Impact burst sparks when you land a hit
        if (state.oppHitFlashAlpha > 0.16f) {
            val sparkAlpha = state.oppHitFlashAlpha.coerceIn(0f, 1f)
            val center = Offset(w * 0.5f + oppDodgeOffsetX, h * 0.31f)
            for (i in 0 until 6) {
                val angle = i * (PI.toFloat() / 3f) + animPhase
                val dist = w * (0.04f + (1f - sparkAlpha) * 0.07f)
                drawCircle(
                    color = ChampionshipGold.copy(alpha = sparkAlpha),
                    radius = w * 0.013f,
                    center = Offset(center.x + cos(angle) * dist, center.y + sin(angle) * dist)
                )
            }
        }

        // 6. Your own first-person foreground gloves
        drawOnlinePlayerGlovesFirstPerson(
            state = state,
            w = w,
            h = h,
            breath = breath,
            guardAnim = guardAnim,
            cameraSway = cameraSway,
            shakeX = shakeX,
            shakeY = shakeY,
            distanceScale = distanceScale
        )

        // 7. Hit flash or counter vignette
        if (state.hitFlashAlpha > 0.02f) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, CrimsonCorner.copy(alpha = state.hitFlashAlpha * 0.55f)),
                    center = Offset(w * 0.5f, h * 0.5f),
                    radius = w * 0.85f
                )
            )
        } else if (state.counterWindowMs > 0L) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, ChampionshipGold.copy(alpha = 0.22f)),
                    center = Offset(w * 0.5f, h * 0.5f),
                    radius = w * 0.9f
                )
            )
        }
    }
}

private fun DrawScope.drawOnlineArenaBackdrop(
    w: Float,
    h: Float,
    counterActive: Boolean,
    isPresentation: Boolean,
    animPhase: Float
) {
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(ArenaObsidian, Color(0xFF121728), ArenaSlate)
        )
    )

    val sweep = if (isPresentation) sin(animPhase) * w * 0.14f else 0f
    val beamAlpha = when {
        isPresentation -> 0.28f
        counterActive -> 0.24f
        else -> 0.15f
    }

    val leftBeam = Path().apply {
        moveTo(w * 0.16f + sweep, 0f)
        lineTo(w * 0.30f + sweep, 0f)
        lineTo(w * 0.68f - sweep * 0.5f, h * 0.85f)
        lineTo(w * 0.22f - sweep * 0.5f, h * 0.85f)
        close()
    }
    drawPath(
        path = leftBeam,
        brush = Brush.verticalGradient(
            colors = listOf(ChalkWhite.copy(alpha = beamAlpha), Color.Transparent),
            startY = 0f,
            endY = h * 0.85f
        )
    )

    val rightBeam = Path().apply {
        moveTo(w * 0.70f - sweep, 0f)
        lineTo(w * 0.84f - sweep, 0f)
        lineTo(w * 0.78f + sweep * 0.5f, h * 0.85f)
        lineTo(w * 0.32f + sweep * 0.5f, h * 0.85f)
        close()
    }
    drawPath(
        path = rightBeam,
        brush = Brush.verticalGradient(
            colors = listOf(ChampionshipGold.copy(alpha = beamAlpha * 0.88f), Color.Transparent),
            startY = 0f,
            endY = h * 0.85f
        )
    )
}

private fun DrawScope.drawOnlineAnimatedCrowd(
    w: Float,
    h: Float,
    parallaxX: Float,
    excitement: Float,
    animPhase: Float
) {
    val fanPalette = listOf(
        CrimsonCorner.copy(alpha = 0.72f),
        CobaltCorner.copy(alpha = 0.72f),
        ChampionshipGold.copy(alpha = 0.72f),
        Color(0xFF334155),
        ChalkWhite.copy(alpha = 0.55f),
        StaminaEmerald.copy(alpha = 0.60f)
    )

    for (tier in 0..1) {
        val baseY = if (tier == 0) h * 0.46f else h * 0.54f
        val count = if (tier == 0) 20 else 16
        val sizeScale = if (tier == 0) 0.78f else 1.0f
        val rowAlpha = if (tier == 0) 0.55f else 0.85f

        for (i in -2..count + 2) {
            val idx = i + tier * 7
            val cx = ((i.toFloat() / count) * w * 1.15f) - w * 0.07f + parallaxX * (0.6f + tier * 0.4f)
            val jumpSpeed = 2f + (idx % 3) + excitement * 4f
            val bounce = abs(sin(animPhase * jumpSpeed + idx * 0.9f)) * h * (0.006f + excitement * 0.028f)
            val cy = baseY - bounce
            val headR = w * 0.020f * sizeScale
            val shirtColor = fanPalette[abs(idx) % fanPalette.size].copy(alpha = rowAlpha)

            if (excitement > 0.38f || idx % 4 == 0) {
                val wave = sin(animPhase * (3f + excitement * 5f) + idx) * headR * 0.7f
                drawLine(
                    color = shirtColor,
                    start = Offset(cx - headR * 0.9f, cy + headR * 0.9f),
                    end = Offset(cx - headR * 1.4f, cy - headR * (0.6f + excitement * 0.8f) + wave),
                    strokeWidth = headR * 0.42f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = shirtColor,
                    start = Offset(cx + headR * 0.9f, cy + headR * 0.9f),
                    end = Offset(cx + headR * 1.4f, cy - headR * (0.6f + excitement * 0.8f) - wave),
                    strokeWidth = headR * 0.42f,
                    cap = StrokeCap.Round
                )
            }

            drawRoundRect(
                color = shirtColor,
                topLeft = Offset(cx - headR * 1.25f, cy + headR * 0.65f),
                size = Size(headR * 2.5f, h * 0.11f * sizeScale),
                cornerRadius = CornerRadius(headR * 0.8f, headR * 0.8f)
            )
            drawCircle(
                color = Color(0xFF1E2433).copy(alpha = rowAlpha),
                radius = headR,
                center = Offset(cx, cy)
            )
        }
    }
}

private fun DrawScope.drawOnlineRingEnvironment(
    w: Float,
    h: Float,
    offsetX: Float,
    offsetY: Float,
    accent: Color
) {
    val matTopY = h * 0.60f + offsetY
    val matPath = Path().apply {
        moveTo(0f, matTopY)
        lineTo(w, matTopY)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(
        path = matPath,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF1F2738), Color(0xFF141824), ArenaObsidian),
            startY = matTopY,
            endY = h
        )
    )

    drawOval(
        color = accent.copy(alpha = 0.26f),
        topLeft = Offset(w * 0.22f + offsetX, h * 0.72f + offsetY),
        size = Size(w * 0.56f, h * 0.14f),
        style = Stroke(width = w * 0.008f)
    )
    drawLine(
        color = ChalkWhite.copy(alpha = 0.08f),
        start = Offset(w * 0.50f + offsetX, matTopY),
        end = Offset(w * 0.50f + offsetX, h),
        strokeWidth = w * 0.006f
    )

    drawRoundRect(
        color = CrimsonCorner,
        topLeft = Offset(-w * 0.06f + offsetX, h * 0.30f + offsetY),
        size = Size(w * 0.065f, h * 0.34f),
        cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
    )
    drawRoundRect(
        color = CobaltCorner,
        topLeft = Offset(w * 0.995f + offsetX, h * 0.30f + offsetY),
        size = Size(w * 0.065f, h * 0.34f),
        cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
    )

    val ropeColors = listOf(
        CrimsonCorner.copy(alpha = 0.80f),
        ChalkWhite.copy(alpha = 0.75f),
        CobaltCorner.copy(alpha = 0.80f)
    )
    val ropeYs = listOf(h * 0.35f, h * 0.44f, h * 0.53f)
    ropeYs.forEachIndexed { idx, baseY ->
        drawLine(
            color = ropeColors[idx],
            start = Offset(-w * 0.05f + offsetX, baseY + offsetY),
            end = Offset(w * 1.05f + offsetX, baseY + offsetY),
            strokeWidth = h * 0.011f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawOnlineOpponentFirstPerson(
    state: OnlineFightUiState,
    w: Float,
    h: Float,
    offsetX: Float,
    offsetY: Float,
    distanceScale: Float,
    breath: Float,
    animPhase: Float
) {
    val isDown = state.oppHp <= 0f
    val isHit = state.oppHitFlashAlpha > 0.14f
    val isGuarding = state.oppGuarding
    val oppPunch = state.oppActivePunch
    val prog = state.oppPunchProgress
    val isPresentation = state.phase == OnlineBoutPhase.PRESENTATION

    val downDropY = if (isDown) h * 0.28f else 0f
    val hitSnapX = if (isHit) (if (state.myActivePunch?.side == HandSide.LEFT) w * 0.035f else -w * 0.035f) else 0f
    val hitSnapY = if (isHit) -h * 0.018f else 0f

    val cx = w * 0.50f + offsetX + hitSnapX + breath * w * 0.008f
    val bodyScale = (if (isDown) 0.88f else 1f) * distanceScale
    val baseTopY = h * 0.19f + (1f - distanceScale) * h * 0.14f
    val topY = baseTopY + offsetY + hitSnapY + downDropY + abs(breath) * h * 0.012f
    val torsoW = w * 0.32f * bodyScale
    val torsoH = h * 0.26f * bodyScale

    val oppGloveColor = state.oppGloveColorOverride ?: state.oppGlove.primaryColor
    val oppTrimColor = state.oppGloveTrimOverride ?: state.oppGlove.trimColor

    // Shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.45f),
        topLeft = Offset(cx - torsoW * 0.7f, topY + torsoH * 1.55f),
        size = Size(torsoW * 1.4f, h * 0.06f)
    )

    // Trunks
    if (!isDown) {
        drawRoundRect(
            color = state.oppTrunksColor,
            topLeft = Offset(cx - torsoW * 0.42f, topY + torsoH * 1.15f),
            size = Size(torsoW * 0.84f, h * 0.17f * bodyScale),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )
        drawRect(
            color = ChampionshipGold,
            topLeft = Offset(cx - torsoW * 0.42f, topY + torsoH * 1.15f),
            size = Size(torsoW * 0.84f, h * 0.025f * bodyScale)
        )
    }

    // Torso
    val torsoTop = topY + torsoH * 0.48f
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(state.oppSkinColor, state.oppSkinColor.copy(alpha = 0.82f))
        ),
        topLeft = Offset(cx - torsoW * 0.50f, torsoTop),
        size = Size(torsoW, torsoH * 0.78f),
        cornerRadius = CornerRadius(torsoW * 0.28f, torsoW * 0.18f)
    )

    // Neck
    drawRect(
        color = state.oppSkinColor.copy(alpha = 0.90f),
        topLeft = Offset(cx - torsoW * 0.14f, topY + torsoH * 0.34f),
        size = Size(torsoW * 0.28f, torsoH * 0.20f)
    )

    // Head
    val headW = w * 0.18f * bodyScale
    val headH = h * 0.135f * bodyScale
    val headLeft = cx - headW * 0.5f
    val headTop = topY

    rotate(degrees = if (isHit) -8f else if (isDown) 14f else 0f, pivot = Offset(cx, headTop + headH * 0.5f)) {
        drawRoundRect(
            color = if (state.oppHitFlashAlpha > 0.25f) Color.White.copy(alpha = 0.85f) else state.oppSkinColor,
            topLeft = Offset(headLeft, headTop),
            size = Size(headW, headH),
            cornerRadius = CornerRadius(headW * 0.45f, headW * 0.42f)
        )

        when (state.oppHairStyle) {
            HairStyle.BUZZ -> {
                drawRoundRect(
                    color = state.oppHairColor,
                    topLeft = Offset(headLeft + headW * 0.06f, headTop - headH * 0.04f),
                    size = Size(headW * 0.88f, headH * 0.26f),
                    cornerRadius = CornerRadius(headW * 0.35f, headW * 0.35f)
                )
            }
            HairStyle.MOHAWK -> {
                drawRoundRect(
                    color = state.oppHairColor,
                    topLeft = Offset(cx - headW * 0.16f, headTop - headH * 0.18f),
                    size = Size(headW * 0.32f, headH * 0.36f),
                    cornerRadius = CornerRadius(headW * 0.12f, headW * 0.12f)
                )
            }
            HairStyle.FADE_WAVES -> {
                drawRoundRect(
                    color = state.oppHairColor,
                    topLeft = Offset(headLeft, headTop - headH * 0.08f),
                    size = Size(headW, headH * 0.30f),
                    cornerRadius = CornerRadius(headW * 0.38f, headW * 0.28f)
                )
            }
            HairStyle.HEADBAND -> {
                drawRoundRect(
                    color = state.oppHairColor,
                    topLeft = Offset(headLeft + headW * 0.02f, headTop - headH * 0.05f),
                    size = Size(headW * 0.96f, headH * 0.30f),
                    cornerRadius = CornerRadius(headW * 0.35f, headW * 0.35f)
                )
                drawRect(
                    color = oppGloveColor,
                    topLeft = Offset(headLeft - w * 0.004f, headTop + headH * 0.16f),
                    size = Size(headW + w * 0.008f, headH * 0.14f)
                )
            }
        }

        val eyeY = headTop + headH * 0.48f
        if (isHit || isDown) {
            drawLine(
                color = Color(0xFF1A1A1A),
                start = Offset(cx - headW * 0.28f, eyeY - headH * 0.04f),
                end = Offset(cx - headW * 0.12f, eyeY + headH * 0.03f),
                strokeWidth = w * 0.007f * bodyScale
            )
            drawLine(
                color = Color(0xFF1A1A1A),
                start = Offset(cx + headW * 0.28f, eyeY - headH * 0.04f),
                end = Offset(cx + headW * 0.12f, eyeY + headH * 0.03f),
                strokeWidth = w * 0.007f * bodyScale
            )
        } else {
            drawLine(
                color = Color(0xFF181818),
                start = Offset(cx - headW * 0.28f, eyeY - headH * 0.10f),
                end = Offset(cx - headW * 0.10f, eyeY - headH * 0.04f),
                strokeWidth = w * 0.007f * bodyScale,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFF181818),
                start = Offset(cx + headW * 0.28f, eyeY - headH * 0.10f),
                end = Offset(cx + headW * 0.10f, eyeY - headH * 0.04f),
                strokeWidth = w * 0.007f * bodyScale,
                cap = StrokeCap.Round
            )
            drawCircle(color = Color(0xFF121212), radius = headW * 0.055f, center = Offset(cx - headW * 0.19f, eyeY))
            drawCircle(color = Color(0xFF121212), radius = headW * 0.055f, center = Offset(cx + headW * 0.19f, eyeY))
        }

        drawRoundRect(
            color = if (isHit) Color(0xFFF8FAFC) else Color(0xFFE2E8F0),
            topLeft = Offset(cx - headW * 0.15f, headTop + headH * 0.76f),
            size = Size(headW * 0.30f, headH * 0.09f),
            cornerRadius = CornerRadius(headW * 0.05f, headW * 0.05f)
        )
    }

    // Arms & Gloves
    if (!isDown) {
        val leftShoulder = Offset(cx - torsoW * 0.45f, torsoTop + torsoH * 0.14f)
        val rightShoulder = Offset(cx + torsoW * 0.45f, torsoTop + torsoH * 0.14f)

        val warmupShift = if (isPresentation) sin(animPhase * 4f) * torsoW * 0.18f else 0f
        var leftGlovePos = Offset(cx - torsoW * 0.34f + warmupShift, headTop + headH * 0.92f + breath * h * 0.012f)
        var rightGlovePos = Offset(cx + torsoW * 0.34f - warmupShift, headTop + headH * 0.92f - breath * h * 0.012f)
        var leftGloveScale = 1f
        var rightGloveScale = 1f

        val attackingLeft = oppPunch == PunchType.JAB || oppPunch == PunchType.HOOK
        val attackingRight = oppPunch == PunchType.CROSS || oppPunch == PunchType.UPPERCUT

        if (isGuarding) {
            leftGlovePos = Offset(cx - headW * 0.46f, headTop + headH * 0.56f)
            rightGlovePos = Offset(cx + headW * 0.46f, headTop + headH * 0.56f)
        } else if (oppPunch != null) {
            val thrust = sin(prog * PI.toFloat()).coerceIn(0f, 1f)
            if (attackingLeft) {
                leftGlovePos = Offset(
                    cx - torsoW * 0.25f * (1f - thrust) + w * 0.04f * thrust,
                    headTop + headH * 0.9f + h * 0.21f * thrust
                )
                leftGloveScale = 1f + thrust * 1.42f
            }
            if (attackingRight) {
                rightGlovePos = Offset(
                    cx + torsoW * 0.25f * (1f - thrust) - w * 0.04f * thrust,
                    headTop + headH * 0.9f + h * 0.21f * thrust
                )
                rightGloveScale = 1f + thrust * 1.42f
            }
        }

        drawLine(
            color = state.oppSkinColor.copy(alpha = 0.92f),
            start = leftShoulder,
            end = leftGlovePos,
            strokeWidth = w * 0.064f * bodyScale,
            cap = StrokeCap.Round
        )
        drawLine(
            color = state.oppSkinColor.copy(alpha = 0.92f),
            start = rightShoulder,
            end = rightGlovePos,
            strokeWidth = w * 0.064f * bodyScale,
            cap = StrokeCap.Round
        )

        if (oppPunch != null && prog < 0.32f) {
            val warnCenter = if (attackingLeft) leftGlovePos else rightGlovePos
            val warnColor = if (oppPunch == PunchType.JAB) WarningAmber else CrimsonCorner
            drawCircle(
                color = warnColor.copy(alpha = 0.35f + prog * 1.2f),
                radius = w * 0.095f * bodyScale,
                center = warnCenter,
                style = Stroke(width = w * 0.010f)
            )
        }

        if (isGuarding) {
            drawArc(
                color = CobaltGlow.copy(alpha = 0.48f),
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx - headW * 0.85f, headTop + headH * 0.25f),
                size = Size(headW * 1.7f, headH * 0.9f),
                style = Stroke(width = w * 0.010f)
            )
        }

        val baseRadius = w * 0.064f * bodyScale
        drawFirstPersonGlove(
            center = leftGlovePos,
            radius = baseRadius * leftGloveScale,
            color = oppGloveColor,
            trimColor = oppTrimColor,
            logo = state.oppGloveLogo,
            customText = state.oppGloveText
        )
        drawFirstPersonGlove(
            center = rightGlovePos,
            radius = baseRadius * rightGloveScale,
            color = oppGloveColor,
            trimColor = oppTrimColor,
            logo = state.oppGloveLogo,
            customText = state.oppGloveText
        )
    }
}

private fun DrawScope.drawOnlinePlayerGlovesFirstPerson(
    state: OnlineFightUiState,
    w: Float,
    h: Float,
    breath: Float,
    guardAnim: Float,
    cameraSway: Float,
    shakeX: Float,
    shakeY: Float,
    distanceScale: Float
) {
    val swayShift = -cameraSway * w * 0.06f
    val idleLeft = Offset(w * 0.24f + swayShift + shakeX, h * 0.84f + breath * h * 0.012f + shakeY)
    val idleRight = Offset(w * 0.76f + swayShift + shakeX, h * 0.84f - breath * h * 0.012f + shakeY)

    val guardLeft = Offset(w * 0.37f + swayShift, h * 0.66f)
    val guardRight = Offset(w * 0.63f + swayShift, h * 0.66f)

    var leftPos = lerpOffset(idleLeft, guardLeft, guardAnim)
    var rightPos = lerpOffset(idleRight, guardRight, guardAnim)
    var leftScale = 1f + guardAnim * 0.08f
    var rightScale = 1f + guardAnim * 0.08f

    val enemyTargetX = w * 0.50f + cameraSway * w * 0.07f
    val enemyTargetY = h * (0.28f + (1f - distanceScale) * 0.14f)

    val punch = state.myActivePunch
    if (punch != null) {
        val thrust = sin(state.myPunchProgress * PI.toFloat()).coerceIn(0f, 1f)
        when (punch) {
            PunchType.JAB -> {
                val target = Offset(enemyTargetX - w * 0.03f, enemyTargetY)
                leftPos = lerpOffset(idleLeft, target, thrust)
                leftScale = 1f - thrust * 0.34f
            }
            PunchType.CROSS -> {
                val target = Offset(enemyTargetX + w * 0.03f, enemyTargetY)
                rightPos = lerpOffset(idleRight, target, thrust)
                rightScale = 1f - thrust * 0.34f
            }
            PunchType.HOOK -> {
                val target = Offset(enemyTargetX, enemyTargetY + h * 0.02f)
                val arcX = lerpFloat(idleLeft.x, target.x, thrust) - sin(thrust * PI.toFloat()) * w * 0.13f
                val arcY = lerpFloat(idleLeft.y, target.y, thrust)
                leftPos = Offset(arcX, arcY)
                leftScale = 1f - thrust * 0.28f
            }
            PunchType.UPPERCUT -> {
                val target = Offset(enemyTargetX, enemyTargetY + h * 0.01f)
                val midDip = if (state.myPunchProgress < 0.35f) h * 0.06f else 0f
                rightPos = lerpOffset(idleRight, target, thrust) + Offset(0f, midDip)
                rightScale = 1f - thrust * 0.26f
            }
        }
    }

    val myGloveColor = state.myGloveColorOverride ?: state.myGlove.primaryColor
    val baseTrim = state.myGloveTrimOverride ?: state.myGlove.trimColor
    val trimColor = if (state.counterWindowMs > 0L) ChampionshipGold else baseTrim
    val playerGloveBase = w * 0.112f

    if (guardAnim > 0.35f) {
        drawRoundRect(
            color = CobaltCorner.copy(alpha = 0.22f * guardAnim),
            topLeft = Offset(w * 0.26f + swayShift, h * 0.56f),
            size = Size(w * 0.48f, h * 0.22f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
            style = Stroke(width = w * 0.009f)
        )
    }

    if (state.counterWindowMs > 0L || state.myGlove.id == "champ_gold") {
        val auraColor = if (state.counterWindowMs > 0L) ChampionshipGold else state.myGlove.glowColor
        drawCircle(
            color = auraColor.copy(alpha = 0.22f),
            radius = playerGloveBase * 1.32f,
            center = leftPos
        )
        drawCircle(
            color = auraColor.copy(alpha = 0.22f),
            radius = playerGloveBase * 1.32f,
            center = rightPos
        )
    }

    drawFirstPersonGlove(
        center = leftPos,
        radius = playerGloveBase * leftScale,
        color = myGloveColor,
        trimColor = trimColor,
        isPlayer = true,
        logo = state.myGloveLogo,
        customText = state.myGloveText
    )
    drawFirstPersonGlove(
        center = rightPos,
        radius = playerGloveBase * rightScale,
        color = myGloveColor,
        trimColor = trimColor,
        isPlayer = true,
        logo = state.myGloveLogo,
        customText = state.myGloveText
    )
}

private fun DrawScope.drawFirstPersonGlove(
    center: Offset,
    radius: Float,
    color: Color,
    trimColor: Color,
    isPlayer: Boolean = false,
    logo: GloveLogo = GloveLogo.NONE,
    customText: String = ""
) {
    val cuffY = if (isPlayer) center.y + radius * 0.65f else center.y + radius * 0.55f
    drawRoundRect(
        color = trimColor.copy(alpha = 0.92f),
        topLeft = Offset(center.x - radius * 0.55f, cuffY),
        size = Size(radius * 1.1f, radius * 0.55f),
        cornerRadius = CornerRadius(radius * 0.25f, radius * 0.25f)
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color.copy(alpha = 1f), color.copy(alpha = 0.72f)),
            center = Offset(center.x - radius * 0.25f, center.y - radius * 0.25f),
            radius = radius * 1.4f
        ),
        radius = radius,
        center = center
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.24f),
        radius = radius * 0.30f,
        center = Offset(center.x - radius * 0.28f, center.y - radius * 0.30f)
    )
    drawCircle(
        color = trimColor.copy(alpha = 0.45f),
        radius = radius,
        center = center,
        style = Stroke(width = radius * 0.08f)
    )
    drawGloveLogoAndText(
        center = center,
        radius = radius * 0.90f,
        primaryColor = color,
        trimColor = trimColor,
        logo = logo,
        customText = customText
    )
}

private fun lerpFloat(a: Float, b: Float, t: Float): Float = a + (b - a) * t

private fun lerpOffset(a: Offset, b: Offset, t: Float): Offset =
    Offset(lerpFloat(a.x, b.x, t), lerpFloat(a.y, b.y, t))
