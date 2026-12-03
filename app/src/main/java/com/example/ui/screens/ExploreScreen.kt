package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.PlotEntity
import com.example.data.PlotStatus
import com.example.ui.ExploreFilterState
import com.example.ui.SortOption
import com.example.ui.components.ApprovalBadge
import com.example.ui.components.PlotListingCard
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.util.Formatters
import com.example.util.plotDrawableRes
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    plots: List<PlotEntity>,
    availableCities: List<String>,
    filterState: ExploreFilterState,
    onQueryChange: (String) -> Unit,
    onCitySelect: (String) -> Unit,
    onApprovalSelect: (String) -> Unit,
    onFacingSelect: (String) -> Unit,
    onMaxBudgetChange: (Float) -> Unit,
    onMinSqYardsChange: (Int) -> Unit,
    onToggleCornerOnly: () -> Unit,
    onToggleSavedOnly: () -> Unit,
    onSortChange: (SortOption) -> Unit,
    onResetFilters: () -> Unit,
    onToggleMapView: (Boolean) -> Unit,
    onSelectMapPlot: (Long) -> Unit,
    onToggleSavedPlot: (PlotEntity) -> Unit,
    onOpenPlotDetail: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showFilterSheet by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Top Header + Search + View Switcher
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            shadowElevation = 2.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "TerraPlots",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "${plots.size} verified parcels ready to explore",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    SingleChoiceSegmentedButtonRow {
                        SegmentedButton(
                            selected = !filterState.isMapView,
                            onClick = { onToggleMapView(false) },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                            icon = {
                                Icon(
                                    imageVector = Icons.Filled.ViewAgenda,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            modifier = Modifier.testTag("toggle_list_view"),
                        ) {
                            Text("List")
                        }
                        SegmentedButton(
                            selected = filterState.isMapView,
                            onClick = { onToggleMapView(true) },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                            icon = {
                                Icon(
                                    imageVector = Icons.Filled.Map,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            modifier = Modifier.testTag("toggle_map_view"),
                        ) {
                            Text("Map")
                        }
                    }
                }

                // Search bar + Filter icon
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = filterState.query,
                        onValueChange = onQueryChange,
                        placeholder = {
                            Text(
                                text = "Search locality, city, or plot code...",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Search plots",
                            )
                        },
                        trailingIcon = {
                            if (filterState.query.isNotEmpty()) {
                                IconButton(onClick = { onQueryChange("") }) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Clear search",
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("search_plots_input"),
                    )

                    Surface(
                        onClick = { showFilterSheet = true },
                        shape = RoundedCornerShape(14.dp),
                        color = if (filterState.activeFilterCount > 0) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(54.dp)
                            .testTag("open_filters_button"),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            BadgedBox(
                                badge = {
                                    if (filterState.activeFilterCount > 0) {
                                        Badge {
                                            Text("${filterState.activeFilterCount}")
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.FilterList,
                                    contentDescription = "Open filters",
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }

                // Quick filter pills row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    availableCities.forEach { city ->
                        val selected = filterState.selectedCity == city
                        FilterChip(
                            selected = selected,
                            onClick = { onCitySelect(city) },
                            label = { Text(city) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White,
                            ),
                        )
                    }

                    FilterChip(
                        selected = filterState.cornerOnly,
                        onClick = onToggleCornerOnly,
                        label = { Text("Corner Plots") },
                    )

                    FilterChip(
                        selected = filterState.savedOnly,
                        onClick = onToggleSavedOnly,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Bookmark,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        label = { Text("Saved") },
                    )

                    Box {
                        FilterChip(
                            selected = filterState.sortBy != SortOption.FEATURED,
                            onClick = { showSortMenu = true },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Sort,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            label = { Text(filterState.sortBy.label) },
                        )
                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false },
                        ) {
                            SortOption.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option.label) },
                                    onClick = {
                                        onSortChange(option)
                                        showSortMenu = false
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }

        // Body: either Plot List or Interactive Map View
        if (filterState.isMapView) {
            InteractiveParcelMapView(
                plots = plots,
                selectedPlotId = filterState.selectedMapPlotId,
                onSelectPin = onSelectMapPlot,
                onOpenDetail = onOpenPlotDetail,
                onResetFilters = onResetFilters,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
        } else {
            PlotResultsList(
                plots = plots,
                hasActiveFilters = filterState.activeFilterCount > 0 || filterState.query.isNotBlank(),
                onResetFilters = onResetFilters,
                onToggleSavedPlot = onToggleSavedPlot,
                onOpenPlotDetail = onOpenPlotDetail,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
        }
    }

    if (showFilterSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            FilterSheetContent(
                availableCities = availableCities,
                filterState = filterState,
                onCitySelect = onCitySelect,
                onApprovalSelect = onApprovalSelect,
                onFacingSelect = onFacingSelect,
                onMaxBudgetChange = onMaxBudgetChange,
                onMinSqYardsChange = onMinSqYardsChange,
                onToggleCornerOnly = onToggleCornerOnly,
                onReset = {
                    onResetFilters()
                    showFilterSheet = false
                },
                onApply = { showFilterSheet = false },
            )
        }
    }
}

@Composable
private fun PlotResultsList(
    plots: List<PlotEntity>,
    hasActiveFilters: Boolean,
    onResetFilters: () -> Unit,
    onToggleSavedPlot: (PlotEntity) -> Unit,
    onOpenPlotDetail: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (plots.isEmpty()) {
        Box(
            modifier = modifier.padding(32.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Landscape,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                    modifier = Modifier.size(64.dp),
                )
                Text(
                    text = "No matching plots found",
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = "Try broadening your budget, city corridor, or plot area filters.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (hasActiveFilters) {
                    Button(onClick = onResetFilters) {
                        Text("Reset All Filters")
                    }
                }
            }
        }
        return
    }

    BoxWithConstraints(modifier = modifier) {
        val columns = if (maxWidth >= 700.dp) 2 else 1
        if (columns == 1) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                item(key = "market_banner") {
                    MarketInsightStrip(plots = plots)
                }
                items(plots, key = { it.id }) { plot ->
                    PlotListingCard(
                        plot = plot,
                        onClick = { onOpenPlotDetail(plot.id) },
                        onToggleSaved = { onToggleSavedPlot(plot) },
                    )
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                item(span = { GridItemSpan(2) }) {
                    MarketInsightStrip(plots = plots)
                }
                items(plots, key = { it.id }) { plot ->
                    PlotListingCard(
                        plot = plot,
                        onClick = { onOpenPlotDetail(plot.id) },
                        onToggleSaved = { onToggleSavedPlot(plot) },
                    )
                }
            }
        }
    }
}

@Composable
private fun MarketInsightStrip(plots: List<PlotEntity>) {
    val availablePlots = plots.filter { it.status == PlotStatus.APPROVED }
    val avgRate = if (availablePlots.isNotEmpty()) {
        availablePlots.map { it.pricePerSqYard }.average()
    } else {
        0.0
    }
    val minArea = availablePlots.minOfOrNull { it.areaSqYards }?.toInt() ?: 0
    val maxArea = availablePlots.maxOfOrNull { it.areaSqYards }?.toInt() ?: 0

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "AVG CORRIDOR RATE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f),
                )
                Text(
                    text = Formatters.formatPerSqYard(avgRate),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "PLOT SIZES",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f),
                )
                Text(
                    text = if (minArea > 0) "$minArea – $maxArea Sq.Yd" else "—",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }
}

