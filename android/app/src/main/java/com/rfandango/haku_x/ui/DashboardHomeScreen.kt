package com.rfandango.haku_x.ui

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val XboxDeep = Color(0xFF075B12)
private val XboxGreen = Color(0xFF43E51C)
private val XboxNeon = Color(0xFF9DFF38)
private val XboxWhite = Color(0xFFF6F8F3)
private val PanelDark = Color(0xD92A352C)

/** The visual home dashboard. Existing library/settings/game launch screens remain separate. */
@Composable
fun DashboardHomeScreen(
  onPlayGame: () -> Unit,
  onMyGames: () -> Unit,
  onGameLibrary: () -> Unit,
  onFavorites: () -> Unit,
  onSettings: () -> Unit,
  onMedia: () -> Unit,
) {
  val context = LocalContext.current
  var now by remember { mutableStateOf(clockText()) }
  var battery by remember { mutableIntStateOf(readBattery(context)) }
  LaunchedEffect(Unit) {
    while (true) {
      now = clockText()
      battery = readBattery(context)
      delay(15_000)
    }
  }

  BoxWithConstraints(
    Modifier.fillMaxSize().background(XboxDeep).windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    val w = maxWidth
    val h = maxHeight
    val compact = w < 600.dp
    val side = w * 0.047f
    val headerY = h * 0.035f
    val headerHeight = h * 0.105f
    val navY = h * 0.165f
    val cardsY = h * 0.285f
    val cardsHeight = h * 0.355f
    val infoY = h * 0.685f
    val infoHeight = h * 0.19f

    XboxWaveBackground(Modifier.fillMaxSize())

    // Logo and app identity, following the reference's upper-left alignment.
    Row(
      Modifier.offset(x = side, y = headerY).height(headerHeight),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy((w * 0.014f).coerceAtLeast(8.dp)),
    ) {
      XboxOrb(Modifier.size((h * 0.075f).coerceIn(34.dp, 62.dp)))
      Text(
        "XBX16",
        color = XboxWhite,
        fontSize = (h.value * 0.052f).coerceIn(21f, 36f).sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = (-0.7).sp,
      )
    }

    // Profile area intentionally uses a local profile label; no fake Xbox Live score is shown.
    Row(
      Modifier.align(Alignment.TopEnd).offset(x = -(side), y = headerY + 2.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        Modifier.size((h * 0.09f).coerceIn(38.dp, 58.dp)).clip(RoundedCornerShape(9.dp))
          .background(Brush.linearGradient(listOf(Color(0xFF557A39), Color(0xFF17251B)))),
        contentAlignment = Alignment.Center,
      ) { Text("X", color = XboxWhite, fontSize = 25.sp, fontWeight = FontWeight.Black) }
      Column(verticalArrangement = Arrangement.Center) {
        Text("Local Player", color = XboxWhite, fontSize = (h.value * 0.027f).coerceIn(12f, 18f).sp, fontWeight = FontWeight.Bold)
        Text("XBX16", color = XboxWhite.copy(alpha = 0.88f), fontSize = (h.value * 0.022f).coerceIn(10f, 15f).sp)
      }
    }

    Row(
      Modifier.offset(x = side, y = navY),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy((w * 0.035f).coerceIn(14.dp, 38.dp)),
    ) {
      DashboardTab("Home", active = true, compact = compact, onClick = {})
      DashboardTab("Game Library", compact = compact, onClick = onGameLibrary)
      DashboardTab("Favorites", compact = compact, onClick = onFavorites)
      DashboardTab("Settings", compact = compact, onClick = onSettings)
      DashboardTab("Media", compact = compact, onClick = onMedia)
    }

    val gap = (w * 0.008f).coerceIn(4.dp, 10.dp)
    val mainW = (w - side * 2 - gap * 4) * 0.292f
    val smallW = ((w - side * 2 - gap * 4) - mainW) / 4f
    Row(
      Modifier.offset(x = side, y = cardsY).size(width = w - side * 2, height = cardsHeight),
      horizontalArrangement = Arrangement.spacedBy(gap),
    ) {
      DashboardCard(
        title = "Play Game",
        description = "Choose a game from your library",
        selected = true,
        width = mainW,
        onClick = onPlayGame,
        main = true,
      )
      DashboardCard("My Games", null, false, smallW, onMyGames, iconType = 1)
      DashboardCard("Game Library", null, false, smallW, onGameLibrary, iconType = 2)
      DashboardCard("Settings", null, false, smallW, onSettings, iconType = 3)
      DashboardCard("Media", null, false, smallW, onMedia, iconType = 4)
    }

    val infoGap = (w * 0.013f).coerceIn(6.dp, 14.dp)
    Row(
      Modifier.offset(x = side, y = infoY).size(width = w - side * 2, height = infoHeight),
      horizontalArrangement = Arrangement.spacedBy(infoGap),
    ) {
      InfoPanel(
        modifier = Modifier.weight(1f),
        title = "Recent Activity",
        subtitle = "Activity appears here when available.",
        icon = { Icon(Icons.Filled.AccessTime, null, tint = XboxWhite, modifier = Modifier.size(30.dp)) },
      )
      InfoPanel(
        modifier = Modifier.weight(1f),
        title = "Xbx16",
        subtitle = "Xbox emulator for Android",
        icon = { XboxOrb(Modifier.size(48.dp)) },
      )
      InfoPanel(
        modifier = Modifier.weight(1f),
        title = "System",
        subtitle = "Version ${com.rfandango.haku_x.BuildConfig.VERSION_NAME}",
        icon = { Icon(Icons.Filled.Info, null, tint = XboxWhite, modifier = Modifier.size(32.dp)) },
      )
    }

    Row(
      Modifier.align(Alignment.BottomStart).offset(x = side, y = -(h * 0.025f)),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      FooterKey("A", "Select", Color(0xFF39D719))
      FooterKey("B", "Back", Color(0xFFE52231))
    }
    Row(
      Modifier.align(Alignment.BottomEnd).offset(x = -side, y = -(h * 0.025f)),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(now, color = Color(0xFF111811), fontSize = 14.sp, fontWeight = FontWeight.Medium)
      BatteryGlyph(battery.coerceIn(0, 100))
    }
  }
}

