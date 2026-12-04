package app.prolauncher.ai
import android.annotation.SuppressLint
import android.content.Context
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.webkit.JsPromptResult
import android.webkit.ValueCallback
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.OutlinedTextField
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.JsResult
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import org.json.JSONArray
import org.json.JSONObject

data class WebAppProject(val id: Long, val title: String, val htmlCode: String, val updatedAt: String, val folder: String = "유틸리티", val icon: String = ":globe:")
val WEBAPP_ICON_PRESETS = listOf(":globe:", ":calc:", ":clock:", ":note:", ":calendar:", ":game:", ":coin:", ":chart:", ":music:", ":book:", ":wrench:", ":bolt:", ":fitness:", ":coffee:", ":cpu:", ":ai:")

val SEED_CALC = """<!DOCTYPE html><html lang="ko"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>더치페이 계산기</title><style>*{box-sizing:border-box;font-family:system-ui,sans-serif}body{margin:0;padding:12px;background:#0f172a;color:#f8fafc}.c{background:#1e293b;border:1px solid #334155;border-radius:12px;padding:12px;margin-bottom:8px}.hd{display:flex;align-items:center;gap:6px;color:#34d399;font-weight:700}input{width:100%;padding:8px;border-radius:8px;border:1px solid #475569;background:#0f172a;color:#fff;margin-top:4px}.r{display:flex;gap:6px;margin-top:8px}button{flex:1;padding:9px;border:none;border-radius:8px;background:#10b981;color:#042f2e;font-weight:700}</style></head><body><div class="c"><div class="hd"><svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#34d399" stroke-width="2" stroke-linecap="round"><rect x="4" y="2" width="16" height="20" rx="2"/><path d="M8 6h8M8 12h2M14 12h2M8 16h2M14 16h2"/></svg><span>더치페이 · 할인 계산기</span></div><input id="a" type="number" value="48000" oninput="u()" placeholder="총액"><div class="r"><input id="d" type="number" value="0" oninput="u()" placeholder="할인%"><input id="p" type="number" value="3" min="1" oninput="u()" placeholder="인원"></div><div class="r"><button onclick="p.value=2;u()">2명</button><button onclick="p.value=4;u()">4명</button><button onclick="sv()">기록저장</button></div></div><div class="c"><div id="o" style="font-size:21px;font-weight:800;color:#fbbf24"></div><div id="h" style="font-size:12px;color:#cbd5e1;margin-top:6px"></div></div><script>function u(){const f=Math.round((+a.value||0)*(1-Math.min(100,Math.max(0,+d.value||0))/100)),n=Math.max(1,+p.value||1),e=Math.ceil(f/n/100)*100;o.textContent=e.toLocaleString()+'원 / 인 (합계 '+f.toLocaleString()+'원)';h.innerHTML=(JSON.parse(localStorage.getItem('pl_dc')||'[]')).join('<br>')||'저장된 기록 없음';return {f,n,e};}function sv(){const r=u(),l=JSON.parse(localStorage.getItem('pl_dc')||'[]');l.unshift('• '+r.f.toLocaleString()+'원 / '+r.n+'명 → '+r.e.toLocaleString()+'원');localStorage.setItem('pl_dc',JSON.stringify(l.slice(0,5)));u();}u();</script></body></html>"""

