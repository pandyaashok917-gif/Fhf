package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.model.CustomDesignSpec
import com.example.model.PlayerSymbol
import com.example.model.StudioCellPattern
import com.example.model.StudioFinish
import com.example.model.StudioOrnament
import com.example.model.StudioTokenShape
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun DrawScope.drawCustomCellPattern(
    pattern: StudioCellPattern,
    accent: Color,
    phase: Float
) {
    val w = size.width
    val h = size.height
    val c = Offset(w / 2f, h / 2f)
    val tint = accent.copy(alpha = 0.22f)

    when (pattern) {
        StudioCellPattern.SOLID_GLASS -> {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.08f), Color.Transparent)
                )
            )
        }
        StudioCellPattern.DIAGONAL_STRIPES -> {
            val step = w * 0.28f
            var x = -h
            while (x < w + h) {
                drawLine(
                    color = tint,
                    start = Offset(x, h),
                    end = Offset(x + h, 0f),
                    strokeWidth = 2.dp.toPx()
                )
                x += step
            }
        }
        StudioCellPattern.CYBER_GRID -> {
            val step = w / 3f
            for (k in 1..2) {
                drawLine(tint, Offset(step * k, 0f), Offset(step * k, h), 1.dp.toPx())
                drawLine(tint, Offset(0f, step * k), Offset(w, step * k), 1.dp.toPx())
            }
        }
        StudioCellPattern.RADIAL_GLOW -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.24f), Color.Transparent),
                    center = c,
                    radius = size.minDimension * 0.55f
                ),
                center = c,
                radius = size.minDimension * 0.55f
            )
        }
        StudioCellPattern.CONCENTRIC -> {
            val rMax = size.minDimension * 0.44f
            drawCircle(tint, radius = rMax, center = c, style = Stroke(1.2.dp.toPx()))
            drawCircle(tint, radius = rMax * 0.6f, center = c, style = Stroke(1.2.dp.toPx()))
        }
        StudioCellPattern.CORNER_BRACKETS -> {
            val len = size.minDimension * 0.22f
            val pad = size.minDimension * 0.08f
            val stroke = 2.dp.toPx()
            val bracketColor = accent.copy(alpha = 0.45f)
            // Top-left
            drawLine(bracketColor, Offset(pad, pad), Offset(pad + len, pad), stroke)
            drawLine(bracketColor, Offset(pad, pad), Offset(pad, pad + len), stroke)
            // Top-right
            drawLine(bracketColor, Offset(w - pad, pad), Offset(w - pad - len, pad), stroke)
            drawLine(bracketColor, Offset(w - pad, pad), Offset(w - pad, pad + len), stroke)
            // Bottom-left
            drawLine(bracketColor, Offset(pad, h - pad), Offset(pad + len, h - pad), stroke)
            drawLine(bracketColor, Offset(pad, h - pad), Offset(pad, h - pad - len), stroke)
            // Bottom-right
            drawLine(bracketColor, Offset(w - pad, h - pad), Offset(w - pad - len, h - pad), stroke)
            drawLine(bracketColor, Offset(w - pad, h - pad), Offset(w - pad, h - pad - len), stroke)
        }
        StudioCellPattern.DOT_MATRIX -> {
            val cols = 3
            for (r in 0 until cols) {
                for (col in 0 until cols) {
                    val dx = w * (0.24f + col * 0.26f)
                    val dy = h * (0.24f + r * 0.26f)
                    drawCircle(tint, radius = 2.dp.toPx(), center = Offset(dx, dy))
                }
            }
        }
        StudioCellPattern.DIAMOND_TILE -> {
            val r = size.minDimension * 0.36f
            val path = Path().apply {
                moveTo(c.x, c.y - r)
                lineTo(c.x + r, c.y)
                lineTo(c.x, c.y + r)
                lineTo(c.x - r, c.y)
                close()
            }
            drawPath(path, color = tint, style = Stroke(1.4.dp.toPx()))
        }
        StudioCellPattern.AURORA_WAVE -> {
            val shift = (sin(phase * 2.0 * PI) * h * 0.08).toFloat()
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.22f),
                        Color.Transparent,
                        rainbowColorAt(phase + 0.3f).copy(alpha = 0.14f)
                    ),
                    start = Offset(0f, shift),
                    end = Offset(w, h - shift)
                )
            )
        }
        StudioCellPattern.ROYAL_CHECK -> {
            val halfW = w / 2f
            val halfH = h / 2f
            drawRect(tint.copy(alpha = 0.14f), Offset(0f, 0f), Size(halfW, halfH))
            drawRect(tint.copy(alpha = 0.14f), Offset(halfW, halfH), Size(halfW, halfH))
        }
    }
}