@Composable
private fun DashboardTab(label: String, active: Boolean = false, compact: Boolean, onClick: () -> Unit) {
  Column(Modifier.clickable(onClick = onClick).padding(bottom = 3.dp), horizontalAlignment = Alignment.Start) {
    Text(label, color = XboxWhite, fontSize = if (compact) 12.sp else 18.sp,
      fontWeight = if (active) FontWeight.Bold else FontWeight.Normal, maxLines = 1)
    Spacer(Modifier.height(5.dp))
    Box(Modifier.height(3.dp).fillMaxWidth(if (active) 1f else 0f)
      .clip(CircleShape).background(XboxNeon))
  }
}

@Composable
private fun DashboardCard(
  title: String,
  description: String?,
  selected: Boolean,
  width: androidx.compose.ui.unit.Dp,
  onClick: () -> Unit,
  main: Boolean = false,
  iconType: Int = 0,
) {
  val shape = RoundedCornerShape(if (main) 12.dp else 8.dp)
  Column(
    Modifier.width(width).fillMaxSize().shadow(if (selected) 10.dp else 2.dp, shape)
      .clip(shape)
      .background(if (selected) Brush.linearGradient(listOf(Color(0xB923B52E), Color(0xE8094315), Color(0xD8003510))) else Brush.linearGradient(listOf(Color(0xB7AEB9A6), Color(0xDD354338))))
      .then(if (selected) Modifier.border(2.5.dp, XboxNeon, shape) else Modifier.border(1.dp, Color(0x99FFFFFF), shape))
      .clickable(onClick = onClick)
      .padding(horizontal = if (main) 16.dp else 7.dp, vertical = 10.dp),
    horizontalAlignment = if (main) Alignment.Start else Alignment.CenterHorizontally,
  ) {
    if (main) {
      Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { DiscIcon(Modifier.size(72.dp)) }
      Text(title, color = XboxWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
      Text(description.orEmpty(), color = XboxWhite, fontSize = 12.sp, lineHeight = 15.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
      Spacer(Modifier.height(4.dp))
    } else {
      Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
        when (iconType) {
          1 -> Icon(Icons.Filled.Star, null, tint = XboxWhite, modifier = Modifier.size(40.dp))
          2 -> GridGlyph()
          3 -> Icon(Icons.Filled.Settings, null, tint = XboxWhite, modifier = Modifier.size(43.dp))
          else -> Icon(Icons.Filled.PlayArrow, null, tint = XboxWhite, modifier = Modifier.size(48.dp))
        }
      }
      Text(title, color = XboxWhite, fontSize = 13.sp, fontWeight = FontWeight.Medium,
        maxLines = 2, textAlign = androidx.compose.ui.text.style.TextAlign.Center, overflow = TextOverflow.Ellipsis)
      Spacer(Modifier.height(18.dp))
    }
  }
}

@Composable
private fun GridGlyph() {
  Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
    repeat(2) {
      Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        repeat(2) { Box(Modifier.size(15.dp).clip(RoundedCornerShape(3.dp)).background(XboxWhite)) }
      }
    }
  }
}

