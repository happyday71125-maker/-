package app.prolauncher.ai
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import kotlin.math.roundToInt

@Composable
fun WebHBar(content: @Composable RowScope.() -> Unit) {
 Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = CV, content = content)
}


@Composable
fun WebAppTokenCard(
 maxTok: Int, webCtx: Int, syncGlobalCtx: Boolean, ui: ResponsiveUi,
 onSetTok: (Int) -> Unit, onSetCtx: (Int) -> Unit, onToggleSyncGlobal: (Boolean) -> Unit, onClose: () -> Unit
) {
 var tokDraft by remember(maxTok) { mutableStateOf(maxTok.toString()) }
 var ctxDraft by remember(webCtx) { mutableStateOf(webCtx.toString()) }
 val estKvMb = ((webCtx / 1024f) * 34f).roundToInt()
 Surface(color = CS, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, CA.copy(alpha = 0.75f)), modifier = Modifier.fillMaxWidth()) {
  Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
   Row(Modifier.fillMaxWidth(), SB, CV) {
    Text("🎛️ 웹앱 출력 토큰(${maxTok}) & 수동 컨텍스트(${webCtx})", fontSize = ui.subSp, fontWeight = FontWeight.Bold, color = CA)
    Text("✕", fontSize = ui.subSp, color = CM, modifier = Modifier.clickable { onClose() })
   }
   Text("① 최대 출력 토큰 (Gemma 4 E2B 추천: ⭐3,072~4,096 / 초과 시 자동 이어쓰기)", fontSize = 10.sp, color = CM)
   WebHBar {
    listOf(1536 to "⚡1,536(미니)", 3072 to "⭐3,072(표준추천)", 4096 to "🚀4,096(복합앱)", 8192 to "👑8,192(대형)", 12288 to "🔥12,288(풀스택)").forEach { (tk, lb) ->
     ChipBtn(lb, maxTok == tk, if (tk == 3072) CG else CA) { onSetTok(tk) }
    }
   }
   Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = CV) {
    ChipBtn("-512", false, CW) { onSetTok(maxTok - 512) }
    ChipBtn("+512", false, CG) { onSetTok(maxTok + 512) }
    ChipBtn("+1024", false, CA) { onSetTok(maxTok + 1024) }
    OutlinedTextField(value = tokDraft, onValueChange = { tokDraft = it.filter { c -> c.isDigit() }.take(5) }, singleLine = true, textStyle = TextStyle(fontSize = 12.sp, color = CW), modifier = Modifier.weight(1f))
    Button(onClick = { tokDraft.toIntOrNull()?.let { onSetTok(it) } }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp), colors = ButtonDefaults.buttonColors(containerColor = CG, contentColor = CON_ACCENT)) { Text("토큰적용", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
   }
   Slider(value = maxTok.coerceIn(512, 12288).toFloat(), onValueChange = { onSetTok(((it / 256f).roundToInt() * 256).coerceIn(512, 12288)) }, valueRange = 512f..12288f, steps = 45, modifier = Modifier.fillMaxWidth().height(20.dp))
   Box(Modifier.fillMaxWidth().height(0.8.dp).background(CBDR))
   Row(Modifier.fillMaxWidth(), SB, CV) {
    Text("② 수동 컨텍스트 윈도우: ${webCtx} (KV 약 +${estKvMb}MB)", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = CG)
    ChipBtn(if (syncGlobalCtx) "🔗전역AI연동 ON" else "✋웹앱독립 수동", syncGlobalCtx, CG) { onToggleSyncGlobal(!syncGlobalCtx) }
   }
   WebHBar {
    listOf(2048 to "🪶2,048(절약)", 4096 to "4,096(기본)", 8192 to "⭐8,192(웹앱추천)", 16384 to "🚀16,384(대형수정)", 32768 to "👑32,768(풀코드)").forEach { (cv, lb) ->
     ChipBtn(lb, webCtx == cv, if (cv == 8192) CG else CA) { onSetCtx(cv) }
    }
   }
   Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = CV) {
    ChipBtn("-1024", false, CW) { onSetCtx(webCtx - 1024) }
    ChipBtn("+1024", false, CG) { onSetCtx(webCtx + 1024) }
    ChipBtn("+2048", false, CA) { onSetCtx(webCtx + 2048) }
    OutlinedTextField(value = ctxDraft, onValueChange = { ctxDraft = it.filter { c -> c.isDigit() }.take(5) }, singleLine = true, textStyle = TextStyle(fontSize = 12.sp, color = CW), modifier = Modifier.weight(1f))
    Button(onClick = { ctxDraft.toIntOrNull()?.let { onSetCtx(it) } }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp), colors = ButtonDefaults.buttonColors(containerColor = CA, contentColor = CON_ACCENT)) { Text("컨텍스트적용", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
   }
   Slider(value = webCtx.coerceIn(1024, 32768).toFloat(), onValueChange = { onSetCtx(((it / 512f).roundToInt() * 512).coerceIn(1024, 32768)) }, valueRange = 1024f..32768f, steps = 61, modifier = Modifier.fillMaxWidth().height(20.dp))
  }
 }
}

