package com.example.whitelistchecker

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.core.net.toUri
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.whitelistchecker.data.ListsCache
import com.example.whitelistchecker.data.TestHistoryStorage
import com.example.whitelistchecker.ui.theme.WhiteListCheckerTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

object AppRoutes {
    const val HOME = "home"
    const val SETTINGS = "settings"
    const val CHECK_ANY = "check_any"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WhiteListCheckerTheme {
                MainNavApp()
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun MainNavApp() {
    val navController = rememberNavController()
    val navItems = listOf(
        AppRoutes.HOME to "Home",
        AppRoutes.CHECK_ANY to "Check Any"
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("WhiteList Checker") },
                actions = {
                    IconButton(
                        onClick = {
                            navController.navigate(AppRoutes.SETTINGS) {
                                launchSingleTop = true
                            }
                        }
                    ) {
                        Text("⚙", style = MaterialTheme.typography.titleLarge)
                    }
                }
            )
        },
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                navItems.forEach { item ->
                    val selected = currentDestination?.hierarchy?.any { it.route == item.first } == true
                    Button(
                        onClick = {
                            if (currentDestination?.route == AppRoutes.SETTINGS) {
                                navController.popBackStack()
                            } else {
                                navController.navigate(item.first) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (selected) "• ${item.second}" else item.second)
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppRoutes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(AppRoutes.HOME) { HomeScreen() }
            composable(AppRoutes.SETTINGS) { SettingsScreen() }
            composable(AppRoutes.CHECK_ANY) { CheckAnySiteOrIpScreen() }
        }
    }
}

@Composable
fun HomeScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isRunning by rememberSaveable { mutableStateOf(false) }
    var progressText by rememberSaveable { mutableStateOf("") }
    var verdictHeadline by rememberSaveable { mutableStateOf<String?>(null) }
    var details by remember { mutableStateOf<List<SiteCheckUi>>(emptyList()) }
    var expandedWhite by rememberSaveable { mutableStateOf(false) }
    var expandedOutside by rememberSaveable { mutableStateOf(false) }

    val whiteDetails = details.filter { it.group == GROUP_WHITE }
    val outsideDetails = details.filter { it.group == GROUP_BLACK }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Text("Home", style = MaterialTheme.typography.headlineSmall)
        }
        item {
            Button(
                onClick = {
                    scope.launch {
                        isRunning = true
                        verdictHeadline = null
                        progressText = ""
                        details = emptyList()
                        expandedWhite = false
                        expandedOutside = false
                        val summary = runExpressCheck(context) { checked, total ->
                            progressText = "Проверено $checked из $total"
                        }
                        details = summary.details
                        val verdict = calculateVerdict(
                            VerdictInput(
                                whiteAvailablePercent = summary.whiteAvailablePercent,
                                blackBlockedPercent = summary.outsideBlockedPercent,
                                keyWhiteAvailable = summary.keyWhiteAvailable,
                                keyWhiteTotal = summary.keyWhiteTotal
                            )
                        )
                        verdictHeadline = when (verdict.verdict) {
                            VerdictColor.GREEN -> "Ограничения есть"
                            VerdictColor.YELLOW -> "Ограничения частичные/нестабильные"
                            VerdictColor.RED -> "Ограничений интернета нет"
                        }
                        val jsonResult = buildExportJson(summary, verdictHeadline!!)
                        TestHistoryStorage.save(
                            context,
                            timestamp = System.currentTimeMillis(),
                            operator = "Авто",
                            verdict = verdictHeadline!!,
                            jsonResult = jsonResult
                        )
                        isRunning = false
                    }
                },
                enabled = !isRunning,
                modifier = Modifier.width(280.dp)
            ) {
                Text(if (isRunning) "Проверяем…" else "Экспресс-проверка")
            }
        }
        item {
            Button(onClick = { }, modifier = Modifier.width(280.dp)) { Text("Расширенная проверка") }
        }
        item {
            Spacer(modifier = Modifier.height(4.dp))
        }
        if (isRunning) {
            item {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            if (progressText.isNotBlank()) {
                item {
                    Text(progressText, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (verdictHeadline == null && !isRunning) {
                        Text(
                            "Запустите проверку.",
                            style = MaterialTheme.typography.titleMedium
                        )
                    } else if (isRunning) {
                        Text("Проверка…", style = MaterialTheme.typography.titleMedium)
                    } else {
                        Text(
                            verdictHeadline!!,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            "Вердикт ориентировочный. Точная картина зависит от региона, оператора, времени суток и настроек DPI оператора.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    val last = TestHistoryStorage.getLast(context)
                                    if (last != null) {
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, last.jsonResult)
                                            putExtra(Intent.EXTRA_SUBJECT, "WhiteList Checker — ${last.verdict}")
                                        }
                                        context.startActivity(Intent.createChooser(shareIntent, "Экспорт отчёта"))
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Экспорт отчёта (JSON)")
                        }
                    }
                }
            }
        }
        if (details.isNotEmpty()) {
            item {
                OutlinedButton(
                    onClick = { expandedWhite = !expandedWhite },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${if (expandedWhite) "▼" else "▶"}  Белый список — подробнее (${whiteDetails.size})",
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }
            if (expandedWhite) {
                items(whiteDetails, key = { it.targetKey }) { row ->
                    ExpressResultRow(row)
                }
            }
            item { HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp)) }
            item {
                OutlinedButton(
                    onClick = { expandedOutside = !expandedOutside },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${if (expandedOutside) "▼" else "▶"}  Вне белого списка — подробнее (${outsideDetails.size})",
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }
            if (expandedOutside) {
                items(outsideDetails, key = { it.targetKey }) { row ->
                    ExpressResultRow(row)
                }
            }
        }
    }
}

