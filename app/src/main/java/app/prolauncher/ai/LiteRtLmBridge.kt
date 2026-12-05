package app.prolauncher.ai
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.runtime.*
import com.google.ai.edge.litertlm.*
import kotlinx.coroutines.*
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import java.util.concurrent.Executors

object LiteRtLmBridge {
 private val singleDisp = Executors.newSingleThreadExecutor { r -> Thread(r, "pl-litert").apply { isDaemon = true } }.asCoroutineDispatcher()
 private val engLock = Any()
 private var engine: Engine? = null; private var loadedPath = ""; private var loadedBe = ""; private var loadedCtx = 0
 private var embEngine: EmbeddingEngine? = null; private var embLoadedPath = ""
 @Volatile private var activeConv: Conversation? = null
 var modelName by mutableStateOf("미연결"); var modelMb by mutableStateOf(0L)
 var embedModelName by mutableStateOf("미연결"); var embedModelMb by mutableStateOf(0L)
 var backendPref by mutableStateOf("CPU"); var enginePref by mutableStateOf("AUTO"); var activeBackendLabel by mutableStateOf("대기")
 var isLoaded by mutableStateOf(false); var isEmbedLoaded by mutableStateOf(false)

 fun initPrefs(ctx: Context) {
  val sp = ctx.applicationContext.getSharedPreferences("pl_ai_v2_prefs", Context.MODE_PRIVATE)
  backendPref = "CPU"
  enginePref = sp.getString("local_engine_pref", "AUTO") ?: "AUTO"
  refreshDetected()
 }
 fun setBackendPref(ctx: Context, p: String) { backendPref = "CPU"; ctx.applicationContext.getSharedPreferences("pl_ai_v2_prefs", 0).edit().putString("litert_backend_pref", "CPU").apply() }
 fun setEnginePref(ctx: Context, p: String) { val n = when (p.uppercase(Locale.US)) { "LITERT" -> "LITERT"; "GGUF" -> "GGUF"; else -> "AUTO" }; enginePref = n; ctx.applicationContext.getSharedPreferences("pl_ai_v2_prefs", 0).edit().putString("local_engine_pref", n).apply() }
 fun findLocalLiteRt(): File? = listOf(File(baseFilesDir(), "litert_models"), File(baseFilesDir(), "llm_models"), baseFilesDir()).flatMap { it.listFiles()?.toList() ?: emptyList() }.filter { it.isFile && it.length() > 1048576L && (it.name.endsWith(".litertlm", true) || it.name.endsWith(".task", true)) && !isEmbedModelName(it.name) }.maxByOrNull { it.lastModified() }
 fun findLocalEmbedLiteRt(): File? = File(baseFilesDir(), "litert_embed_models").listFiles()?.filter { it.isFile && it.length() > 1048576L && (it.name.endsWith(".litertlm", true) || it.name.endsWith(".task", true)) }?.maxByOrNull { it.lastModified() }
 fun refreshDetected() = runCatching {
  val f = findLocalLiteRt(); if (f != null) { modelName = f.name; modelMb = f.length() / 1048576L } else { modelName = "미연결"; modelMb = 0L }
  val ef = findLocalEmbedLiteRt(); if (ef != null) { embedModelName = ef.name; embedModelMb = ef.length() / 1048576L } else { embedModelName = "미연결"; embedModelMb = 0L }
 }
 fun abortCurrent() { runCatching { activeConv?.cancelProcess() } }
 fun releaseEmbedNow() {
  val ee = synchronized(engLock) { val o = embEngine; embEngine = null; embLoadedPath = ""; isEmbedLoaded = false; o }
  runCatching { ee?.close() }
 }
 fun releaseNow() {
  abortCurrent()
  val (c, e, ee) = synchronized(engLock) {
   val oldC = activeConv; activeConv = null
   val oldE = engine; engine = null
   val oldEe = embEngine; embEngine = null; embLoadedPath = ""
   loadedPath = ""; loadedBe = ""; loadedCtx = 0
   isLoaded = false; isEmbedLoaded = false; activeBackendLabel = "대기"
   Triple(oldC, oldE, oldEe)
  }
  runCatching { c?.close() }
  runCatching { e?.close() }
  runCatching { ee?.close() }
 }
 fun clearModels(ctx: Context): String {
  appCtxRef = ctx.applicationContext; releaseNow(); var b = 0L
  listOf("litert_models", "litert_embed_models").forEach { dn -> File(ctx.applicationContext.filesDir, dn).listFiles()?.forEach { b += it.length(); runCatching { it.delete() } } }
  embedVecCache.clear(); refreshDetected()
  return "🗑️ LiteRT-LM 채팅·임베딩 모델 비우기 완료 (${b / 1048576L}MB 확보)"
 }

