package com.tt.friction.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tt.friction.data.FrictionItem
import com.tt.friction.data.FrictionLog
import com.tt.friction.data.ItemDraft
import com.tt.friction.data.SpanStat
import com.tt.friction.data.startOfDay
import com.tt.friction.data.startOfWeek
import com.tt.friction.data.spanStat
import com.tt.friction.ui.components.CircleIconButton
import com.tt.friction.ui.components.FrictionCard
import com.tt.friction.ui.components.ScreenHeader
import com.tt.friction.ui.components.SectionTitle
import com.tt.friction.ui.components.formatMinutes
import com.tt.friction.ui.components.formatTime
import com.tt.friction.ui.theme.Green
import com.tt.friction.ui.theme.GreenContainer
import com.tt.friction.ui.theme.categoryColor
import com.tt.friction.ui.theme.categoryContainer
import com.tt.friction.ui.theme.onGreenContainer
import com.tt.friction.ui.theme.greenContainer
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    items: List<FrictionItem>,
    logs: List<FrictionLog>,
    snackbarHostState: SnackbarHostState,
    onLog: suspend (FrictionItem) -> Long,
    onUndo: suspend (Long) -> Unit,
    onEditLog: suspend (FrictionLog, Int) -> Unit,
    onSave: suspend (FrictionItem?, ItemDraft) -> Unit,
    onDelete: suspend (Long) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var showEditor by remember { mutableStateOf(false) }
    var editorTarget by remember { mutableStateOf<FrictionItem?>(null) }

    val now = System.currentTimeMillis()
    val today = spanStat(logs.filter { it.occurredAt >= startOfDay(now) })
    val week = spanStat(logs.filter { it.occurredAt >= startOfWeek(now) })
    val titleOf = remember(items) { items.associate { it.id to it.title } }
    val categoryOf = remember(items) { items.associate { it.id to it.category } }

    suspend fun logOne(item: FrictionItem) {
        val logId = onLog(item)
        val result = snackbarHostState.showSnackbar(
            message = "已记录「${item.title}」${formatMinutes(item.defaultMinutes)}",
            actionLabel = "撤销",
        )
        if (result == SnackbarResult.ActionPerformed) onUndo(logId)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            ScreenHeader("摩擦记录") {
                CircleIconButton(Icons.Default.Add, "新建摩擦") {
                    editorTarget = null
                    showEditor = true
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("今日浪费", today, "今天已记录 ${today.count} 次", Modifier.weight(1f))
                StatCard("本周合计", week, "本周共 ${week.count} 次", Modifier.weight(1f))
            }
        }
        item { SectionTitle("一键记录", "点一下立即记录；长按可修改") }

        if (items.isEmpty()) {
            item { EmptyItems(onAdd = { editorTarget = null; showEditor = true }) }
        } else {
            items(items.chunked(2), key = { "item-${it.first().id}" }) { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { item ->
                        FrictionChip(
                            item = item,
                            modifier = Modifier.weight(1f),
                            onClick = { scope.launch { logOne(item) } },
                            onLongClick = {
                                editorTarget = item
                                showEditor = true
                            },
                        )
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }

        item { SectionTitle("最近记录", if (logs.isEmpty()) null else "点某条记录可以修改时长") }
        if (logs.isEmpty()) {
            item {
                Text(
                    text = "还没有记录。遇到烦心事时，点上面的事项即可。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(logs.take(20), key = { "log-${it.id}" }) { log ->
                LogRow(
                    log = log,
                    title = titleOf[log.itemId] ?: "已删除的事项",
                    category = categoryOf[log.itemId] ?: "其他",
                    onDelete = onDelete,
                    onEditLog = onEditLog,
                )
            }
        }
    }

    if (showEditor) {
        ItemEditorSheet(
            item = editorTarget,
            onDismiss = { showEditor = false },
            onSave = {
                scope.launch {
                    onSave(editorTarget, it)
                    showEditor = false
                }
            },
            onDelete = editorTarget?.let { target ->
                {
                    scope.launch {
                        onDelete(target.id)
                        showEditor = false
                    }
                }
            },
        )
    }
}

@Composable
private fun StatCard(title: String, stat: SpanStat, caption: String, modifier: Modifier = Modifier) {
    FrictionCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(18.dp).background(GreenContainer, CircleShape), contentAlignment = Alignment.Center) {
                Box(Modifier.size(6.dp).background(Green, CircleShape))
            }
            Spacer(Modifier.width(8.dp))
            Text(title, style = MaterialTheme.typography.titleSmall)
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = "${stat.minutes}",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text("分钟", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        Text(caption, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun EmptyItems(onAdd: () -> Unit) {
    FrictionCard(containerColor = greenContainer()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Info, contentDescription = null, tint = Green)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("还没有摩擦事项", style = MaterialTheme.typography.titleSmall, color = onGreenContainer())
                Text(
                    "先把反复浪费你时间的事情加进来，以后一键就能记录。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TextButton(onClick = onAdd) { Text("新建", color = Green) }
        }
    }
}

@Composable
private fun FrictionChip(
    item: FrictionItem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    Surface(
        modifier = modifier.combinedClickable(onClick = onClick, onLongClick = onLongClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(Modifier.padding(14.dp).heightIn(min = 100.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).background(categoryColor(item.category), CircleShape))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(item.category, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text(
                text = formatMinutes(item.defaultMinutes),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun LogRow(
    log: FrictionLog,
    title: String,
    category: String,
    onDelete: suspend (Long) -> Unit,
    onEditLog: suspend (FrictionLog, Int) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val onInk = MaterialTheme.colorScheme.onSurface
    var editing by remember { mutableStateOf(false) }

    Surface(shape = RoundedCornerShape(16.dp), color = categoryContainer(category), onClick = { editing = true }) {
        Row(Modifier.padding(start = 12.dp, top = 10.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = onInk)
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${formatTime(log.occurredAt)} · ${formatMinutes(log.minutes)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = { scope.launch { onDelete(log.id) } }) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "删除这条记录",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    if (editing) {
        var minutes by remember { mutableStateOf(log.minutes) }
        AlertDialog(
            onDismissRequest = { editing = false },
            title = { Text("这次用了多久？") },
            text = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StepButton("−", enabled = minutes > 5, onClick = { minutes -= 5 })
                    Text(
                        text = "$minutes 分钟",
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                    )
                    StepButton("+", enabled = minutes < 240, onClick = { minutes += 5 })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { onEditLog(log, minutes) }
                    editing = false
                }) { Text("保存", color = Green) }
            },
            dismissButton = {
                TextButton(onClick = { editing = false }) { Text("取消") }
            },
        )
    }
}
