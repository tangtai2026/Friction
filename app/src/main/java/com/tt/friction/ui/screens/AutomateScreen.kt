package com.tt.friction.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.tt.friction.data.FrictionItem
import com.tt.friction.data.FrictionLog
import com.tt.friction.data.ItemDraft
import com.tt.friction.data.ItemStat
import com.tt.friction.data.startOfWeek
import com.tt.friction.data.statsByItem
import com.tt.friction.ui.components.CategoryDot
import com.tt.friction.ui.components.FrictionCard
import com.tt.friction.ui.components.ScreenHeader
import com.tt.friction.ui.components.SectionTitle
import com.tt.friction.ui.components.formatMinutes
import com.tt.friction.ui.theme.Green
import com.tt.friction.ui.theme.GreenDark
import com.tt.friction.ui.theme.onGreenContainer
import com.tt.friction.ui.theme.greenContainer
import kotlinx.coroutines.launch

/** 本周至少浪费这么多分钟、发生这么多次，就值得优先自动化。 */
private const val PRIORITY_MIN_MINUTES = 30
private const val PRIORITY_MIN_COUNT = 3

@Composable
fun AutomateScreen(
    items: List<FrictionItem>,
    logs: List<FrictionLog>,
    onToggle: suspend (FrictionItem, Boolean) -> Unit,
    onEdit: suspend (FrictionItem, ItemDraft) -> Unit,
    onDelete: suspend (Long) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var editorTarget by remember { mutableStateOf<FrictionItem?>(null) }

    val weekStart = startOfWeek(System.currentTimeMillis())
    val weekly = statsByItem(logs.filter { it.occurredAt >= weekStart }, items).associateBy { it.item.id }
    val candidates = items.filter { it.automatable }.sortedByDescending { weekly[it.id]?.minutes ?: 0 }
    val others = items.filter { !it.automatable }.sortedByDescending { weekly[it.id]?.minutes ?: 0 }
    val reclaimable = candidates.sumOf { weekly[it.id]?.minutes ?: 0 }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { ScreenHeader("自动化") }
        item {
            FrictionCard(Modifier.fillMaxWidth(), containerColor = greenContainer()) {
                Text("每周可回收", style = MaterialTheme.typography.titleSmall, color = onGreenContainer())
                Spacer(Modifier.height(4.dp))
                Text("$reclaimable", style = MaterialTheme.typography.displaySmall, color = GreenDark)
                Text("分钟", style = MaterialTheme.typography.labelLarge, color = onGreenContainer())
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "已标记「可自动化」的摩擦，本周共花掉这么多时间。把它们交给脚本或 AI，就能省回来。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item { SectionTitle("值得交给 AI 或脚本", "按本周浪费的时间排序") }
        if (candidates.isEmpty()) {
            item {
                FrictionCard(Modifier.fillMaxWidth()) {
                    Text(
                        text = "还没有自动化候选。在下面把重复性的工作标记为「可自动化」，Friction 会按浪费的时间帮你排序。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            items(candidates, key = { it.id }) { item ->
                ItemRow(
                    item = item,
                    stat = weekly[item.id],
                    onToggle = { value -> scope.launch { onToggle(item, value) } },
                    onEdit = { editorTarget = item },
                )
            }
        }

        if (others.isNotEmpty()) {
            item { SectionTitle("其他摩擦", "打开开关，表示它可以自动化") }
            items(others, key = { it.id }) { item ->
                ItemRow(
                    item = item,
                    stat = weekly[item.id],
                    onToggle = { value -> scope.launch { onToggle(item, value) } },
                    onEdit = { editorTarget = item },
                )
            }
        }
    }

    val target = editorTarget
    if (target != null) {
        ItemEditorSheet(
            item = target,
            onDismiss = { editorTarget = null },
            onSave = { draft ->
                scope.launch {
                    onEdit(target, draft)
                    editorTarget = null
                }
            },
            onDelete = {
                scope.launch {
                    onDelete(target.id)
                    editorTarget = null
                }
            },
        )
    }
}

@Composable
private fun ItemRow(
    item: FrictionItem,
    stat: ItemStat?,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
) {
    val minutes = stat?.minutes ?: 0
    val count = stat?.count ?: 0
    val priority = item.automatable && minutes >= PRIORITY_MIN_MINUTES && count >= PRIORITY_MIN_COUNT
    val secondary = MaterialTheme.colorScheme.onSurfaceVariant

    FrictionCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CategoryDot(item.category)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(item.title, style = MaterialTheme.typography.titleSmall)
                    if (priority) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "优先",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier
                                .background(Green, RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
                Text(
                    text = if (count == 0) "本周没有发生" else "本周 ${formatMinutes(minutes)} · $count 次",
                    style = MaterialTheme.typography.bodySmall,
                    color = secondary,
                )
            }
            Switch(
                checked = item.automatable,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(checkedTrackColor = Green, checkedThumbColor = Color.White),
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (item.automatable) {
                Text(
                    text = suggestionFor(item),
                    style = MaterialTheme.typography.bodySmall,
                    color = secondary,
                    modifier = Modifier.weight(1f),
                )
            } else {
                Spacer(Modifier.weight(1f))
            }
            TextButton(onClick = onEdit) { Text("编辑", color = Green) }
        }
    }
}

private fun suggestionFor(item: FrictionItem): String = when (item.category) {
    "数据处理" -> "规则明确、批量重复，最适合写成脚本。"
    "沟通" -> "试试模板回复、邮件规则或自动转发。"
    "家务" -> "考虑设置固定提醒，或交给定时任务。"
    "工作" -> "把步骤写下来，看看哪一步能交给 AI 或脚本。"
    else -> "拆出重复的步骤，再交给脚本处理。"
}