@Composable
fun WebAppShelfPanel(
 projects: List<WebAppProject>, folders: List<String>, curAppId: Long, pinnedIds: Set<Long>, ui: ResponsiveUi,
 onAddFolder: (String) -> Unit, onOpen: (WebAppProject, Boolean) -> Unit, onTogglePin: (WebAppProject) -> Unit, onDelete: (Long) -> Unit
) {
 var shelfFilter by remember { mutableStateOf("전체") }
 var newFolderIn by remember { mutableStateOf("") }
 val flt = remember(projects, shelfFilter) { if (shelfFilter == "전체") projects else projects.filter { it.folder == shelfFilter } }
 Surface(color = CS, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, CA.copy(alpha = 0.7f)), modifier = Modifier.fillMaxWidth().heightIn(max = 240.dp)) {
  Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
   WebHBar { (listOf("전체") + folders).distinct().forEach { f -> ChipBtn(if (f == "전체") "📁전체(${projects.size})" else "📁$f", shelfFilter == f, CG) { shelfFilter = f } } }
   Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = CV) {
    OutlinedTextField(value = newFolderIn, onValueChange = { newFolderIn = it }, placeholder = { Text("새 폴더 추가...", fontSize = 11.sp) }, singleLine = true, modifier = Modifier.weight(1f))
    ChipBtn("➕폴더", true, CG) { val nf = newFolderIn.trim(); if (nf.isNotEmpty()) { onAddFolder(nf); newFolderIn = "" } }
   }
   LazyColumn(verticalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.weight(1f, fill = false)) {
    items(flt, key = { it.id }) { p ->
     val isPin = p.id in pinnedIds
     Surface(color = if (p.id == curAppId) CG.copy(alpha = 0.16f) else CS2, shape = RoundedCornerShape(8.dp), border = BorderStroke(0.7.dp, if (p.id == curAppId) CG else CBDR), modifier = Modifier.fillMaxWidth().clickable { onOpen(p, true) }) {
      Row(Modifier.padding(horizontal = 10.dp, vertical = 7.dp), SB, CV) {
       Column(Modifier.weight(1f)) { Text("${p.icon.ifBlank { ":globe:" }} ${p.title}" + (if (isPin) " 📌" else ""), fontSize = ui.bodySp, fontWeight = FontWeight.SemiBold, color = CW, maxLines = 1, overflow = TextOverflow.Ellipsis); Text("📁${p.folder} · ${p.updatedAt} · ${p.htmlCode.length}자", fontSize = 10.sp, color = CM) }
       Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = CV) {
        Text(if (isPin) "📌해제" else "📌홈고정", fontSize = 11.sp, color = if (isPin) CG else CW, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onTogglePin(p) })
        Text("💻편집", fontSize = 11.sp, color = CA, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onOpen(p, false) })
      Text(":trash: 삭제", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFEF4444), modifier = Modifier.clickable { onDelete(p.id) })
       }
      }
     }
    }
   }
  }
 }
}

