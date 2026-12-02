package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.GloveCustomization
import com.example.model.GloveItem
import com.example.model.GloveLogo
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GlovePreviewBadge(
    glove: GloveItem,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    customization: GloveCustomization? = null
) {
    val primaryColor = customization?.resolvedPrimaryColor(glove) ?: glove.primaryColor
    val trimColor = customization?.resolvedTrimColor(glove) ?: glove.trimColor
    val logo = customization?.logo ?: GloveLogo.NONE
    val customText = customization?.cleanText().orEmpty()
    val glowColor = if (customization?.useCustomColors == true) primaryColor else glove.glowColor

    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Guante ${glove.name}" }
    ) {
        val w = this.size.width
        val h = this.size.height

        // Subtle aura glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glowColor.copy(alpha = 0.35f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.5f),
                radius = w * 0.5f
            ),
            radius = w * 0.5f,
            center = Offset(w * 0.5f, h * 0.5f)
        )

        rotate(degrees = -14f, pivot = Offset(w * 0.5f, h * 0.5f)) {
            // Wrist cuff
            drawRoundRect(
                color = trimColor,
                topLeft = Offset(w * 0.28f, h * 0.62f),
                size = Size(w * 0.42f, h * 0.24f),
                cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
            )
            // Cuff stripe
            drawRect(
                color = primaryColor,
                topLeft = Offset(w * 0.32f, h * 0.68f),
                size = Size(w * 0.34f, h * 0.05f)
            )

            // Thumb
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(primaryColor, primaryColor.copy(alpha = 0.78f))
                ),
                topLeft = Offset(w * 0.60f, h * 0.36f),
                size = Size(w * 0.22f, h * 0.30f),
                cornerRadius = CornerRadius(w * 0.11f, w * 0.11f)
            )

            // Main padded fist
            drawRoundRect(
                brush = Brush.radialGradient(
                    colors = listOf(primaryColor, primaryColor.copy(alpha = 0.74f)),
                    center = Offset(w * 0.40f, h * 0.32f),
                    radius = w * 0.45f
                ),
                topLeft = Offset(w * 0.20f, h * 0.16f),
                size = Size(w * 0.54f, h * 0.50f),
                cornerRadius = CornerRadius(w * 0.24f, w * 0.24f)
            )

            // Specular highlight
            drawOval(
                color = Color.White.copy(alpha = 0.24f),
                topLeft = Offset(w * 0.27f, h * 0.22f),
                size = Size(w * 0.24f, h * 0.14f)
            )

            // Trim outline
            drawRoundRect(
                color = trimColor.copy(alpha = 0.65f),
                topLeft = Offset(w * 0.20f, h * 0.16f),
                size = Size(w * 0.54f, h * 0.50f),
                cornerRadius = CornerRadius(w * 0.24f, w * 0.24f),
                style = Stroke(width = w * 0.03f)
            )

            // Custom logo & text on glove face
            drawGloveLogoAndText(
                center = Offset(w * 0.47f, h * 0.41f),
                radius = w * 0.25f,
                primaryColor = primaryColor,
                trimColor = trimColor,
                logo = logo,
                customText = customText
            )
        }
    }
}

fun DrawScope.drawGloveLogoAndText(
    center: Offset,
    radius: Float,
    primaryColor: Color,
    trimColor: Color,
    logo: GloveLogo,
    customText: String
) {
    val cleanText = customText.trim().uppercase().take(10)
    val hasLogo = logo != GloveLogo.NONE
    val hasText = cleanText.isNotEmpty()
    if (!hasLogo && !hasText) return
    if (radius < 10f) return

    val luma = primaryColor.red * 0.299f + primaryColor.green * 0.587f + primaryColor.blue * 0.114f
    val contrastColor = if (luma > 0.64f) Color(0xFF14161F) else Color(0xFFFFFBEB)
    val accentEmblemColor = run {
        val trimDiff = kotlin.math.abs(trimColor.red - primaryColor.red) +
            kotlin.math.abs(trimColor.green - primaryColor.green) +
            kotlin.math.abs(trimColor.blue - primaryColor.blue)
        if (trimDiff > 0.35f) trimColor else contrastColor
    }

    if (hasLogo) {
        val logoCenter = if (hasText) {
            Offset(center.x, center.y - radius * 0.22f)
        } else {
            center
        }
        val emblemSize = if (hasText) radius * 0.34f else radius * 0.46f
        drawGloveEmblem(
            center = logoCenter,
            emblemRadius = emblemSize,
            logo = logo,
            fillColor = accentEmblemColor,
            outlineColor = if (luma > 0.64f) Color.White.copy(alpha = 0.7f) else Color.Black.copy(alpha = 0.65f)
        )
    }

    if (hasText) {
        val textCenterY = if (hasLogo) center.y + radius * 0.40f else center.y + radius * 0.12f
        val maxWidth = radius * 1.52f
        val targetSize = when {
            cleanText.length <= 3 -> radius * 0.42f
            cleanText.length <= 6 -> radius * 0.33f
            else -> radius * 0.26f
        }.coerceAtLeast(8f)

        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color(0xFF090B10).toArgb()
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = targetSize
            style = Paint.Style.STROKE
            strokeWidth = (targetSize * 0.18f).coerceAtLeast(1.8f)
        }
        val measured = shadowPaint.measureText(cleanText)
        val finalSize = if (measured > maxWidth && measured > 0f) {
            (targetSize * (maxWidth / measured)).coerceAtLeast(7f)
        } else {
            targetSize
        }
        shadowPaint.textSize = finalSize

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = contrastColor.toArgb()
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = finalSize
            style = Paint.Style.FILL
        }

        val canvas = drawContext.canvas.nativeCanvas
        canvas.drawText(cleanText, center.x, textCenterY, shadowPaint)
        canvas.drawText(cleanText, center.x, textCenterY, fillPaint)
    }
}