val SEED_POMO = """<!DOCTYPE html><html lang="ko"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>포모도로 타이머</title><style>body{margin:0;padding:16px;background:#1c1917;color:#fafaf9;font-family:system-ui,sans-serif;text-align:center}.b{background:#292524;border-radius:16px;padding:18px;border:1px solid #44403c}.hd{display:inline-flex;align-items:center;gap:6px;color:#34d399;font-weight:700}#ck{font-size:48px;font-weight:800;color:#fbbf24;margin:10px 0}button{padding:9px 12px;margin:3px;border:none;border-radius:9px;font-weight:700;background:#10b981;color:#052e16}</style></head><body><div class="b"><div class="hd"><svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#34d399" stroke-width="2" stroke-linecap="round"><circle cx="12" cy="12" r="10"/><path d="M12 6v6l4 2"/></svg><span id="m">집중 세션 (25분)</span></div><div id="ck">25:00</div><button id="bt" onclick="tg()">시작</button><button onclick="ps(25,'집중 세션 (25분)')">25분</button><button onclick="ps(5,'휴식 세션 (5분)')">5분</button><div id="st" style="margin-top:8px;font-size:12px;color:#a8a29e"></div></div><script>let s=1500,t=null;function up(){ck.textContent=String(Math.floor(s/60)).padStart(2,'0')+':'+String(s%60).padStart(2,'0');st.textContent='완료 세션: '+(localStorage.getItem('pl_pm')||0)+'회';}function tg(){if(t){clearInterval(t);t=null;bt.textContent='재개';}else{bt.textContent='일시정지';t=setInterval(()=>{if(s>0){s--;up();}else{clearInterval(t);t=null;bt.textContent='시작';localStorage.setItem('pl_pm',(+localStorage.getItem('pl_pm')||0)+1);up();if(window.ProLauncher)ProLauncher.vibrate(80);alert('세션 완료!');}},1000);}}function ps(n,l){if(t){clearInterval(t);t=null;}s=n*60;m.textContent=l;bt.textContent='시작';up();}up();</script></body></html>"""

val STARTER_HTML = """<!DOCTYPE html><html lang="ko"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>새 웹앱</title><style>body{margin:0;padding:16px;font-family:system-ui,sans-serif;background:#0f172a;color:#f8fafc}.card{background:#1e293b;border:1px solid #334155;border-radius:14px;padding:16px}h3{display:flex;align-items:center;gap:8px;margin:0 0 8px;color:#34d399}button{padding:10px 16px;border:none;border-radius:10px;background:#10b981;color:#042f2e;font-weight:700}</style></head><body><div class="card"><h3><svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="#34d399" stroke-width="2" stroke-linecap="round"><circle cx="12" cy="12" r="10"/><path d="M2 12h20M12 2a15.3 15.3 0 0 1 4 10 15.3 15.3 0 0 1-4 10 15.3 15.3 0 0 1-4-10 15.3 15.3 0 0 1 4-10z"/></svg><span>나만의 미니 웹앱</span></h3><p id="msg" style="color:#cbd5e1">웹앱 스튜디오에서 HTML5 · CSS3 · WebGL · JS 앱을 제작해 보세요.</p><button onclick="msg.textContent='실행 확인: '+new Date().toLocaleTimeString()">실행 테스트</button></div></body></html>"""

fun loadWebAppFolders(ctx: Context): List<String> = runCatching {
 val raw = ctx.getSharedPreferences("pl_ai_v4_custom", Context.MODE_PRIVATE).getString("webapp_folders_v1", null) ?: return listOf("유틸리티", "생산성", "게임·취미")
 val a = JSONArray(raw); buildList { for (i in 0 until a.length()) a.optString(i).trim().takeIf { it.isNotEmpty() }?.let { add(it) } }.ifEmpty { listOf("유틸리티", "생산성", "게임·취미") }
}.getOrElse { listOf("유틸리티", "생산성", "게임·취미") }

fun saveWebAppFolders(ctx: Context, f: List<String>) {
 val a = JSONArray(); f.distinct().filter { it.isNotBlank() }.forEach { a.put(it.trim()) }
 ctx.getSharedPreferences("pl_ai_v4_custom", Context.MODE_PRIVATE).edit().putString("webapp_folders_v1", a.toString()).apply()
}