@Composable
fun WebAppAiPane(
 ui: ResponsiveUi, maxTok: Int, webCtx: Int, tokenOpen: Boolean, onToggleTok: () -> Unit,
 reqMode: String, onSetReqMode: (String) -> Unit,
 aiPromptIn: String, onPrompt: (String) -> Unit,
 aiAns: String, aiBusy: Boolean, hasEndHtml: Boolean,
 hasPendingCode: Boolean, canUndoCode: Boolean, patchFailed: Boolean = false,
 voiceCodingOn: Boolean = false, onToggleVoice: () -> Unit = {}, onOpenVoiceCfg: () -> Unit = {},
 onLaunch: (String, String) -> Unit, onStop: () -> Unit, onRetryFullModify: () -> Unit = {},
 onApplyRun: () -> Unit, onDiscardPending: () -> Unit, onUndoCode: () -> Unit, onEmptyWarn: (String) -> Unit
) {
 val focusReq = remember { FocusRequester() }
 Column(Modifier.fillMaxSize().padding(8.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
  WebHBar {
   ChipBtn("⚡부분패치(고속)", reqMode == "PATCH", CG) { onSetReqMode("PATCH"); runCatching { focusReq.requestFocus() } }
   ChipBtn("🔧전체코드 수정", reqMode == "MODIFY", CA) { onSetReqMode("MODIFY"); runCatching { focusReq.requestFocus() } }
   ChipBtn("✨새 웹앱 제작", reqMode == "NEW", CW) { onSetReqMode("NEW"); runCatching { focusReq.requestFocus() } }
   ChipBtn(if (voiceCodingOn) ":rec: 보이스 중지" else ":mic: 보이스 코딩", voiceCodingOn, if (voiceCodingOn) Color(0xFFEF4444) else CG) { onToggleVoice() }
   ChipBtn("🗣️${vSendWord}", false, CA) { onOpenVoiceCfg() }
   ChipBtn("🪙${maxTok}·🧠${webCtx}", tokenOpen, CA) { onToggleTok() }
   if (aiAns.contains("<") && !aiBusy && !hasEndHtml) ChipBtn("➕끊긴코드 이어쓰기", false, CW) { onLaunch("CONTINUE", "") }
   if (canUndoCode && !aiBusy) ChipBtn("↩️이전코드 복원", false, CA) { onUndoCode() }
  }
  if (hasPendingCode && !aiBusy) {
   Surface(color = CG.copy(alpha = 0.15f), shape = RoundedCornerShape(9.dp), border = BorderStroke(1.dp, CG), modifier = Modifier.fillMaxWidth()) {
    Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), SB, CV) {
     Text("✅ 요청하신 코드가 준비됨 · 확인 후 반영하세요", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CG, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
     Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = CV) {
      ChipBtn("✅ 코드 반영&실행", true, CG) { onApplyRun() }
      ChipBtn("취소", false, CM) { onDiscardPending() }
     }
    }
   }
  }
  if (patchFailed && !hasPendingCode && !aiBusy) {
   Surface(color = CA.copy(alpha = 0.15f), shape = RoundedCornerShape(9.dp), border = BorderStroke(1.dp, CA), modifier = Modifier.fillMaxWidth()) {
    Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), SB, CV) {
     Text("⚠️ 부분 패치 위치 미매칭 · 원탭 전환 가능", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CA, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
     ChipBtn("🔧 전체코드 수정으로 재요청", true, CA) { onRetryFullModify() }
    }
   }
  }
  Surface(color = CS2, shape = RoundedCornerShape(9.dp), border = BorderStroke(0.8.dp, CBDR), modifier = Modifier.weight(1f).fillMaxWidth()) {
   Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(8.dp)) {
    val w = if (!aiBusy && aiAns.contains("<html", true) && !hasEndHtml) "⚠️ 코드가 </html> 전에 멈췄습니다. [➕끊긴코드 이어쓰기] 또는 토큰 상향을 이용해 보세요.\n\n" else ""
    val guide = when (reqMode) {
     "PATCH" -> "⚡ [부분 패치 고속 수정 모드] (출력 ${maxTok}t · 컨텍스트 ${webCtx})\n• 전체를 다시 쓰지 않고 바꿀 부분만 SEARCH/REPLACE 블록으로 빠르게 교체합니다.\n• 완료 후 [✅ 코드 반영&실행]을 눌러 적용하세요."
     "MODIFY" -> "🔧 [전체 코드 수정 모드] (출력 ${maxTok}t · 컨텍스트 ${webCtx})\n• 임의로 코드를 바꾸지 않습니다. 수정 사항을 아래 입력창에 직접 적고 [수정요청 ↑]을 눌러주세요."
     else -> "✨ [새 웹앱 제작 모드] (출력 ${maxTok}t · 컨텍스트 ${webCtx})\n• 새로 만들고 싶은 웹앱의 기능을 아래 입력창에 적고 [제작요청 ↑]을 눌러주세요."
    }
    Text(w + aiAns.ifBlank { guide }, fontSize = 11.5.sp, lineHeight = 16.sp, fontFamily = FontFamily.Monospace, color = CW)
   }
  }
  Row(Modifier.fillMaxWidth(), verticalAlignment = CV, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
   ChipBtn(if (voiceCodingOn) "🔴" else "🎙️", voiceCodingOn, if (voiceCodingOn) Color(0xFFEF4444) else CG) { onToggleVoice() }
   OutlinedTextField(
    value = aiPromptIn,
    onValueChange = onPrompt,
    placeholder = { Text(if (reqMode == "NEW") "새로 만들 웹앱 설명 입력 후 [제작요청 ↑]..." else if (reqMode == "PATCH") "빠르게 패치할 부분 입력 후 [패치요청 ↑]..." else "수정할 내용을 구체적으로 입력 후 [수정요청 ↑]...", fontSize = ui.subSp) },
    singleLine = true,
    modifier = Modifier.weight(1f).focusRequester(focusReq)
   )
   if (aiBusy) Button(onClick = onStop, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))) { Text("⏹️", fontSize = 12.sp) }
   else Button(
    onClick = {
     val q = aiPromptIn.trim()
     if (q.isEmpty()) {
      onEmptyWarn(if (reqMode == "NEW") "⚠️ 먼저 새로 만들 웹앱의 기능을 입력창에 적어주세요!" else "⚠️ 먼저 어떤 부분을 수정·패치할지 입력창에 적어주세요!")
      runCatching { focusReq.requestFocus() }
     } else {
      onPrompt("")
      onLaunch(reqMode, q)
     }
    },
    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
    colors = ButtonDefaults.buttonColors(containerColor = if (reqMode == "NEW") CA else CG, contentColor = CON_ACCENT)
   ) { Text(if (reqMode == "PATCH") "패치요청 ↑" else if (reqMode == "MODIFY") "수정요청 ↑" else "제작요청 ↑", fontSize = 11.5.sp, fontWeight = FontWeight.Bold) }
  }
 }
}

