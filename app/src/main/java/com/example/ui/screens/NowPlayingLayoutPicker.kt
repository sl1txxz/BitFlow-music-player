/*
 * Visual Now Playing Layout Picker for EchoX.
 *
 * Pager-driven preview picker inspired by Shift
 * (https://github.com/isaiahscape/shift, GPL-3.0).
 */

package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp as floatLerp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.components.AlbumArtwork
import com.example.ui.theme.AlbumArtPalette
import com.example.ui.theme.EchoXHapticAction
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.LocalEchoXHaptics
import com.example.ui.theme.NowPlayingLook
import com.example.ui.theme.rememberReducedMotion
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal fun lookSubtitle(look: NowPlayingLook): String = when (look) {
    NowPlayingLook.DEFAULT -> "Album-tinted gradient, wavy seek bar & inline lyrics"
    NowPlayingLook.EXPRESSIVE -> "Rich palette wash with Playfair Display typography"
    NowPlayingLook.EXPRESSIVE_PLUS -> "Edge-to-edge full-bleed cover fading to pure black"
    NowPlayingLook.CARD_STYLE -> "Modular rounded cards with theme toggle & quick dock"
    NowPlayingLook.EXTERA -> "Wavy scrub bar, rhythm glow & squircle transport controls"
    NowPlayingLook.EDITORIAL -> "Two-tone magazine layout with asymmetric word-pill"
    NowPlayingLook.POSTER -> "Curved bottom rim cover, arc scrubber & right pill rail"
    NowPlayingLook.SHIFT -> "Minimal rounded square cover, hairline scrubber & volume"
    NowPlayingLook.LIQUID_GLASS -> "Full-bleed blurred art with morphing dark & pastel glass"
}

@Composable
internal fun NowPlayingLayoutPickerDialog(
    selectedLook: NowPlayingLook,
    songTitle: String = "Midnight Echo",
    songArtist: String = "BitFlow Studio",
    artUri: String? = null,
    albumArtPalette: AlbumArtPalette? = null,
    onApply: (NowPlayingLook) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        NowPlayingLayoutPickerContent(
            selectedLook = selectedLook,
            songTitle = songTitle,
            songArtist = songArtist,
            artUri = artUri,
            albumArtPalette = albumArtPalette,
            onApply = onApply,
            onDismiss = onDismiss
        )
    }
}