private fun DrawScope.drawGloveEmblem(
    center: Offset,
    emblemRadius: Float,
    logo: GloveLogo,
    fillColor: Color,
    outlineColor: Color
) {
    val r = emblemRadius
    when (logo) {
        GloveLogo.NONE -> Unit

        GloveLogo.STAR -> {
            val path = Path()
            for (i in 0 until 10) {
                val angle = (-PI / 2.0 + i * PI / 5.0).toFloat()
                val rad = if (i % 2 == 0) r else r * 0.44f
                val px = center.x + cos(angle) * rad
                val py = center.y + sin(angle) * rad
                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            path.close()
            drawPath(path, color = outlineColor, style = Stroke(width = r * 0.22f))
            drawPath(path, color = fillColor)
        }

        GloveLogo.LIGHTNING -> {
            val path = Path().apply {
                moveTo(center.x + r * 0.16f, center.y - r)
                lineTo(center.x - r * 0.56f, center.y + r * 0.08f)
                lineTo(center.x - r * 0.04f, center.y + r * 0.08f)
                lineTo(center.x - r * 0.22f, center.y + r)
                lineTo(center.x + r * 0.56f, center.y - r * 0.10f)
                lineTo(center.x + r * 0.06f, center.y - r * 0.10f)
                close()
            }
            drawPath(path, color = outlineColor, style = Stroke(width = r * 0.20f))
            drawPath(path, color = fillColor)
        }

        GloveLogo.CROWN -> {
            val path = Path().apply {
                moveTo(center.x - r * 0.85f, center.y + r * 0.65f)
                lineTo(center.x - r * 0.90f, center.y - r * 0.45f)
                lineTo(center.x - r * 0.36f, center.y + r * 0.10f)
                lineTo(center.x, center.y - r * 0.72f)
                lineTo(center.x + r * 0.36f, center.y + r * 0.10f)
                lineTo(center.x + r * 0.90f, center.y - r * 0.45f)
                lineTo(center.x + r * 0.85f, center.y + r * 0.65f)
                close()
            }
            drawPath(path, color = outlineColor, style = Stroke(width = r * 0.20f))
            drawPath(path, color = fillColor)
        }

        GloveLogo.SHIELD -> {
            val path = Path().apply {
                moveTo(center.x, center.y - r * 0.90f)
                lineTo(center.x + r * 0.78f, center.y - r * 0.52f)
                lineTo(center.x + r * 0.65f, center.y + r * 0.25f)
                lineTo(center.x, center.y + r * 0.95f)
                lineTo(center.x - r * 0.65f, center.y + r * 0.25f)
                lineTo(center.x - r * 0.78f, center.y - r * 0.52f)
                close()
            }
            drawPath(path, color = outlineColor, style = Stroke(width = r * 0.20f))
            drawPath(path, color = fillColor)
            drawCircle(color = outlineColor, radius = r * 0.24f, center = center)
        }

        GloveLogo.CMB -> {
            drawCircle(color = Color(0xFF0A7D3B), radius = r)
            drawCircle(color = Color(0xFFFFC31F), radius = r, style = Stroke(width = r * 0.20f))
            drawCircle(color = Color(0xFFFFC31F), radius = r * 0.56f)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color(0xFF090B10).toArgb()
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textSize = (r * 0.56f).coerceAtLeast(6f)
            }
            drawContext.canvas.nativeCanvas.drawText("CMB", center.x, center.y + r * 0.20f, paint)
        }

        GloveLogo.FLAME -> {
            val outer = Path().apply {
                moveTo(center.x, center.y - r)
                cubicTo(
                    center.x + r * 0.75f, center.y - r * 0.35f,
                    center.x + r * 0.85f, center.y + r * 0.65f,
                    center.x, center.y + r * 0.92f
                )
                cubicTo(
                    center.x - r * 0.85f, center.y + r * 0.65f,
                    center.x - r * 0.75f, center.y - r * 0.35f,
                    center.x, center.y - r
                )
                close()
            }
            drawPath(outer, color = outlineColor, style = Stroke(width = r * 0.20f))
            drawPath(outer, color = fillColor)
            drawCircle(
                color = outlineColor.copy(alpha = 0.75f),
                radius = r * 0.28f,
                center = Offset(center.x, center.y + r * 0.28f)
            )
        }
    }
}