@Composable
private fun DiscIcon(modifier: Modifier = Modifier) {
  Canvas(modifier) {
    drawCircle(XboxWhite)
    drawCircle(Color(0xFF33623B), radius = size.minDimension * 0.20f, style = Stroke(width = size.minDimension * 0.06f))
    drawCircle(Color(0xFF33623B), radius = size.minDimension * 0.075f)
  }
}

@Composable
private fun XboxOrb(modifier: Modifier = Modifier) {
  Canvas(modifier) {
    drawCircle(Brush.linearGradient(listOf(Color.White, Color(0xFFB7C2B4), Color(0xFF667064))))
    val p1 = Path().apply {
      moveTo(size.width * 0.18f, size.height * 0.12f)
      cubicTo(size.width * 0.35f, size.height * 0.08f, size.width * 0.45f, size.height * 0.35f, size.width * 0.50f, size.height * 0.48f)
      cubicTo(size.width * 0.59f, size.height * 0.28f, size.width * 0.75f, size.height * 0.10f, size.width * 0.86f, size.height * 0.16f)
      cubicTo(size.width * 0.72f, size.height * 0.39f, size.width * 0.63f, size.height * 0.61f, size.width * 0.53f, size.height * 0.86f)
      cubicTo(size.width * 0.42f, size.height * 0.60f, size.width * 0.29f, size.height * 0.32f, size.width * 0.18f, size.height * 0.12f)
      close()
    }
    drawPath(p1, Brush.linearGradient(listOf(Color(0xFF67E52A), Color(0xFF0C7D1A), Color(0xFF35C622))))
    val p2 = Path().apply {
      moveTo(size.width * 0.12f, size.height * 0.29f)
      cubicTo(size.width * 0.30f, size.height * 0.36f, size.width * 0.39f, size.height * 0.48f, size.width * 0.49f, size.height * 0.63f)
      cubicTo(size.width * 0.61f, size.height * 0.47f, size.width * 0.72f, size.height * 0.37f, size.width * 0.89f, size.height * 0.29f)
      cubicTo(size.width * 0.76f, size.height * 0.55f, size.width * 0.63f, size.height * 0.73f, size.width * 0.50f, size.height * 0.91f)
      cubicTo(size.width * 0.34f, size.height * 0.70f, size.width * 0.22f, size.height * 0.49f, size.width * 0.12f, size.height * 0.29f)
      close()
    }
    drawPath(p2, Color(0xFF178B20))
  }
}

@Composable
private fun InfoPanel(modifier: Modifier, title: String, subtitle: String, icon: @Composable () -> Unit) {
  Row(
    modifier.clip(RoundedCornerShape(7.dp)).background(PanelDark).padding(horizontal = 10.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) { icon() }
    Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
      Text(title, color = XboxWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
      Spacer(Modifier.height(4.dp))
      Text(subtitle, color = XboxWhite.copy(alpha = 0.92f), fontSize = 10.sp, lineHeight = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
  }
}

@Composable
private fun FooterKey(key: String, label: String, color: Color) {
  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
    Box(Modifier.size(21.dp).clip(CircleShape).background(color), contentAlignment = Alignment.Center) {
      Text(key, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Black)
    }
    Text(label, color = XboxWhite, fontSize = 13.sp)
  }
}

@Composable
private fun BatteryGlyph(level: Int) {
  Canvas(Modifier.size(width = 27.dp, height = 15.dp)) {
    val body = Size(size.width * 0.84f, size.height * 0.78f)
    drawRoundRect(Color(0xFF111811), topLeft = Offset(0f, size.height * 0.11f), size = body, cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx()), style = Stroke(width = 1.7.dp.toPx()))
    drawRect(Color(0xFF111811), topLeft = Offset(size.width * 0.86f, size.height * 0.32f), size = Size(size.width * 0.11f, size.height * 0.36f))
    if (level > 0) drawRect(Color(0xFF111811), topLeft = Offset(size.width * 0.09f, size.height * 0.24f), size = Size(size.width * 0.68f * level / 100f, size.height * 0.52f))
  }
}

