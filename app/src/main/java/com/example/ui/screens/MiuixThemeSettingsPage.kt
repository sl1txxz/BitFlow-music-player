package com.example.ui.screens

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.MusicLibraryUiState
import com.example.ui.theme.AnimationIntensity
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.MiuixBarStyle
import com.example.ui.theme.MiuixKeyColors
import com.example.ui.theme.MiuixSpec2025SupportedPaletteStyles
import com.example.ui.theme.miuixColorSpecFor
import com.example.ui.theme.miuixKeyColorFor
import com.example.ui.theme.miuixPaletteStyleFor
import com.example.ui.theme.monetMiuixThemeController
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.basic.VerticalScrollBar
import top.yukonga.miuix.kmp.basic.rememberScrollBarAdapter
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.interfaces.ExperimentalScrollBarApi
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.preference.OverlayDropdownPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.squircle.squircleBorder
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.symbol.SymbolWeights
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.Colors
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeColorSpec
import top.yukonga.miuix.kmp.theme.ThemePaletteStyle
import top.yukonga.miuix.kmp.utils.scrollEndHaptic

private val PaletteStyleOptions = ThemePaletteStyle.entries.map { it.name }
private val ColorSpecOptions = ThemeColorSpec.entries.map { it.name }
private val KeyColorOptions = listOf("Default") + MiuixKeyColors.map { it.first }
private val BarStyleOptions = MiuixBarStyle.entries.map { it.label }
private val AnimationIntensityOptions = AnimationIntensity.entries.map { it.label }

private val ThemeIllustrationGradientColors = listOf(Color(0xFF406EFF), Color(0xFF55B9FA))
private val ThemeIllustrationLightPanelColor = Color.White.copy(alpha = 0.22f)
private val ThemeIllustrationDarkPanelColor = Color.Black.copy(alpha = 0.22f)
private val ThemeIllustrationLightLineColor = Color(0xFF285ABC).copy(alpha = 0.6f)
private val ThemeIllustrationDarkLineColor = Color.White.copy(alpha = 0.35f)
private val ThemeIllustrationRowTops = floatArrayOf(148f, 356f)
private val ThemeIllustrationLineOffsets = floatArrayOf(52f, 100f)
private val ThemeIllustrationLineWidths = floatArrayOf(460f, 312f)