@Composable
private fun NowPlayingLayoutPickerContent(
    selectedLook: NowPlayingLook,
    songTitle: String,
    songArtist: String,
    artUri: String?,
    albumArtPalette: AlbumArtPalette?,
    onApply: (NowPlayingLook) -> Unit,
    onDismiss: () -> Unit
) {
    val looks = NowPlayingLook.entries
    val initialIndex = remember(selectedLook) { looks.indexOf(selectedLook).coerceAtLeast(0) }
    val pagerState = rememberPagerState(initialPage = initialIndex, pageCount = { looks.size })
    val chipListState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val echoXHaptics = LocalEchoXHaptics.current
    val reducedMotion = rememberReducedMotion()
    val scheme = MaterialTheme.colorScheme
    val seedColor = albumArtPalette?.vibrant ?: scheme.primary
    val accentColor = remember(seedColor, scheme.primary) {
        lerp(seedColor, scheme.primary, 0.35f)
    }
    val activeLook = looks[pagerState.currentPage]

    LaunchedEffect(pagerState.currentPage) {
        chipListState.animateScrollToItem(
            index = (pagerState.currentPage - 1).coerceAtLeast(0)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        lerp(scheme.surface, seedColor, 0.14f),
                        scheme.surface
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("layout_picker_dialog")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 12.dp, top = 12.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Now Playing Look",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface
                    )
                    Text(
                        text = "${pagerState.currentPage + 1} of ${looks.size} layouts • Swipe to preview",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = {
                        echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                        onDismiss()
                    },
                    modifier = Modifier.testTag("layout_picker_close")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close layout picker",
                        tint = scheme.onSurfaceVariant
                    )
                }
            }

            // Scrollable pill tabs synced with pager
            LazyRow(
                state = chipListState,
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                itemsIndexed(looks, key = { _, look -> look.name }) { index, look ->
                    val isCurrentPage = pagerState.currentPage == index
                    val isCurrentlyApplied = look == selectedLook
                    val chipBg by animateColorAsState(
                        targetValue = if (isCurrentPage) accentColor else scheme.surfaceContainerHigh,
                        animationSpec = ExpressiveMotion.snappyTween(180, reducedMotion = reducedMotion),
                        label = "pickerTabBg"
                    )
                    val chipFg by animateColorAsState(
                        targetValue = if (isCurrentPage) {
                            if (accentColor.luminance() > 0.45f) Color(0xFF101318) else Color.White
                        } else scheme.onSurface,
                        animationSpec = ExpressiveMotion.snappyTween(180, reducedMotion = reducedMotion),
                        label = "pickerTabFg"
                    )
                    val corner by animateDpAsState(
                        targetValue = if (isCurrentPage) 20.dp else 14.dp,
                        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
                        label = "pickerTabCorner"
                    )
                    Surface(
                        shape = RoundedCornerShape(corner),
                        color = chipBg,
                        border = if (isCurrentlyApplied && !isCurrentPage) {
                            BorderStroke(1.dp, accentColor.copy(alpha = 0.65f))
                        } else null,
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(corner))
                            .semantics { role = Role.Tab }
                            .clickable {
                                echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                scope.launch { pagerState.animateScrollToPage(index) }
                            }
                            .testTag("layout_picker_tab_${look.name.lowercase()}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            if (isCurrentlyApplied) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Active layout",
                                    tint = chipFg,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = look.label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isCurrentPage) FontWeight.Bold else FontWeight.Medium,
                                color = chipFg,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Central swipeable phone-bezel previews
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                val horizontalPeek = if (maxWidth > 520.dp) 120.dp else 62.dp
                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = horizontalPeek, vertical = 8.dp),
                    pageSpacing = 18.dp,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("layout_picker_pager")
                ) { page ->
                    val look = looks[page]
                    val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                    val absOffset = abs(pageOffset).coerceIn(0f, 1f)
                    val targetScale = floatLerp(1f, 0.88f, absOffset)
                    val targetAlpha = floatLerp(1f, 0.56f, absOffset)
                    val isCurrentApplied = look == selectedLook

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = targetScale
                                scaleY = targetScale
                                alpha = targetAlpha
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(30.dp),
                            color = Color.Black,
                            border = BorderStroke(
                                width = if (isCurrentApplied) 2.5.dp else 1.5.dp,
                                color = if (isCurrentApplied) accentColor else scheme.outlineVariant.copy(alpha = 0.7f)
                            ),
                            shadowElevation = if (absOffset < 0.2f) 18.dp else 6.dp,
                            modifier = Modifier
                                .fillMaxHeight()
                                .aspectRatio(9f / 18.5f, matchHeightConstraintsFirst = true)
                                .clickable {
                                    if (pagerState.currentPage != page) {
                                        scope.launch { pagerState.animateScrollToPage(page) }
                                    }
                                }
                                .testTag("layout_picker_card_${look.name.lowercase()}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(4.dp)
                                    .clip(RoundedCornerShape(26.dp))
                            ) {
                                LayoutMiniPreview(
                                    look = look,
                                    songTitle = songTitle,
                                    songArtist = songArtist,
                                    artUri = artUri,
                                    albumArtPalette = albumArtPalette
                                )
                                if (isCurrentApplied) {
                                    Surface(
                                        shape = CircleShape,
                                        color = accentColor,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(10.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = if (accentColor.luminance() > 0.45f) Color(0xFF101318) else Color.White,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = "Active",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (accentColor.luminance() > 0.45f) Color(0xFF101318) else Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Selected look title + short description
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp, vertical = 8.dp)
            ) {
                Text(
                    text = activeLook.label,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = lookSubtitle(activeLook),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Cancel / Apply action row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                        onDismiss()
                    },
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("layout_picker_cancel")
                ) {
                    Text("Cancel", fontWeight = FontWeight.SemiBold)
                }
                val isSameAsCurrent = activeLook == selectedLook
                val applyFg = if (accentColor.luminance() > 0.45f) Color(0xFF101318) else Color.White
                Button(
                    onClick = {
                        echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                        onApply(activeLook)
                        onDismiss()
                    },
                    enabled = !pagerState.isScrollInProgress,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor,
                        contentColor = applyFg
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("layout_picker_apply")
                ) {
                    Text(
                        text = if (isSameAsCurrent) "Keep ${activeLook.label}" else "Apply ${activeLook.label}",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
internal fun LayoutMiniPreview(
    look: NowPlayingLook,
    songTitle: String,
    songArtist: String,
    artUri: String?,
    albumArtPalette: AlbumArtPalette?
) {
    val fallbackScheme = MaterialTheme.colorScheme
    val seed = albumArtPalette?.vibrant ?: fallbackScheme.primary
    val deep = albumArtPalette?.darkSurface ?: lerp(Color(0xFF121216), seed, 0.25f)
    val softTint = lerp(Color(0xFF18181D), seed, 0.42f)

    when (look) {
        NowPlayingLook.POSTER -> MiniPosterPreview(songTitle, songArtist, artUri, seed, deep)
        NowPlayingLook.SHIFT -> MiniShiftPreview(songTitle, songArtist, artUri, seed, deep)
        NowPlayingLook.EDITORIAL -> MiniEditorialPreview(songTitle, songArtist, artUri, seed, deep)
        NowPlayingLook.EXTERA -> MiniExteraPreview(songTitle, songArtist, artUri, seed, deep)
        NowPlayingLook.CARD_STYLE -> MiniCardStylePreview(songTitle, songArtist, artUri, seed, deep)
        NowPlayingLook.EXPRESSIVE_PLUS -> MiniExpressivePlusPreview(songTitle, songArtist, artUri, seed)
        NowPlayingLook.EXPRESSIVE -> MiniDefaultPreview(songTitle, songArtist, artUri, softTint, deep, expressive = true)
        NowPlayingLook.DEFAULT -> MiniDefaultPreview(songTitle, songArtist, artUri, lerp(Color(0xFF231828), seed, 0.3f), Color(0xFF140D19), expressive = false)
        NowPlayingLook.LIQUID_GLASS -> MiniLiquidGlassPreview(songTitle, songArtist, artUri, seed, deep)
    }
}

@Composable
private fun MiniDefaultPreview(
    title: String,
    artist: String,
    artUri: String?,
    top: Color,
    bottom: Color,
    expressive: Boolean
) {
    val pillAccent = if (expressive) lerp(top, Color.White, 0.65f) else Color(0xFFE9D5FF)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(top, bottom)))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Icon(Icons.Rounded.KeyboardArrowDown, null, tint = Color.White.copy(0.8f), modifier = Modifier.size(16.dp))
            Box(Modifier.width(24.dp).height(3.dp).align(Alignment.CenterVertically).clip(CircleShape).background(Color.White.copy(0.35f)))
            Icon(Icons.Rounded.MoreHoriz, null, tint = Color.White.copy(0.8f), modifier = Modifier.size(16.dp))
        }
        AlbumArtwork(
            artUri = artUri,
            contentDescription = null,
            shape = RoundedCornerShape(if (expressive) 20.dp else 14.dp),
            iconSize = 36.dp,
            decodeSizePx = 320,
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .aspectRatio(1f)
        )
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                color = Color.White,
                fontSize = if (expressive) 14.sp else 12.sp,
                fontWeight = FontWeight.Bold,
                fontStyle = if (expressive) FontStyle.Italic else FontStyle.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(artist, color = Color.White.copy(0.72f), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        MiniWavyBar(color = pillAccent)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.Shuffle, null, tint = Color.White.copy(0.6f), modifier = Modifier.size(13.dp))
            Icon(Icons.Rounded.SkipPrevious, null, tint = Color.White, modifier = Modifier.size(19.dp))
            Box(
                modifier = Modifier.size(34.dp).clip(RoundedCornerShape(if (expressive) 12.dp else 17.dp)).background(pillAccent),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Pause, null, tint = Color(0xFF141118), modifier = Modifier.size(18.dp))
            }
            Icon(Icons.Rounded.SkipNext, null, tint = Color.White, modifier = Modifier.size(19.dp))
            Icon(Icons.Rounded.Repeat, null, tint = Color.White.copy(0.6f), modifier = Modifier.size(13.dp))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Icon(Icons.Rounded.Favorite, null, tint = pillAccent, modifier = Modifier.size(12.dp))
            Icon(Icons.Rounded.Lyrics, null, tint = Color.White.copy(0.65f), modifier = Modifier.size(12.dp))
            Icon(Icons.AutoMirrored.Rounded.QueueMusic, null, tint = Color.White.copy(0.65f), modifier = Modifier.size(12.dp))
        }
    }
}

