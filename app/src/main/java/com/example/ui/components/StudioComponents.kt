package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ColorStudioEngine
import com.example.model.CustomColorConfig
import com.example.model.CustomDesignSpec
import com.example.model.DesignStudioEngine
import com.example.model.PlayerSymbol
import com.example.model.StudioCellPattern
import com.example.model.StudioFinish
import com.example.model.StudioFrameShape
import com.example.model.StudioOrnament
import com.example.model.StudioTokenShape
import com.example.model.TokenStyle
import com.example.ui.theme.ArcadeEmerald
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.ShunyaTeal
import com.example.ui.theme.WarmGoldLight
import kotlin.random.Random

@Composable
fun ColorStudioCard(
    currentConfig: CustomColorConfig,
    onApplyConfig: (CustomColorConfig) -> Unit,
    modifier: Modifier = Modifier
) {
    var draft by remember(
        currentConfig.colorIndex,
        currentConfig.accentHue,
        currentConfig.accentSat,
        currentConfig.accentVal,
        currentConfig.xHue,
        currentConfig.oHue
    ) { mutableStateOf(currentConfig) }

    var pageOffset by remember { mutableIntStateOf(((currentConfig.colorIndex - 1) / 12) * 12) }
    var idInput by remember(currentConfig.colorIndex) { mutableStateOf(currentConfig.colorIndex.toString()) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            width = if (currentConfig.enabled) 2.dp else 1.2.dp,
            brush = if (currentConfig.enabled) {
                Brush.linearGradient(RainbowSpectrumColors)
            } else {
                Brush.linearGradient(listOf(ShunyaTeal.copy(alpha = 0.6f), SaffronGold.copy(alpha = 0.6f)))
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = draft.accentColor.copy(alpha = 0.2f),
                        border = BorderStroke(1.5.dp, draft.accentColor),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.ColorLens,
                                contentDescription = null,
                                tint = draft.accentColor
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "1,00,000+ Color Studio",
                            style = MaterialTheme.typography.titleLarge,
                            color = WarmGoldLight
                        )
                        Text(
                            text = "Color #${formatCoins(draft.colorIndex)} of 1,00,000 • Live Mixer",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (currentConfig.enabled) ArcadeEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (currentConfig.enabled) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ArcadeEmerald.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, ArcadeEmerald)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Active",
                                tint = ArcadeEmerald,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Active",
                                style = MaterialTheme.typography.labelSmall,
                                color = ArcadeEmerald
                            )
                        }
                    }
                }
            }

            // Live Mini Board Preview
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = draft.boardSurfaceColor,
                border = BorderStroke(1.5.dp, draft.cellBorderColor)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            modifier = Modifier.size(44.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = draft.cellSurfaceColor,
                            border = BorderStroke(1.dp, draft.cellBorderColor)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                                TokenPreviewBox(
                                    symbol = PlayerSymbol.X,
                                    tokenStyle = TokenStyle.NEON_GLOW,
                                    xColor = draft.xTokenColor,
                                    oColor = draft.oTokenColor,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier.size(44.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = draft.cellSurfaceColor,
                            border = BorderStroke(1.dp, draft.cellBorderColor)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                                TokenPreviewBox(
                                    symbol = PlayerSymbol.O,
                                    tokenStyle = TokenStyle.NEON_GLOW,
                                    xColor = draft.xTokenColor,
                                    oColor = draft.oTokenColor,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            val randomId = Random.nextInt(1, ColorStudioEngine.TOTAL_COLORS + 1)
                            val next = ColorStudioEngine.configForIndex(randomId)
                            draft = next
                            idInput = randomId.toString()
                            pageOffset = ((randomId - 1) / 12) * 12
                            onApplyConfig(next.copy(enabled = true))
                        },
                        modifier = Modifier.testTag("color_studio_random"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SaffronGold)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Casino,
                            contentDescription = "Random color",
                            tint = SaffronGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Surprise", color = WarmGoldLight)
                    }
                }
            }

            // Visual Touch Rainbow Spectrum Pad (Drag across 100,000+ live colors!)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            val nx = (offset.x / size.width.toFloat()).coerceIn(0f, 0.9999f)
                            val ny = (offset.y / size.height.toFloat()).coerceIn(0f, 0.9999f)
                            val pickedId = ColorStudioEngine.indexFromTouch(nx, ny)
                            val picked = ColorStudioEngine.configForIndex(pickedId)
                            draft = picked
                            idInput = pickedId.toString()
                            pageOffset = ((pickedId - 1) / 12) * 12
                        }
                    }
                    .pointerInput(Unit) {
                        detectDragGestures { change, _ ->
                            change.consume()
                            val nx = (change.position.x / size.width.toFloat()).coerceIn(0f, 0.9999f)
                            val ny = (change.position.y / size.height.toFloat()).coerceIn(0f, 0.9999f)
                            val pickedId = ColorStudioEngine.indexFromTouch(nx, ny)
                            val picked = ColorStudioEngine.configForIndex(pickedId)
                            draft = picked
                            idInput = pickedId.toString()
                            pageOffset = ((pickedId - 1) / 12) * 12
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        brush = Brush.horizontalGradient(RainbowSpectrumColors)
                    )
                    drawRect(
                        brush = Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.28f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.45f)
                            )
                        )
                    )
                    val indicatorX = (draft.accentHue / 360f).coerceIn(0.03f, 0.97f) * size.width
                    val indicatorY = (1f - draft.accentVal).coerceIn(0.15f, 0.85f) * size.height
                    drawCircle(
                        color = Color.White,
                        radius = 12.dp.toPx(),
                        center = Offset(indicatorX, indicatorY)
                    )
                    drawCircle(
                        color = draft.accentColor,
                        radius = 8.dp.toPx(),
                        center = Offset(indicatorX, indicatorY)
                    )
                }
            }

            // Quick Vibe Families + Exact Color # Finder (1..100,000)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val vibes = listOf(
                    "Cyber Neon" to 74201,
                    "Royal Gold" to 12004,
                    "Ruby Blaze" to 38519,
                    "Arctic Mint" to 55880,
                    "Sakura Glow" to 91402
                )
                items(vibes) { (label, presetId) ->
                    val swatch = ColorStudioEngine.colorSwatchForIndex(presetId)
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable {
                                val next = ColorStudioEngine.configForIndex(presetId)
                                draft = next
                                idInput = presetId.toString()
                                pageOffset = ((presetId - 1) / 12) * 12
                                onApplyConfig(next.copy(enabled = true))
                            },
                        shape = RoundedCornerShape(50),
                        color = swatch.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, swatch.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = WarmGoldLight,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = idInput,
                    onValueChange = { raw ->
                        val digits = raw.filter { it.isDigit() }.take(6)
                        idInput = digits
                        val parsed = digits.toIntOrNull()
                        if (parsed != null && parsed in 1..ColorStudioEngine.TOTAL_COLORS) {
                            draft = ColorStudioEngine.configForIndex(parsed)
                            pageOffset = ((parsed - 1) / 12) * 12
                        }
                    },
                    label = { Text("Color # (1–100,000)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("color_studio_id_input")
                )

                OutlinedButton(
                    onClick = {
                        pageOffset = (pageOffset - 12).coerceAtLeast(0)
                    },
                    shape = RoundedCornerShape(12.dp)
                ) { Text("‹ Page") }

                OutlinedButton(
                    onClick = {
                        pageOffset = (pageOffset + 12).coerceAtMost(ColorStudioEngine.TOTAL_COLORS - 12)
                    },
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Page ›") }
            }

            // 12 Swatch Dots for Current Page of 100,000
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                val pageIndices = (1..12).map { (pageOffset + it).coerceIn(1, ColorStudioEngine.TOTAL_COLORS) }
                items(pageIndices) { colorId ->
                    val swatch = ColorStudioEngine.colorSwatchForIndex(colorId)
                    val isSelected = draft.colorIndex == colorId
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                val chosen = ColorStudioEngine.configForIndex(colorId)
                                draft = chosen
                                idInput = colorId.toString()
                                onApplyConfig(chosen.copy(enabled = true))
                            }
                            .padding(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(swatch)
                                .then(
                                    if (isSelected) {
                                        Modifier.background(Color.Transparent)
                                    } else {
                                        Modifier
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Surface(
                                    modifier = Modifier.size(14.dp),
                                    shape = CircleShape,
                                    color = Color.White
                                ) {}
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "#$colorId",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) WarmGoldLight else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Continuous HSV Sliders (360 x 100 x 100 = Millions of mixes)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Board Spectrum Hue (${draft.accentHue.toInt()}°)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Slider(
                    value = draft.accentHue,
                    onValueChange = { draft = draft.copy(accentHue = it) },
                    valueRange = 0f..359f,
                    colors = SliderDefaults.colors(
                        thumbColor = draft.accentColor,
                        activeTrackColor = draft.accentColor
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "X Color (${draft.xHue.toInt()}°)",
                            style = MaterialTheme.typography.labelSmall,
                            color = draft.xTokenColor
                        )
                        Slider(
                            value = draft.xHue,
                            onValueChange = { draft = draft.copy(xHue = it) },
                            valueRange = 0f..359f,
                            colors = SliderDefaults.colors(
                                thumbColor = draft.xTokenColor,
                                activeTrackColor = draft.xTokenColor
                            )
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "O Color (${draft.oHue.toInt()}°)",
                            style = MaterialTheme.typography.labelSmall,
                            color = draft.oTokenColor
                        )
                        Slider(
                            value = draft.oHue,
                            onValueChange = { draft = draft.copy(oHue = it) },
                            valueRange = 0f..359f,
                            colors = SliderDefaults.colors(
                                thumbColor = draft.oTokenColor,
                                activeTrackColor = draft.oTokenColor
                            )
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onApplyConfig(draft.copy(enabled = true)) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("apply_custom_color_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SaffronGold,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Apply Custom Color", fontWeight = FontWeight.Bold)
                }

                if (currentConfig.enabled) {
                    OutlinedButton(
                        onClick = { onApplyConfig(draft.copy(enabled = false)) },
                        modifier = Modifier.height(48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Use Theme")
                    }
                }
            }
        }
    }
}

@Composable
fun DesignStudioCard(
    currentSpec: CustomDesignSpec,
    xColor: Color,
    oColor: Color,
    boardSurface: Color,
    cellSurface: Color,
    cellBorder: Color,
    onApplySpec: (CustomDesignSpec) -> Unit,
    modifier: Modifier = Modifier
) {
    var draft by remember(currentSpec.designId, currentSpec.enabled) {
        mutableStateOf(currentSpec)
    }
    var idInput by remember(currentSpec.designId) { mutableStateOf(currentSpec.designId.toString()) }

    fun updateLayer(updated: CustomDesignSpec) {
        val syncedId = DesignStudioEngine.idForSpec(updated)
        draft = updated.copy(designId = syncedId)
        idInput = syncedId.toString()
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            width = if (currentSpec.enabled) 2.dp else 1.2.dp,
            brush = if (currentSpec.enabled) {
                Brush.linearGradient(RainbowSpectrumColors)
            } else {
                Brush.linearGradient(listOf(SaffronGold.copy(alpha = 0.65f), Color(0xFFFF4D9D).copy(alpha = 0.65f)))
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SaffronGold.copy(alpha = 0.16f),
                        border = BorderStroke(1.5.dp, SaffronGold),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Brush,
                                contentDescription = null,
                                tint = SaffronGold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "1,00,000+ Design Studio",
                            style = MaterialTheme.typography.titleLarge,
                            color = WarmGoldLight
                        )
                        Text(
                            text = "Design #${formatCoins(draft.designId)} of 1,00,000",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (currentSpec.enabled) ArcadeEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (currentSpec.enabled) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ArcadeEmerald.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, ArcadeEmerald)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Active",
                                tint = ArcadeEmerald,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Active",
                                style = MaterialTheme.typography.labelSmall,
                                color = ArcadeEmerald
                            )
                        }
                    }
                }
            }

            // Live Custom Design Cell + Token Preview
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = boardSurface,
                border = BorderStroke(1.2.dp, cellBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(PlayerSymbol.X, PlayerSymbol.O).forEach { sym ->
                            Surface(
                                modifier = Modifier.size(54.dp),
                                shape = RoundedCornerShape((54f * draft.frameShape.cornerRatio).dp),
                                color = cellSurface,
                                border = BorderStroke(1.2.dp, cellBorder)
                            ) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        drawCustomCellPattern(
                                            pattern = draft.cellPattern,
                                            accent = cellBorder,
                                            phase = 0.35f
                                        )
                                    }
                                    TokenPreviewBox(
                                        symbol = sym,
                                        tokenStyle = TokenStyle.CLASSIC,
                                        customDesignSpec = draft,
                                        xColor = xColor,
                                        oColor = oColor,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(11.dp)
                                    )
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            val randomId = Random.nextInt(1, DesignStudioEngine.TOTAL_DESIGNS + 1)
                            val next = DesignStudioEngine.designForId(randomId, enabled = true)
                            draft = next
                            idInput = randomId.toString()
                            onApplySpec(next)
                        },
                        modifier = Modifier.testTag("design_studio_random"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ShunyaTeal)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Casino,
                            contentDescription = "Random design",
                            tint = ShunyaTeal,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Random", color = ShunyaTeal)
                    }
                }
            }

            Text(
                text = draft.summaryLabel + " • ${draft.finish.title}",
                style = MaterialTheme.typography.labelMedium,
                color = WarmGoldLight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Design ID Stepper (1..100,000)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = idInput,
                    onValueChange = { raw ->
                        val digits = raw.filter { it.isDigit() }.take(6)
                        idInput = digits
                        val parsed = digits.toIntOrNull()
                        if (parsed != null && parsed in 1..DesignStudioEngine.TOTAL_DESIGNS) {
                            draft = DesignStudioEngine.designForId(parsed, enabled = draft.enabled)
                        }
                    },
                    label = { Text("Design # (1–100,000)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("design_studio_id_input")
                )

                OutlinedButton(
                    onClick = {
                        val prev = if (draft.designId <= 1) DesignStudioEngine.TOTAL_DESIGNS else draft.designId - 1
                        draft = DesignStudioEngine.designForId(prev, enabled = draft.enabled)
                        idInput = prev.toString()
                    },
                    shape = RoundedCornerShape(12.dp)
                ) { Text("-1") }

                OutlinedButton(
                    onClick = {
                        val next = if (draft.designId >= DesignStudioEngine.TOTAL_DESIGNS) 1 else draft.designId + 1
                        draft = DesignStudioEngine.designForId(next, enabled = draft.enabled)
                        idInput = next.toString()
                    },
                    shape = RoundedCornerShape(12.dp)
                ) { Text("+1") }
            }

            // Interactive Layer Mixers (Combine to create any of 100,000 designs)
            DesignLayerRow(
                title = "1. X & O Shape (10)",
                items = StudioTokenShape.entries,
                selected = draft.tokenShape,
                labelOf = { it.title },
                onSelect = { updateLayer(draft.copy(tokenShape = it)) }
            )
            DesignLayerRow(
                title = "2. Token Ornament (10)",
                items = StudioOrnament.entries,
                selected = draft.ornament,
                labelOf = { it.title },
                onSelect = { updateLayer(draft.copy(ornament = it)) }
            )
            DesignLayerRow(
                title = "3. Cell Pattern (10)",
                items = StudioCellPattern.entries,
                selected = draft.cellPattern,
                labelOf = { it.title },
                onSelect = { updateLayer(draft.copy(cellPattern = it)) }
            )
            DesignLayerRow(
                title = "4. Finish & Material (10)",
                items = StudioFinish.entries,
                selected = draft.finish,
                labelOf = { it.title },
                onSelect = { updateLayer(draft.copy(finish = it)) }
            )
            DesignLayerRow(
                title = "5. Cell Frame Cut (5)",
                items = StudioFrameShape.entries,
                selected = draft.frameShape,
                labelOf = { it.title },
                onSelect = { updateLayer(draft.copy(frameShape = it)) }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "6. Animated Aura Shimmer",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Switch(
                    checked = draft.animatedAura,
                    onCheckedChange = { updateLayer(draft.copy(animatedAura = it)) }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onApplySpec(draft.copy(enabled = true)) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("apply_custom_design_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SaffronGold,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Apply Design #${formatCoins(draft.designId)}", fontWeight = FontWeight.Bold)
                }

                if (currentSpec.enabled) {
                    OutlinedButton(
                        onClick = { onApplySpec(draft.copy(enabled = false)) },
                        modifier = Modifier.height(48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Classic")
                    }
                }
            }
        }
    }
}

@Composable
private fun <T> DesignLayerRow(
    title: String,
    items: List<T>,
    selected: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(items) { item ->
                val isSelected = item == selected
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { onSelect(item) },
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) SaffronGold.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(
                        width = if (isSelected) 1.4.dp else 1.dp,
                        color = if (isSelected) SaffronGold else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Text(
                        text = labelOf(item),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSelected) WarmGoldLight else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }
    }
}
