package com.tt.friction

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tt.friction.data.FrictionItem
import com.tt.friction.data.FrictionLog
import com.tt.friction.data.ItemDraft
import com.tt.friction.ui.screens.AutomateScreen
import com.tt.friction.ui.screens.HomeScreen
import com.tt.friction.ui.screens.InsightsScreen
import com.tt.friction.ui.screens.ItemEditorSheet
import com.tt.friction.ui.theme.FrictionTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** 在真实设备上渲染各个页面，检查最关键的操作路径。 */
@RunWith(AndroidJUnit4::class)
class FrictionUiTest {

    @get:Rule
    val rule = createComposeRule()

    private val mail = FrictionItem(1, "整理邮件", "工作", 15, automatable = true, createdAt = 0)
    private val report = FrictionItem(2, "合并表格", "数据处理", 30, automatable = true, createdAt = 0)
    private val bills = FrictionItem(3, "缴纳水电费", "家务", 10, automatable = false, createdAt = 0)

    private fun show(
        hostState: SnackbarHostState = SnackbarHostState(),
        content: @Composable () -> Unit,
    ) {
        rule.setContent {
            FrictionTheme {
                Scaffold(snackbarHost = { SnackbarHost(hostState) }) { padding ->
                    Box(Modifier.padding(padding)) { content() }
                }
            }
        }
    }

    @Test
    fun home_showsItemAndLogThatShareTheSameId() {
        // 回归测试：事项和记录的 id 都是 1 时，首页不能崩溃。
        val logs = listOf(FrictionLog(1, mail.id, 15, System.currentTimeMillis()))
        show {
            HomeScreen(
                items = listOf(mail),
                logs = logs,
                snackbarHostState = SnackbarHostState(),
                onLog = { 1L },
                onUndo = {},
                onEditLog = { _, _ -> },
                onSave = { _, _ -> },
                onDelete = {},
            )
        }
        rule.onAllNodesWithText("整理邮件").assertCountEquals(2)
        rule.onAllNodesWithText("整理邮件")[1].assertIsDisplayed()
        rule.onNodeWithText("最近记录").assertIsDisplayed()
    }

    @Test
    fun home_tapItem_logsItOnce() {
        var logged: FrictionItem? = null
        show {
            HomeScreen(
                items = listOf(mail),
                logs = emptyList(),
                snackbarHostState = SnackbarHostState(),
                onLog = {
                    logged = it
                    1L
                },
                onUndo = {},
                onEditLog = { _, _ -> },
                onSave = { _, _ -> },
                onDelete = {},
            )
        }
        rule.onAllNodesWithText("整理邮件")[0].performClick()
        rule.waitUntil(5_000) { logged != null }
        assertEquals(mail, logged)
    }

    @Test
    fun home_tapItem_showsUndoPrompt() {
        val host = SnackbarHostState()
        show(host) {
            HomeScreen(
                items = listOf(mail),
                logs = emptyList(),
                snackbarHostState = host,
                onLog = { 1L },
                onUndo = {},
                onEditLog = { _, _ -> },
                onSave = { _, _ -> },
                onDelete = {},
            )
        }
        rule.onAllNodesWithText("整理邮件")[0].performClick()
        rule.waitUntil(5_000) {
            rule.onAllNodesWithText("已记录", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithText("撤销").assertIsDisplayed()
    }

    @Test
    fun home_tapLog_editsItsMinutes() {
        var changed: Pair<Long, Int>? = null
        val logs = listOf(FrictionLog(7, mail.id, 15, System.currentTimeMillis()))
        show {
            HomeScreen(
                items = listOf(mail),
                logs = logs,
                snackbarHostState = SnackbarHostState(),
                onLog = { 1L },
                onUndo = {},
                onEditLog = { log, minutes -> changed = log.id to minutes },
                onSave = { _, _ -> },
                onDelete = {},
            )
        }
        rule.onAllNodesWithText("整理邮件")[1].performClick()
        rule.onNodeWithText("这次用了多久？").assertIsDisplayed()
        rule.onNodeWithText("+").performClick()
        rule.onNodeWithText("保存").performClick()
        rule.waitUntil(5_000) { changed != null }
        assertEquals(7L to 20, changed)
    }

    @Test
    fun insights_rendersSummaryChartAndRanking() {
        val now = System.currentTimeMillis()
        val logs = listOf(
            FrictionLog(1, mail.id, 15, now),
            FrictionLog(2, report.id, 30, now - 3_600_000),
        )
        show { InsightsScreen(items = listOf(mail, report), logs = logs) }
        rule.onNodeWithText("对比上周").assertIsDisplayed()
        rule.onNodeWithText("类别分布").assertIsDisplayed()
        rule.onNodeWithText("最耗时的摩擦").assertIsDisplayed()
        rule.onNodeWithText("合并表格").assertIsDisplayed()
    }

    @Test
    fun automate_marksFrequentWasteAsPriority() {
        val now = System.currentTimeMillis()
        val logs = (1..3).map { FrictionLog(it.toLong(), mail.id, 15, now - it * 60_000L) }
        show {
            AutomateScreen(
                items = listOf(mail, bills),
                logs = logs,
                onToggle = { _, _ -> },
                onEdit = { _, _ -> },
                onDelete = {},
            )
        }
        rule.onNodeWithText("值得交给 AI 或脚本").assertIsDisplayed()
        rule.onNodeWithText("优先").assertIsDisplayed()
        rule.onNodeWithText("缴纳水电费").assertIsDisplayed()
    }

    @Test
    fun automate_switch_reportsNewValue() {
        var changed: Pair<Long, Boolean>? = null
        show {
            AutomateScreen(
                items = listOf(mail, bills),
                logs = emptyList(),
                onToggle = { item, value -> changed = item.id to value },
                onEdit = { _, _ -> },
                onDelete = {},
            )
        }
        val switches = rule.onAllNodes(isToggleable())
        assertEquals(2, switches.fetchSemanticsNodes().size)
        switches[1].performClick()
        rule.waitUntil(5_000) { changed != null }
        assertEquals(bills.id to true, changed)
    }

    @Test
    fun editor_newItem_savesDraft() {
        var saved: ItemDraft? = null
        show {
            ItemEditorSheet(
                item = null,
                onDismiss = {},
                onSave = { saved = it },
                onDelete = null,
            )
        }
        rule.onNode(hasSetTextAction()).performTextInput("写周报")
        rule.onNodeWithText("+").performClick()
        rule.onNodeWithText("保存").performClick()
        rule.waitUntil(5_000) { saved != null }
        assertEquals("写周报", saved?.title)
        assertEquals(20, saved?.defaultMinutes)
        assertEquals(false, saved?.automatable)
    }

    @Test
    fun editor_blankTitle_cannotSave() {
        var saved: ItemDraft? = null
        show {
            ItemEditorSheet(
                item = null,
                onDismiss = {},
                onSave = { saved = it },
                onDelete = null,
            )
        }
        rule.onNodeWithText("保存").performClick()
        assertNull(saved)
    }

    @Test
    fun home_emptyState_offersToCreate() {
        show {
            HomeScreen(
                items = emptyList(),
                logs = emptyList(),
                snackbarHostState = SnackbarHostState(),
                onLog = { 1L },
                onUndo = {},
                onEditLog = { _, _ -> },
                onSave = { _, _ -> },
                onDelete = {},
            )
        }
        rule.onNodeWithText("还没有摩擦事项").assertIsDisplayed()
        assertTrue(rule.onAllNodesWithText("新建").fetchSemanticsNodes().isNotEmpty())
    }
}