@Composable
private fun MiniExpressivePlusPreview(
    title: String,
    artist: String,
    artUri: String?,
    seed: Color
) {
    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        AlbumArtwork(
            artUri = artUri,
            contentDescription = null,
            shape = RoundedCornerShape(0.dp),
            iconSize = 48.dp,
            decodeSizePx = 320,
            modifier = Modifier.fillMaxWidth().fillMaxHeight(0.68f).align(Alignment.TopCenter)
        )
        Box(
            modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    0f to Color.Black.copy(0.25f),
                    0.38f to Color.Transparent,
                    0.66f to Color.Black.copy(0.92f),
                    1f to Color.Black
                )
            )
        )
        Column(
            modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(artist, color = Color.White.copy(0.7f), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            MiniWavyBar(color = lerp(seed, Color.White, 0.55f))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Shuffle, null, tint = Color.White.copy(0.65f), modifier = Modifier.size(12.dp))
                Icon(Icons.Rounded.SkipPrevious, null, tint = Color.White, modifier = Modifier.size(18.dp))
                Box(Modifier.size(32.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Pause, null, tint = Color.Black, modifier = Modifier.size(16.dp))
                }
                Icon(Icons.Rounded.SkipNext, null, tint = Color.White, modifier = Modifier.size(18.dp))
                Icon(Icons.Rounded.Repeat, null, tint = Color.White.copy(0.65f), modifier = Modifier.size(12.dp))
            }
        }
    }
}

