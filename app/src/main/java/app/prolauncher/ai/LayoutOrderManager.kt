package app.prolauncher.ai

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object LayoutOrderManager {
 private const val PREFS = "pl_layout_order_v1"

 val DEF_HOME_TOP = listOf("CPU_RAM", "BRIEF", "SETTINGS")
 val DEF_HOME_SECTIONS = listOf("JARVIS", "MEMO", "APPS")
 val DEF_HOME_DOCK = listOf("WRITER", "READER", "APPS", "WEBAPP", "MEMO", "AI")
 val DEF_AI_BAR = listOf("ENG", "RAG", "CPU", "TOK", "HIST", "IDLE", "THINK", "STREAM", "MIC", "WAKE", "TTS", "BLK")
 val DEF_WEB_BAR = listOf("MODES", "VOICE", "AI_EDIT", "PIN", "SHELF", "SAVE_DEL", "AI_WIN", "FILE_IO")
 val DEF_MEMO_BAR = listOf("DICT", "CHECK", "BULLET", "DATE", "DIVIDER", "NEWLINE", "TAG", "AI", "TTS")
 val DEF_MEMO_CARD = listOf("CHECK", "TAG", "AI", "COPY", "EDIT", "DEL")
 val DEF_WRITER_TOP = listOf("FOLDER", "NEW", "SAVE", "SHELF", "MANAGE", "IMPORT", "EXPORT", "PDF", "SHARE", "SPLIT_AI", "FLOAT_AI")
 val DEF_WRITER_SUB = listOf("MODES", "FONT", "DICT", "HEADING", "STYLE", "LIST", "EXTRA")
 val DEF_READER_TOP = listOf("TOC", "AI", "HL", "SCISSORS", "TTS", "MEMO", "BM")
 val DEF_READER_CFG = listOf("0", "1", "2")
 val DEF_SETTINGS_TABS = listOf("0", "1", "2", "3", "4")

 private val ALL_SECTIONS = listOf("HOME_TOP", "HOME", "DOCK", "AI", "WEB", "MEMO_BAR", "MEMO_CARD", "WRITER_TOP", "WRITER_SUB", "READER_TOP", "READER_CFG", "SETTINGS")

 private var homeTopAll by mutableStateOf(DEF_HOME_TOP)
 private var homeSectionsAll by mutableStateOf(DEF_HOME_SECTIONS)
 private var homeDockAll by mutableStateOf(DEF_HOME_DOCK)
 private var aiToolbarAll by mutableStateOf(DEF_AI_BAR)
 private var webToolbarAll by mutableStateOf(DEF_WEB_BAR)
 private var memoToolbarAll by mutableStateOf(DEF_MEMO_BAR)
 private var memoCardAll by mutableStateOf(DEF_MEMO_CARD)
 private var writerTopBarAll by mutableStateOf(DEF_WRITER_TOP)
 private var writerSubBarAll by mutableStateOf(DEF_WRITER_SUB)
 private var readerTopBarAll by mutableStateOf(DEF_READER_TOP)
 private var readerCfgTabsAll by mutableStateOf(DEF_READER_CFG)
 private var settingsTabsAll by mutableStateOf(DEF_SETTINGS_TABS)
 private var hiddenBySec by mutableStateOf<Map<String, Set<String>>>(emptyMap())
 private var initialized = false

 val homeTop: List<String> get() = visibleOf("HOME_TOP")
 val homeSections: List<String> get() = visibleOf("HOME")
 val homeDock: List<String> get() = visibleOf("DOCK")
 val aiToolbar: List<String> get() = visibleOf("AI")
 val webToolbar: List<String> get() = visibleOf("WEB")
 val memoToolbar: List<String> get() = visibleOf("MEMO_BAR")
 val memoCardActions: List<String> get() = visibleOf("MEMO_CARD")
 val writerTopBar: List<String> get() = visibleOf("WRITER_TOP")
 val writerSubBar: List<String> get() = visibleOf("WRITER_SUB")
 val readerTopBar: List<String> get() = visibleOf("READER_TOP")
 val readerCfgTabs: List<String> get() = visibleOf("READER_CFG")
 val settingsTabs: List<String> get() = visibleOf("SETTINGS")

 private fun defaultsOf(sec: String): List<String> = when (sec) {
  "HOME_TOP" -> DEF_HOME_TOP
  "HOME" -> DEF_HOME_SECTIONS
  "DOCK" -> DEF_HOME_DOCK
  "AI" -> DEF_AI_BAR
  "WEB" -> DEF_WEB_BAR
  "MEMO_BAR" -> DEF_MEMO_BAR
  "MEMO_CARD" -> DEF_MEMO_CARD
  "WRITER_TOP" -> DEF_WRITER_TOP
  "WRITER_SUB" -> DEF_WRITER_SUB
  "READER_TOP" -> DEF_READER_TOP
  "READER_CFG" -> DEF_READER_CFG
  else -> DEF_SETTINGS_TABS
 }

 private fun prefKeyOf(sec: String): String = when (sec) {
  "HOME_TOP" -> "home_top"
  "HOME" -> "home_sections"
  "DOCK" -> "home_dock"
  "AI" -> "ai_bar"
  "WEB" -> "web_bar"
  "MEMO_BAR" -> "memo_bar"
  "MEMO_CARD" -> "memo_card"
  "WRITER_TOP" -> "writer_top"
  "WRITER_SUB" -> "writer_sub"
  "READER_TOP" -> "reader_top"
  "READER_CFG" -> "reader_cfg"
  else -> "settings_tabs"
 }

 private fun parseOrder(raw: String?, defaults: List<String>): List<String> {
  if (raw.isNullOrBlank()) return defaults
  val valid = defaults.toSet()
  val saved = raw.split(",").map { it.trim() }.filter { it in valid }.distinct()
  return saved + defaults.filterNot { it in saved }
 }

 private fun parseHidden(raw: String?, sec: String): Set<String> {
  if (raw.isNullOrBlank()) return emptySet()
  val valid = defaultsOf(sec).toSet()
  val parsed = raw.split(",").map { it.trim() }.filter { it in valid }.toMutableSet()
  if (sec == "SETTINGS") parsed.remove("3")
  if (sec == "HOME_TOP") parsed.remove("SETTINGS")
  if (parsed.size >= valid.size) return emptySet()
  return parsed
 }

 fun init(ctx: Context) {
  if (initialized) return
  val sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
  homeTopAll = parseOrder(sp.getString("home_top", null), DEF_HOME_TOP)
  homeSectionsAll = parseOrder(sp.getString("home_sections", null), DEF_HOME_SECTIONS)
  homeDockAll = parseOrder(sp.getString("home_dock", null), DEF_HOME_DOCK)
  aiToolbarAll = parseOrder(sp.getString("ai_bar", null), DEF_AI_BAR)
  webToolbarAll = parseOrder(sp.getString("web_bar", null), DEF_WEB_BAR)
  memoToolbarAll = parseOrder(sp.getString("memo_bar", null), DEF_MEMO_BAR)
  memoCardAll = parseOrder(sp.getString("memo_card", null), DEF_MEMO_CARD)
  writerTopBarAll = parseOrder(sp.getString("writer_top", null), DEF_WRITER_TOP)
  writerSubBarAll = parseOrder(sp.getString("writer_sub", null), DEF_WRITER_SUB)
  readerTopBarAll = parseOrder(sp.getString("reader_top", null), DEF_READER_TOP)
  readerCfgTabsAll = parseOrder(sp.getString("reader_cfg", null), DEF_READER_CFG)
  settingsTabsAll = parseOrder(sp.getString("settings_tabs", null), DEF_SETTINGS_TABS)
  hiddenBySec = ALL_SECTIONS.associateWith { sec -> parseHidden(sp.getString("hide_${prefKeyOf(sec)}", null), sec) }
  initialized = true
 }

 fun listOfSection(sec: String): List<String> = when (sec) {
  "HOME_TOP" -> homeTopAll
  "HOME" -> homeSectionsAll
  "DOCK" -> homeDockAll
  "AI" -> aiToolbarAll
  "WEB" -> webToolbarAll
  "MEMO_BAR" -> memoToolbarAll
  "MEMO_CARD" -> memoCardAll
  "WRITER_TOP" -> writerTopBarAll
  "WRITER_SUB" -> writerSubBarAll
  "READER_TOP" -> readerTopBarAll
  "READER_CFG" -> readerCfgTabsAll
  else -> settingsTabsAll
 }

 fun isHidden(sec: String, id: String): Boolean = id in (hiddenBySec[sec] ?: emptySet())

 fun isLockedVisible(sec: String, id: String): Boolean = (sec == "SETTINGS" && id == "3") || (sec == "HOME_TOP" && id == "SETTINGS")

 private fun visibleOf(sec: String): List<String> {
  val all = listOfSection(sec)
  val hid = hiddenBySec[sec] ?: emptySet()
  val vis = all.filterNot { it in hid }
  return if (vis.isNotEmpty()) vis else listOf(all.first())
 }

 private fun saveSection(ctx: Context, sec: String, list: List<String>) {
  val sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
  when (sec) {
   "HOME_TOP" -> homeTopAll = list
   "HOME" -> homeSectionsAll = list
   "DOCK" -> homeDockAll = list
   "AI" -> aiToolbarAll = list
   "WEB" -> webToolbarAll = list
   "MEMO_BAR" -> memoToolbarAll = list
   "MEMO_CARD" -> memoCardAll = list
   "WRITER_TOP" -> writerTopBarAll = list
   "WRITER_SUB" -> writerSubBarAll = list
   "READER_TOP" -> readerTopBarAll = list
   "READER_CFG" -> readerCfgTabsAll = list
   else -> settingsTabsAll = list
  }
  sp.edit().putString(prefKeyOf(sec), list.joinToString(",")).apply()
 }

 fun toggleHidden(ctx: Context, sec: String, id: String): Boolean {
  if (isLockedVisible(sec, id)) return false
  val all = listOfSection(sec)
  val cur = (hiddenBySec[sec] ?: emptySet()).toMutableSet()
  val nowHidden = if (id in cur) {
   cur.remove(id)
   false
  } else {
   if (all.count { it !in cur } <= 1) return false
   cur.add(id)
   true
  }
  hiddenBySec = hiddenBySec.toMutableMap().apply { put(sec, cur.toSet()) }
  ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
   .edit().putString("hide_${prefKeyOf(sec)}", cur.joinToString(",")).apply()
  return nowHidden
 }

 fun move(ctx: Context, sec: String, index: Int, delta: Int) {
  val cur = listOfSection(sec).toMutableList()
  val target = index + delta
  if (index !in cur.indices || target !in cur.indices) return
  val tmp = cur[index]
  cur[index] = cur[target]
  cur[target] = tmp
  saveSection(ctx, sec, cur)
 }

 fun resetSection(ctx: Context, sec: String) {
  saveSection(ctx, sec, defaultsOf(sec))
  hiddenBySec = hiddenBySec.toMutableMap().apply { put(sec, emptySet()) }
  ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
   .edit().remove("hide_${prefKeyOf(sec)}").apply()
 }

 fun resetAll(ctx: Context) {
  ALL_SECTIONS.forEach { resetSection(ctx, it) }
 }

 fun labelFor(sec: String, id: String): String = when (sec) {
  "HOME_TOP" -> when (id) {
   "CPU_RAM" -> ":cpu: CPU · RAM 모니터"
   "BRIEF" -> ":speaker: 오늘 일정 브리핑"
   else -> ":settings: 통합 설정 버튼"
  }
  "HOME" -> when (id) {
   "JARVIS" -> ":mic: AI 비서 · 일정 브리핑 카드"
   "MEMO" -> ":pin: 중요 메모 카드"
   else -> ":folder: 홈 앱 폴더 · 즐겨찾기 앱"
  }
  "DOCK" -> when (id) {
   "WRITER" -> ":writer: 마크다운"
   "READER" -> ":book: 독서대"
   "APPS" -> ":apps: 앱 서랍"
   "WEBAPP" -> ":globe: 웹앱"
   "MEMO" -> ":note: 메모장"
   else -> ":ai: AI"
  }
  "AI" -> when (id) {
   "ENG" -> ":cpu: AI 모델·엔진 전환"
   "RAG" -> ":folder: 메모·문서 참조 (RAG)"
   "CPU" -> ":bolt: CPU 성능 모드"
   "TOK" -> ":sliders: 기본 출력·컨텍스트 토큰"
   "HIST" -> ":link: 기억 대화 수"
   "IDLE" -> ":clock: 유휴 RAM 자동 해제"
   "THINK" -> ":ai: 심층 추론 · 추론 토큰"
   "STREAM" -> ":bolt: 실시간 토큰 스트리밍"
   "MIC" -> ":mic: 음성 입력 · 트리거"
   "WAKE" -> ":bell: 호출어 대기"
   "TTS" -> ":speaker: AI 답변 음성 낭독"
   else -> ":moon: 화면 꺼짐 방지"
  }
  "WEB" -> when (id) {
   "MODES" -> ":play: 앱사용 · 코드편집 · 동시보기"
   "VOICE" -> ":mic: 보이스 코딩"
   "AI_EDIT" -> ":wrench: AI 수정요청"
   "PIN" -> ":pin: 홈 화면 고정"
   "SHELF" -> ":folder: 대표 아이콘 · 보관함"
   "SAVE_DEL" -> ":save: 저장 · 삭제 · 새로고침"
   "AI_WIN" -> ":split: 분할 AI · 플로팅 AI"
   else -> ":plus: 새웹앱 · HTML 입출력 · 메모"
  }
  "MEMO_BAR" -> when (id) {
   "DICT" -> ":mic: 음성 전사"
   "CHECK" -> ":chk_on: 체크리스트 (☐)"
   "BULLET" -> ":note: 글머리 기호 (•)"
   "DATE" -> ":clock: 날짜·시간 삽입"
   "DIVIDER" -> ":minus: 구분선 삽입"
   "NEWLINE" -> ":down: 스마트 줄바꿈 (↵)"
   "TAG" -> ":tag: 자동 해시태그"
   "AI" -> ":ai: AI 대화창으로 복사"
   else -> ":speaker: 일정 음성 브리핑"
  }
  "MEMO_CARD" -> when (id) {
   "CHECK" -> ":chk_on: 체크리스트 변환"
   "TAG" -> ":tag: 해시태그 생성"
   "AI" -> ":ai: AI로 보내기"
   "COPY" -> ":note: 클립보드 복사"
   "EDIT" -> ":writer: 메모 수정"
   else -> ":trash: 메모 삭제"
  }
  "WRITER_TOP" -> when (id) {
   "FOLDER" -> ":folder: 현재 폴더 전환"
   "NEW" -> ":plus: 새 문서"
   "SAVE" -> ":save: 문서 저장"
   "SHELF" -> ":book: 문서함 열기"
   "MANAGE" -> ":settings: 폴더 관리·백업"
   "IMPORT" -> ":download: 파일 열기 (.md/.txt)"
   "EXPORT" -> ":upload: 파일 내보내기 (.md)"
   "PDF" -> ":note: PDF 내보내기"
   "SHARE" -> ":link: 메모 탭으로 공유"
   "SPLIT_AI" -> ":split: 분할 AI"
   else -> ":drag: 플로팅 AI"
  }
  "WRITER_SUB" -> when (id) {
   "MODES" -> ":writer: 편집 · 미리보기 · 동시보기"
   "FONT" -> ":sliders: 글자 크기 조절"
   "DICT" -> ":mic: 음성 전사"
   "HEADING" -> ":tag: 제목 (# H1 · ## H2)"
   "STYLE" -> ":sparkle: 굵게 · 기울임"
   "LIST" -> ":chk_on: 목록 · 할일"
   else -> ":note: 인용 · 코드 · 구분선"
  }
  "READER_TOP" -> when (id) {
   "TOC" -> ":apps: 목차 (☰)"
   "AI" -> ":ai: AI 해설"
   "HL" -> ":writer: 형광펜"
   "SCISSORS" -> ":wrench: 구절 발췌 (✂)"
   "TTS" -> ":speaker: TTS 연속 낭독"
   "MEMO" -> ":note: 독서 메모"
   else -> ":bookmark: 책갈피"
  }
  "READER_CFG" -> when (id) {
   "0" -> ":book: 화면·글꼴"
   "1" -> ":speaker: TTS 낭독"
   else -> ":folder: 폴더·백업"
  }
  else -> when (id) {
   "0" -> ":speaker: 음성·TTS"
   "1" -> ":ai: AI 모델"
   "2" -> ":folder: 프롬프트"
   "3" -> ":sun: 화면·홈"
   else -> ":save: 백업·폴더"
  }
 }
}