@OptIn(ExperimentalScrollBarApi::class)
@Composable
fun MiuixThemeSettingsPage(
    uiState: MusicLibraryUiState,
    onBack: () -> Unit,
    onThemeModeChange: (AppThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onKeyColorIndexChange: (Int) -> Unit,
    onPaletteStyleChange: (Int) -> Unit,
    onColorSpecChange: (Int) -> Unit,
    onTopBarStyleChange: (MiuixBarStyle) -> Unit,
    onNavBarStyleChange: (MiuixBarStyle) -> Unit,
    onEnableSquircleChange: (Boolean) -> Unit,
    onEnableBlurChange: (Boolean) -> Unit,
    onScrollEndHapticChange: (Boolean) -> Unit,
    onAnimationIntensityChange: (AnimationIntensity) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val shaderSupported = remember {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            runCatching { isRuntimeShaderSupported() }.getOrDefault(false)
    }
    val blurActive = uiState.miuixEnableBlur && shaderSupported
    val glassHeaderActive = uiState.miuixTopBarStyle == MiuixBarStyle.GLASS && blurActive
    val backdrop: LayerBackdrop? = if (blurActive) rememberLayerBackdrop() else null
    val topAppBarScrollBehavior = MiuixScrollBehavior()
    val lazyListState = rememberLazyListState()

    val isSystem = uiState.themeMode == AppThemeMode.SYSTEM
    val systemDark = isSystemInDarkTheme()
    val isDark = when (uiState.themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> systemDark
    }
    val isMonet = uiState.dynamicColor

    val scrollHapticModifier = if (uiState.miuixScrollEndHapticEnabled && uiState.hapticsEnabled) {
        Modifier.scrollEndHaptic()
    } else {
        Modifier
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MiuixTheme.colorScheme.background)
            .testTag("miuix_theme_settings_page")
    ) {
        val isWide = maxWidth >= 600.dp

        Scaffold(
            containerColor = MiuixTheme.colorScheme.background,
            topBar = {
                if (glassHeaderActive && backdrop != null) {
                    GlassTopAppBar(
                        title = "Theme Settings",
                        backdrop = backdrop,
                        scrollBehavior = topAppBarScrollBehavior,
                        navigationIcon = {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .padding(start = 10.dp)
                                    .minimumInteractiveComponentSize()
                                    .testTag("miuix_theme_settings_back")
                            ) {
                                Icon(
                                    painter = rememberSymbolPainter(
                                        MiuixIcons.Symbol.Back,
                                        weight = SymbolWeights.Medium
                                    ),
                                    contentDescription = "Back",
                                    tint = MiuixTheme.colorScheme.onBackground,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    )
                } else {
                    TopAppBar(
                        title = "Theme Settings",
                        color = MiuixTheme.colorScheme.surface,
                        scrollBehavior = topAppBarScrollBehavior,
                        navigationIcon = {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .padding(start = 10.dp)
                                    .minimumInteractiveComponentSize()
                                    .testTag("miuix_theme_settings_back")
                            ) {
                                Icon(
                                    painter = rememberSymbolPainter(
                                        MiuixIcons.Symbol.Back,
                                        weight = SymbolWeights.Medium
                                    ),
                                    contentDescription = "Back",
                                    tint = MiuixTheme.colorScheme.onBackground,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier)
            ) {
                LazyColumn(
                    state = lazyListState,
                    modifier = Modifier
                        .fillMaxSize()
                        .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection)
                        .then(scrollHapticModifier)
                        .testTag("miuix_theme_settings_list"),
                    overscrollEffect = null,
                    contentPadding = PaddingValues(
                        top = innerPadding.calculateTopPadding(),
                        bottom = innerPadding.calculateBottomPadding() + 28.dp
                    )
                ) {
                    item(key = "themePreview") {
                        val lightPreviewColors = if (isMonet) {
                            rememberMonetPreviewColors(
                                seedIndex = uiState.miuixKeyColorIndex,
                                colorSpec = uiState.miuixColorSpec,
                                paletteStyle = uiState.miuixPaletteStyle,
                                dark = false
                            )
                        } else {
                            null
                        }
                        val darkPreviewColors = if (isMonet) {
                            rememberMonetPreviewColors(
                                seedIndex = uiState.miuixKeyColorIndex,
                                colorSpec = uiState.miuixColorSpec,
                                paletteStyle = uiState.miuixPaletteStyle,
                                dark = true
                            )
                        } else {
                            null
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp)
                                .selectableGroup(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ThemeModePreview(
                                title = "Light Mode",
                                dark = false,
                                wide = isWide,
                                squircle = uiState.miuixEnableSquircle && shaderSupported,
                                monetColors = lightPreviewColors,
                                isSelected = !isDark,
                                onClick = { onThemeModeChange(AppThemeMode.LIGHT) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("miuix_preview_light_mode")
                            )
                            ThemeModePreview(
                                title = "Dark Mode",
                                dark = true,
                                wide = isWide,
                                squircle = uiState.miuixEnableSquircle && shaderSupported,
                                monetColors = darkPreviewColors,
                                isSelected = isDark,
                                onClick = { onThemeModeChange(AppThemeMode.DARK) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("miuix_preview_dark_mode")
                            )
                        }
                    }

                    item(key = "followSystem") {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp)
                                .padding(bottom = 12.dp)
                        ) {
                            SwitchPreference(
                                title = "Follow System",
                                checked = isSystem,
                                onCheckedChange = { followSystem ->
                                    if (followSystem) {
                                        onThemeModeChange(AppThemeMode.SYSTEM)
                                    } else {
                                        onThemeModeChange(if (isDark) AppThemeMode.DARK else AppThemeMode.LIGHT)
                                    }
                                },
                                modifier = Modifier.testTag("miuix_theme_follow_system_switch")
                            )
                        }
                    }

                    item(key = "monetTitle") {
                        SmallTitle(text = "Dynamic Color")
                    }

                    item(key = "monetGroup") {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp)
                                .padding(bottom = 12.dp)
                        ) {
                            SwitchPreference(
                                title = "Monet Dynamic Color",
                                summary = if (uiState.miuixKeyColorIndex == 0 && Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                                    "Choose a preset Key Color below on Android < 12"
                                } else {
                                    null
                                },
                                checked = isMonet,
                                onCheckedChange = onDynamicColorChange,
                                modifier = Modifier.testTag("miuix_theme_monet_switch")
                            )
                            AnimatedVisibility(
                                visible = isMonet,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically()
                            ) {
                                Column {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        color = MiuixTheme.colorScheme.dividerLine
                                    )
                                    MiuixAdaptiveDropdownPreference(
                                        backdrop = backdrop,
                                        title = "Key Color",
                                        items = KeyColorOptions,
                                        selectedIndex = uiState.miuixKeyColorIndex.coerceIn(0, KeyColorOptions.lastIndex),
                                        onSelectedIndexChange = onKeyColorIndexChange,
                                        modifier = Modifier.testTag("miuix_theme_key_color_dropdown")
                                    )
                                    if (uiState.miuixKeyColorIndex > 0) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = 16.dp),
                                            color = MiuixTheme.colorScheme.dividerLine
                                        )
                                        MiuixAdaptiveDropdownPreference(
                                            backdrop = backdrop,
                                            title = "Palette Style",
                                            items = PaletteStyleOptions,
                                            selectedIndex = uiState.miuixPaletteStyle.coerceIn(0, PaletteStyleOptions.lastIndex),
                                            onSelectedIndexChange = onPaletteStyleChange,
                                            modifier = Modifier.testTag("miuix_theme_palette_style_dropdown")
                                        )
                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = 16.dp),
                                            color = MiuixTheme.colorScheme.dividerLine
                                        )
                                        val currentStyle = miuixPaletteStyleFor(uiState.miuixPaletteStyle)
                                        val isSpec2025Supported = currentStyle in MiuixSpec2025SupportedPaletteStyles
                                        val (specItems, specIdx, specEnabled) = if (!isSpec2025Supported) {
                                            Triple(listOf(ThemeColorSpec.Spec2021.name), 0, false)
                                        } else {
                                            Triple(
                                                ColorSpecOptions,
                                                uiState.miuixColorSpec.coerceIn(0, ColorSpecOptions.lastIndex),
                                                true
                                            )
                                        }
                                        MiuixAdaptiveDropdownPreference(
                                            backdrop = backdrop,
                                            title = "Color Spec",
                                            enabled = specEnabled,
                                            items = specItems,
                                            selectedIndex = specIdx,
                                            onSelectedIndexChange = onColorSpecChange,
                                            modifier = Modifier.testTag("miuix_theme_color_spec_dropdown")
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "chromeBarsTitle") {
                        SmallTitle(text = "Chrome & Bars")
                    }

                    item(key = "chromeBarsGroup") {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp)
                                .padding(bottom = 12.dp)
                        ) {
                            MiuixAdaptiveDropdownPreference(
                                backdrop = backdrop,
                                title = "TopAppBar Style",
                                summary = if (uiState.miuixTopBarStyle == MiuixBarStyle.GLASS && !uiState.miuixEnableBlur) {
                                    "Enable Live Blur below for full glass refraction"
                                } else {
                                    null
                                },
                                items = BarStyleOptions,
                                selectedIndex = MiuixBarStyle.entries.indexOf(uiState.miuixTopBarStyle).coerceAtLeast(0),
                                onSelectedIndexChange = { idx ->
                                    onTopBarStyleChange(MiuixBarStyle.entries.getOrElse(idx) { MiuixBarStyle.GLASS })
                                },
                                modifier = Modifier.testTag("miuix_theme_topbar_style_dropdown")
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MiuixTheme.colorScheme.dividerLine
                            )
                            MiuixAdaptiveDropdownPreference(
                                backdrop = backdrop,
                                title = "Floating NavigationBar Style",
                                items = BarStyleOptions,
                                selectedIndex = MiuixBarStyle.entries.indexOf(uiState.miuixNavBarStyle).coerceAtLeast(0),
                                onSelectedIndexChange = { idx ->
                                    onNavBarStyleChange(MiuixBarStyle.entries.getOrElse(idx) { MiuixBarStyle.GLASS })
                                },
                                modifier = Modifier.testTag("miuix_theme_navbar_style_dropdown")
                            )
                        }
                    }

                    item(key = "appearanceTitle") {
                        SmallTitle(text = "Appearance & Interaction")
                    }

                    item(key = "appearanceGroup") {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp)
                                .padding(bottom = 12.dp)
                        ) {
                            SwitchPreference(
                                title = "Enable Squircle Shapes",
                                summary = if (!shaderSupported) {
                                    "Uses rounded corner fallback on this Android version"
                                } else {
                                    null
                                },
                                checked = uiState.miuixEnableSquircle,
                                onCheckedChange = onEnableSquircleChange,
                                modifier = Modifier.testTag("miuix_theme_squircle_switch")
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MiuixTheme.colorScheme.dividerLine
                            )
                            SwitchPreference(
                                title = "Enable Blur Effect",
                                summary = if (!shaderSupported) {
                                    "Uses translucent Haze blur fallback on this Android version"
                                } else {
                                    null
                                },
                                checked = uiState.miuixEnableBlur,
                                onCheckedChange = onEnableBlurChange,
                                modifier = Modifier.testTag("miuix_theme_blur_switch")
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MiuixTheme.colorScheme.dividerLine
                            )
                            SwitchPreference(
                                title = "Enable Scroll End Haptic",
                                checked = uiState.miuixScrollEndHapticEnabled,
                                onCheckedChange = onScrollEndHapticChange,
                                modifier = Modifier.testTag("miuix_theme_scroll_haptic_switch")
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MiuixTheme.colorScheme.dividerLine
                            )
                            MiuixAdaptiveDropdownPreference(
                                backdrop = backdrop,
                                title = "Animation Intensity",
                                items = AnimationIntensityOptions,
                                selectedIndex = AnimationIntensity.entries.indexOf(uiState.animationIntensity).coerceAtLeast(0),
                                onSelectedIndexChange = { idx ->
                                    onAnimationIntensityChange(
                                        AnimationIntensity.entries.getOrElse(idx) { AnimationIntensity.BALANCED }
                                    )
                                },
                                modifier = Modifier.testTag("miuix_theme_animation_intensity_dropdown")
                            )
                        }
                    }

                    item(key = "themeSettingsBottomSpacer") {
                        Spacer(
                            modifier = Modifier
                                .height(16.dp)
                                .navigationBarsPadding()
                        )
                    }
                }

                VerticalScrollBar(
                    adapter = rememberScrollBarAdapter(lazyListState),
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight(),
                    trackPadding = PaddingValues(
                        top = innerPadding.calculateTopPadding(),
                        bottom = innerPadding.calculateBottomPadding() + 12.dp
                    )
                )
            }
        }
    }
}

