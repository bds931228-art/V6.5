package com.chery.eq7.launcher.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chery.eq7.launcher.R
import com.chery.eq7.launcher.model.ActiveDropdown
import com.chery.eq7.launcher.model.AppStrings
import com.chery.eq7.launcher.model.CockpitState
import com.chery.eq7.launcher.ui.components.GlassCard
import com.chery.eq7.launcher.ui.map.MapLibre3DCard
import com.chery.eq7.launcher.ui.theme.CockpitLayout
import com.chery.eq7.launcher.ui.theme.CockpitPalette
import com.chery.eq7.launcher.ui.theme.LocalCockpitMetrics
import com.chery.eq7.launcher.ui.classic.ClassicGaugeStyle
import com.chery.eq7.launcher.ui.classic.ClassicLeftWidget
import com.chery.eq7.launcher.ui.classic.ClassicLuxuryLeftDial
import com.chery.eq7.launcher.ui.classic.ClassicLuxurySpeedDial
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun CockpitHomeScreen(
    state: CockpitState,
    palette: CockpitPalette,
    strings: AppStrings,
    onToggleDropdown: (ActiveDropdown) -> Unit,
    onToggleMusicPlay: () -> Unit,
    onSelectCity: (String) -> Unit,
    onOpenAddCity: () -> Unit,
    onImportMbtiles: () -> Unit
) {
    var timePair by remember { mutableStateOf(currentHourMinute()) }
    LaunchedEffect(Unit) {
        while (true) {
            timePair = currentHourMinute()
            delay(15_000L)
        }
    }

    AnimatedContent(
        targetState = state.layout,
        transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(220)) },
        label = "cockpit_layout"
    ) { layout ->
        when (layout) {
            CockpitLayout.SPATIAL_GLASS -> SpatialGlassCockpit(
                state, palette, strings, timePair, onToggleDropdown, onToggleMusicPlay, onSelectCity, onOpenAddCity, onImportMbtiles
            )
            CockpitLayout.DIAGONAL_SPLIT -> DiagonalSplitCockpit(
                state, palette, strings, timePair, onToggleDropdown, onSelectCity, onOpenAddCity, onImportMbtiles
            )
            CockpitLayout.CINEMATIC_HORIZON -> CinematicHorizonCockpit(
                state, palette, strings, timePair, onToggleDropdown, onToggleMusicPlay, onSelectCity, onOpenAddCity, onImportMbtiles
            )
            CockpitLayout.CLASSIC -> ClassicGaugesCockpit(
                state, palette, strings, timePair, onToggleDropdown, onSelectCity, onOpenAddCity, onImportMbtiles
            )
        }
    }
}

private fun currentHourMinute(): Pair<String, String> {
    val now = Date()
    return SimpleDateFormat("HH", Locale.US).format(now) to SimpleDateFormat("mm", Locale.US).format(now)
}

@Composable
private fun SpatialGlassCockpit(
    state: CockpitState,
    palette: CockpitPalette,
    strings: AppStrings,
    timePair: Pair<String, String>,
    onToggleDropdown: (ActiveDropdown) -> Unit,
    onToggleMusicPlay: () -> Unit,
    onSelectCity: (String) -> Unit,
    onOpenAddCity: () -> Unit,
    onImportMbtiles: () -> Unit
) {
    val metrics = LocalCockpitMetrics.current
    Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = metrics.horizontalGutter, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        MapLibre3DCard(
            modifier = Modifier.weight(metrics.spatialMapWeight).fillMaxHeight(),
            state = state, palette = palette, strings = strings,
            onSelectCity = onSelectCity, onOpenAddCity = onOpenAddCity, onImportMbtiles = onImportMbtiles
        )

        Column(
            modifier = Modifier.weight(metrics.spatialCarWeight).fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text("${timePair.first}:${timePair.second}", color = palette.textPrimary, fontSize = metrics.clockFontSize, fontWeight = FontWeight.ExtraLight, letterSpacing = 2.sp)
                Column(horizontalAlignment = Alignment.End) {
                    Text("${state.estimatedRangeKm} KM", color = palette.accent, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text("${state.rangeStandard.label} • ${state.batteryPercent}%", color = palette.textSecondary, fontSize = 12.sp)
                }
            }

            Box(
                modifier = Modifier.fillMaxWidth().weight(1f).clickable { onToggleDropdown(ActiveDropdown.VEHICLE) },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.car_hero_eq7_dark),
                    contentDescription = "Chery eQ7",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth(0.95f).fillMaxHeight(0.92f)
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                // Music Player Mini-Card
                GlassCard(modifier = Modifier.weight(1.3f).height(metrics.quickTileHeight), palette = palette, cornerRadius = 16.dp) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier.size(38.dp).clip(CircleShape).background(palette.accentSoft),
                                contentAlignment = Alignment.Center
                            ) { Icon(Icons.Rounded.MusicNote, null, tint = palette.accent) }
                            Column {
                                Text(state.currentTrackTitle, color = palette.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                Text(strings.nowPlaying, color = palette.textSecondary, fontSize = 11.sp, maxLines = 1)
                            }
                        }
                        IconButton(onClick = onToggleMusicPlay, modifier = Modifier.size(34.dp)) {
                            Icon(if (state.isMusicPlaying) Icons.Rounded.PauseCircleFilled else Icons.Rounded.PlayCircleFilled, null, tint = palette.accent, modifier = Modifier.size(30.dp))
                        }
                    }
                }
                QuickCockpitTile(Modifier.weight(0.85f), palette, Icons.Rounded.AcUnit, strings.climateAndComfort, String.format(Locale.US, "%.1f°C", state.driverTemp)) {
                    onToggleDropdown(ActiveDropdown.CLIMATE)
                }
                QuickCockpitTile(Modifier.weight(0.85f), palette, Icons.Rounded.Speed, strings.driveMode, state.driveMode.name) {
                    onToggleDropdown(ActiveDropdown.CONTROL_CENTER)
                }
            }
        }
    }
}