@Composable
private fun InteractiveParcelMapView(
    plots: List<PlotEntity>,
    selectedPlotId: Long?,
    onSelectPin: (Long) -> Unit,
    onOpenDetail: (Long) -> Unit,
    onResetFilters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedPlot = plots.firstOrNull { it.id == selectedPlotId } ?: plots.firstOrNull()
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFE7EDE4)),
    ) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }

        // Architectural Parcel & Transit Map Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft terrain base
            drawRect(color = Color(0xFFE9EFE6))

            // Green belt zones
            drawRoundRect(
                color = Color(0xFFD5E5D2),
                topLeft = Offset(w * 0.04f, h * 0.56f),
                size = Size(w * 0.34f, h * 0.32f),
                cornerRadius = CornerRadius(48f, 48f),
            )
            drawRoundRect(
                color = Color(0xFFD5E5D2),
                topLeft = Offset(w * 0.58f, h * 0.08f),
                size = Size(w * 0.36f, h * 0.28f),
                cornerRadius = CornerRadius(48f, 48f),
            )

            // Survey grid lines
            val gridStep = 72f
            var gx = 0f
            while (gx < w) {
                drawLine(
                    color = Color(0xFFD7DFD5),
                    start = Offset(gx, 0f),
                    end = Offset(gx, h),
                    strokeWidth = 1.2f,
                )
                gx += gridStep
            }
            var gy = 0f
            while (gy < h) {
                drawLine(
                    color = Color(0xFFD7DFD5),
                    start = Offset(0f, gy),
                    end = Offset(w, gy),
                    strokeWidth = 1.2f,
                )
                gy += gridStep
            }

            // Outer Ring Expressway loop
            drawOval(
                color = Color(0xFFFDFBF6),
                topLeft = Offset(w * 0.08f, h * 0.12f),
                size = Size(w * 0.84f, h * 0.72f),
                style = Stroke(width = 18f),
            )
            drawOval(
                color = Color(0xFFD6C49A),
                topLeft = Offset(w * 0.08f, h * 0.12f),
                size = Size(w * 0.84f, h * 0.72f),
                style = Stroke(width = 2.5f),
            )

            // Diagonal Arterial Boulevard
            val highwayPath = Path().apply {
                moveTo(0f, h * 0.78f)
                cubicTo(w * 0.35f, h * 0.60f, w * 0.62f, h * 0.34f, w, h * 0.16f)
            }
            drawPath(
                path = highwayPath,
                color = Color.White,
                style = Stroke(width = 16f),
            )
            drawPath(
                path = highwayPath,
                color = secondaryColor.copy(alpha = 0.55f),
                style = Stroke(
                    width = 3f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f), 0f),
                ),
            )

            // Cross Metro Corridor
            drawLine(
                color = primaryColor.copy(alpha = 0.22f),
                start = Offset(w * 0.12f, h * 0.22f),
                end = Offset(w * 0.90f, h * 0.76f),
                strokeWidth = 10f,
            )
        }

        // Top-left map legend pill
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            shape = RoundedCornerShape(12.dp),
            shadowElevation = 3.dp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(14.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Explore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "Growth Corridor Map  •  ${plots.size} Plots",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        if (plots.isEmpty()) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("No plots match current map filters", style = MaterialTheme.typography.titleMedium)
                    Button(onClick = onResetFilters) {
                        Text("Reset Filters")
                    }
                }
            }
        } else {
            // Plot price pins positioned proportionally
            plots.forEach { plot ->
                val isSelected = selectedPlot?.id == plot.id
                val pinWidthPx = with(density) { 96.dp.toPx() }
                val pinHeightPx = with(density) { 44.dp.toPx() }
                val usableHeight = (heightPx - with(density) { 170.dp.toPx() }).coerceAtLeast(180f)
                val x = (plot.mapX * widthPx - pinWidthPx / 2f).roundToInt()
                    .coerceIn(16, (widthPx - pinWidthPx - 16).roundToInt().coerceAtLeast(16))
                val y = (plot.mapY * usableHeight).roundToInt()
                    .coerceIn(80, (usableHeight - pinHeightPx).roundToInt().coerceAtLeast(80))

                Surface(
                    onClick = { onSelectPin(plot.id) },
                    shape = RoundedCornerShape(20.dp),
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else if (plot.status == PlotStatus.SOLD) {
                        MaterialTheme.colorScheme.surfaceVariant
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                    ),
                    shadowElevation = if (isSelected) 8.dp else 3.dp,
                    modifier = Modifier
                        .offset { IntOffset(x, y) }
                        .minimumInteractiveComponentSize()
                        .testTag("map_pin_${plot.id}"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) Color(0xFFFBBF24)
                                    else if (plot.isCornerPlot) MaterialTheme.colorScheme.secondary
                                    else MaterialTheme.colorScheme.primary
                                )
                        )
                        Text(
                            text = Formatters.formatCompactPrice(plot.totalPrice),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            // Bottom Selected Plot Preview Card
            AnimatedVisibility(
                visible = selectedPlot != null,
                enter = fadeIn() + slideInVertically { it / 2 },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
                    .widthIn(max = 560.dp),
            ) {
                selectedPlot?.let { plot ->
                    Card(
                        onClick = { onOpenDetail(plot.id) },
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("map_preview_card"),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Image(
                                painter = painterResource(id = plotDrawableRes(plot.imageKey)),
                                contentDescription = plot.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(92.dp)
                                    .clip(RoundedCornerShape(14.dp)),
                            )

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    ApprovalBadge(text = plot.approvalType)
                                    Text(
                                        text = plot.plotCode,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Text(
                                    text = plot.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.LocationOn,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = "${plot.locality}, ${plot.city}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "${Formatters.formatCompactPrice(plot.totalPrice)} • ${plot.areaSqYards.toInt()} Sq.Yd",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = JetBrainsMonoFamily,
                                        ),
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Surface(
                                        color = MaterialTheme.colorScheme.primary,
                                        shape = CircleShape,
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clickable { onOpenDetail(plot.id) }
                                            .testTag("map_open_detail_button"),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                contentDescription = "Open plot details",
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterSheetContent(
    availableCities: List<String>,
    filterState: ExploreFilterState,
    onCitySelect: (String) -> Unit,
    onApprovalSelect: (String) -> Unit,
    onFacingSelect: (String) -> Unit,
    onMaxBudgetChange: (Float) -> Unit,
    onMinSqYardsChange: (Int) -> Unit,
    onToggleCornerOnly: () -> Unit,
    onReset: () -> Unit,
    onApply: () -> Unit,
) {
    val approvals = listOf("All", "HMDA", "DTCP", "RERA", "BMRDA", "PMRDA")
    val facings = listOf("All", "North-East", "East", "North", "West", "South-East")
    val areaOptions = listOf(0, 150, 250, 400)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "Filter Land Parcels",
            style = MaterialTheme.typography.headlineSmall,
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("City Corridor", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                availableCities.forEach { city ->
                    FilterChip(
                        selected = filterState.selectedCity == city,
                        onClick = { onCitySelect(city) },
                        label = { Text(city) },
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Layout Approval Authority", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                approvals.forEach { approval ->
                    FilterChip(
                        selected = filterState.selectedApproval == approval,
                        onClick = { onApprovalSelect(approval) },
                        label = { Text(approval) },
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Max Total Budget", style = MaterialTheme.typography.titleSmall)
                Text(
                    text = if (filterState.maxBudgetLakhs >= 300f) "Any Budget"
                    else if (filterState.maxBudgetLakhs >= 100f) "Up to ₹${Formatters.formatNumber(filterState.maxBudgetLakhs / 100.0, 2)} Cr"
                    else "Up to ₹${filterState.maxBudgetLakhs.toInt()} L",
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Slider(
                value = filterState.maxBudgetLakhs,
                onValueChange = onMaxBudgetChange,
                valueRange = 25f..300f,
                steps = 10,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Minimum Plot Area", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                areaOptions.forEach { minSqYd ->
                    FilterChip(
                        selected = filterState.minSqYards == minSqYd,
                        onClick = { onMinSqYardsChange(minSqYd) },
                        label = { Text(if (minSqYd == 0) "Any Size" else "$minSqYd+ Sq.Yd") },
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Plot Facing", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                facings.forEach { facing ->
                    FilterChip(
                        selected = filterState.selectedFacing == facing,
                        onClick = { onFacingSelect(facing) },
                        label = { Text(facing) },
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("Corner Plots Only", style = MaterialTheme.typography.titleSmall)
                Text(
                    text = "Two-side road frontage parcels",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = filterState.cornerOnly,
                onCheckedChange = { onToggleCornerOnly() },
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = onReset,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("reset_filters_button"),
            ) {
                Text("Reset")
            }
            Button(
                onClick = onApply,
                modifier = Modifier
                    .weight(1.4f)
                    .height(48.dp)
                    .testTag("apply_filters_button"),
            ) {
                Text("Apply Filters")
            }
        }
    }
}
