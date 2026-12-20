package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicatorDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.local.PlaylistSummary
import com.example.data.local.SongEntity
import com.example.data.model.SortOrder
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.LocalEchoXExtendedColors
import com.example.ui.theme.LocalIsMiuixUi
import com.example.ui.theme.MissingArtContainerDark
import com.example.ui.theme.MissingArtContainerLight
import com.example.ui.theme.MissingArtIconGray
import com.example.ui.theme.rememberReducedMotion
import top.yukonga.miuix.kmp.theme.MiuixTheme
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

val LocalSongLaunchOriginRecorder = staticCompositionLocalOf<((Rect?) -> Unit)?> { null }

/**
 * Material 3 Expressive (MD3E) silhouette shapes for song artwork morphing on track changes.
 */
enum class Md3ExpressiveArtShapeType {
    SCALLOP_COOKIE,
    CLOVER_FOUR_LEAF,
    SUNNY_BURST,
    SOFT_HEX_COOKIE,
    PILL_SQUIRCLE,
    TRI_FLOWER
}

private fun evaluateMd3ShapeRadius(type: Md3ExpressiveArtShapeType, theta: Float): Float = when (type) {
    Md3ExpressiveArtShapeType.SCALLOP_COOKIE ->
        0.905f + 0.095f * abs(cos(5f * theta)).pow(0.75f)
    Md3ExpressiveArtShapeType.CLOVER_FOUR_LEAF ->
        0.79f + 0.21f * cos(4f * theta)
    Md3ExpressiveArtShapeType.SUNNY_BURST ->
        0.87f + 0.13f * cos(12f * theta)
    Md3ExpressiveArtShapeType.SOFT_HEX_COOKIE ->
        0.85f + 0.15f * abs(cos(3f * theta)).pow(0.75f)
    Md3ExpressiveArtShapeType.PILL_SQUIRCLE -> {
        val c = abs(cos(theta)).pow(3.2f)
        val s = abs(sin(theta)).pow(3.2f)
        (0.95f / (c + s).pow(1f / 3.2f)).coerceIn(0.75f, 1f)
    }
    Md3ExpressiveArtShapeType.TRI_FLOWER ->
        0.82f + 0.18f * cos(3f * theta - (PI / 2f).toFloat())
}

/**
 * Animated Shape that smoothly morphs between two MD3E silhouette profiles.
 */
