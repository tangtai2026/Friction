package com.tt.friction

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.tt.friction.ui.screens.AutomateScreen
import com.tt.friction.ui.screens.HomeScreen
import com.tt.friction.ui.screens.InsightsScreen
import com.tt.friction.ui.theme.FrictionTheme
import com.tt.friction.ui.theme.Green
import com.tt.friction.ui.theme.GreenContainer
import com.tt.friction.ui.theme.InkSoft

class MainActivity : ComponentActivity() {
    private val viewModel: FrictionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FrictionTheme {
                FrictionApp(viewModel)
            }
        }
    }
}

private enum class Tab(val label: String, val icon: ImageVector) {
    Record("记录", Icons.Default.Home),
    Insights("洞察", Icons.Default.DateRange),
    Automate("自动化", Icons.Default.Build),
}

@Composable
fun FrictionApp(viewModel: FrictionViewModel) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var tab by remember { mutableStateOf(Tab.Record) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
                Tab.entries.forEach { entry ->
                    NavigationBarItem(
                        selected = tab == entry,
                        onClick = { tab = entry },
                        icon = { Icon(entry.icon, contentDescription = entry.label) },
                        label = { Text(entry.label) },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = GreenContainer,
                            selectedIconColor = Green,
                            selectedTextColor = MaterialTheme.colorScheme.onSurface,
                            unselectedIconColor = InkSoft,
                            unselectedTextColor = InkSoft,
                        ),
                    )
                }
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (tab) {
                Tab.Record -> HomeScreen(
                    items = state.items,
                    logs = state.logs,
                    snackbarHostState = snackbarHostState,
                    onLog = { viewModel.log(it.id, it.defaultMinutes) },
                    onUndo = { viewModel.deleteLog(it) },
                onEditLog = { log, minutes -> viewModel.updateLogMinutes(log.id, minutes) },
                    onSave = viewModel::saveItem,
                    onDelete = viewModel::deleteItem,
                )
                Tab.Insights -> InsightsScreen(items = state.items, logs = state.logs)
                Tab.Automate -> AutomateScreen(
                    items = state.items,
                    logs = state.logs,
                    onToggle = viewModel::setAutomatable,
                    onEdit = { item, draft -> viewModel.saveItem(item, draft) },
                    onDelete = viewModel::deleteItem,
                )
            }
        }
    }
}
