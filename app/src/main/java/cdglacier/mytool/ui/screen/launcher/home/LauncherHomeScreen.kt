package cdglacier.mytool.ui.screen.launcher.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cdglacier.mytool.data.repository.AppRepository
import cdglacier.mytool.ui.component.AppIcon
import cdglacier.mytool.ui.component.AppIconUiModel
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlin.math.abs

@EntryPoint
@InstallIn(SingletonComponent::class)
interface AppRepositoryEntryPoint {
    fun appRepository(): AppRepository
}

@Composable
fun LauncherHomeRoute(
    onNavigateToRecent: () -> Unit,
    onNavigateToInitialSearch: () -> Unit,
    viewModel: LauncherHomeViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val appRepository = remember {
        EntryPointAccessors.fromApplication(
            context.applicationContext,
            AppRepositoryEntryPoint::class.java,
        ).appRepository()
    }
    LauncherHomeScreen(
        uiState = uiState,
        iconLoader = appRepository::loadIcon,
        onSlotTap = viewModel::onSlotTap,
        onSlotLongPress = viewModel::onSlotLongPress,
        onPickerQueryChange = viewModel::onPickerQueryChange,
        onPickerSelect = viewModel::onPickerSelect,
        onPickerDismiss = viewModel::onPickerDismiss,
        onSwipeLeft = onNavigateToRecent,
        onSwipeDown = onNavigateToInitialSearch,
    )
}

@OptIn(ExperimentalComposeUiApi::class, ExperimentalFoundationApi::class)
@Composable
fun LauncherHomeScreen(
    uiState: LauncherHomeUiState,
    iconLoader: (String) -> android.graphics.drawable.Drawable?,
    onSlotTap: (Int) -> Unit,
    onSlotLongPress: (Int) -> Unit,
    onPickerQueryChange: (String) -> Unit,
    onPickerSelect: (String) -> Unit,
    onPickerDismiss: () -> Unit,
    onSwipeLeft: () -> Unit,
    onSwipeDown: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                var totalDx = 0f
                var totalDy = 0f
                detectDragGestures(
                    onDragStart = { totalDx = 0f; totalDy = 0f },
                    onDragEnd = {
                        val threshold = 120f
                        if (abs(totalDx) > abs(totalDy)) {
                            if (-totalDx > threshold) onSwipeLeft()
                        } else {
                            if (totalDy > threshold) onSwipeDown()
                        }
                    },
                    onDragCancel = {},
                    onDrag = { _, drag ->
                        totalDx += drag.x
                        totalDy += drag.y
                    },
                )
            },
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            itemsIndexed(uiState.favoriteSlots) { index, app ->
                FavoriteSlot(
                    label = app?.label.orEmpty(),
                    packageName = app?.packageName,
                    iconLoader = iconLoader,
                    onTap = { onSlotTap(index) },
                    onLongPress = { onSlotLongPress(index) },
                )
            }
        }
    }

    val picker = uiState.picker
    if (picker != null) {
        AlertDialog(
            onDismissRequest = onPickerDismiss,
            confirmButton = {
                TextButton(onClick = onPickerDismiss) { Text("キャンセル") }
            },
            title = { Text("アプリを選択") },
            text = {
                Column {
                    OutlinedTextField(
                        value = picker.query,
                        onValueChange = onPickerQueryChange,
                        placeholder = { Text("絞り込み") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(picker.filtered) { app ->
                            Box(
                                modifier = Modifier.combinedClickable(
                                    onClick = { onPickerSelect(app.packageName) },
                                    onLongClick = {},
                                ),
                            ) {
                                AppIcon(
                                    uiModel = AppIconUiModel(app.packageName, app.label),
                                    iconLoader = iconLoader,
                                )
                            }
                        }
                    }
                }
            },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FavoriteSlot(
    label: String,
    packageName: String?,
    iconLoader: (String) -> android.graphics.drawable.Drawable?,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onTap,
                onLongClick = onLongPress,
            ),
    ) {
        if (packageName != null) {
            AppIcon(
                uiModel = AppIconUiModel(packageName, label),
                iconLoader = iconLoader,
            )
        } else {
            Text(
                text = "+",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