class Md3ExpressiveMorphShape(
    private val fromType: Md3ExpressiveArtShapeType,
    private val toType: Md3ExpressiveArtShapeType,
    private val progress: Float
) : Shape {
    override fun createOutline(
        size: androidx.compose.ui.geometry.Size,
        layoutDirection: androidx.compose.ui.unit.LayoutDirection,
        density: androidx.compose.ui.unit.Density
    ): androidx.compose.ui.graphics.Outline {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val rx = size.width / 2f
        val ry = size.height / 2f
        val t = progress.coerceIn(0f, 1f)
        val steps = 160
        val path = Path()
        for (i in 0..steps) {
            val theta = (2.0 * PI * i / steps).toFloat()
            val rFrom = evaluateMd3ShapeRadius(fromType, theta)
            val rTo = evaluateMd3ShapeRadius(toType, theta)
            val scale = rFrom * (1f - t) + rTo * t
            val x = cx + rx * scale * cos(theta)
            val y = cy + ry * scale * sin(theta)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return androidx.compose.ui.graphics.Outline.Generic(path)
    }
}

/**
 * M3 Expressive scalloped flower / cloud silhouette shape for the Expressive Now Playing artwork.
 */
fun ScallopFlowerShape(
    lobes: Int = 10,
    depthRatio: Float = 0.088f
): Shape = GenericShape { size, _ ->
    val cx = size.width / 2f
    val cy = size.height / 2f
    val rx = size.width / 2f
    val ry = size.height / 2f
    val steps = 180
    for (i in 0..steps) {
        val theta = (2.0 * PI * i / steps).toFloat()
        val wave = abs(cos(lobes * theta / 2f)).pow(0.75f)
        val scale = (1f - depthRatio) + depthRatio * wave
        val x = cx + rx * scale * cos(theta)
        val y = cy + ry * scale * sin(theta)
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

/**
 * Material 3 Expressive morphing-shape contained loading indicator backed by
 * [ContainedLoadingIndicator] from Material 3 Expressive (`LoadingIndicatorSamples.kt`).
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveLoadingIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
    progress: (() -> Float)? = null,
    containerColor: Color = LoadingIndicatorDefaults.containedContainerColor,
    indicatorColor: Color = LoadingIndicatorDefaults.containedIndicatorColor
) {
    val reducedMotion = rememberReducedMotion()
    when {
        progress != null -> {
            ContainedLoadingIndicator(
                progress = { progress().coerceIn(0f, 1f) },
                modifier = modifier.size(size),
                containerColor = containerColor,
                indicatorColor = indicatorColor
            )
        }
        reducedMotion -> {
            ContainedLoadingIndicator(
                progress = { 0f },
                modifier = modifier.size(size),
                containerColor = containerColor,
                indicatorColor = indicatorColor
            )
        }
        else -> {
            ContainedLoadingIndicator(
                modifier = modifier.size(size),
                containerColor = containerColor,
                indicatorColor = indicatorColor
            )
        }
    }
}

/**
 * Displays album cover art or a simple gray music note placeholder when no cover photo exists.
 */
@Composable
fun AlbumArtwork(
    artUri: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(10.dp),
    iconSize: Dp = 26.dp,
    decodeSizePx: Int? = 240
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f || isSystemInDarkTheme()
    val fallbackBg = if (isDark) MissingArtContainerDark else MissingArtContainerLight

    Box(
        modifier = modifier
            .clip(shape)
            .background(fallbackBg),
        contentAlignment = Alignment.Center
    ) {
        if (artUri.isNullOrBlank()) {
            SimpleGrayMusicNote(iconSize = iconSize, contentDescription = contentDescription)
        } else {
            val context = LocalContext.current
            var imageLoaded by remember(artUri) { mutableStateOf(false) }
            val imageRequest = remember(context, artUri, decodeSizePx) {
                ImageRequest.Builder(context)
                    .data(artUri)
                    .apply {
                        if (decodeSizePx != null && decodeSizePx > 0) {
                            size(decodeSizePx)
                        }
                    }
                    .crossfade(140)
                    .build()
            }
            if (!imageLoaded) {
                SimpleGrayMusicNote(iconSize = iconSize, contentDescription = null)
            }
            AsyncImage(
                model = imageRequest,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                onSuccess = { imageLoaded = true },
                onError = { imageLoaded = false },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun SimpleGrayMusicNote(
    iconSize: Dp,
    contentDescription: String?
) {
    Icon(
        imageVector = Icons.Rounded.MusicNote,
        contentDescription = contentDescription,
        tint = MissingArtIconGray,
        modifier = Modifier.size(iconSize)
    )
}

/**
 * Three-dots corner dropdown menu modeled after the reference screenshot:
 * Header "Sort order" followed by single-select rows with left label and right RadioButton.
 */
@Composable
fun SortOrderDropdownMenu(
    expanded: Boolean,
    currentSortOrder: SortOrder,
    onSelectSortOrder: (SortOrder) -> Unit,
    onDismiss: () -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .widthIn(min = 236.dp, max = 268.dp)
            .testTag("sort_order_dropdown")
    ) {
        Text(
            text = "Sort order",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        )

        SortOrder.entries.forEach { order ->
            val selected = order == currentSortOrder
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onSelectSortOrder(order)
                        onDismiss()
                    }
                    .minimumInteractiveComponentSize()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
                    .testTag("sort_option_${order.name.lowercase()}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = order.label,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(16.dp))
                RadioButton(
                    selected = selected,
                    onClick = null,
                    colors = RadioButtonDefaults.colors(
                        selectedColor = MaterialTheme.colorScheme.primary,
                        unselectedColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }
}

/**
 * Material 3 Expressive connected toggle button group with shape-morphing active states
 * and spring-physics transitions aligned with m3.material.io.
 */
@Composable
fun <T> ExpressiveConnectedButtonGroup(
    items: List<T>,
    selectedItem: T,
    labelProvider: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTagProvider: ((T) -> String)? = null,
    selectedContainerColor: Color = MaterialTheme.colorScheme.primary,
    selectedContentColor: Color = MaterialTheme.colorScheme.onPrimary,
    unselectedContainerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    unselectedContentColor: Color = MaterialTheme.colorScheme.onSurface
) {
    val reducedMotion = rememberReducedMotion()
    val isMiuix = LocalIsMiuixUi.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { alpha = if (enabled) 1f else 0.42f },
        horizontalArrangement = Arrangement.spacedBy(if (isMiuix) 6.dp else 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEachIndexed { index, item ->
            val selected = item == selectedItem
            val interactionSource = remember { MutableInteractionSource() }
            val pressed by interactionSource.collectIsPressedAsState()

            val outerRadius = if (isMiuix) 12.dp else 24.dp
            val innerRestingRadius = when {
                isMiuix -> 12.dp
                selected -> 24.dp
                pressed -> 16.dp
                else -> 8.dp
            }
            val startCorner by animateDpAsState(
                targetValue = if (index == 0) outerRadius else innerRestingRadius,
                animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
                label = "connectedStartCorner"
            )
            val endCorner by animateDpAsState(
                targetValue = if (index == items.lastIndex) outerRadius else innerRestingRadius,
                animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
                label = "connectedEndCorner"
            )
            val containerColor by animateColorAsState(
                targetValue = if (selected) selectedContainerColor else unselectedContainerColor,
                animationSpec = ExpressiveMotion.snappyTween(200, reducedMotion = reducedMotion),
                label = "connectedBg"
            )
            val contentColor by animateColorAsState(
                targetValue = if (selected) selectedContentColor else unselectedContentColor,
                animationSpec = ExpressiveMotion.snappyTween(200, reducedMotion = reducedMotion),
                label = "connectedFg"
            )
            val pressScale by animateFloatAsState(
                targetValue = if (pressed && enabled) 0.96f else 1f,
                animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
                label = "connectedScale"
            )
            val pressAlpha by animateFloatAsState(
                targetValue = if (pressed && enabled) 0.85f else 1f,
                animationSpec = ExpressiveMotion.snappyTween(140, reducedMotion = reducedMotion),
                label = "connectedAlpha"
            )

            val shape = RoundedCornerShape(
                topStart = startCorner,
                bottomStart = startCorner,
                topEnd = endCorner,
                bottomEnd = endCorner
            )

            Surface(
                shape = shape,
                color = containerColor,
                modifier = Modifier
                    .weight(if (selected && !isMiuix) 1.08f else 1f)
                    .height(if (isMiuix) 42.dp else 48.dp)
                    .minimumInteractiveComponentSize()
                    .graphicsLayer {
                        scaleX = pressScale
                        scaleY = pressScale
                        alpha = pressAlpha
                    }
                    .clip(shape)
                    .semantics { role = Role.RadioButton }
                    .clickable(
                        enabled = enabled,
                        interactionSource = interactionSource,
                        indication = androidx.compose.material3.ripple(),
                        onClick = { onSelect(item) }
                    )
                    .let { mod ->
                        val tag = testTagProvider?.invoke(item)
                        if (tag != null) mod.testTag(tag) else mod
                    }
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                    Text(
                        text = labelProvider(item),
                        style = if (items.size >= 4) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = contentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

private val SongCardDefaultShape = RoundedCornerShape(18.dp)
private val SongCardActiveShape = RoundedCornerShape(24.dp)
private val SongCardPressedShape = RoundedCornerShape(26.dp)
private val SongRowArtShape = RoundedCornerShape(10.dp)

@Composable
fun SongListItem(
    song: SongEntity,
    isPlayingCurrent: Boolean,
    isActivelyPlaying: Boolean,
    onClick: () -> Unit,
    onPlayNext: () -> Unit,
    onAddToQueue: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToPlaylist: () -> Unit,
    modifier: Modifier = Modifier,
    extraMenuActionLabel: String? = null,
    onExtraMenuAction: (() -> Unit)? = null,
    onEditTrackInfo: ((SongEntity) -> Unit)? = null
) {
    var menuExpanded by remember { mutableStateOf(false) }
    var showDetailsDialog by remember { mutableStateOf(false) }
    var itemCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val originRecorder = LocalSongLaunchOriginRecorder.current
    val extendedColors = LocalEchoXExtendedColors.current
    val reducedMotion = rememberReducedMotion()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val customBg = LocalCustomBackgroundConfig.current
    val isMiuix = LocalIsMiuixUi.current
    val cardBg = if (isPlayingCurrent) {
        if (customBg.isActive) {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = (customBg.cardOpacity + 0.16f).coerceIn(0.32f, 0.95f))
        } else {
            MaterialTheme.colorScheme.secondaryContainer
        }
    } else {
        extendedColors.songCardBg
    }
    val cardBorder = when {
        customBg.isActive -> androidx.compose.foundation.BorderStroke(
            width = 0.75.dp,
            color = Color.White.copy(alpha = if (isPlayingCurrent) 0.28f else 0.14f)
        )
        isMiuix -> androidx.compose.foundation.BorderStroke(
            width = 0.5.dp,
            color = MiuixTheme.colorScheme.dividerLine.copy(alpha = 0.55f)
        )
        else -> null
    }
    val cardShape = when {
        isMiuix -> RoundedCornerShape(14.dp)
        pressed -> SongCardPressedShape
        isPlayingCurrent -> SongCardActiveShape
        else -> SongCardDefaultShape
    }
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "songCardScale"
    )

    Surface(
        shape = cardShape,
        color = cardBg,
        border = cardBorder,
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned { itemCoords = it }
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
                alpha = if (pressed) 0.90f else 1f
            }
            .clip(cardShape)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = {
                    val coords = itemCoords
                    originRecorder?.invoke(
                        if (coords != null && coords.isAttached) coords.boundsInRoot() else null
                    )
                    onClick()
                }
            )
            .minimumInteractiveComponentSize()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(contentAlignment = Alignment.Center) {
                AlbumArtwork(
                    artUri = song.artUri,
                    contentDescription = "Cover art for ${song.title}",
                    modifier = Modifier.size(44.dp),
                    shape = SongRowArtShape,
                    iconSize = 22.dp,
                    decodeSizePx = 192
                )
                if (isPlayingCurrent) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(SongRowArtShape)
                            .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.45f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = if (isActivelyPlaying) "Now playing" else "Paused",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (isPlayingCurrent) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (isPlayingCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = song.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Box {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable { menuExpanded = true }
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = extendedColors.songCardMoreBg,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = "More options for ${song.title}",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    DropdownMenuItem(
                        text = { Text("Play next") },
                        leadingIcon = { Icon(Icons.AutoMirrored.Rounded.PlaylistPlay, contentDescription = null) },
                        onClick = {
                            menuExpanded = false
                            onPlayNext()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Add to queue") },
                        leadingIcon = { Icon(Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = null) },
                        onClick = {
                            menuExpanded = false
                            onAddToQueue()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(if (song.isFavorite) "Remove favorite" else "Add to favorites") },
                        leadingIcon = {
                            Icon(
                                if (song.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = null
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onToggleFavorite()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Add to playlist") },
                        leadingIcon = { Icon(Icons.AutoMirrored.Rounded.PlaylistAdd, contentDescription = null) },
                        onClick = {
                            menuExpanded = false
                            onAddToPlaylist()
                        }
                    )
                    if (onEditTrackInfo != null) {
                        DropdownMenuItem(
                            text = { Text("Search / Edit Track Info") },
                            leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onEditTrackInfo(song)
                            }
                        )
                    }
                    if (extraMenuActionLabel != null && onExtraMenuAction != null) {
                        DropdownMenuItem(
                            text = { Text(extraMenuActionLabel) },
                            onClick = {
                                menuExpanded = false
                                onExtraMenuAction()
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("Track info") },
                        leadingIcon = { Icon(Icons.Rounded.Info, contentDescription = null) },
                        onClick = {
                            menuExpanded = false
                            showDetailsDialog = true
                        }
                    )
                }
            }
        }
    }

    if (showDetailsDialog) {
        SongDetailsDialog(song = song, onDismiss = { showDetailsDialog = false })
    }
}

@Composable
fun SongDetailsDialog(song: SongEntity, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(song.title, maxLines = 2, overflow = TextOverflow.Ellipsis) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                DetailRow("Artist", song.artist)
                DetailRow("Album", song.album)
                if (song.albumArtist.isNotBlank()) DetailRow("Album artist", song.albumArtist)
                if (song.composer.isNotBlank()) DetailRow("Composer", song.composer)
                if (song.year > 0) DetailRow("Year", song.year.toString())
                DetailRow("Duration", formatDuration(song.durationMs))
                DetailRow("Folder", song.folderName)
                DetailRow("Format", song.mimeType)
                if (song.sizeBytes > 0L) {
                    val mb = song.sizeBytes / (1024.0 * 1024.0)
                    DetailRow("File size", String.format(Locale.US, "%.2f MB", mb))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun AddToPlaylistDialog(
    song: SongEntity,
    playlists: List<PlaylistSummary>,
    onSelectPlaylist: (PlaylistSummary) -> Unit,
    onCreateNewPlaylist: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var newName by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add to playlist") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                playlists.forEach { playlist ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelectPlaylist(playlist)
                                onDismiss()
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(playlist.name, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "${playlist.songCount} songs",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("Or new playlist name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = newName.isNotBlank(),
                onClick = {
                    onCreateNewPlaylist(newName.trim())
                    onDismiss()
                }
            ) {
                Text("Create & Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

fun formatDuration(durationMs: Long): String {
    val totalSeconds = (durationMs / 1000L).coerceAtLeast(0L)
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%d:%02d", minutes, seconds)
    }
}
