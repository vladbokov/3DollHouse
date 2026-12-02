package com.dollhouse.lab.studio

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dollhouse.lab.R
import com.dollhouse.lab.filament.FilamentSurface
import com.dollhouse.lab.filament.applyGesture
import com.dollhouse.lab.filament.rememberRoomOrbitCamera
import com.dollhouse.lab.model.RoomLayout
import com.dollhouse.lab.ui.theme.rememberToyRoomPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RoomStudioScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val roomViewModel: RoomStudioViewModel = viewModel(factory = RoomStudioViewModel.Factory)
    val layout by roomViewModel.layout.collectAsState()
    var orbit by rememberRoomOrbitCamera()
    val palette = rememberToyRoomPalette()
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    val panels: @Composable (RoomLayout, Modifier) -> Unit = { layout, panelModifier ->
        FilamentSurface(
            layout = layout,
            palette = palette,
            orbit = orbit,
            onCameraGesture = { pan, zoom -> orbit = orbit.applyGesture(pan, zoom) },
            modifier = panelModifier,
        )
        RoomPlan(
            layout = layout,
            palette = palette,
            onMoveFurniture = roomViewModel::moveFurniture,
            onMoveEnd = roomViewModel::saveLayout,
            modifier = panelModifier,
        )
    }

    Column(modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.room_studio_title)) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = stringResource(R.string.action_back),
                    )
                }
            },
            actions = {
                TextButton(onClick = roomViewModel::resetLayout, enabled = layout != null) {
                    Text(stringResource(R.string.action_reset_layout))
                }
            },
        )
        val loadedLayout = layout ?: return@Column
        val contentModifier =
            Modifier.weight(1f)
                .fillMaxWidth()
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(
                        WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom
                    )
                )
        if (isLandscape) {
            Row(contentModifier) { panels(loadedLayout, Modifier.weight(1f).fillMaxHeight()) }
        } else {
            Column(contentModifier) { panels(loadedLayout, Modifier.weight(1f).fillMaxWidth()) }
        }
    }
}
