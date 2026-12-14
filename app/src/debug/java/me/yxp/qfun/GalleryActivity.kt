package me.yxp.qfun

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import me.yxp.qfun.ui.components.molecules.FloatingLiquidTabs
import me.yxp.qfun.ui.core.theme.QFunTheme
import me.yxp.qfun.ui.pages.plugin.*
import me.yxp.qfun.ui.pages.settings.*
import me.yxp.qfun.ui.viewmodel.PluginListUiState
import me.yxp.qfun.ui.viewmodel.UpdateLogState

class GalleryActivity : ComponentActivity() {
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        enableEdgeToEdge()
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setShowWhenLocked(true)
        setTurnScreenOn(true)
        val page = intent.getIntExtra("screen", 1)

        val categories = listOf("消息" to listOf("消息防撤回", "消息复读", "精确消息时间", "取消回复时自动 @"),
            "群聊" to listOf("群打卡", "屏蔽全体提醒", "简洁群管菜单"),
            "其他" to listOf("自动续火", "一键点赞", "移除表情回应")).map { (name, list) ->
                CategoryData(name, list.map { FunctionData(it, it, "", it in listOf("消息防撤回","消息复读","取消回复时自动 @","群打卡","简洁群管菜单"), true, false) })
            }
        val local = listOf(
            LocalPluginData("a", "每日早安", "1.1", "QFun", "每天 08:00 发送问候", true, true, true),
            LocalPluginData("b", "关键词回复", "1.0", "QFun", "收到指定关键词时自动回复", true, true),
            LocalPluginData("c", "定时提醒", "1.0", "QFun", "在设定的时间发送提醒", false, false)
        )
        val online = PluginListUiState.Success(local.map {
            OnlinePluginData(it.id, it.name, "1.2", it.author, it.description, 42, "2026-12-15",
                if (it.hasUpdate) PluginInstallState.Update else PluginInstallState.Install)
        })
        setContent {
            androidx.compose.runtime.LaunchedEffect(page) {
                kotlinx.coroutines.delay(3000L)
                capture(page)
            }
            QFunTheme(false) {
                val backdrop = rememberLayerBackdrop()
                val route = remember {
                    ScriptRoute().apply {
                        open(listOf("", "", "", "local", "online", "logs", "settings", "import", "detail", "access")[page], "a")
                    }
                }
                Box(Modifier.fillMaxSize().background(QFunTheme.colors.background).navigationBarsPadding()) {
                    Box(Modifier.fillMaxSize().layerBackdrop(backdrop)
                            .background(QFunTheme.colors.background).padding(bottom = 80.dp).clipToBounds()) {
                        when (page) {
                            1 -> HostOverview(categories, 2, { _, _ -> }, {}, null, {}, {}, {})
                            2 -> SettingsScreen(
            categories = categories,
            searchResults = emptyList(),
            searchQuery = "",
            onQueryChange = { _ -> },
            isSearchActive = false,
            onSearchActiveChange = { _ -> },
            versionInfo = "1.3.5",
            themeMode = 0,
            isDarkTheme = false,
            onThemeToggle = {},
            onImportConfig = {},
            onExportConfig = {},
            onDexRefindClick = {},
            onFunctionToggle = { _, _ -> },
            onFunctionClick = { _ -> },
            onGithubClick = {},
            onTelegramClick = {},
            onGroupClick = {},
            onDonateClick = {},
            activeConfigKey = null,
            onDismissDialog = {},
            showUpdateLogDialog = false,
            updateLogState = UpdateLogState(),
            onUpdateLogClick = {},
            onDismissUpdateLog = {},
            isNeedRestart = false,
            onRestartStateChange = {},
            onBackClick = {},
                            )
                            else -> PluginScreen(
            route = route,
            localPlugins = local,
            onlineUiState = online,
            isLocalRefreshing = false,
            isOnlineRefreshing = false,
            themeMode = 0,
            isDarkTheme = false,
            onThemeToggle = {},
            onBackClick = {},
            onCreatePlugin = {},
            onDocsClick = {},
            onRefreshLocal = {},
            onRefreshOnline = {},
            onPluginRunToggle = { _, _ -> },
            onPluginAutoLoadToggle = { _, _ -> },
            onPluginUpdate = { _ -> },
            onPluginDelete = { _ -> },
            onPluginReload = { _ -> },
            onPluginUpload = { _ -> },
            onPluginDownload = { _ -> },
            onPickIcon = {},
            onPluginEntryClick = {},
            showCreateDialog = false,
            onDismissCreateDialog = {},
            onConfirmCreatePlugin = { _, _, _, _ -> },
            showSuccessDialog = false,
            createdPluginPath = "",
            onDismissSuccessDialog = {},
            isSearchActive = false,
            onSearchActiveChange = { _ -> },
            searchQuery = "",
            onQueryChange = { _ -> },
                            )
                        }
                    }
                    FloatingLiquidTabs(listOf("首页","功能","脚本"), (page-1).coerceAtMost(2), {}, backdrop,
                        Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp))
                }
            }
        }
    }

    private fun capture(page: Int) {
        val view = window.decorView
        if (view.width == 0 || view.height == 0) {
            view.postDelayed({ capture(page) }, 700L)
            return
        }
        val bitmap = android.graphics.Bitmap.createBitmap(view.width, view.height, android.graphics.Bitmap.Config.ARGB_8888)
        android.view.PixelCopy.request(window, bitmap, { result ->
            if (result == android.view.PixelCopy.SUCCESS) {
                val tmp = java.io.File(filesDir, "preview.tmp")
                tmp.outputStream().use { bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
                tmp.renameTo(java.io.File(filesDir, "page$page.png"))
            } else view.postDelayed({ capture(page) }, 700L)
        }, android.os.Handler(mainLooper))
    }
}