@Composable
private fun XboxWaveBackground(modifier: Modifier = Modifier) {
  Canvas(modifier) {
    drawRect(Brush.linearGradient(listOf(Color(0xFF04510D), Color(0xFF1BC20D), Color(0xFFB7E9A2), Color(0xFFE8EBE6)), start = Offset.Zero, end = Offset(size.width, size.height)))
    val upper = Path().apply {
      moveTo(0f, size.height * 0.02f)
      cubicTo(size.width * 0.22f, size.height * 0.10f, size.width * 0.35f, size.height * 0.43f, size.width * 0.63f, size.height * 0.16f)
      cubicTo(size.width * 0.79f, size.height * 0.02f, size.width * 0.88f, size.height * 0.02f, size.width, size.height * 0.14f)
      lineTo(size.width, size.height * 0.49f)
      cubicTo(size.width * 0.72f, size.height * 0.40f, size.width * 0.48f, size.height * 0.46f, size.width * 0.25f, size.height * 0.33f)
      cubicTo(size.width * 0.13f, size.height * 0.27f, size.width * 0.04f, size.height * 0.31f, 0f, size.height * 0.36f)
      close()
    }
    drawPath(upper, Brush.linearGradient(listOf(Color(0xFF063E0B), Color(0xFF35DE13), Color(0xFFB9F99D), Color(0xFF178B0A))))
    val lightWave = Path().apply {
      moveTo(0f, size.height * 0.43f)
      cubicTo(size.width * 0.24f, size.height * 0.32f, size.width * 0.44f, size.height * 0.40f, size.width * 0.69f, size.height * 0.18f)
      cubicTo(size.width * 0.82f, size.height * 0.07f, size.width * 0.91f, size.height * 0.01f, size.width, 0f)
      lineTo(size.width, size.height * 0.18f)
      cubicTo(size.width * 0.77f, size.height * 0.31f, size.width * 0.57f, size.height * 0.46f, size.width * 0.33f, size.height * 0.50f)
      cubicTo(size.width * 0.20f, size.height * 0.52f, size.width * 0.08f, size.height * 0.56f, 0f, size.height * 0.61f)
      close()
    }
    drawPath(lightWave, Brush.linearGradient(listOf(Color(0xFFBDF9A4), Color(0xFFF8FFF0), Color(0xFF67D83C), Color(0xFFB1EE8F))))
    val bottom = Path().apply {
      moveTo(0f, size.height * 0.86f)
      cubicTo(size.width * 0.17f, size.height * 0.78f, size.width * 0.32f, size.height * 0.97f, size.width * 0.50f, size.height * 0.90f)
      cubicTo(size.width * 0.72f, size.height * 0.82f, size.width * 0.88f, size.height * 0.92f, size.width, size.height * 0.83f)
      lineTo(size.width, size.height)
      lineTo(0f, size.height)
      close()
    }
    drawPath(bottom, Brush.linearGradient(listOf(Color(0xFF0A760D), Color(0xFF5DE52C), Color(0xFF09610D))))
    drawPath(Path().apply {
      moveTo(0f, size.height * 0.90f)
      cubicTo(size.width * 0.20f, size.height * 0.78f, size.width * 0.35f, size.height * 0.94f, size.width * 0.55f, size.height * 0.91f)
      cubicTo(size.width * 0.75f, size.height * 0.88f, size.width * 0.90f, size.height * 0.86f, size.width, size.height * 0.72f)
      lineTo(size.width, size.height * 0.83f)
      cubicTo(size.width * 0.83f, size.height * 0.98f, size.width * 0.61f, size.height * 0.99f, size.width * 0.44f, size.height * 0.96f)
      cubicTo(size.width * 0.24f, size.height * 0.92f, size.width * 0.12f, size.height * 0.94f, 0f, size.height)
      close()
    }, Color(0xFFE7EEE2))
  }
}

private fun clockText(): String = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())

private fun readBattery(context: Context): Int {
  return runCatching {
    val manager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
    val value = manager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
    if (value in 0..100) value else {
      @Suppress("DEPRECATION")
      val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
      val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
      val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
      if (level >= 0 && scale > 0) level * 100 / scale else 0
    }
  }.getOrDefault(0)
}