@Composable
fun LayoutOrderSettingsCard(ctx: Context, ui: ResponsiveUi) {
 LayoutOrderManager.init(ctx)
 var activeSec by remember { mutableStateOf("HOME") }
 val items = LayoutOrderManager.listOfSection(activeSec)
 val visCnt = items.count { !LayoutOrderManager.isHidden(activeSec, it) }
 Surface(color = CS, shape = RoundedCornerShape(14.dp), border = BorderStroke(0.8.dp, CG.copy(alpha = 0.65f)), modifier = Modifier.fillMaxWidth()) {
  Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
   Row(Modifier.fillMaxWidth(), SB, CV) {
    Column(Modifier.weight(1f)) {
     Text(":sliders: 전 메뉴 · 하위 메뉴 순서 & 표시/숨김 (12개 영역)", fontWeight = FontWeight.Bold, fontSize = ui.bodySp, color = CG)
     Text("모든 탭과 하위 메뉴를 ↑/↓로 배치하고, 표시/숨김으로 깔끔하게 정리하세요.", fontSize = ui.subSp, color = CM)
    }
    Text("전체 복원", fontSize = ui.subSp, fontWeight = FontWeight.SemiBold, color = CA, modifier = Modifier.clickable { LayoutOrderManager.resetAll(ctx) }.padding(4.dp))
   }
   Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = CV) {
    listOf(
     "HOME_TOP" to "홈 상단",
     "HOME" to "홈 화면",
     "DOCK" to "하단 독",
     "MEMO_BAR" to "메모 툴바",
     "MEMO_CARD" to "메모 카드",
     "AI" to "AI 바",
     "WEB" to "웹앱 바",
     "WRITER_TOP" to "마크다운 상단",
     "WRITER_SUB" to "마크다운 편집바",
     "READER_TOP" to "독서대 상단",
     "READER_CFG" to "독서대 설정탭",
     "SETTINGS" to "통합설정 탭"
    ).forEach { (k, lb) ->
     ChipBtn(lb, activeSec == k, if (activeSec == k) CG else CW) { activeSec = k }
    }
   }
   Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    items.forEachIndexed { idx, id ->
     val hid = LayoutOrderManager.isHidden(activeSec, id)
     val locked = LayoutOrderManager.isLockedVisible(activeSec, id)
     Surface(
      color = if (hid) CS.copy(alpha = 0.65f) else CS2,
      shape = RoundedCornerShape(10.dp),
      border = BorderStroke(0.7.dp, if (hid) CBDR.copy(alpha = 0.5f) else CBDR),
      modifier = Modifier.fillMaxWidth()
     ) {
      Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp), SB, CV) {
       Row(Modifier.weight(1f), verticalAlignment = CV, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("${idx + 1}.", fontSize = ui.subSp, fontWeight = FontWeight.Bold, color = if (hid) CD else CG)
        Text(
         LayoutOrderManager.labelFor(activeSec, id),
         fontSize = ui.subSp,
         fontWeight = FontWeight.Medium,
         color = if (hid) CD else CW,
         textDecoration = if (hid) TextDecoration.LineThrough else null,
         maxLines = 1,
         overflow = TextOverflow.Ellipsis
        )
       }
       Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = CV) {
        Surface(
         color = if (locked) CS else if (hid) Color(0xFFEF4444).copy(alpha = 0.14f) else CG.copy(alpha = 0.16f),
         shape = RoundedCornerShape(7.dp),
         border = BorderStroke(0.7.dp, if (locked) CBDR else if (hid) Color(0xFFEF4444) else CG),
         modifier = Modifier.clickable(enabled = !locked) { LayoutOrderManager.toggleHidden(ctx, activeSec, id) }
        ) {
         Text(
          if (locked) "필수" else if (hid) "숨김" else "표시",
          fontSize = 10.sp,
          fontWeight = FontWeight.Bold,
          color = if (locked) CM else if (hid) Color(0xFFF87171) else CG,
          modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
         )
        }
        Surface(
         color = if (idx > 0) CG.copy(alpha = 0.16f) else CS,
         shape = RoundedCornerShape(7.dp),
         border = BorderStroke(0.7.dp, if (idx > 0) CG else CBDR),
         modifier = Modifier.clickable(enabled = idx > 0) { LayoutOrderManager.move(ctx, activeSec, idx, -1) }
        ) {
         Row(Modifier.padding(horizontal = 7.dp, vertical = 4.dp)) { VIcon(ProIcons.ChevronUp, if (idx > 0) CG else CD, 13.dp) }
        }
        Surface(
         color = if (idx < items.lastIndex) CA.copy(alpha = 0.16f) else CS,
         shape = RoundedCornerShape(7.dp),
         border = BorderStroke(0.7.dp, if (idx < items.lastIndex) CA else CBDR),
         modifier = Modifier.clickable(enabled = idx < items.lastIndex) { LayoutOrderManager.move(ctx, activeSec, idx, 1) }
        ) {
         Row(Modifier.padding(horizontal = 7.dp, vertical = 4.dp)) { VIcon(ProIcons.ChevronDown, if (idx < items.lastIndex) CA else CD, 13.dp) }
        }
       }
      }
     }
    }
   }
   Box(Modifier.fillMaxWidth().height(0.7.dp).background(CBDR))
   Row(Modifier.fillMaxWidth(), SB, CV) {
    Text("표시 중 ${visCnt} / 전체 ${items.size}개", fontSize = 10.5.sp, color = CM)
    ChipBtn(":refresh: 이 영역 초기화", false, CW) { LayoutOrderManager.resetSection(ctx, activeSec) }
   }
  }
 }
}