fun loadWebApps(ctx: Context): List<WebAppProject> = runCatching {
 val raw = ctx.getSharedPreferences("pl_ai_v4_custom", Context.MODE_PRIVATE).getString("webapp_projects_v1", null)
 if (raw == null) return listOf(WebAppProject(9001L, "더치페이 계산기", SEED_CALC, "기본 내장", "유틸리티", ":calc:"), WebAppProject(9002L, "포모도로 타이머", SEED_POMO, "기본 내장", "생산성", ":clock:")).also { saveWebApps(ctx, it) }
 val a = JSONArray(raw); buildList { for (i in 0 until a.length()) a.getJSONObject(i).let { o -> add(WebAppProject(o.getLong("id"), o.optString("title", "웹앱"), o.optString("htmlCode", ""), o.optString("updatedAt", ""), o.optString("folder", "유틸리티").ifBlank { "유틸리티" }, o.optString("icon", ":globe:").ifBlank { ":globe:" })) } }
}.getOrElse { emptyList() }

fun saveWebApps(ctx: Context, list: List<WebAppProject>) {
 val a = JSONArray(); list.forEach { w -> a.put(JSONObject().put("id", w.id).put("title", w.title).put("htmlCode", w.htmlCode).put("updatedAt", w.updatedAt).put("folder", w.folder).put("icon", w.icon.ifBlank { ":globe:" })) }
 ctx.getSharedPreferences("pl_ai_v4_custom", Context.MODE_PRIVATE).edit().putString("webapp_projects_v1", a.toString()).apply()
}

fun extractCleanHtmlFromAi(raw: String): String {
 val nb = raw.substringBefore("\n\n⏱️").substringBefore("\n⏱️").removeSuffix(" ▍").trim()
 Regex("```(?:html|HTML)?\\s*([\\s\\S]*?)```").find(nb)?.groupValues?.getOrNull(1)?.trim()?.takeIf { it.contains("<") }?.let { return it }
 val u = nb.indexOf("```html", ignoreCase = true).takeIf { it >= 0 }?.let { it + 7 } ?: nb.indexOf("```").takeIf { it >= 0 }?.let { it + 3 }
 val c = if (u != null && u < nb.length) nb.substring(u).trim() else nb
 val d = c.indexOf("<!DOCTYPE", ignoreCase = true).takeIf { it >= 0 } ?: c.indexOf("<html", ignoreCase = true)
 return if (d >= 0) { val e = c.lastIndexOf("</html>", ignoreCase = true); if (e > d) c.substring(d, e + 7).trim() else c.substring(d).trim() } else c
}

class WebAppNativeBridge(private val ctx: Context) {
 @JavascriptInterface
 fun vibrate(ms: Long) {
  runCatching {
   @Suppress("DEPRECATION")
   val vib = ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
   val dur = ms.coerceIn(10L, 500L)
   if (Build.VERSION.SDK_INT >= 26) vib.vibrate(VibrationEffect.createOneShot(dur, VibrationEffect.DEFAULT_AMPLITUDE))
   else { @Suppress("DEPRECATION") vib.vibrate(dur) }
  }
 }
 @JavascriptInterface
 fun speak(text: String) { val t = text.trim(); if (t.isNotEmpty()) uiP(0L) { speakOneShot(ctx, t) } }
 @JavascriptInterface
 fun copy(text: String) { if (text.isNotEmpty()) uiP(0L) { copyToClip(ctx, text) } }
}

private fun injectRuntimeGuardHtml(html: String): String {
 val guard = "<script>(function(){window.addEventListener('unhandledrejection',function(e){var r=e&&e.reason;console.error('UnhandledPromise: '+(r&&r.message?r.message:String(r)));});})();</script>"
 val headEnd = html.indexOf("</head>", ignoreCase = true)
 if (headEnd >= 0) return html.substring(0, headEnd) + guard + html.substring(headEnd)
 val bodyEnd = html.lastIndexOf("</body>", ignoreCase = true)
 if (bodyEnd >= 0) return html.substring(0, bodyEnd) + guard + html.substring(bodyEnd)
 val docTypeEnd = Regex("<!DOCTYPE[^>]*>", RegexOption.IGNORE_CASE).find(html)?.range?.last
 return if (docTypeEnd != null) html.substring(0, docTypeEnd + 1) + guard + html.substring(docTypeEnd + 1) else html + guard
}