@Composable
private fun ExpressResultRow(item: SiteCheckUi) {
    val okColor = MaterialTheme.colorScheme.primary
    val badColor = MaterialTheme.colorScheme.error
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = item.hostLabel,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = if (item.passed) "✓" else "✗",
            style = MaterialTheme.typography.titleMedium,
            color = if (item.passed) okColor else badColor
        )
    }
}

@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    var customTargets by rememberSaveable { mutableStateOf("") }
    var selectedOperator by rememberSaveable { mutableStateOf("Автоопределение") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall)
        Text("White list preset: Экспресс / Основная / Полная")
        Text("Black list preset: Базовый / Расширенный")
        OutlinedTextField(
            value = customTargets,
            onValueChange = { customTargets = it },
            label = { Text("Свой список (домены / URL / IP)") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = selectedOperator,
            onValueChange = { selectedOperator = it },
            label = { Text("Оператор") },
            modifier = Modifier.fillMaxWidth()
        )
        Text("Переключатели: автообновление списков, предупреждение Wi-Fi/VPN")
        var updateStatus by rememberSaveable { mutableStateOf("") }
        var updating by rememberSaveable { mutableStateOf(false) }
        val scope = rememberCoroutineScope()
        OutlinedButton(
            onClick = {
                scope.launch {
                    updating = true
                    updateStatus = ""
                    val ok = withContext(Dispatchers.IO) {
                        ListsCache.fetchAndSave(context)
                    }
                    updateStatus = if (ok) "Списки обновлены" else "Не удалось (сеть или кеш)"
                    updating = false
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !updating
        ) {
            Text(if (updating) "Обновляем…" else "Обновить списки сейчас")
        }
        if (updateStatus.isNotBlank()) {
            Text(updateStatus, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun CheckAnySiteOrIpScreen() {
    var target by rememberSaveable { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    var resultText by rememberSaveable { mutableStateOf("") }
    var running by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Check Any Site or IP", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(
            value = target,
            onValueChange = { target = it },
            label = { Text("Введите сайт или IP") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                scope.launch {
                    running = true
                    resultText = "Проверяем…"
                    val result = checkSite(target)
                    val mark = if (result.status == CheckStatus.AVAILABLE) "✓" else "✗"
                    resultText = "${hostFromUrl(result.target)}  $mark"
                    running = false
                }
            },
            enabled = target.isNotBlank() && !running
        ) {
            Text(if (running) "Проверяем…" else "Проверить")
        }
        if (resultText.isNotBlank()) {
            Text(resultText, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

private const val GROUP_WHITE = "WHITE"
private const val GROUP_BLACK = "BLACK"

private data class ExpressSummary(
    val whiteAvailable: Int,
    val whiteTotal: Int,
    val outsideAvailable: Int,
    val outsideTotal: Int,
    val keyWhiteAvailable: Int,
    val keyWhiteTotal: Int,
    val whiteAvailablePercent: Int,
    val outsideBlockedPercent: Int,
    val details: List<SiteCheckUi>
)

private data class SiteCheckUi(
    val group: String,
    /** Уникальный ключ для LazyColumn */
    val targetKey: String,
    val hostLabel: String,
    val status: CheckStatus,
    val passed: Boolean
)

private fun buildExportJson(summary: ExpressSummary, verdict: String): String {
    val detailsArr = JSONArray()
    summary.details.forEach { d ->
        detailsArr.put(JSONObject().apply {
            put("group", d.group)
            put("host", d.hostLabel)
            put("passed", d.passed)
        })
    }
    return JSONObject().apply {
        put("timestamp", System.currentTimeMillis())
        put("operator", "Авто")
        put("verdict", verdict)
        put("whiteAvailable", summary.whiteAvailable)
        put("whiteTotal", summary.whiteTotal)
        put("outsideAvailable", summary.outsideAvailable)
        put("outsideTotal", summary.outsideTotal)
        put("details", detailsArr)
    }.toString(2)
}

private fun hostFromUrl(urlOrRaw: String): String {
    return try {
        val normalized = if (urlOrRaw.startsWith("http://") || urlOrRaw.startsWith("https://")) {
            urlOrRaw
        } else {
            "https://$urlOrRaw"
        }
        normalized.toUri().host ?: urlOrRaw
    } catch (_: Exception) {
        urlOrRaw
    }
}

private suspend fun runExpressCheck(
    context: Context,
    onProgress: ((checked: Int, total: Int) -> Unit)? = null
): ExpressSummary {
    val expressWhite = ListsCache.getExpressWhite(context)
    val expressBlack = ListsCache.getExpressBlack(context)
    val total = expressWhite.size + expressBlack.size
    var checked = 0
    val whiteResults = expressWhite.map { url ->
        val r = checkSite(url)
        checked++
        onProgress?.invoke(checked, total)
        r
    }
    val blackResults = expressBlack.map { url ->
        val r = checkSite(url)
        checked++
        onProgress?.invoke(checked, total)
        r
    }
    val detailRows = buildList {
        whiteResults.forEach { result ->
            add(
                SiteCheckUi(
                    group = GROUP_WHITE,
                    targetKey = "${GROUP_WHITE}_${result.target}",
                    hostLabel = hostFromUrl(result.target),
                    status = result.status,
                    passed = result.status == CheckStatus.AVAILABLE
                )
            )
        }
        blackResults.forEach { result ->
            add(
                SiteCheckUi(
                    group = GROUP_BLACK,
                    targetKey = "${GROUP_BLACK}_${result.target}",
                    hostLabel = hostFromUrl(result.target),
                    status = result.status,
                    passed = result.status == CheckStatus.AVAILABLE
                )
            )
        }
    }
    val whiteAvailableCount = whiteResults.count { it.status == CheckStatus.AVAILABLE }
    val outsideAvailableCount = blackResults.count { it.status == CheckStatus.AVAILABLE }
    val outsideBlockedCount = blackResults.count { it.status != CheckStatus.AVAILABLE }
    val keyWhiteSubset = whiteResults.take(7)
    val keyWhiteAvailable = keyWhiteSubset.count { it.status == CheckStatus.AVAILABLE }
    val whitePercent = if (whiteResults.isNotEmpty()) {
        (whiteAvailableCount * 100) / whiteResults.size
    } else {
        0
    }
    val outsideBlockedPercent = if (blackResults.isNotEmpty()) {
        (outsideBlockedCount * 100) / blackResults.size
    } else {
        0
    }
    return ExpressSummary(
        whiteAvailable = whiteAvailableCount,
        whiteTotal = whiteResults.size,
        outsideAvailable = outsideAvailableCount,
        outsideTotal = blackResults.size,
        keyWhiteAvailable = keyWhiteAvailable,
        keyWhiteTotal = keyWhiteSubset.size,
        whiteAvailablePercent = whitePercent,
        outsideBlockedPercent = outsideBlockedPercent,
        details = detailRows
    )
}

@Preview(showBackground = true)
@Composable
fun AppPreview() {
    WhiteListCheckerTheme {
        MainNavApp()
    }
}