@Composable
private fun MiniCardStylePreview(
    title: String,
    artist: String,
    artUri: String?,
    seed: Color,
    deep: Color
) {
    val cardBg = lerp(deep, Color.White, 0.10f)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(deep)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Surface(shape = RoundedCornerShape(10.dp), color = cardBg, modifier = Modifier.fillMaxWidth().height(20.dp)) {
            Row(Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("NOW PLAYING", color = Color.White.copy(0.7f), fontSize = 7.sp, fontWeight = FontWeight.Bold)
                Icon(Icons.Rounded.MoreHoriz, null, tint = Color.White.copy(0.7f), modifier = Modifier.size(12.dp))
            }
        }
        Surface(shape = RoundedCornerShape(14.dp), color = cardBg, modifier = Modifier.fillMaxWidth().weight(1f)) {
            AlbumArtwork(artUri = artUri, contentDescription = null, shape = RoundedCornerShape(12.dp), iconSize = 30.dp, decodeSizePx = 280, modifier = Modifier.fillMaxSize().padding(6.dp))
        }
        Surface(shape = RoundedCornerShape(12.dp), color = cardBg, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(artist, color = Color.White.copy(0.65f), fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
                Box(Modifier.fillMaxWidth().height(7.dp).clip(CircleShape).background(Color.White.copy(0.16f))) {
                    Box(Modifier.fillMaxWidth(0.56f).fillMaxHeight().clip(CircleShape).background(lerp(seed, Color.White, 0.35f)))
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Surface(shape = RoundedCornerShape(12.dp), color = cardBg, modifier = Modifier.weight(1f).height(34.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.SkipPrevious, null, tint = Color.White, modifier = Modifier.size(16.dp)) }
            }
            Surface(shape = RoundedCornerShape(12.dp), color = lerp(seed, Color.White, 0.45f), modifier = Modifier.weight(1.4f).height(34.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Pause, null, tint = Color(0xFF101318), modifier = Modifier.size(16.dp)) }
            }
            Surface(shape = RoundedCornerShape(12.dp), color = cardBg, modifier = Modifier.weight(1f).height(34.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.SkipNext, null, tint = Color.White, modifier = Modifier.size(16.dp)) }
            }
        }
    }
}