@Composable
private fun DiagonalSplitCockpit(
    state: CockpitState,
    palette: CockpitPalette,
    strings: AppStrings,
    timePair: Pair<String, String>,
    onToggleDropdown: (ActiveDropdown) -> Unit,
    onSelectCity: (String) -> Unit,
    onOpenAddCity: () -> Unit,
    onImportMbtiles: () -> Unit
) {
    val metrics = LocalCockpitMetrics.current
    Box(modifier = Modifier.fillMaxSize().padding(horizontal = metrics.horizontalGutter, vertical = 8.dp)) {
        // True geometric diagonal split background accent
        Canvas(modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(26.dp))) {
            val path = Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width * 0.62f, 0f)
                lineTo(size.width * 0.50f, size.height)
                lineTo(0f, size.height)
                close()
            }
            drawPath(path, Brush.linearGradient(listOf(Color(0xFFFFFFFF), Color(0xFFDDE7EF))))
            drawLine(Color(0x663B82F6), Offset(size.width * 0.62f, 0f), Offset(size.width * 0.50f, size.height), strokeWidth = 3f)
        }

        Row(
            modifier = Modifier.fillMaxSize().padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(modifier = Modifier.weight(0.56f).fillMaxHeight(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.width(126.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(timePair.first, color = palette.textPrimary, fontSize = metrics.diagonalClockFontSize, fontWeight = FontWeight.Bold, lineHeight = metrics.diagonalClockFontSize)
                    Text(timePair.second, color = palette.accent, fontSize = metrics.diagonalClockFontSize, fontWeight = FontWeight.Light, lineHeight = metrics.diagonalClockFontSize)
                    Spacer(Modifier.height(10.dp))
                    Text("${state.batteryPercent}% • ${state.estimatedRangeKm}km", color = palette.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                Image(
                    painter = painterResource(R.drawable.car_hero_eq7),
                    contentDescription = "Chery eQ7 Light",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.weight(1f).fillMaxHeight(0.88f).clickable { onToggleDropdown(ActiveDropdown.VEHICLE) }
                )
            }

            MapLibre3DCard(
                modifier = Modifier.weight(0.44f).fillMaxHeight(),
                state = state, palette = palette, strings = strings,
                onSelectCity = onSelectCity, onOpenAddCity = onOpenAddCity, onImportMbtiles = onImportMbtiles
            )
        }
    }
}

@Composable
private fun CinematicHorizonCockpit(
    state: CockpitState,
    palette: CockpitPalette,
    strings: AppStrings,
    timePair: Pair<String, String>,
    onToggleDropdown: (ActiveDropdown) -> Unit,
    onToggleMusicPlay: () -> Unit,
    onSelectCity: (String) -> Unit,
    onOpenAddCity: () -> Unit,
    onImportMbtiles: () -> Unit
) {
    val metrics = LocalCockpitMetrics.current
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = metrics.horizontalGutter, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("${timePair.first} : ${timePair.second}", color = palette.textPrimary, fontSize = metrics.horizonClockFontSize, fontWeight = FontWeight.Thin, letterSpacing = 6.sp)
            Column(horizontalAlignment = Alignment.End) {
                Text("CHERY eQ7 • CINEMATIC HORIZON", color = palette.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text("${state.estimatedRangeKm} km (${state.rangeStandard.label}) • ${state.driveMode.name}", color = palette.textPrimary, fontSize = 17.sp)
            }
        }
        Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(
                modifier = Modifier
                    .weight(0.58f).fillMaxHeight().clip(RoundedCornerShape(24.dp))
                    .background(Brush.verticalGradient(listOf(Color(0x55272D35), Color(0xAA847E77))))
                    .clickable { onToggleDropdown(ActiveDropdown.VEHICLE) },
                contentAlignment = Alignment.Center
            ) {
                Image(painter = painterResource(R.drawable.car_hero_eq7_horizon), contentDescription = "eQ7 Horizon", contentScale = ContentScale.Fit, modifier = Modifier.fillMaxWidth(0.94f))
            }
            MapLibre3DCard(
                modifier = Modifier.weight(0.42f).fillMaxHeight(),
                state = state, palette = palette, strings = strings,
                onSelectCity = onSelectCity, onOpenAddCity = onOpenAddCity, onImportMbtiles = onImportMbtiles
            )
        }
    }
}