@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
fun LiveWebAppRunner(htmlCode: String, reloadTick: Int, modifier: Modifier = Modifier, onJsError: (String) -> Unit = {}) {
 val ctx = LocalContext.current
 var lastHtml by remember { mutableStateOf("") }; var lastTick by remember { mutableStateOf(-1) }
 var wvRef by remember { mutableStateOf<WebView?>(null) }
 var jsDialogMsg by remember { mutableStateOf<String?>(null) }
 var jsDialogConfirm by remember { mutableStateOf(false) }
 var jsPendingRes by remember { mutableStateOf<JsResult?>(null) }
var jsPromptMsg by remember { mutableStateOf<String?>(null) }
var jsPromptInput by remember { mutableStateOf("") }
var jsPromptPending by remember { mutableStateOf<JsPromptResult?>(null) }
var pendingFileCb by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }
 val errCb by rememberUpdatedState(onJsError)
  val fileChooserLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
    val cb = pendingFileCb
    pendingFileCb = null
    if (cb == null) return@rememberLauncherForActivityResult
    val uris: Array<Uri>? = if (res.resultCode == Activity.RESULT_OK) {
      val d = res.data
      val clip = d?.clipData
      when {
        clip != null && clip.itemCount > 0 -> Array(clip.itemCount) { i -> clip.getItemAt(i).uri }
        d?.data != null -> arrayOf(d.data!!)
        else -> null
      }
    } else null
    runCatching { cb.onReceiveValue(uris) }
  }

 DisposableEffect(Unit) {
  onDispose {
   jsPendingRes?.cancel(); jsPendingRes = null
      jsPromptPending?.cancel(); jsPromptPending = null
      runCatching { pendingFileCb?.onReceiveValue(null) }; pendingFileCb = null
   wvRef?.let { w ->
    runCatching {
     w.stopLoading()
     w.loadUrl("about:blank")
     w.clearHistory()
     w.removeAllViews()
     w.destroy()
    }
   }
   wvRef = null
  }
 }

 if (jsDialogMsg != null) {
  AlertDialog(
   onDismissRequest = { jsPendingRes?.cancel(); jsPendingRes = null; jsDialogMsg = null },
   title = { Text(":globe: 웹앱 알림", fontWeight = FontWeight.Bold, color = CG) },
   text = { Text(jsDialogMsg ?: "", color = CW) },
   confirmButton = {
    Button(onClick = { jsPendingRes?.confirm(); jsPendingRes = null; jsDialogMsg = null }) { Text("확인") }
   },
   dismissButton = if (jsDialogConfirm) {
    { TextButton(onClick = { jsPendingRes?.cancel(); jsPendingRes = null; jsDialogMsg = null }) { Text("취소") } }
   } else null
  )
 }
  if (jsPromptMsg != null) {
    AlertDialog(
      onDismissRequest = { jsPromptPending?.cancel(); jsPromptPending = null; jsPromptMsg = null },
      title = { Text(":globe: 웹앱 입력", fontWeight = FontWeight.Bold, color = CG) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(jsPromptMsg ?: "", color = CW)
          OutlinedTextField(value = jsPromptInput, onValueChange = { jsPromptInput = it }, singleLine = false, maxLines = 4, modifier = Modifier.fillMaxWidth())
        }
      },
      confirmButton = {
        Button(onClick = { jsPromptPending?.confirm(jsPromptInput); jsPromptPending = null; jsPromptMsg = null }) { Text("확인") }
      },
      dismissButton = {
        TextButton(onClick = { jsPromptPending?.cancel(); jsPromptPending = null; jsPromptMsg = null }) { Text("취소") }
      }
    )
  }

 AndroidView(
  factory = { c -> WebView(c).apply {
   wvRef = this
   layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
   setLayerType(View.LAYER_TYPE_NONE, null)
   isFocusable = true
   isFocusableInTouchMode = true
   setOnTouchListener { v, ev ->
    if (ev.actionMasked == MotionEvent.ACTION_DOWN || ev.actionMasked == MotionEvent.ACTION_MOVE) {
     v.parent?.requestDisallowInterceptTouchEvent(true)
    }
    false
   }
   settings.apply {
    javaScriptEnabled = true
    domStorageEnabled = true
    mediaPlaybackRequiresUserGesture = false
    allowFileAccess = false
    allowContentAccess = true
    useWideViewPort = true
    loadWithOverviewMode = true
    builtInZoomControls = false
    displayZoomControls = false
    mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
   }
   addJavascriptInterface(WebAppNativeBridge(ctx.applicationContext), "ProLauncher")
   webChromeClient = object : WebChromeClient() {
    override fun onConsoleMessage(cm: android.webkit.ConsoleMessage): Boolean {
     if (cm.messageLevel() == android.webkit.ConsoleMessage.MessageLevel.ERROR) {
      val msg = cm.message().orEmpty().trim()
      if (msg.isNotEmpty() && !msg.contains("favicon.ico")) errCb("Line ${cm.lineNumber()}: $msg")
     }
     return super.onConsoleMessage(cm)
    }
    override fun onJsAlert(view: WebView?, url: String?, message: String?, result: JsResult?): Boolean {
     jsPendingRes?.cancel()
     jsPendingRes = result; jsDialogConfirm = false; jsDialogMsg = message.orEmpty()
     return true
    }
    override fun onJsConfirm(view: WebView?, url: String?, message: String?, result: JsResult?): Boolean {
     jsPendingRes?.cancel()
     jsPendingRes = result; jsDialogConfirm = true; jsDialogMsg = message.orEmpty()
     return true
    }
      override fun onJsPrompt(view: WebView?, url: String?, message: String?, defaultValue: String?, result: JsPromptResult?): Boolean {
        jsPromptPending?.cancel()
        jsPromptPending = result; jsPromptMsg = message.orEmpty(); jsPromptInput = defaultValue.orEmpty()
        return true
      }
      override fun onShowFileChooser(webView: WebView?, filePathCallback: ValueCallback<Array<Uri>>?, fileChooserParams: FileChooserParams?): Boolean {
        runCatching { pendingFileCb?.onReceiveValue(null) }
        pendingFileCb = filePathCallback
        return runCatching {
          val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            if (fileChooserParams?.mode == FileChooserParams.MODE_OPEN_MULTIPLE) {
              putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
            }
          }
          fileChooserLauncher.launch(intent)
          true
        }.getOrElse {
          runCatching { pendingFileCb?.onReceiveValue(null) }
          pendingFileCb = null
          false
        }
      }
   }
   webViewClient = WebViewClient()
  } },
  modifier = modifier,
  update = { wv ->
   if (lastHtml != htmlCode || lastTick != reloadTick) {
    lastHtml = htmlCode; lastTick = reloadTick
    wv.loadDataWithBaseURL("https://app.prolauncher.local/", injectRuntimeGuardHtml(htmlCode), "text/html", "UTF-8", null)
   }
  }
 )
}