@Composable
fun VoiceControlSettingsDialog(
 ctx: android.content.Context,
 ui: ResponsiveUi,
 showWebAppOptions: Boolean = false,
 onMessage: (String) -> Unit,
 onDismiss: () -> Unit
) {
 var sendWordDraft by remember { mutableStateOf(vSendWord) }
 var undoWordDraft by remember { mutableStateOf(vUndoWord) }
 var clearWordDraft by remember { mutableStateOf(vClearWord) }
 var holdSecDraft by remember { mutableStateOf(vMicHoldSec.toString()) }
var silKeepDraft by remember { mutableStateOf(vSilenceKeepSec.toString()) }
 var waitSecDraft by remember { mutableStateOf(vWaitSec.toString()) }
 AlertDialog(
  onDismissRequest = onDismiss,
  title = { Text(if (showWebAppOptions) ":mic: 보이스 코딩 · 음성 설정" else ":mic: 음성 제어 설정", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = CG) },
  text = {
   Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text("홈 · AI 스튜디오 · 웹앱 스튜디오 전체 마이크에 공통 적용됩니다.", fontSize = ui.subSp, color = CM)
    WebHBar {
     ChipBtn("⏱️ ${vWaitSec}초 침묵 자동전송", !vTriggerMode, CG) { setVoiceTriggerMode(ctx, false); onMessage("⏱️ ${vWaitSec}초 침묵 자동전송 + '${vSendWord}' 즉시전송") }
     ChipBtn("🗣️ 단어('${vSendWord}')로만 전송", vTriggerMode, CA) { setVoiceTriggerMode(ctx, true); onMessage("🗣️ '${vSendWord}' 말할 때만 전송 (침묵해도 이어듣기)") }
    }
    WebHBar {
     ChipBtn(if (vMuteBeep) "🔇 비프음 무음 ON" else "🔔 비프음 허용", vMuteBeep, CG) { setVoiceMuteBeep(ctx, !vMuteBeep); onMessage(if (vMuteBeep) "🔇 마이크 비프음 무음 ON" else "🔔 비프음 기본 허용") }
     ChipBtn(if (vDeepMuteBeep) "🔇 강력 무음 ON" else "🔈 강력 무음 OFF", vDeepMuteBeep, CA) { setVoiceDeepMuteBeep(ctx, !vDeepMuteBeep); onMessage(if (vDeepMuteBeep) "🔇 시스템 효과음까지 강력 무음 ON" else "🔈 강력 무음 OFF") }
     ChipBtn(if (vSafeUndo) "🛡️ 오인식 방지 ON" else "⚡ 짧은 취소 허용", vSafeUndo, CG) { setVoiceSafeUndo(ctx, !vSafeUndo); onMessage(if (vSafeUndo) "🛡️ 지정된 부분삭제 명령어만 인식" else "⚡ 짧은 '취소/지워줘'도 허용") }
    }
    if (showWebAppOptions) {
     WebHBar {
      ChipBtn(if (vAutoApplyCode) "⚡ 즉시 반영 ON" else "✋ 수동 반영", vAutoApplyCode, CG) { setVoiceAutoApplyCode(ctx, !vAutoApplyCode); onMessage(if (vAutoApplyCode) "⚡ 보이스코딩 완료 시 즉시 반영 ON" else "✋ 수동 반영 모드") }
      ChipBtn(if (vCodeTts) "🔊 완료 음성안내 ON" else "🔇 완료 음성안내 OFF", vCodeTts, CA) { setVoiceCodeTts(ctx, !vCodeTts); onMessage(if (vCodeTts) "🔊 완료 TTS 안내 ON" else "🔇 완료 TTS 안내 OFF") }
     }
    }
    Box(Modifier.fillMaxWidth().height(0.8.dp).background(CBDR))
Text("🤫 무음 지속 유지 시간 (말이 멈춰도 마이크 유지 · 0=무제한)", fontSize = ui.subSp, fontWeight = FontWeight.Bold, color = CA)
WebHBar {
 listOf(5 to "5초", 10 to "10초", 15 to "15초", 30 to "30초", 60 to "60초", 0 to "∞ 무제한").forEach { (sec, lb) ->
  ChipBtn(lb, vSilenceKeepSec == sec, CA) {
   val nv = setVoiceSilenceKeepSec(ctx, sec)
   silKeepDraft = nv.toString()
   onMessage(if (nv <= 0) "🤫 무음 유지: 무제한 (말을 멈춰도 계속 대기)" else "🤫 무음 지속 유지: ${nv}초 저장됨")
  }
 }
}
OutlinedTextField(value = silKeepDraft, onValueChange = { silKeepDraft = it.filter { c -> c.isDigit() }.take(3) }, label = { Text("무음 지속 유지 직접입력 (3~300초, 0=무제한)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
Box(Modifier.fillMaxWidth().height(0.8.dp).background(CBDR))
    Text("🎙️ 마이크 인식 유지 시간 (무음 시 자동 종료 · 0=무제한)", fontSize = ui.subSp, fontWeight = FontWeight.Bold, color = CG)
    WebHBar {
     listOf(15 to "15초", 30 to "30초", 60 to "60초", 120 to "2분", 0 to "∞ 무제한").forEach { (sec, lb) ->
      ChipBtn(lb, vMicHoldSec == sec, CG) {
       val nv = setVoiceMicHoldSec(ctx, sec)
       holdSecDraft = nv.toString()
       onMessage(if (nv <= 0) "🎙️ 마이크 유지 시간: 무제한 (직접 끌 때까지 유지)" else "🎙️ 마이크 유지 시간: ${nv}초 저장됨")
      }
     }
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = CV, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
     OutlinedTextField(
      value = holdSecDraft,
      onValueChange = { raw -> holdSecDraft = raw.filter { it.isDigit() }.take(3) },
      label = { Text("유지 시간 직접 입력 (0=무제한, 10~300초)") },
      singleLine = true,
      modifier = Modifier.weight(1f)
     )
    }
    Box(Modifier.fillMaxWidth().height(0.8.dp).background(CBDR))
    Text("🗣️ 전송 트리거 단어 (쉼표로 복수 지정)", fontSize = ui.subSp, fontWeight = FontWeight.Bold, color = CA)
    WebHBar {
     listOf("전송", "오버", "실행", "보내줘", "코딩해", "완료").forEach { tw ->
      ChipBtn(tw, vSendWord == tw, CA) { sendWordDraft = setVoiceSendWord(ctx, tw); onMessage("🗣️ 전송 트리거 단어: '$tw' 저장됨") }
     }
    }
    OutlinedTextField(value = sendWordDraft, onValueChange = { sendWordDraft = it.take(24) }, label = { Text("전송 트리거 단어 (예: 전송, 오버)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(value = undoWordDraft, onValueChange = { undoWordDraft = it.take(64) }, label = { Text("부분 삭제 명령어 (예: 방금 지워, 방금 취소)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(value = clearWordDraft, onValueChange = { clearWordDraft = it.take(64) }, label = { Text("전체 삭제 명령어 (예: 전체 지우기, 다 지워)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
    Box(Modifier.fillMaxWidth().height(0.8.dp).background(CBDR))
    Text("⏱️ 침묵 자동전송 대기 시간 (타이머 모드, 1~30초)", fontSize = ui.subSp, fontWeight = FontWeight.Bold, color = CW)
    WebHBar {
     listOf(1, 2, 3, 5, 8, 10, 15).forEach { sec ->
      ChipBtn("${sec}초", vWaitSec == sec, CG) { val nv = setVoiceWaitSec(ctx, sec); waitSecDraft = nv.toString(); onMessage("⏱️ 침묵 자동전송: ${nv}초") }
     }
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = CV, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
     OutlinedButton(onClick = { val nv = setVoiceWaitSec(ctx, vWaitSec - 1); waitSecDraft = nv.toString() }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)) { Text("−1초", fontSize = ui.subSp, color = CW) }
     OutlinedTextField(value = waitSecDraft, onValueChange = { raw -> waitSecDraft = raw.filter { it.isDigit() }.take(2) }, label = { Text("직접 입력 (초)") }, singleLine = true, modifier = Modifier.weight(1f))
     OutlinedButton(onClick = { val nv = setVoiceWaitSec(ctx, vWaitSec + 1); waitSecDraft = nv.toString() }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)) { Text("+1초", fontSize = ui.subSp, color = CA) }
    }
   }
  },
  confirmButton = {
   Button(onClick = {
    val nw = setVoiceSendWord(ctx, sendWordDraft)
    val nu = setVoiceUndoWord(ctx, undoWordDraft)
    val nc = setVoiceClearWord(ctx, clearWordDraft)
    val nh = setVoiceMicHoldSec(ctx, holdSecDraft.toIntOrNull() ?: vMicHoldSec)
val ns = setVoiceSilenceKeepSec(ctx, silKeepDraft.toIntOrNull() ?: vSilenceKeepSec)
    val nv = setVoiceWaitSec(ctx, waitSecDraft.toIntOrNull() ?: vWaitSec)
    val hLbl = if (nh <= 0) "∞" else "${nh}초"
    onMessage("✅ 음성 설정 저장됨 (유지 ${hLbl} · ${if (vTriggerMode) "🗣️'$nw'" else "⏱️${nv}초+🗣️'$nw'"})")
    onDismiss()
   }) { Text("적용") }
  },
  dismissButton = {
   Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
    TextButton(onClick = {
     resetVoiceCmdDefaults(ctx)
     sendWordDraft = vSendWord; undoWordDraft = vUndoWord; clearWordDraft = vClearWord
     holdSecDraft = vMicHoldSec.toString(); silKeepDraft = vSilenceKeepSec.toString(); waitSecDraft = vWaitSec.toString()
     onMessage("↺ 음성 명령어·유지시간 기본값으로 복원됨")
    }) { Text("↺ 초기화", color = CM) }
    TextButton(onClick = onDismiss) { Text("닫기") }
   }
  }
 )
}