fun DrawScope.drawCustomDesignToken(
    symbol: PlayerSymbol,
    spec: CustomDesignSpec,
    xColor: Color,
    oColor: Color,
    progress: Float,
    rainbowPhase: Float
) {
    val w = size.width
    val h = size.height
    val c = Offset(w / 2f, h / 2f)
    val baseStroke = size.minDimension * 0.17f

    val rawColor = if (symbol == PlayerSymbol.X) xColor else oColor
    val effectiveColor = when (spec.finish) {
        StudioFinish.METALLIC -> if (symbol == PlayerSymbol.X) Color(0xFFFFCA3A) else Color(0xFFE2E8F0)
        StudioFinish.FROSTED -> Color(0xFF90E0EF)
        StudioFinish.EMBER -> Color(0xFFFF6D00)
        else -> rawColor
    }

    val brush: Brush? = when (spec.finish) {
        StudioFinish.METALLIC -> Brush.linearGradient(
            listOf(effectiveColor, Color.White.copy(alpha = 0.9f), effectiveColor)
        )
        StudioFinish.HOLOGRAPHIC -> Brush.linearGradient(
            listOf(Color(0xFF00F5D4), Color(0xFFF72585), Color(0xFF4CC9F0))
        )
        StudioFinish.PRISM -> Brush.linearGradient(
            listOf(effectiveColor, Color.White.copy(alpha = 0.75f), rainbowColorAt(rainbowPhase + 0.35f))
        )
        StudioFinish.RAINBOW_FLOW -> Brush.linearGradient(
            listOf(
                rainbowColorAt(rainbowPhase),
                rainbowColorAt(rainbowPhase + 0.28f),
                rainbowColorAt(rainbowPhase + 0.56f),
                rainbowColorAt(rainbowPhase + 0.84f)
            )
        )
        StudioFinish.EMBER -> Brush.linearGradient(
            listOf(Color(0xFFFF2E63), Color(0xFFFF9F1C), Color(0xFFFFE66D))
        )
        StudioFinish.FROSTED -> Brush.linearGradient(
            listOf(Color(0xFF4CC9F0), Color(0xFFADE8F4), Color.White)
        )
        else -> null
    }

    val cap = when (spec.tokenShape) {
        StudioTokenShape.PIXEL, StudioTokenShape.BLADE -> StrokeCap.Square
        StudioTokenShape.CIRCUIT -> StrokeCap.Butt
        else -> StrokeCap.Round
    }

    val auraAlpha = if (spec.animatedAura) {
        0.22f + 0.16f * ((sin(rainbowPhase * 2.0 * PI) + 1.0) / 2.0).toFloat()
    } else {
        0.24f
    }

    when (symbol) {
        PlayerSymbol.X -> {
            val leg1 = (progress * 2f).coerceIn(0f, 1f)
            val leg2 = ((progress - 0.5f) * 2f).coerceIn(0f, 1f)

            fun strokeX(
                width: Float,
                color: Color? = null,
                useBrush: Brush? = brush,
                pathEffect: PathEffect? = null
            ) {
                if (leg1 > 0f) {
                    if (useBrush != null && color == null) {
                        drawLine(
                            brush = useBrush,
                            start = Offset(0f, 0f),
                            end = Offset(w * leg1, h * leg1),
                            strokeWidth = width,
                            cap = cap,
                            pathEffect = pathEffect
                        )
                    } else {
                        drawLine(
                            color = color ?: effectiveColor,
                            start = Offset(0f, 0f),
                            end = Offset(w * leg1, h * leg1),
                            strokeWidth = width,
                            cap = cap,
                            pathEffect = pathEffect
                        )
                    }
                }
                if (leg2 > 0f) {
                    if (useBrush != null && color == null) {
                        drawLine(
                            brush = useBrush,
                            start = Offset(w, 0f),
                            end = Offset(w - w * leg2, h * leg2),
                            strokeWidth = width,
                            cap = cap,
                            pathEffect = pathEffect
                        )
                    } else {
                        drawLine(
                            color = color ?: effectiveColor,
                            start = Offset(w, 0f),
                            end = Offset(w - w * leg2, h * leg2),
                            strokeWidth = width,
                            cap = cap,
                            pathEffect = pathEffect
                        )
                    }
                }
            }

            // Finish glow underlayer
            if (spec.finish == StudioFinish.NEON || spec.finish == StudioFinish.ELECTRIC || spec.finish == StudioFinish.RAINBOW_FLOW || spec.tokenShape == StudioTokenShape.NEON_HALO) {
                strokeX(baseStroke * 1.9f, color = effectiveColor.copy(alpha = auraAlpha), useBrush = null)
            }

            when (spec.tokenShape) {
                StudioTokenShape.DUAL_RAIL -> {
                    strokeX(baseStroke * 1.32f)
                    strokeX(baseStroke * 0.55f, color = Color(0xFF0B1020), useBrush = null)
                    strokeX(baseStroke * 0.22f, color = Color.White.copy(alpha = 0.85f), useBrush = null)
                }
                StudioTokenShape.TRIPLE_RIB -> {
                    strokeX(baseStroke * 1.45f)
                    strokeX(baseStroke * 0.85f, color = Color(0xFF0D1322), useBrush = null)
                    strokeX(baseStroke * 0.42f, color = Color.White.copy(alpha = 0.9f), useBrush = null)
                }
                StudioTokenShape.CIRCUIT -> {
                    val dash = PathEffect.dashPathEffect(floatArrayOf(baseStroke * 1.4f, baseStroke * 0.55f))
                    strokeX(baseStroke * 0.95f, pathEffect = dash)
                    if (progress > 0.7f) {
                        drawCircle(effectiveColor, radius = baseStroke * 0.45f, center = Offset(0f, 0f))
                        drawCircle(effectiveColor, radius = baseStroke * 0.45f, center = Offset(w, 0f))
                        drawCircle(effectiveColor, radius = baseStroke * 0.45f, center = Offset(0f, h))
                        drawCircle(effectiveColor, radius = baseStroke * 0.45f, center = Offset(w, h))
                    }
                }
                StudioTokenShape.CRYSTAL -> {
                    strokeX(baseStroke * 1.1f)
                    strokeX(baseStroke * 0.35f, color = Color.White.copy(alpha = 0.78f), useBrush = null)
                }
                StudioTokenShape.CALLIGRAPHY -> {
                    strokeX(baseStroke * 1.25f)
                    strokeX(baseStroke * 0.28f, color = Color.White.copy(alpha = 0.55f), useBrush = null)
                }
                else -> {
                    strokeX(baseStroke * 1.0f)
                    if (spec.finish == StudioFinish.ROYAL_INK) {
                        strokeX(baseStroke * 0.4f, color = Color(0xFF090E1A), useBrush = null)
                    }
                }
            }
        }

        PlayerSymbol.O -> {
            val sweep = 360f * progress
            val inset = baseStroke / 2f
            val arcSize = Size(w - baseStroke, h - baseStroke)
            val topLeft = Offset(inset, inset)

            fun strokeO(
                width: Float,
                color: Color? = null,
                useBrush: Brush? = brush,
                pathEffect: PathEffect? = null
            ) {
                val style = Stroke(width = width, cap = cap, pathEffect = pathEffect)
                if (spec.tokenShape == StudioTokenShape.PIXEL) {
                    if (useBrush != null && color == null) {
                        drawRect(brush = useBrush, topLeft = topLeft, size = arcSize, style = style)
                    } else {
                        drawRect(color = color ?: effectiveColor, topLeft = topLeft, size = arcSize, style = style)
                    }
                } else {
                    if (useBrush != null && color == null) {
                        drawArc(
                            brush = useBrush,
                            startAngle = -90f,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = style
                        )
                    } else {
                        drawArc(
                            color = color ?: effectiveColor,
                            startAngle = -90f,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = style
                        )
                    }
                }
            }

            if (spec.finish == StudioFinish.NEON || spec.finish == StudioFinish.ELECTRIC || spec.finish == StudioFinish.RAINBOW_FLOW || spec.tokenShape == StudioTokenShape.NEON_HALO) {
                strokeO(baseStroke * 1.9f, color = effectiveColor.copy(alpha = auraAlpha), useBrush = null)
            }

            when (spec.tokenShape) {
                StudioTokenShape.DUAL_RAIL -> {
                    strokeO(baseStroke * 1.3f)
                    strokeO(baseStroke * 0.52f, color = Color(0xFF0B1020), useBrush = null)
                    strokeO(baseStroke * 0.2f, color = Color.White.copy(alpha = 0.85f), useBrush = null)
                }
                StudioTokenShape.TRIPLE_RIB -> {
                    strokeO(baseStroke * 1.42f)
                    strokeO(baseStroke * 0.82f, color = Color(0xFF0D1322), useBrush = null)
                    strokeO(baseStroke * 0.38f, color = Color.White.copy(alpha = 0.9f), useBrush = null)
                }
                StudioTokenShape.CIRCUIT -> {
                    val dash = PathEffect.dashPathEffect(floatArrayOf(baseStroke * 1.35f, baseStroke * 0.5f))
                    strokeO(baseStroke * 0.95f, pathEffect = dash)
                }
                StudioTokenShape.CRYSTAL -> {
                    strokeO(baseStroke * 1.05f)
                    strokeO(baseStroke * 0.32f, color = Color.White.copy(alpha = 0.78f), useBrush = null)
                }
                else -> {
                    strokeO(baseStroke * 1.0f)
                    if (spec.finish == StudioFinish.ROYAL_INK) {
                        strokeO(baseStroke * 0.38f, color = Color(0xFF090E1A), useBrush = null)
                    }
                }
            }
        }
    }

    if (progress > 0.72f) {
        drawStudioOrnament(
            ornament = spec.ornament,
            center = c,
            width = w,
            height = h,
            baseStroke = baseStroke,
            accent = effectiveColor,
            rainbowPhase = rainbowPhase
        )
    }
}