fun webAppPkgOf(id: Long): String = "webapp://$id"

fun isWebAppPinnedHome(ctx: Context, id: Long): Boolean {
 val favs = ctx.getSharedPreferences("pl_ai_v2_prefs", Context.MODE_PRIVATE).getStringSet("fav_pkgs", emptySet()) ?: emptySet()
 return favs.contains(webAppPkgOf(id))
}
fun buildFuzzyHtmlRegex(needle: String): Regex? {
 val toks = needle.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
 if (toks.isEmpty() || needle.trim().length < 8) return null
 val pat = buildString {
  toks.forEachIndexed { idx, tk ->
   if (idx > 0) {
    val pv = toks[idx - 1].last(); val nx = tk.first()
    append(if ((pv.isLetterOrDigit() || pv == '_') && (nx.isLetterOrDigit() || nx == '_')) "\\s+" else "\\s*")
   }
   append(Regex.escape(tk))
  }
 }
 return runCatching { Regex(pat) }.getOrNull()
}
fun applyWebAppPatch(orig: String, raw: String): Pair<String, Int> {
 val cl = raw.substringBefore("\n\n⏱️").substringBefore("\n⏱️").removeSuffix(" ▍").trim()
 val rx = Regex("<{3,7}\\s*SEARCH[^\\n]*\\n([\\s\\S]*?)\\n={3,7}[^\\n]*\\n([\\s\\S]*?)\\n>{3,7}\\s*REPLACE", RegexOption.IGNORE_CASE)
 var res = orig; var h = 0
 rx.findAll(cl).forEach { m ->
  val s = m.groupValues[1]; val r = m.groupValues[2]; val st = s.trim()
  if (s.isNotEmpty() && res.contains(s)) { res = res.replaceFirst(s, r); h++ }
  else if (st.length >= 6 && res.contains(st)) { res = res.replaceFirst(st, r.trim()); h++ }
  else {
   val fz = buildFuzzyHtmlRegex(st)?.find(res)
   if (fz != null) { res = res.replaceRange(fz.range, r.trim()); h++ }
  }
 }
 return res to h
}

