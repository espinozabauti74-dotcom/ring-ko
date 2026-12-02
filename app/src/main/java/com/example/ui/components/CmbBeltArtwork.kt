package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.CmbBeltTier

@Composable
fun CmbBeltGraphic(
    tier: CmbBeltTier,
    unlocked: Boolean,
    modifier: Modifier = Modifier,
    width: Dp = 152.dp,
    height: Dp = 64.dp
) {
    Canvas(
        modifier = modifier
            .width(width)
            .height(height)
            .semantics {
                contentDescription = if (unlocked) {
                    "${tier.beltName} obtenido"
                } else {
                    "${tier.beltName} bloqueado"
                }
            }
    ) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f

        val alphaMult = if (unlocked) 1f else 0.34f
        val strap = tier.strapColor.copy(alpha = alphaMult)
        val primary = tier.platePrimary.copy(alpha = alphaMult)
        val accent = tier.plateAccent.copy(alpha = alphaMult)
        val goldTrim = Color(0xFFFFC31F).copy(alpha = alphaMult)
        val emeraldCmb = Color(0xFF0EA64E).copy(alpha = alphaMult)

        if (unlocked) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primary.copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = w * 0.44f
                ),
                radius = w * 0.44f,
                center = Offset(cx, cy)
            )
        }

        // Green CMB winged leather strap
        val strapPath = Path().apply {
            moveTo(w * 0.04f, h * 0.28f)
            lineTo(w * 0.96f, h * 0.28f)
            lineTo(w * 0.98f, h * 0.50f)
            lineTo(w * 0.96f, h * 0.72f)
            lineTo(w * 0.04f, h * 0.72f)
            lineTo(w * 0.02f, h * 0.50f)
            close()
        }
        drawPath(strapPath, color = strap)
        drawPath(strapPath, color = goldTrim.copy(alpha = 0.55f * alphaMult), style = Stroke(width = h * 0.04f))

        // Side metallic medallions
        val sideOffsets = listOf(w * 0.14f, w * 0.26f, w * 0.74f, w * 0.86f)
        sideOffsets.forEachIndexed { idx, sx ->
            val r = if (idx == 1 || idx == 2) h * 0.16f else h * 0.12f
            drawCircle(color = accent, radius = r * 1.08f, center = Offset(sx, cy))
            drawCircle(color = primary, radius = r * 0.86f, center = Offset(sx, cy))
            drawCircle(color = emeraldCmb, radius = r * 0.42f, center = Offset(sx, cy))
        }

        // Tier-specific center championship plate
        when (tier) {
            CmbBeltTier.SILVER -> {
                drawCircle(color = accent, radius = h * 0.42f, center = Offset(cx, cy))
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = alphaMult), primary, accent),
                        center = Offset(cx - h * 0.10f, cy - h * 0.10f),
                        radius = h * 0.45f
                    ),
                    radius = h * 0.37f,
                    center = Offset(cx, cy)
                )
            }
            CmbBeltTier.DIAMOND -> {
                val diamondPlate = Path().apply {
                    moveTo(cx, cy - h * 0.45f)
                    lineTo(cx + h * 0.48f, cy)
                    lineTo(cx, cy + h * 0.45f)
                    lineTo(cx - h * 0.48f, cy)
                    close()
                }
                drawPath(diamondPlate, color = accent)
                val innerDiamond = Path().apply {
                    moveTo(cx, cy - h * 0.38f)
                    lineTo(cx + h * 0.40f, cy)
                    lineTo(cx, cy + h * 0.38f)
                    lineTo(cx - h * 0.40f, cy)
                    close()
                }
                drawPath(
                    innerDiamond,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = alphaMult),
                            primary,
                            accent
                        )
                    )
                )
            }
            CmbBeltTier.ETERNAL -> {
                val crownBase = Path().apply {
                    moveTo(cx - h * 0.24f, cy - h * 0.34f)
                    lineTo(cx - h * 0.18f, cy - h * 0.47f)
                    lineTo(cx - h * 0.06f, cy - h * 0.37f)
                    lineTo(cx, cy - h * 0.50f)
                    lineTo(cx + h * 0.06f, cy - h * 0.37f)
                    lineTo(cx + h * 0.18f, cy - h * 0.47f)
                    lineTo(cx + h * 0.24f, cy - h * 0.34f)
                    close()
                }
                drawPath(crownBase, color = goldTrim)
                drawRoundRect(
                    color = accent,
                    topLeft = Offset(cx - h * 0.45f, cy - h * 0.36f),
                    size = Size(h * 0.90f, h * 0.72f),
                    cornerRadius = CornerRadius(h * 0.20f, h * 0.20f)
                )
                drawRoundRect(
                    color = goldTrim,
                    topLeft = Offset(cx - h * 0.42f, cy - h * 0.33f),
                    size = Size(h * 0.84f, h * 0.66f),
                    cornerRadius = CornerRadius(h * 0.18f, h * 0.18f),
                    style = Stroke(width = h * 0.06f)
                )
            }
        }

        // Authentic CMB green center medallion & emblem text
        drawCircle(color = emeraldCmb, radius = h * 0.24f, center = Offset(cx, cy))
        drawCircle(color = goldTrim, radius = h * 0.24f, center = Offset(cx, cy), style = Stroke(width = h * 0.038f))

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.White.copy(alpha = alphaMult).toArgb()
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = (h * 0.17f).coerceAtLeast(8f)
        }
        drawContext.canvas.nativeCanvas.drawText("CMB", cx, cy + h * 0.06f, labelPaint)
    }
}