@Composable
private fun ClassicGaugesCockpit(
    state: CockpitState,
    palette: CockpitPalette,
    strings: AppStrings,
    timePair: Pair<String, String>,
    onToggleDropdown: (ActiveDropdown) -> Unit,
    onSelectCity: (String) -> Unit,
    onOpenAddCity: () -> Unit,
    onImportMbtiles: () -> Unit
) {
    val metrics = LocalCockpitMetrics.current
    var leftWidget by remember { mutableStateOf(ClassicLeftWidget.CLOCK) }
    var gaugeStyle by remember { mutableStateOf(ClassicGaugeStyle.DIGITAL) }

    Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = metrics.horizontalGutter, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // v5.1.0 Luxury Left Gauge / Swiss Chronometer Clock / Charge / Power / Compass
        GlassCard(
            modifier = Modifier.weight(metrics.classicGaugeWeight + 0.03f).fillMaxHeight(),
            palette = palette,
            cornerRadius = 24.dp
        ) {
            ClassicLuxuryLeftDial(
                modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 8.dp),
                palette = palette,
                widget = leftWidget,
                batteryPercent = state.batteryPercent,
                estimatedRangeKm = state.estimatedRangeKm,
                speedKmh = state.speedKmh,
                driveMode = state.driveMode,
                isArabic = strings.isArabic,
                onSelectWidget = { leftWidget = it }
            )
        }

        // Center Column: Real MapLibre 3D + Photorealistic Metallic Grey Chery eQ7
        Column(modifier = Modifier.weight(metrics.classicCenterWeight - 0.06f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            MapLibre3DCard(
                modifier = Modifier.weight(0.54f).fillMaxWidth(),
                state = state, palette = palette, strings = strings,
                onSelectCity = onSelectCity, onOpenAddCity = onOpenAddCity, onImportMbtiles = onImportMbtiles
            )
            GlassCard(modifier = Modifier.weight(0.46f).fillMaxWidth().clickable { onToggleDropdown(ActiveDropdown.VEHICLE) }, palette = palette) {
                Image(painter = painterResource(R.drawable.car_hero_eq7_dark), contentDescription = "eQ7 Classic", contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize().padding(6.dp))
            }
        }

        // v5.1.0 60 FPS Luxury Speedometer with Comet Trail & Selectable DIGITAL / NUMERIC style
        GlassCard(
            modifier = Modifier.weight(metrics.classicGaugeWeight + 0.03f).fillMaxHeight(),
            palette = palette,
            cornerRadius = 24.dp
        ) {
            ClassicLuxurySpeedDial(
                modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 8.dp),
                palette = palette,
                speedKmh = state.speedKmh,
                gear = state.gear,
                driveMode = state.driveMode,
                gaugeStyle = gaugeStyle,
                isArabic = strings.isArabic,
                onToggleStyle = {
                    gaugeStyle = if (gaugeStyle == ClassicGaugeStyle.DIGITAL) ClassicGaugeStyle.NUMERIC else ClassicGaugeStyle.DIGITAL
                }
            )
        }
    }
}

@Composable
private fun GaugeDialCard(modifier: Modifier, palette: CockpitPalette, valueText: String, unitText: String, progress: Float, subLabel: String) {
    GlassCard(modifier = modifier, palette = palette, cornerRadius = 24.dp) {
        Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(188.dp)) {
                drawArc(palette.cardBorder, 135f, 270f, false, style = Stroke(width = 16f, cap = StrokeCap.Round))
                drawArc(palette.accent.copy(alpha = 0.28f), 135f, 270f * progress, false, style = Stroke(width = 24f, cap = StrokeCap.Round))
                drawArc(palette.accent, 135f, 270f * progress, false, style = Stroke(width = 14f, cap = StrokeCap.Round))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(subLabel, color = palette.textSecondary, fontSize = 12.sp)
                Text(valueText, color = palette.textPrimary, fontSize = 40.sp, fontWeight = FontWeight.Bold)
                Text(unitText, color = palette.accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun QuickCockpitTile(
    modifier: Modifier,
    palette: CockpitPalette,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val metrics = LocalCockpitMetrics.current
    GlassCard(modifier = modifier.height(metrics.quickTileHeight).clickable { onClick() }, palette = palette, cornerRadius = 16.dp) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, null, tint = palette.accent, modifier = Modifier.size(22.dp))
            Column {
                Text(title, color = palette.textSecondary, fontSize = 11.sp, maxLines = 1)
                Text(subtitle, color = palette.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }
    }
}