@Composable
private fun MiniExteraPreview(
    title: String,
    artist: String,
    artUri: String?,
    seed: Color,
    deep: Color
) {
    val accent = lerp(seed, Color.White, 0.45f)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(seed.copy(alpha = 0.5f), deep, Color(0xFF0E0E0E))
                )
            )
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(Modifier.width(26.dp).height(3.dp).clip(CircleShape).background(Color.White.copy(0.4f)))
        AlbumArtwork(artUri = artUri, contentDescription = null, shape = RoundedCornerShape(18.dp), iconSize = 32.dp, decodeSizePx = 280, modifier = Modifier.fillMaxWidth(0.92f).aspectRatio(1f))
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(artist, color = Color.White.copy(0.68f), fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        MiniWavyBar(color = accent)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(30.dp).clip(RoundedCornerShape(10.dp)).background(Color.White.copy(0.14f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.SkipPrevious, null, tint = Color.White, modifier = Modifier.size(16.dp))
            }
            Box(Modifier.size(38.dp).clip(RoundedCornerShape(13.dp)).background(accent), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Pause, null, tint = Color(0xFF101318), modifier = Modifier.size(18.dp))
            }
            Box(Modifier.size(30.dp).clip(RoundedCornerShape(10.dp)).background(Color.White.copy(0.14f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.SkipNext, null, tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }
        Text("1.0×", color = Color.White.copy(0.6f), fontSize = 8.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun MiniEditorialPreview(
    title: String,
    artist: String,
    artUri: String?,
    seed: Color,
    deep: Color
) {
    val bg = lerp(Color(0xFF1C1417), deep, 0.5f)
    val accent = lerp(seed, Color(0xFFFFD8A8), 0.35f)
    val scallopedShape = remember {
        GenericShape { size, _ ->
            val r = minOf(size.width, size.height) * 0.46f
            val cx = size.width / 2f
            val cy = size.height / 2f
            val lobes = 10
            val steps = 80
            for (i in 0..steps) {
                val a = (2.0 * PI * i / steps).toFloat()
                val rad = r * (0.90f + 0.10f * cos(lobes * a))
                val x = cx + rad * cos(a)
                val y = cy + rad * sin(a)
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text("NOW PLAYING", color = accent, fontSize = 7.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            AlbumArtwork(artUri = artUri, contentDescription = null, shape = scallopedShape, iconSize = 28.dp, decodeSizePx = 280, modifier = Modifier.fillMaxWidth(0.76f).aspectRatio(1f))
        }
        Column {
            Text(title, color = Color(0xFFF6EFE9), fontSize = 15.sp, fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(artist, color = accent.copy(0.85f), fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        MiniWavyBar(color = accent, withThumb = true)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = CircleShape, color = accent, modifier = Modifier.weight(1.6f).height(28.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Text("PAUSE", color = bg, fontSize = 8.sp, fontWeight = FontWeight.Black, letterSpacing = 0.8.sp)
                }
            }
            Surface(shape = CircleShape, color = Color.White.copy(0.14f), modifier = Modifier.size(28.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.SkipPrevious, null, tint = Color.White, modifier = Modifier.size(14.dp)) }
            }
            Surface(shape = CircleShape, color = Color.White.copy(0.14f), modifier = Modifier.size(28.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.SkipNext, null, tint = Color.White, modifier = Modifier.size(14.dp)) }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(4) {
                Box(Modifier.weight(1f).height(14.dp).clip(CircleShape).background(Color.White.copy(0.12f)))
            }
        }
    }
}

@Composable
private fun MiniPosterPreview(
    title: String,
    artist: String,
    artUri: String?,
    seed: Color,
    deep: Color
) {
    val bgTop = lerp(Color(0xFF141417), seed, 0.25f)
    val bgMid = lerp(Color(0xFF141417), seed, 0.45f)
    val bgBot = lerp(Color(0xFF141417), seed, 0.14f)
    val arcShape = remember {
        GenericShape { size, _ ->
            moveTo(0f, size.height * 0.94f)
            cubicTo(size.width * 0.33f, size.height * 0.94f, size.width * 0.66f, size.height * 0.84f, size.width, size.height * 0.66f)
            lineTo(size.width, 0f)
            lineTo(0f, 0f)
            close()
        }
    }
    val ink = lerp(seed, Color.White, 0.68f)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(bgTop, bgMid, bgBot)))
    ) {
        Box(modifier = Modifier.fillMaxWidth().weight(0.56f)) {
            AlbumArtwork(
                artUri = artUri,
                contentDescription = null,
                shape = arcShape,
                iconSize = 36.dp,
                decodeSizePx = 320,
                modifier = Modifier.fillMaxSize()
            )
            Canvas(modifier = Modifier.fillMaxSize()) {
                val p = Path().apply {
                    moveTo(size.width * 0.06f, size.height * 0.92f)
                    cubicTo(size.width * 0.35f, size.height * 0.92f, size.width * 0.66f, size.height * 0.83f, size.width * 0.94f, size.height * 0.66f)
                }
                drawPath(p, Color.White.copy(alpha = 0.28f), style = Stroke(width = 3f, cap = StrokeCap.Round))
                val progress = Path().apply {
                    moveTo(size.width * 0.06f, size.height * 0.92f)
                    cubicTo(size.width * 0.24f, size.height * 0.92f, size.width * 0.42f, size.height * 0.89f, size.width * 0.56f, size.height * 0.84f)
                }
                drawPath(progress, ink, style = Stroke(width = 3.5f, cap = StrokeCap.Round))
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.44f)
                .padding(start = 12.dp, end = 8.dp, bottom = 10.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(artist, color = Color.White.copy(0.68f), fontSize = 8.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
                Text("Swept lyric line", color = Color.White.copy(0.92f), fontSize = 9.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Text("Next line waits softly", color = Color.White.copy(0.40f), fontSize = 8.sp, maxLines = 1)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Shuffle, null, tint = Color.White.copy(0.6f), modifier = Modifier.size(11.dp))
                    Icon(Icons.Rounded.Lyrics, null, tint = ink, modifier = Modifier.size(11.dp))
                    Icon(Icons.AutoMirrored.Rounded.QueueMusic, null, tint = Color.White.copy(0.6f), modifier = Modifier.size(11.dp))
                }
            }
            Surface(shape = CircleShape, color = Color.White.copy(0.14f)) {
                Column(
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    MiniRailGlyph(Icons.Rounded.MoreHoriz)
                    MiniRailGlyph(Icons.Rounded.Favorite, tint = ink)
                    MiniRailGlyph(Icons.Rounded.SkipPrevious)
                    Box(Modifier.size(20.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Pause, null, tint = Color.Black, modifier = Modifier.size(12.dp))
                    }
                    MiniRailGlyph(Icons.Rounded.SkipNext)
                }
            }
        }
    }
}

@Composable
private fun MiniShiftPreview(
    title: String,
    artist: String,
    artUri: String?,
    seed: Color,
    deep: Color
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(lerp(Color(0xFF141417), seed, 0.32f), lerp(Color(0xFF141417), seed, 0.44f), deep)))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(Modifier.width(26.dp).height(3.dp).clip(CircleShape).background(Color.White.copy(0.45f)))
        AlbumArtwork(
            artUri = artUri,
            contentDescription = null,
            shape = RoundedCornerShape(14.dp),
            iconSize = 36.dp,
            decodeSizePx = 320,
            modifier = Modifier.fillMaxWidth(0.92f).aspectRatio(1f)
        )
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(artist, color = Color.White.copy(0.68f), fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Box(Modifier.size(18.dp).clip(CircleShape).background(Color.White.copy(0.16f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Star, null, tint = Color.White, modifier = Modifier.size(10.dp))
            }
            Spacer(Modifier.width(4.dp))
            Box(Modifier.size(18.dp).clip(CircleShape).background(Color.White.copy(0.16f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.MoreHoriz, null, tint = Color.White, modifier = Modifier.size(10.dp))
            }
        }
        Text("Feel the light sweep across", color = Color.White.copy(0.85f), fontSize = 8.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        // Hairline capsule scrubber
        Box(Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(Color.White.copy(0.24f))) {
            Box(Modifier.fillMaxWidth(0.42f).fillMaxHeight().clip(CircleShape).background(Color.White))
        }
        // Oversized glyphs
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.SkipPrevious, null, tint = Color.White, modifier = Modifier.size(22.dp))
            Icon(Icons.Rounded.Pause, null, tint = Color.White, modifier = Modifier.size(28.dp))
            Icon(Icons.Rounded.SkipNext, null, tint = Color.White, modifier = Modifier.size(22.dp))
        }
        // Volume hairline
        Box(Modifier.fillMaxWidth(0.84f).height(3.dp).clip(CircleShape).background(Color.White.copy(0.20f))) {
            Box(Modifier.fillMaxWidth(0.68f).fillMaxHeight().clip(CircleShape).background(Color.White.copy(0.75f)))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Icon(Icons.Rounded.Lyrics, null, tint = Color.White.copy(0.75f), modifier = Modifier.size(12.dp))
            Icon(Icons.Rounded.Shuffle, null, tint = Color.White.copy(0.55f), modifier = Modifier.size(12.dp))
            Icon(Icons.Rounded.Repeat, null, tint = Color.White.copy(0.55f), modifier = Modifier.size(12.dp))
            Icon(Icons.AutoMirrored.Rounded.QueueMusic, null, tint = Color.White.copy(0.75f), modifier = Modifier.size(12.dp))
        }
    }
}

