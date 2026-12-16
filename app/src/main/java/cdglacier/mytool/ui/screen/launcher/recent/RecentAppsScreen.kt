package cdglacier.mytool.ui.screen.launcher.recent

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cdglacier.mytool.data.repository.AppRepository
import cdglacier.mytool.ui.component.AppIcon
import cdglacier.mytool.ui.component.AppIconUiModel
import cdglacier.mytool.ui.screen.launcher.home.AppRepositoryEntryPoint
import dagger.hilt.android.EntryPointAccessors
import java.text.DateFormat
import java.util.Date

@Composable
fun RecentAppsRoute(
    onBack: () -> Unit,
    viewModel: RecentAppsViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val appRepository: AppRepository = remember {
        EntryPointAccessors.fromApplication(
            context.applicationContext,
            AppRepositoryEntryPoint::class.java,
        ).appRepository()
    }
    LaunchedEffect(Unit) { viewModel.refresh() }
    RecentAppsScreen(
        uiState = uiState,
        iconLoader = appRepository::loadIcon,
        onAppClick = viewModel::onAppClick,
        onOpenUsageSettings = {
            context.startActivity(
                Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        },
        onBack = onBack,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecentAppsScreen(
    uiState: RecentAppsUiState,
    iconLoader: (String) -> android.graphics.drawable.Drawable?,
    onAppClick: (String) -> Unit,
    onOpenUsageSettings: () -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("最近使ったアプリ") },
                navigationIcon = {
                    Text(
                        text = "←",
                        modifier = Modifier
                            .clickable(onClick = onBack)
                            .padding(16.dp),
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
            )
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when {
                uiState.isLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                !uiState.hasPermission -> UsagePermissionPrompt(onOpenUsageSettings)
                uiState.items.isEmpty() -> Text(
                    text = "使用履歴がありません",
                    modifier = Modifier.align(Alignment.Center),
                )
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(uiState.items, key = { it.info.packageName }) { recent ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onAppClick(recent.info.packageName) }
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                        ) {
                            AppIcon(
                                uiModel = AppIconUiModel(recent.info.packageName, recent.info.label),
                                iconLoader = iconLoader,
                                showLabel = false,
                            )
                            Column(modifier = Modifier.padding(start = 16.dp)) {
                                Text(recent.info.label, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    text = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
                                        .format(Date(recent.lastUsed)),
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UsagePermissionPrompt(onOpenUsageSettings: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "「使用履歴へのアクセス」権限が必要です",
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = "設定画面で MyTool を許可してください。",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 8.dp),
        )
        Button(
            onClick = onOpenUsageSettings,
            modifier = Modifier.padding(top = 16.dp),
        ) {
            Text("設定を開く")
        }
    }
}