fun toggleWebAppPinnedHome(ctx: Context, id: Long, title: String, icon: String = ":globe:"): Boolean {
 val repo = LauncherRepository(ctx)
 val pkg = webAppPkgOf(id)
 val lbl = "${icon.ifBlank { ":globe:" }} $title"
 repo.toggleFavorite(pkg, lbl)
 packageChangeTick++
 return repo.getFavoritePackages().contains(pkg)
}

@Composable
fun PinnedWebAppRunnerOverlay(appId: Long, onClose: () -> Unit, onEditInStudio: (Long) -> Unit) {
 val ctx = LocalContext.current
 val aiCfg = remember { loadAiCfg(ctx) }
 val ui = rememberUi(aiCfg.uiScale)
 val app = remember(appId) { loadWebApps(ctx).find { it.id == appId } }
 var reloadTick by remember { mutableStateOf(0) }
 Column(Modifier.fillMaxSize().background(CBG).padding(horizontal = ui.hPad, vertical = ui.vPad), verticalArrangement = Arrangement.spacedBy(6.dp)) {
  Row(Modifier.fillMaxWidth(), SB, CV) {
   Text("${app?.icon?.ifBlank { ":globe:" } ?: ":globe:"} ${app?.title ?: "웹앱"}", fontSize = ui.titleSp, fontWeight = FontWeight.Bold, color = CW, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
   Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp), verticalAlignment = CV) {
    ChipBtn(":refresh: 새로고침", false, CW) { reloadTick++ }
    ChipBtn(":wrench: 편집", false, CA) {
     ctx.getSharedPreferences("pl_ai_v4_custom", Context.MODE_PRIVATE).edit()
      .putLong("webapp_active_id_v1", appId)
      .putString("webapp_active_title_v1", app?.title ?: "웹앱")
      .putString("webapp_active_code_v1", app?.htmlCode ?: STARTER_HTML)
      .apply()
     onEditInStudio(appId)
    }
    ChipBtn(":close: 홈으로", true, CG) { onClose() }
   }
  }
  Surface(color = CS, shape = RoundedCornerShape(12.dp), border = BorderStroke(0.9.dp, CG.copy(alpha = 0.65f)), modifier = Modifier.weight(1f).fillMaxWidth()) {
   LiveWebAppRunner(app?.htmlCode ?: STARTER_HTML, reloadTick, Modifier.fillMaxSize())
  }
 }
}