@Composable
private fun MiuixAdaptiveDropdownPreference(
    backdrop: LayerBackdrop?,
    title: String,
    items: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true
) {
    if (backdrop != null) {
        GlassDropdownPreference(
            backdrop = backdrop,
            title = title,
            summary = summary,
            enabled = enabled,
            items = items,
            selectedIndex = selectedIndex,
            onSelectedIndexChange = onSelectedIndexChange,
            modifier = modifier
        )
    } else {
        OverlayDropdownPreference(
            title = title,
            summary = summary,
            enabled = enabled,
            items = items,
            selectedIndex = selectedIndex,
            onSelectedIndexChange = onSelectedIndexChange,
            modifier = modifier
        )
    }
}

@Composable
private fun ThemeModePreview(
    title: String,
    dark: Boolean,
    wide: Boolean,
    squircle: Boolean,
    monetColors: Colors?,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isSelected) MiuixTheme.colorScheme.primary else Color.Transparent
    Card(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .semantics(mergeDescendants = true) {
                role = Role.RadioButton
                selected = isSelected
            },
        cornerRadius = 26.dp,
        insideMargin = PaddingValues(vertical = 6.dp),
        colors = CardDefaults.defaultColors(color = Color.Transparent),
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (squircle) {
                        Modifier.squircleBorder(
                            width = 3.dp,
                            color = borderColor,
                            cornerRadius = 26.dp
                        )
                    } else {
                        Modifier.border(
                            width = 3.dp,
                            color = borderColor,
                            shape = RoundedCornerShape(26.dp)
                        )
                    }
                )
                .padding(6.dp)
        ) {
            ThemeModeIllustration(
                dark = dark,
                wide = wide,
                squircle = squircle,
                monetColors = monetColors
            )
        }
        Text(
            text = title,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            color = if (isSelected) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurfaceSecondary,
            style = MiuixTheme.textStyles.body2,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ThemeModeIllustration(
    dark: Boolean,
    wide: Boolean,
    squircle: Boolean,
    monetColors: Colors?,
    modifier: Modifier = Modifier
) {
    Spacer(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(if (wide) 2f else 1f)
            .then(
                if (squircle) {
                    Modifier.squircleClip(20.dp)
                } else {
                    Modifier.clip(RoundedCornerShape(20.dp))
                }
            )
            .drawWithCache {
                val bgBrush = if (monetColors == null) {
                    Brush.verticalGradient(ThemeIllustrationGradientColors)
                } else {
                    null
                }
                val bgColor = monetColors?.background ?: Color.Unspecified
                val defaultPanelColor = if (dark) ThemeIllustrationDarkPanelColor else ThemeIllustrationLightPanelColor
                val defaultLineColor = if (dark) ThemeIllustrationDarkLineColor else ThemeIllustrationLightLineColor
                val accentPanelColor = monetColors?.secondaryContainerVariant ?: defaultPanelColor
                val accentLineColor = monetColors?.onSecondaryContainerVariant ?: defaultLineColor
                val panelColor = monetColors?.surfaceContainer ?: defaultPanelColor
                val lineColor = monetColors?.onSurfaceContainer ?: defaultLineColor
                onDrawBehind {
                    if (bgBrush != null) {
                        drawRect(brush = bgBrush)
                    } else {
                        drawRect(color = bgColor)
                    }
                    val illustrationWidth = size.width * if (wide) 0.7f else 1f
                    val start = (size.width - illustrationWidth) / 2f
                    val unitX = illustrationWidth / 680f
                    val unitY = size.height / 680f
                    val cornerUnit = minOf(unitX, unitY)
                    val panelSize = Size(584f * unitX, 176f * unitY)
                    val panelCorner = CornerRadius(44f * cornerUnit)
                    val lineCorner = CornerRadius(12f * cornerUnit)
                    val lineX = start + 112f * unitX
                    val lineH = 24f * unitY
                    for (i in ThemeIllustrationRowTops.indices) {
                        val top = ThemeIllustrationRowTops[i]
                        val rowLineColor = if (i == 0) accentLineColor else lineColor
                        drawRoundRect(
                            color = if (i == 0) accentPanelColor else panelColor,
                            topLeft = Offset(start + 48f * unitX, top * unitY),
                            size = panelSize,
                            cornerRadius = panelCorner
                        )
                        for (j in ThemeIllustrationLineOffsets.indices) {
                            drawRoundRect(
                                color = rowLineColor,
                                topLeft = Offset(lineX, (top + ThemeIllustrationLineOffsets[j]) * unitY),
                                size = Size(ThemeIllustrationLineWidths[j] * unitX, lineH),
                                cornerRadius = lineCorner
                            )
                        }
                    }
                }
            }
    )
}

@Composable
private fun rememberMonetPreviewColors(
    seedIndex: Int,
    colorSpec: Int,
    paletteStyle: Int,
    dark: Boolean
): Colors {
    val keyColor = miuixKeyColorFor(seedIndex)
    val spec = miuixColorSpecFor(colorSpec)
    val style = miuixPaletteStyleFor(paletteStyle)
    val controller = remember(keyColor, spec, style, dark) {
        monetMiuixThemeController(
            mode = if (dark) ColorSchemeMode.MonetDark else ColorSchemeMode.MonetLight,
            keyColor = keyColor,
            colorSpec = spec,
            paletteStyle = style
        )
    }
    return controller.currentColors()
}
