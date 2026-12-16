package cdglacier.mytool.ui.component

import android.graphics.drawable.Drawable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.compose.material3.MaterialTheme

data class AppIconUiModel(
    val packageName: String,
    val label: String,
)

@Composable
fun AppIcon(
    uiModel: AppIconUiModel,
    iconLoader: (String) -> Drawable?,
    modifier: Modifier = Modifier,
    showLabel: Boolean = true,
) {
    var painter by remember(uiModel.packageName) { mutableStateOf<Painter?>(null) }
    LaunchedEffect(uiModel.packageName) {
        val drawable = iconLoader(uiModel.packageName)
        painter = drawable?.toBitmap(96, 96)?.asImageBitmap()?.let { BitmapPainter(it) }
    }
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
            painter?.let {
                androidx.compose.foundation.Image(painter = it, contentDescription = uiModel.label)
            }
        }
        if (showLabel) {
            Text(
                text = uiModel.label,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}