@Composable
private fun MiniRailGlyph(icon: ImageVector, tint: Color = Color.White.copy(0.82f)) {
    Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(12.dp))
}

@Composable
private fun MiniWavyBar(color: Color, withThumb: Boolean = false) {
    Canvas(modifier = Modifier.fillMaxWidth().height(12.dp)) {
        val midY = size.height / 2f
        val activeEnd = size.width * 0.56f
        val path = Path().apply {
            moveTo(0f, midY)
            val steps = 28
            for (i in 1..steps) {
                val x = activeEnd * i / steps
                val y = midY + sin(x * 0.25f) * 2.4f
                lineTo(x, y)
            }
        }
        drawLine(
            color = Color.White.copy(alpha = 0.24f),
            start = Offset(activeEnd, midY),
            end = Offset(size.width, midY),
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )
        drawPath(path, color = color, style = Stroke(width = 3.5f, cap = StrokeCap.Round))
        if (withThumb) {
            drawLine(
                color = color,
                start = Offset(activeEnd, midY - 5f),
                end = Offset(activeEnd, midY + 5f),
                strokeWidth = 3.5f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun MiniLiquidGlassPreview(
    title: String,
    artist: String,
    artUri: String?,
    seed: Color,
    deep: Color
) {
    val pastelTint = lerp(seed, Color(0xFFEBE8FF), 0.72f)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(lerp(seed, Color(0xFF283148), 0.45f), deep)))
    ) {
        if (!artUri.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.25f))
            )
            com.example.ui.components.AlbumArtwork(
                artUri = artUri,
                contentDescription = null,
                shape = RoundedCornerShape(0.dp),
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Black.copy(alpha = 0.22f), Color.Black.copy(alpha = 0.56f))
                        )
                    )
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(pastelTint.copy(alpha = 0.85f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.KeyboardArrowDown, null, tint = Color(0xFF131720), modifier = Modifier.size(12.dp))
                }
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(pastelTint.copy(alpha = 0.85f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.MoreVert, null, tint = Color(0xFF131720), modifier = Modifier.size(11.dp))
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 22.dp, height = 28.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(pastelTint.copy(alpha = 0.86f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.SkipPrevious, null, tint = Color(0xFF131720), modifier = Modifier.size(13.dp))
                }
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 30.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF13161E).copy(alpha = 0.72f))
                        .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Pause, null, tint = Color.White, modifier = Modifier.size(15.dp))
                }
                Box(
                    modifier = Modifier
                        .size(width = 22.dp, height = 28.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(pastelTint.copy(alpha = 0.86f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.SkipNext, null, tint = Color(0xFF131720), modifier = Modifier.size(13.dp))
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(title, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(artist, color = Color.White.copy(alpha = 0.76f), fontSize = 8.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                Box(Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.25f))) {
                    Box(Modifier.fillMaxWidth(0.54f).fillMaxHeight().clip(CircleShape).background(pastelTint))
                }
            }
        }
    }
}