 suspend fun importModelUri(ctx: Context, uri: Uri): String = withContext(Dispatchers.IO) {
  appCtxRef = ctx.applicationContext; var name = "gemma4_e2b.litertlm"
  runCatching { ctx.contentResolver.query(uri, null, null, null, null)?.use { c -> val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME); if (idx >= 0 && c.moveToFirst()) name = c.getString(idx) } }
  if (isEmbedModelName(name)) return@withContext importEmbedModelUri(ctx, uri)
  val safe = (if (name.endsWith(".litertlm", true) || name.endsWith(".task", true)) name else "$name.litertlm").replace(Regex("[^a-zA-Z0-9가-힣._-]"), "_")
  val dir = File(ctx.applicationContext.filesDir, "litert_models").apply { mkdirs() }
  withContext(singleDisp) { releaseNow() }; dir.listFiles()?.forEach { runCatching { it.delete() } }
  val target = File(dir, safe)
  val ok = runCatching { ctx.contentResolver.openInputStream(uri)?.use { i -> FileOutputStream(target).use { o -> i.copyTo(o) } }; target.exists() && target.length() > 1048576L }.getOrDefault(false)
  if (!ok) { runCatching { target.delete() }; return@withContext "⚠️ 유효한 .litertlm 파일이 아닙니다." }
  refreshDetected(); "✅ LiteRT-LM 채팅 모델 등록 완료! [${target.name.take(22)} · ${target.length() / 1048576L}MB · ${backendPref} 우선]"
 }

 suspend fun importEmbedModelUri(ctx: Context, uri: Uri): String = withContext(Dispatchers.IO) {
  appCtxRef = ctx.applicationContext; var name = "embeddinggemma2.litertlm"
  runCatching { ctx.contentResolver.query(uri, null, null, null, null)?.use { c -> val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME); if (idx >= 0 && c.moveToFirst()) name = c.getString(idx) } }
  val safe = (if (name.endsWith(".litertlm", true) || name.endsWith(".task", true)) name else "$name.litertlm").replace(Regex("[^a-zA-Z0-9가-힣._-]"), "_")
  val dir = File(ctx.applicationContext.filesDir, "litert_embed_models").apply { mkdirs() }
  withContext(singleDisp) { releaseEmbedNow() }; dir.listFiles()?.forEach { runCatching { it.delete() } }
  val target = File(dir, safe)
  val ok = runCatching { ctx.contentResolver.openInputStream(uri)?.use { i -> FileOutputStream(target).use { o -> i.copyTo(o) } }; target.exists() && target.length() > 1048576L }.getOrDefault(false)
  if (!ok) { runCatching { target.delete() }; return@withContext "⚠️ 유효한 임베딩 .litertlm 파일이 아닙니다." }
  embedVecCache.clear(); refreshDetected()
  val tv = embedText("임베딩젬마2 점검", true)
  val mb = target.length() / 1048576L
  if (tv != null) "✅ LiteRT 임베딩젬마2 활성! [${target.name.take(20)} · ${mb}MB · ${tv.size}차원]" else "✅ LiteRT 임베딩 등록됨 [${target.name.take(20)} · ${mb}MB]"
 }

 private fun ensureEmbedLocked(f: File): EmbeddingEngine? {
  val p = f.absolutePath
  synchronized(engLock) { if (embEngine != null && embLoadedPath == p) return embEngine }
  releaseEmbedNow(); val cDir = appCtxRef?.cacheDir?.absolutePath
  val order = listOf("CPU")
  for (be in order) {
   val ee = runCatching { EmbeddingEngine(EmbeddingEngineConfig(modelPath = p, backend = Backend.CPU(), cacheDir = cDir)).also { it.initialize() } }.getOrNull()
   if (ee != null) {
    synchronized(engLock) { embEngine = ee; embLoadedPath = p; isEmbedLoaded = true; embedModelName = f.name; embedModelMb = f.length() / 1048576L }
    return ee
   }
  }
  return null
 }

 suspend fun embedText(rawText: String, isQuery: Boolean, docTitle: String = "문서"): FloatArray? {
  val ef = findLocalEmbedLiteRt() ?: return null
  val clean = rawText.replace("\n", " ").trim().take(if (isQuery) 260 else 420)
  if (clean.isEmpty()) return null
  val formatted = if (isQuery) "task: search result | query: $clean" else "title: ${docTitle.ifBlank { "none" }} | text: $clean"
  val cKey = "lrt_${ef.name}_${ef.length()}_${isQuery}_${formatted.hashCode()}"
  embedVecCache[cKey]?.let { return it }
  lastModelUseMs = System.currentTimeMillis(); llmMutex.lock()
  try {
   return withContext(singleDisp) {
    val ee = ensureEmbedLocked(ef) ?: return@withContext null
    val rawV = runCatching { ee.computeEmbedding(listOf(InputData.Text(formatted)), EmbeddingOptions(normalize = true, insertSpecialTokens = true)).embedding }.getOrNull()
    if (rawV != null && rawV.isNotEmpty()) {
     val nv = normVec(rawV)
     if (embedVecCache.size > 768) embedVecCache.clear()
     embedVecCache[cKey] = nv; nv
    } else null
   }
  } finally { lastModelUseMs = System.currentTimeMillis(); llmMutex.unlock() }
 }

 @OptIn(ExperimentalApi::class)
 private fun ensureEngineLocked(f: File, reqCtx: Int): Pair<Engine?, String> {
  val want = backendPref; val p = f.absolutePath; val c = reqCtx.coerceIn(1024, 32768)
  synchronized(engLock) {
   if (engine != null && loadedPath == p && loadedBe == want && loadedCtx == c) return engine to activeBackendLabel
  }
  val oldE = synchronized(engLock) { val o = engine; engine = null; loadedPath = ""; loadedBe = ""; loadedCtx = 0; isLoaded = false; activeBackendLabel = "대기"; o }
  runCatching { oldE?.close() }
  val cDir = appCtxRef?.cacheDir?.absolutePath
  for (be in listOf("CPU")) {
   val eng = runCatching { Engine(EngineConfig(modelPath = p, backend = Backend.CPU(), maxNumTokens = c, cacheDir = cDir)).also { it.initialize() } }.getOrNull()
   if (eng != null) {
    synchronized(engLock) { engine = eng; loadedPath = p; loadedBe = want; loadedCtx = c; isLoaded = true; activeBackendLabel = be; modelName = f.name; modelMb = f.length() / 1048576L }
    return eng to be
   }
  }
  return null to "실패"
 }

 suspend fun generate(f: File, sysP: String, history: List<ChatMsg>, userMsg: String, onStream: ((String) -> Unit)? = null, genId: Long = 0L, temp: Float = 0.6f, ctxSize: Int = 4096, maxTok: Int = 2048, histTurns: Int = 2): String? {
  lastModelUseMs = System.currentTimeMillis(); llmMutex.lock()
  try {
   return withContext(singleDisp) {
    val effMax = (if (thinkOn) thinkMaxTok else maxTok).coerceIn(256, 16384); val effCtx = maxOf(ctxSize, effMax + 512).coerceIn(1024, 32768)
    val (eng, usedBe) = ensureEngineLocked(f, effCtx); if (eng == null) return@withContext null
    val hasRag = sysP.contains("\n\n[참고")
    val baseSys = (if (hasRag) sysP.substringBefore("\n\n[참고") else sysP).trim().take(420)
    val ragRaw = if (hasRag) "[참고" + sysP.substringAfter("\n\n[참고") else ""
    val ragBudget = ((effCtx - effMax - 384).coerceAtLeast(600) * 2).coerceIn(1400, 12000)
    val ragBlock = ragRaw.take(ragBudget).trim()
    val hLim = (histTurns.coerceIn(0, 20)) * 2
    val hist = if (hLim <= 0) "" else history.takeLast(hLim).joinToString("\n") { (if (it.isUser) "이전질문: " else "이전답변: ") + it.text.substringBefore("\n\n⏱️").substringBefore("\n⏱️").replace("▍", "").take(140) }
    val sysFinal = if (ragBlock.isNotEmpty()) "$baseSys\n아래 [참고 자료]의 내용을 최우선 근거로 삼아 한국어로 정확히 답변하세요." else baseSys
    val promptMsg = buildString {
     if (hist.isNotBlank()) { append("[최근 대화 맥락]\n").append(hist).append("\n\n") }
     if (ragBlock.isNotEmpty()) { append(ragBlock).append("\n\n[질문]\n") }
     append(userMsg)
    }
    val ragBadge = buildString { if (ragBlock.contains("[실시간 날씨")) append(" · 🌤️날씨"); if (ragBlock.contains("[실시간 웹 검색")) append(" · 🌐웹검색"); if (ragBlock.contains("내 메모")) append(" · 🗂️RAG") }
    val convCfg = ConversationConfig(systemInstruction = Contents.of(sysFinal), samplerConfig = SamplerConfig(topK = 40, topP = 0.95, temperature = temp.coerceIn(0.05f, 1.2f).toDouble()), thinkingConfig = ThinkingConfig(enableThinking = thinkOn), maxOutputToken = effMax)
    var conv: Conversation? = null; val sb = StringBuilder(); val thSb = StringBuilder(); var chunks = 0; var tStart = System.currentTimeMillis(); var lastMs = 0L; var loopCut = false
    try {
     conv = eng.createConversation(convCfg); activeConv = conv
     conv.sendMessageAsync(promptMsg).collect { msg ->
      if (genId != 0L && genId != activeGenId) { runCatching { conv.cancelProcess() }; throw CancellationException("aborted") }
      val thCh = msg.channels["thought"] ?: msg.channels["thinking"] ?: msg.channels.values.firstOrNull { it.isNotEmpty() } ?: ""
      val ch = msg.toString()
      if (thCh.isNotEmpty() || ch.isNotEmpty()) {
       if (chunks == 0) tStart = System.currentTimeMillis(); chunks++
       if (thCh.isNotEmpty()) thSb.append(thCh)
       if (ch.isNotEmpty()) sb.append(ch)
       if (repPenalty > 1.01f && chunks % 6 == 0) {
        if (sb.length > 90) {
         val (lp, trimmed) = detectRepetitionLoop(sb.toString(), repPenalty)
         if (lp) { loopCut = true; sb.setLength(0); sb.append(trimmed); runCatching { conv.cancelProcess() }; throw CancellationException("rep_loop") }
        } else if (sb.isEmpty() && thSb.length > 120) {
         val (lp, trimmed) = detectRepetitionLoop(thSb.toString(), repPenalty)
         if (lp) { loopCut = true; thSb.setLength(0); thSb.append(trimmed); runCatching { conv.cancelProcess() }; throw CancellationException("rep_loop") }
        }
       }
       if (streamOn && onStream != null) {
        val now = System.currentTimeMillis()
        if (now - lastMs >= 30L || ch.contains('\n') || thCh.contains('\n')) {
         lastMs = now; val el = ((now - tStart).coerceAtLeast(50L)) / 1000f
         val comb = if (thSb.isNotEmpty()) "<think>" + thSb.toString() + (if (sb.isNotEmpty()) "</think>" + sb.toString() else "") else sb.toString()
         val disp = formatStreamText(comb, false)
         if (disp.isNotBlank()) runCatching { onStream.invoke(disp + "\n\n⏱️ %.1f ch/s · LiteRT-%s%s · ctx %d".format(Locale.US, chunks / el, usedBe, ragBadge, effCtx)) }
        }
       }
      }
     }
    } catch (_: CancellationException) {} catch (_: Throwable) { if (sb.isEmpty() && thSb.isEmpty()) return@withContext null } finally { if (activeConv === conv) activeConv = null; runCatching { conv?.close() } }
    lastModelUseMs = System.currentTimeMillis()
    val finalRaw = if (thSb.isNotEmpty()) "<think>" + thSb.toString() + "</think>" + sb.toString() else sb.toString()
    val cl = cleanThink(finalRaw.trim(), baseSys).takeIf { it.isNotBlank() } ?: return@withContext null
    val loopTag = if (loopCut) " · 🛡️반복차단" else ""
    val fin = cl + "\n\n⏱️ %.1f초 · LiteRT-%s%s%s · ctx %d · 기억 %d대화".format(Locale.US, ((System.currentTimeMillis() - tStart).coerceAtLeast(50L)) / 1000f, usedBe, ragBadge, loopTag, effCtx, histTurns)
    if (streamOn && onStream != null) runCatching { onStream.invoke(fin) }; fin
   }
  } finally { lastModelUseMs = System.currentTimeMillis(); llmMutex.unlock() }
 }
}