private fun DrawScope.drawStudioOrnament(
    ornament: StudioOrnament,
    center: Offset,
    width: Float,
    height: Float,
    baseStroke: Float,
    accent: Color,
    rainbowPhase: Float
) {
    when (ornament) {
        StudioOrnament.NONE -> Unit
        StudioOrnament.CENTER_GEM -> {
            drawCircle(Color.White.copy(alpha = 0.92f), radius = baseStroke * 0.42f, center = center)
            drawCircle(accent, radius = baseStroke * 0.22f, center = center)
        }
        StudioOrnament.FOUR_SPARK -> {
            val r = baseStroke * 0.8f
            drawLine(Color.White, Offset(center.x - r, center.y), Offset(center.x + r, center.y), baseStroke * 0.24f, StrokeCap.Round)
            drawLine(Color.White, Offset(center.x, center.y - r), Offset(center.x, center.y + r), baseStroke * 0.24f, StrokeCap.Round)
        }
        StudioOrnament.ORBIT_DOTS -> {
            val radius = size.minDimension * 0.45f
            for (k in 0..3) {
                val angle = ((k * 90.0) + (rainbowPhase * 90.0)) * PI / 180.0
                val ox = center.x + (radius * cos(angle)).toFloat()
                val oy = center.y + (radius * sin(angle)).toFloat()
                drawCircle(Color.White, radius = baseStroke * 0.25f, center = Offset(ox, oy))
            }
        }
        StudioOrnament.CORNER_PIPS -> {
            val r = baseStroke * 0.24f
            drawCircle(Color.White, r, Offset(r, r))
            drawCircle(Color.White, r, Offset(width - r, r))
            drawCircle(Color.White, r, Offset(r, height - r))
            drawCircle(Color.White, r, Offset(width - r, height - r))
        }
        StudioOrnament.MINI_CROWN -> {
            val cw = baseStroke * 1.1f
            val ch = baseStroke * 0.7f
            val path = Path().apply {
                moveTo(center.x - cw / 2f, center.y + ch / 2f)
                lineTo(center.x - cw / 2f, center.y - ch / 3f)
                lineTo(center.x - cw / 5f, center.y)
                lineTo(center.x, center.y - ch / 2f)
                lineTo(center.x + cw / 5f, center.y)
                lineTo(center.x + cw / 2f, center.y - ch / 3f)
                lineTo(center.x + cw / 2f, center.y + ch / 2f)
                close()
            }
            drawPath(path, color = Color(0xFFFFD166))
        }
        StudioOrnament.RETICLE -> {
            drawCircle(
                color = Color.White.copy(alpha = 0.85f),
                radius = size.minDimension * 0.22f,
                center = center,
                style = Stroke(baseStroke * 0.18f)
            )
        }
        StudioOrnament.DIAMOND_CREST -> {
            val d = baseStroke * 0.6f
            val path = Path().apply {
                moveTo(center.x, center.y - d)
                lineTo(center.x + d, center.y)
                lineTo(center.x, center.y + d)
                lineTo(center.x - d, center.y)
                close()
            }
            drawPath(path, color = Color.White.copy(alpha = 0.9f))
            drawPath(path, color = accent, style = Stroke(baseStroke * 0.16f))
        }
        StudioOrnament.HALO_RING -> {
            drawCircle(
                color = accent.copy(alpha = 0.75f),
                radius = size.minDimension * 0.34f,
                center = center,
                style = Stroke(baseStroke * 0.16f)
            )
        }
        StudioOrnament.AURORA_STAR -> {
            val starColor = rainbowColorAt(rainbowPhase + 0.5f)
            val d = baseStroke * 0.75f
            drawLine(starColor, Offset(center.x - d, center.y), Offset(center.x + d, center.y), baseStroke * 0.26f, StrokeCap.Round)
            drawLine(starColor, Offset(center.x, center.y - d), Offset(center.x, center.y + d), baseStroke * 0.26f, StrokeCap.Round)
            drawCircle(Color.White, baseStroke * 0.22f, center)
        }
    }
}
