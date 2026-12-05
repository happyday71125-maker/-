package app.prolauncher.ai

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.em

object ProIcons {
 private fun strokeVec(name: String, vararg paths: String, sw: Float = 2f): ImageVector {
  val b = ImageVector.Builder(name = name, defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
  val st = SolidColor(Color.White)
  for (p in paths) {
   b.addPath(
    pathData = PathParser().parsePathString(p).toNodes(),
    fill = null,
    stroke = st,
    strokeLineWidth = sw,
    strokeLineCap = StrokeCap.Round,
    strokeLineJoin = StrokeJoin.Round
   )
  }
  return b.build()
 }

 private fun fillVec(name: String, vararg paths: String): ImageVector {
  val b = ImageVector.Builder(name = name, defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
  val fl = SolidColor(Color.White)
  for (p in paths) {
   b.addPath(pathData = PathParser().parsePathString(p).toNodes(), fill = fl)
  }
  return b.build()
 }

 val Home by lazy { strokeVec("Home", "M3 10.5L12 3l9 7.5V20a1 1 0 0 1-1 1h-5v-6H9v6H4a1 1 0 0 1-1-1v-9.5z") }
 val Apps by lazy { strokeVec("Apps", "M4 4h6v6H4z", "M14 4h6v6h-6z", "M4 14h6v6H4z", "M14 14h6v6h-6z") }
 val Edit by lazy { strokeVec("Edit", "M12 20h9", "M16.5 3.5a2.12 2.12 0 0 1 3 3L7 19l-4 1 1-4L16.5 3.5z") }
 val Book by lazy { strokeVec("Book", "M2 4h6a4 4 0 0 1 4 4v13a3 3 0 0 0-3-3H2z", "M22 4h-6a4 4 0 0 0-4 4v13a3 3 0 0 1 3-3h7z") }
 val Note by lazy { strokeVec("Note", "M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z", "M14 2v6h6", "M8 13h8", "M8 17h5") }
 val Sparkle by lazy { strokeVec("Sparkle", "M12 3l2.2 5.8L20 11l-5.8 2.2L12 19l-2.2-5.8L4 11l5.8-2.2L12 3z", "M19 3v4", "M17 5h4") }
 val Globe by lazy { strokeVec("Globe", "M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20z", "M2 12h20", "M12 2a15.3 15.3 0 0 1 4 10 15.3 15.3 0 0 1-4 10 15.3 15.3 0 0 1-4-10 15.3 15.3 0 0 1 4-10z") }
 val Mic by lazy { strokeVec("Mic", "M12 2a3 3 0 0 0-3 3v6a3 3 0 0 0 6 0V5a3 3 0 0 0-3-3z", "M19 10v1a7 7 0 0 1-14 0v-1", "M12 18v4", "M8 22h8") }
 val RecDot by lazy { fillVec("RecDot", "M12 4a8 8 0 1 0 0 16 8 8 0 0 0 0-16z") }
 val Speaker by lazy { strokeVec("Speaker", "M11 5L6 9H2v6h4l5 4V5z", "M15.5 8.5a5 5 0 0 1 0 7", "M19 5a10 10 0 0 1 0 14") }
 val VolumeMute by lazy { strokeVec("VolumeMute", "M11 5L6 9H2v6h4l5 4V5z", "M22 9l-6 6", "M16 9l6 6") }
 val Bell by lazy { strokeVec("Bell", "M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9", "M13.73 21a2 2 0 0 1-3.46 0") }
 val BellOff by lazy { strokeVec("BellOff", "M13.73 21a2 2 0 0 1-3.46 0", "M18.63 13A17.9 17.9 0 0 1 18 8", "M6.26 6.26A5.86 5.86 0 0 0 6 8c0 7-3 9-3 9h14", "M18 8a6 6 0 0 0-9.33-5", "M2 2l20 20") }
 val Vibrate by lazy { strokeVec("Vibrate", "M8 4h8a1 1 0 0 1 1 1v14a1 1 0 0 1-1 1H8a1 1 0 0 1-1-1V5a1 1 0 0 1 1-1z", "M3 8v8", "M21 8v8") }
 val Play by lazy { fillVec("Play", "M6 4l14 8-14 8V4z") }
 val Pause by lazy { fillVec("Pause", "M6 4h4v16H6z", "M14 4h4v16h-4z") }
 val Stop by lazy { fillVec("Stop", "M6 6h12v12H6z") }
 val FastForward by lazy { strokeVec("FastForward", "M13 19l9-7-9-7v14z", "M2 19l9-7-9-7v14z") }
 val Refresh by lazy { strokeVec("Refresh", "M21 4v6h-6", "M20.49 15a9 9 0 1 1-2.12-9.36L21 10") }
 val Undo by lazy { strokeVec("Undo", "M9 14L4 9l5-5", "M4 9h10.5a5.5 5.5 0 0 1 5.5 5.5v0a5.5 5.5 0 0 1-5.5 5.5H11") }
 val ChevronUp by lazy { strokeVec("ChevronUp", "M18 15l-6-6-6 6", sw = 2.4f) }
 val ChevronDown by lazy { strokeVec("ChevronDown", "M6 9l6 6 6-6", sw = 2.4f) }
 val ChevronLeft by lazy { strokeVec("ChevronLeft", "M15 18l-6-6 6-6", sw = 2.4f) }
 val ChevronRight by lazy { strokeVec("ChevronRight", "M9 18l6-6-6-6", sw = 2.4f) }
 val CheckCircle by lazy { strokeVec("CheckCircle", "M22 11.08V12a10 10 0 1 1-5.93-9.14", "M22 4L12 14.01l-3-3") }
 val CheckSquare by lazy { strokeVec("CheckSquare", "M9 11l3 3L22 4", "M21 12v7a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11") }
 val Square by lazy { strokeVec("Square", "M5 3h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2z") }
 val Warning by lazy { strokeVec("Warning", "M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z", "M12 9v4", "M12 17h.01") }
 val Close by lazy { strokeVec("Close", "M18 6L6 18", "M6 6l12 12", sw = 2.3f) }
 val Plus by lazy { strokeVec("Plus", "M12 5v14", "M5 12h14", sw = 2.3f) }
 val Minus by lazy { strokeVec("Minus", "M5 12h14", sw = 2.3f) }
 val Bolt by lazy { strokeVec("Bolt", "M13 2L3 14h9l-1 8 10-12h-9l1-8z") }
 val Clock by lazy { strokeVec("Clock", "M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20z", "M12 6v6l4 2") }
 val Search by lazy { strokeVec("Search", "M11 3a8 8 0 1 0 0 16 8 8 0 0 0 0-16z", "M21 21l-4.35-4.35") }
 val Settings by lazy { strokeVec("Settings", "M12 9a3 3 0 1 0 0 6 3 3 0 0 0 0-6z", "M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 1 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 1 1-4 0v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 1 1-2.83-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 1 1 0-4h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 1 1 2.83-2.83l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 1 1 4 0v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 1 1 2.83 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9c.26.6.77 1.02 1.51 1H21a2 2 0 1 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1z") }
 val Sliders by lazy { strokeVec("Sliders", "M4 21v-7", "M4 10V3", "M12 21v-9", "M12 8V3", "M20 21v-5", "M20 12V3", "M1 14h6", "M9 8h6", "M17 16h6") }
 val Folder by lazy { strokeVec("Folder", "M22 19a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h5l2 3h9a2 2 0 0 1 2 2z") }
 val Save by lazy { strokeVec("Save", "M19 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11l5 5v11a2 2 0 0 1-2 2z", "M17 21v-8H7v8", "M7 3v5h8") }
 val Upload by lazy { strokeVec("Upload", "M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4", "M17 8l-5-5-5 5", "M12 3v12") }
 val Download by lazy { strokeVec("Download", "M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4", "M7 10l5 5 5-5", "M12 15V3") }
 val Trash by lazy { strokeVec("Trash", "M3 6h18", "M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2", "M10 11v6", "M14 11v6") }
 val Pin by lazy { strokeVec("Pin", "M12 17v5", "M9 3h6l1 7 3 3v2H5v-2l3-3 1-7z") }
 val Bookmark by lazy { strokeVec("Bookmark", "M19 21l-7-5-7 5V5a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2z") }
 val Star by lazy { fillVec("Star", "M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z") }
 val StarOutline by lazy { strokeVec("StarOutline", "M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z") }
 val Shield by lazy { strokeVec("Shield", "M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z") }
 val Wrench by lazy { strokeVec("Wrench", "M14.7 6.3a1 1 0 0 0 0 1.4l1.6 1.6a1 1 0 0 0 1.4 0l3.77-3.77a6 6 0 0 1-7.94 7.94l-6.91 6.91a2.12 2.12 0 0 1-3-3l6.91-6.91a6 6 0 0 1 7.94-7.94l-3.76 3.76z") }
 val Split by lazy { strokeVec("Split", "M3 4h18v16H3z", "M12 4v16") }
 val Drag by lazy { strokeVec("Drag", "M5 9l-3 3 3 3", "M9 5l3-3 3 3", "M15 19l-3 3-3-3", "M19 9l3 3-3 3", "M2 12h20", "M12 2v20") }
 val Help by lazy { strokeVec("Help", "M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20z", "M9.09 9a3 3 0 0 1 5.83 1c0 2-3 3-3 3", "M12 17h.01") }
 val Moon by lazy { strokeVec("Moon", "M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z") }
 val Sun by lazy { strokeVec("Sun", "M12 7a5 5 0 1 0 0 10 5 5 0 0 0 0-10z", "M12 1v2", "M12 21v2", "M4.22 4.22l1.42 1.42", "M18.36 18.36l1.42 1.42", "M1 12h2", "M21 12h2", "M4.22 19.78l1.42-1.42", "M18.36 5.64l1.42-1.42") }
 val Tag by lazy { strokeVec("Tag", "M20.59 13.41l-7.17 7.17a2 2 0 0 1-2.83 0L2 12V2h10l8.59 8.59a2 2 0 0 1 0 2.82z", "M7 7h.01") }
 val Link by lazy { strokeVec("Link", "M10 13a5 5 0 0 0 7.54.54l3-3a5 5 0 0 0-7.07-7.07l-1.72 1.71", "M14 11a5 5 0 0 0-7.54-.54l-3 3a5 5 0 0 0 7.07 7.07l1.71-1.71") }
 val Accessibility by lazy { strokeVec("Accessibility", "M12 4a2 2 0 1 0 0 4 2 2 0 0 0 0-4z", "M5 9h14", "M12 9v5", "M9 20l3-6 3 6") }
 val Battery by lazy { strokeVec("Battery", "M2 7h16a2 2 0 0 1 2 2v6a2 2 0 0 1-2 2H2V7z", "M22 11v2") }
 val Calculator by lazy { strokeVec("Calculator", "M4 2h16a2 2 0 0 1 2 2v16a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2z", "M8 6h8", "M8 12h2", "M14 12h2", "M8 16h2", "M14 16h2") }
 val Chart by lazy { strokeVec("Chart", "M18 20V10", "M12 20V4", "M6 20v-6") }
 val Game by lazy { strokeVec("Game", "M6 12h4", "M8 10v4", "M15 13h.01", "M18 11h.01", "M4 8h16a2 2 0 0 1 2 2v5a3 3 0 0 1-3 3h-2l-2-2H9l-2 2H5a3 3 0 0 1-3-3v-5a2 2 0 0 1 2-2z") }
 val Coin by lazy { strokeVec("Coin", "M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20z", "M12 6v12", "M15 9.5a3 2.5 0 0 0-6 0c0 2.5 6 2 6 5a3 2.5 0 0 1-6 0") }
 val Music by lazy { strokeVec("Music", "M9 18V5l12-2v13", "M6 15a3 3 0 1 0 0 6 3 3 0 0 0 0-6z", "M18 13a3 3 0 1 0 0 6 3 3 0 0 0 0-6z") }
 val Cpu by lazy { strokeVec("Cpu", "M6 6h12v12H6z", "M9 1v3", "M15 1v3", "M9 20v3", "M15 20v3", "M20 9h3", "M20 15h3", "M1 9h3", "M1 15h3") }

 fun ofKey(key: String): ImageVector = when (key) {
  "home" -> Home; "apps" -> Apps; "writer", "edit" -> Edit; "book" -> Book; "note", "calendar" -> Note
  "ai", "sparkle" -> Sparkle; "globe" -> Globe; "mic" -> Mic; "rec", "green" -> RecDot; "speaker" -> Speaker
  "mute" -> VolumeMute; "bell" -> Bell; "bell_off" -> BellOff; "vibrate" -> Vibrate; "play" -> Play
  "pause" -> Pause; "stop" -> Stop; "ff" -> FastForward; "refresh" -> Refresh; "undo" -> Undo
  "up" -> ChevronUp; "down" -> ChevronDown; "left" -> ChevronLeft; "right" -> ChevronRight
  "check" -> CheckCircle; "chk_on" -> CheckSquare; "chk_off" -> Square; "warn" -> Warning
  "close" -> Close; "plus" -> Plus; "minus" -> Minus; "bolt" -> Bolt; "clock", "timer" -> Clock
  "search" -> Search; "settings" -> Settings; "sliders" -> Sliders; "folder" -> Folder; "save" -> Save
  "upload" -> Upload; "download" -> Download; "trash" -> Trash; "pin" -> Pin; "bookmark" -> Bookmark
  "star" -> Star; "star_off" -> StarOutline; "shield" -> Shield; "wrench" -> Wrench; "split" -> Split
  "drag" -> Drag; "help" -> Help; "moon" -> Moon; "sun" -> Sun; "tag" -> Tag; "link" -> Link
  "access" -> Accessibility; "battery" -> Battery; "calc" -> Calculator; "chart" -> Chart
  "game", "fitness" -> Game; "coin" -> Coin; "music", "coffee" -> Music; "cpu" -> Cpu
  else -> Sparkle
 }

 fun tintOverrideFor(key: String): Color? = when (key) {
  "rec" -> Color(0xFFEF4444); "green" -> Color(0xFF10B981); else -> null
 }

 fun mapCodePoint(cp: Int): String? = when (cp) {
  0x1F3E0 -> "home"; 0x2630, 0x1F4F1 -> "apps"; 0x270D, 0x270F, 0x2712, 0x1F58D -> "writer"
  0x1F4D6, 0x1F4DA, 0x1F4D5, 0x1F4DC -> "book"; 0x1F4DD, 0x1F4C4, 0x1F4D1, 0x1F4CB, 0x1F4C5 -> "note"
  0x1F999, 0x1F916, 0x1F9E0, 0x2728, 0x1FA84 -> "ai"; 0x1F310, 0x1F4BB -> "globe"
  0x1F399, 0x1F5E3, 0x1F442 -> "mic"; 0x1F534 -> "rec"; 0x1F7E2 -> "green"
  0x1F50A, 0x1F508, 0x1F509 -> "speaker"; 0x1F507 -> "mute"; 0x1F514 -> "bell"; 0x1F515 -> "bell_off"
  0x1F4F3 -> "vibrate"; 0x25B6 -> "play"; 0x23F8 -> "pause"; 0x23F9 -> "stop"; 0x23E9 -> "ff"
  0x1F504, 0x267B, 0x21BA -> "refresh"; 0x21A9 -> "undo"; 0x1F53C, 0x23EB, 0x2B06 -> "up"
  0x1F53D, 0x23EC, 0x2B07, 0x25BC -> "down"; 0x25C0, 0x2B05 -> "left"; 0x2705, 0x2713 -> "check"
  0x2611 -> "chk_on"; 0x2610 -> "chk_off"; 0x26A0, 0x1F6A8 -> "warn"; 0x2715, 0x274C -> "close"
  0x2795, 0x1F195 -> "plus"; 0x2796 -> "minus"; 0x26A1, 0x1F525, 0x1F680, 0x1FAB6 -> "bolt"
  0x23F1, 0x23F0, 0x1F552, 0x23F3, 0x23F2 -> "clock"; 0x1F50E, 0x1F50D -> "search"; 0x2699 -> "settings"
  0x1F39B, 0x1F39A, 0x1F4CF, 0x1F4D0, 0x2696 -> "sliders"; 0x1F4C1, 0x1F4C2, 0x1F5C2, 0x1F4E6, 0x1F4ED -> "folder"
  0x1F4BE -> "save"; 0x1F4E4 -> "upload"; 0x1F4E5 -> "download"; 0x1F5D1, 0x1F9F9 -> "trash"
  0x1F4CC, 0x1F4CD -> "pin"; 0x1F516 -> "bookmark"; 0x2605, 0x2B50, 0x1F451, 0x1F48E -> "star"
  0x2606 -> "star_off"; 0x1F6E1, 0x1F512 -> "shield"; 0x1F527, 0x1F6E0, 0x1FA7A, 0x2702 -> "wrench"
  0x25EB, 0x1FA9F, 0x1F5D5 -> "split"; 0x2725 -> "drag"; 0x2753, 0x1F4A1, 0x1F4AD, 0x1F4AC -> "help"
  0x1F319, 0x1F311, 0x1F30C -> "moon"; 0x2600, 0x1F324, 0x2601, 0x1F30A, 0x1F33F, 0x1F332, 0x1F3A8, 0x1FAE7 -> "sun"
  0x1F3F7, 0x1F524 -> "tag"; 0x1F517, 0x1F4F6 -> "link"; 0x267F, 0x270B, 0x1F446, 0x1F441 -> "access"
  0x1F50B, 0x1F526 -> "battery"; 0x1F9EE -> "calc"; 0x1F4CA, 0x1F3AF -> "chart"
  0x1F3AE, 0x1F3CB -> "game"; 0x1F4B0, 0x1FA99 -> "coin"; 0x1F3B5, 0x2615, 0x1F373 -> "music"
  else -> if (cp in 0x1F300..0x1FAFF) "sparkle" else null
 }

 val knownTokenKeys = setOf(
  "home", "apps", "writer", "edit", "book", "note", "calendar", "ai", "sparkle", "globe",
  "mic", "rec", "green", "speaker", "mute", "bell", "bell_off", "vibrate", "play", "pause",
  "stop", "ff", "refresh", "undo", "up", "down", "left", "right", "check", "chk_on", "chk_off",
  "warn", "close", "plus", "minus", "bolt", "clock", "timer", "search", "settings", "sliders",
  "folder", "save", "upload", "download", "trash", "pin", "bookmark", "star", "star_off",
  "shield", "wrench", "split", "drag", "help", "moon", "sun", "tag", "link", "access",
  "battery", "calc", "chart", "game", "fitness", "coin", "music", "coffee", "cpu"
 )
}

fun mayNeedVectorInline(s: String): Boolean {
 var i = 0; val n = s.length
 while (i < n) {
  val c = s[i]; val code = c.code
  if (c == ':' && i + 3 < n) return true
  if (code in 0xD800..0xDBFF) return true
  if (code in 0x2190..0x2BFF && ProIcons.mapCodePoint(code) != null) return true
  i++
 }
 return false
}

private fun matchTokenAt(s: String, idx: Int): Pair<String, Int>? {
 if (s[idx] != ':') return null
 val end = s.indexOf(':', idx + 1)
 if (end <= idx + 1 || end - idx > 12) return null
 val key = s.substring(idx + 1, end)
 return if (key in ProIcons.knownTokenKeys) key to (end + 1) else null
}

fun extractLeadingVectorIcon(s: String): Triple<ImageVector?, Color?, String> {
 val t = s.trimStart()
 if (t.isEmpty()) return Triple(null, null, s)
 val tok = matchTokenAt(t, 0)
 if (tok != null) {
  val k = tok.first
  return Triple(ProIcons.ofKey(k), ProIcons.tintOverrideFor(k), t.substring(tok.second).trimStart())
 }
 val cp = Character.codePointAt(t, 0)
 val k = ProIcons.mapCodePoint(cp) ?: return Triple(null, null, s)
 var nx = Character.charCount(cp)
 while (nx < t.length && (t[nx].code == 0xFE0F || t[nx].code == 0xFE0E || t[nx].code == 0x200D)) {
  if (t[nx].code == 0x200D && nx + 1 < t.length) nx += 1 + Character.charCount(Character.codePointAt(t, nx + 1)) else nx += 1
 }
 return Triple(ProIcons.ofKey(k), ProIcons.tintOverrideFor(k), t.substring(nx).trimStart())
}

fun buildVectorAnnotatedText(raw: String): Pair<AnnotatedString, Set<String>> {
 val used = LinkedHashSet<String>(4)
 val ann = buildAnnotatedString {
  var i = 0; val n = raw.length
  while (i < n) {
   val tok = matchTokenAt(raw, i)
   if (tok != null) { used.add(tok.first); appendInlineContent("vi_${tok.first}", "·"); i = tok.second; continue }
   val cp = Character.codePointAt(raw, i)
   val k = ProIcons.mapCodePoint(cp)
   if (k != null) {
    used.add(k); appendInlineContent("vi_$k", "·"); i += Character.charCount(cp)
    while (i < n && (raw[i].code == 0xFE0F || raw[i].code == 0xFE0E)) i++
    continue
   }
   if (cp == 0xFE0F || cp == 0xFE0E) { i += 1; continue }
   if (cp < 0x10000) append(cp.toChar()) else { append(Character.highSurrogate(cp)); append(Character.lowSurrogate(cp)) }
   i += Character.charCount(cp)
  }
 }
 return ann to used
}

val UNIFIED_ICON_DP = 14.dp
val UNIFIED_ICON_SP = 14.sp

@Composable
fun VIcon(icon: ImageVector, tint: Color = CW, size: Dp = UNIFIED_ICON_DP, modifier: Modifier = Modifier) {
 val unified = if (size > 0.dp) UNIFIED_ICON_DP else UNIFIED_ICON_DP
 androidx.compose.material3.Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = modifier.size(unified))
}

@Composable
fun Text(
 text: String, modifier: Modifier = Modifier, color: Color = Color.Unspecified, fontSize: TextUnit = TextUnit.Unspecified,
 fontStyle: FontStyle? = null, fontWeight: FontWeight? = null, fontFamily: FontFamily? = null, letterSpacing: TextUnit = TextUnit.Unspecified,
 textDecoration: TextDecoration? = null, textAlign: TextAlign? = null, lineHeight: TextUnit = TextUnit.Unspecified,
 overflow: TextOverflow = TextOverflow.Clip, softWrap: Boolean = true, maxLines: Int = Int.MAX_VALUE, minLines: Int = 1,
 onTextLayout: ((TextLayoutResult) -> Unit)? = null, style: TextStyle = LocalTextStyle.current
) {
 if (!mayNeedVectorInline(text)) {
  androidx.compose.material3.Text(text = text, modifier = modifier, color = color, fontSize = fontSize, fontStyle = fontStyle, fontWeight = fontWeight, fontFamily = fontFamily, letterSpacing = letterSpacing, textDecoration = textDecoration, textAlign = textAlign, lineHeight = lineHeight, overflow = overflow, softWrap = softWrap, maxLines = maxLines, minLines = minLines, onTextLayout = onTextLayout, style = style)
  return
 }
 val (ann, keys) = remember(text) { buildVectorAnnotatedText(text) }
 if (keys.isEmpty()) {
  androidx.compose.material3.Text(text = text, modifier = modifier, color = color, fontSize = fontSize, fontStyle = fontStyle, fontWeight = fontWeight, fontFamily = fontFamily, letterSpacing = letterSpacing, textDecoration = textDecoration, textAlign = textAlign, lineHeight = lineHeight, overflow = overflow, softWrap = softWrap, maxLines = maxLines, minLines = minLines, onTextLayout = onTextLayout, style = style)
  return
 }
 val baseTint = if (color != Color.Unspecified) color else if (style.color != Color.Unspecified) style.color else LocalContentColor.current
 val inlineMap = remember(keys, baseTint) {
  keys.associate { k ->
   "vi_$k" to InlineTextContent(Placeholder(UNIFIED_ICON_SP, UNIFIED_ICON_SP, PlaceholderVerticalAlign.Center)) {
    androidx.compose.material3.Icon(imageVector = ProIcons.ofKey(k), contentDescription = null, tint = ProIcons.tintOverrideFor(k) ?: baseTint, modifier = Modifier.fillMaxSize().padding(0.6.dp))
   }
  }
 }
 androidx.compose.material3.Text(text = ann, modifier = modifier, color = color, fontSize = fontSize, fontStyle = fontStyle, fontWeight = fontWeight, fontFamily = fontFamily, letterSpacing = letterSpacing, textDecoration = textDecoration, textAlign = textAlign, lineHeight = lineHeight, overflow = overflow, softWrap = softWrap, maxLines = maxLines, minLines = minLines, inlineContent = inlineMap, onTextLayout = onTextLayout ?: {}, style = style)
}

@Composable
fun Text(
 text: AnnotatedString, modifier: Modifier = Modifier, color: Color = Color.Unspecified, fontSize: TextUnit = TextUnit.Unspecified,
 fontStyle: FontStyle? = null, fontWeight: FontWeight? = null, fontFamily: FontFamily? = null, letterSpacing: TextUnit = TextUnit.Unspecified,
 textDecoration: TextDecoration? = null, textAlign: TextAlign? = null, lineHeight: TextUnit = TextUnit.Unspecified,
 overflow: TextOverflow = TextOverflow.Clip, softWrap: Boolean = true, maxLines: Int = Int.MAX_VALUE, minLines: Int = 1,
 inlineContent: Map<String, InlineTextContent> = emptyMap(), onTextLayout: (TextLayoutResult) -> Unit = {}, style: TextStyle = LocalTextStyle.current
) {
 androidx.compose.material3.Text(text = text, modifier = modifier, color = color, fontSize = fontSize, fontStyle = fontStyle, fontWeight = fontWeight, fontFamily = fontFamily, letterSpacing = letterSpacing, textDecoration = textDecoration, textAlign = textAlign, lineHeight = lineHeight, overflow = overflow, softWrap = softWrap, maxLines = maxLines, minLines = minLines, inlineContent = inlineContent, onTextLayout = onTextLayout, style = style)
}
