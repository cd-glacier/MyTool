package cdglacier.mytool.ui.screen.launcher.initial

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cdglacier.mytool.data.repository.AppRepository
import cdglacier.mytool.domain.usecase.InitialSection
import cdglacier.mytool.ui.component.AppIcon
import cdglacier.mytool.ui.component.AppIconUiModel
import cdglacier.mytool.ui.screen.launcher.home.AppRepositoryEntryPoint
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.launch

@Composable
fun InitialSearchRoute(
    onBack: () -> Unit,
    viewModel: InitialSearchViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val appRepository: AppRepository = remember {
        EntryPointAccessors.fromApplication(
            context.applicationContext,
            AppRepositoryEntryPoint::class.java,
        ).appRepository()
    }
    InitialSearchScreen(
        uiState = uiState,
        iconLoader = appRepository::loadIcon,
        onAppClick = viewModel::onAppClick,
        onBack = onBack,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InitialSearchScreen(
    uiState: InitialSearchUiState,
    iconLoader: (String) -> android.graphics.drawable.Drawable?,
    onAppClick: (String) -> Unit,
    onBack: () -> Unit,
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val headerIndices = remember(uiState.sections) {
        val map = mutableMapOf<String, Int>()
        var index = 0
        uiState.sections.forEach { section ->
            map[section.bucket] = index
            index += 1 + section.apps.size
        }
        map
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("頭文字で検索") },
                navigationIcon = {
                    Text(
                        text = "←",
                        modifier = Modifier.clickable(onClick = onBack).padding(16.dp),
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
            )
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when {
                uiState.isLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                else -> Row(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    ) {
                        uiState.sections.forEach { section ->
                            item(key = "h_${section.bucket}") {
                                SectionHeader(section.bucket)
                            }
                            items(section.apps, key = { it.packageName }) { app ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onAppClick(app.packageName) }
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                ) {
                                    AppIcon(
                                        uiModel = AppIconUiModel(app.packageName, app.label),
                                        iconLoader = iconLoader,
                                        showLabel = false,
                                    )
                                    Text(
                                        text = app.label,
                                        modifier = Modifier.padding(start = 16.dp),
                                        style = MaterialTheme.typography.bodyLarge,
                                    )
                                }
                            }
                        }
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(horizontal = 8.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.Center,
                    ) {
                        uiState.sections.forEach { section ->
                            Text(
                                text = section.bucket,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier
                                    .padding(vertical = 2.dp)
                                    .clickable {
                                        val target = headerIndices[section.bucket] ?: return@clickable
                                        scope.launch { listState.animateScrollToItem(target) }
                                    },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(bucket: String) {
    Text(
        text = bucket,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    )
}
