package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.LeadEntity
import com.example.data.LeadStatus
import com.example.data.PlotEntity
import com.example.data.PlotStatus
import com.example.ui.AdminDashboardStats
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.VerifiedEmerald
import com.example.util.Formatters

enum class AdminSubTab(val label: String) {
    OVERVIEW("Overview"),
    LISTINGS("Listings"),
    LEADS("Leads"),
}

@Composable
fun AdminDashboardScreen(
    stats: AdminDashboardStats,
    plots: List<PlotEntity>,
    leads: List<LeadEntity>,
    onUpdatePlotStatus: (Long, String) -> Unit,
    onToggleFeatured: (PlotEntity) -> Unit,
    onDeletePlot: (Long) -> Unit,
    onUpdateLeadStatus: (Long, String) -> Unit,
    onOpenPlotDetail: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeTab by rememberSaveable { mutableStateOf(AdminSubTab.OVERVIEW) }
    var listingFilter by rememberSaveable { mutableStateOf("ALL") }
    var leadFilter by rememberSaveable { mutableStateOf("ALL") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            shadowElevation = 2.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "Admin Console",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "${stats.pendingCount} pending approvals  •  ${stats.newLeadsCount} new leads",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    AdminSubTab.entries.forEachIndexed { idx, tab ->
                        val countLabel = when (tab) {
                            AdminSubTab.OVERVIEW -> tab.label
                            AdminSubTab.LISTINGS -> "${tab.label} (${plots.size})"
                            AdminSubTab.LEADS -> "${tab.label} (${leads.size})"
                        }
                        SegmentedButton(
                            selected = activeTab == tab,
                            onClick = { activeTab = tab },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = idx,
                                count = AdminSubTab.entries.size,
                            ),
                            modifier = Modifier.testTag("admin_tab_${tab.name.lowercase()}"),
                        ) {
                            Text(
                                text = countLabel,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        when (activeTab) {
            AdminSubTab.OVERVIEW -> AdminOverviewTab(
                stats = stats,
                plots = plots,
                onApprove = { id -> onUpdatePlotStatus(id, PlotStatus.APPROVED) },
                onReject = { id -> onUpdatePlotStatus(id, PlotStatus.REJECTED) },
                onOpenPlotDetail = onOpenPlotDetail,
                onSwitchToListings = { activeTab = AdminSubTab.LISTINGS },
                onSwitchToLeads = { activeTab = AdminSubTab.LEADS },
                modifier = Modifier.weight(1f),
            )

            AdminSubTab.LISTINGS -> AdminListingsTab(
                plots = plots,
                statusFilter = listingFilter,
                onFilterChange = { listingFilter = it },
                onUpdatePlotStatus = onUpdatePlotStatus,
                onToggleFeatured = onToggleFeatured,
                onDeletePlot = onDeletePlot,
                onOpenPlotDetail = onOpenPlotDetail,
                modifier = Modifier.weight(1f),
            )

            AdminSubTab.LEADS -> AdminLeadsTab(
                leads = leads,
                statusFilter = leadFilter,
                onFilterChange = { leadFilter = it },
                onUpdateLeadStatus = onUpdateLeadStatus,
                onOpenPlotDetail = onOpenPlotDetail,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun AdminOverviewTab(
    stats: AdminDashboardStats,
    plots: List<PlotEntity>,
    onApprove: (Long) -> Unit,
    onReject: (Long) -> Unit,
    onOpenPlotDetail: (Long) -> Unit,
    onSwitchToListings: () -> Unit,
    onSwitchToLeads: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pendingPlots = plots.filter { it.status == PlotStatus.PENDING }
    val cityDistribution = plots
        .groupBy { it.city }
        .mapValues { it.value.size }
        .entries
        .sortedByDescending { it.value }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Column(
                modifier = Modifier.widthIn(max = 760.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    KpiCard(
                        label = "ACTIVE PLOTS",
                        value = stats.approvedCount.toString(),
                        sub = "${stats.soldCount} sold parcels",
                        accentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f).clickable { onSwitchToListings() },
                    )
                    KpiCard(
                        label = "PENDING REVIEW",
                        value = stats.pendingCount.toString(),
                        sub = "Owner submissions",
                        accentColor = if (stats.pendingCount > 0) PendingAmber else VerifiedEmerald,
                        modifier = Modifier.weight(1f).clickable { onSwitchToListings() },
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    KpiCard(
                        label = "BUYER LEADS",
                        value = stats.totalLeads.toString(),
                        sub = "${stats.newLeadsCount} awaiting callback",
                        accentColor = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f).clickable { onSwitchToLeads() },
                    )
                    KpiCard(
                        label = "ACTIVE INVENTORY",
                        value = Formatters.formatCompactPrice(stats.portfolioValue),
                        sub = "${stats.totalListings} total records",
                        accentColor = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // City Corridor Distribution Card
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("Corridor Distribution", style = MaterialTheme.typography.titleMedium)
                    val maxCityCount = (cityDistribution.maxOfOrNull { it.value } ?: 1).coerceAtLeast(1)
                    cityDistribution.forEach { (cityName, count) ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(cityName, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    text = "$count plots",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(fraction = count.toFloat() / maxCityCount.toFloat())
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(MaterialTheme.colorScheme.primary),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Pending Approvals Quick Queue
        item {
            Row(
                modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Approval Queue (${pendingPlots.size})",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }

        if (pendingPlots.isEmpty()) {
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
                ) {
                    Text(
                        text = "All landowner submissions have been reviewed.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
        } else {
            items(pendingPlots, key = { it.id }) { plot ->
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, PendingAmber.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxWidth()
                        .clickable { onOpenPlotDetail(plot.id) },
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "${plot.plotCode} • ${plot.approvalType}",
                                style = MaterialTheme.typography.labelSmall,
                                color = PendingAmber,
                            )
                            Text(
                                text = Formatters.formatCompactPrice(plot.totalPrice),
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Text(plot.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${plot.locality}, ${plot.city} • ${plot.areaSqYards.toInt()} Sq.Yd • Owner: ${plot.ownerName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = { onReject(plot.id) },
                                modifier = Modifier.weight(1f).height(44.dp),
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Reject")
                            }
                            Button(
                                onClick = { onApprove(plot.id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("overview_approve_${plot.id}"),
                            ) {
                                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Approve")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminListingsTab(
    plots: List<PlotEntity>,
    statusFilter: String,
    onFilterChange: (String) -> Unit,
    onUpdatePlotStatus: (Long, String) -> Unit,
    onToggleFeatured: (PlotEntity) -> Unit,
    onDeletePlot: (Long) -> Unit,
    onOpenPlotDetail: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val filters = listOf("ALL", PlotStatus.PENDING, PlotStatus.APPROVED, PlotStatus.SOLD, PlotStatus.REJECTED)
    val visiblePlots = if (statusFilter == "ALL") plots else plots.filter { it.status == statusFilter }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            filters.forEach { st ->
                FilterChip(
                    selected = statusFilter == st,
                    onClick = { onFilterChange(st) },
                    label = { Text(st) },
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize(),
        ) {
            items(visiblePlots, key = { it.id }) { plot ->
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxWidth()
                        .clickable { onOpenPlotDetail(plot.id) },
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                StatusPill(status = plot.status)
                                Text(
                                    text = "${plot.plotCode} • ${plot.areaSqYards.toInt()} Sq.Yd",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onToggleFeatured(plot) }) {
                                    Icon(
                                        imageVector = if (plot.isFeatured) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                        contentDescription = "Toggle featured",
                                        tint = if (plot.isFeatured) PendingAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                IconButton(onClick = { onDeletePlot(plot.id) }) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteOutline,
                                        contentDescription = "Delete listing",
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        }

                        Text(plot.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${plot.locality}, ${plot.city} • ${Formatters.formatCompactPrice(plot.totalPrice)} (${Formatters.formatPerSqYard(plot.pricePerSqYard)})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            when (plot.status) {
                                PlotStatus.PENDING -> {
                                    OutlinedButton(
                                        onClick = { onUpdatePlotStatus(plot.id, PlotStatus.REJECTED) },
                                        modifier = Modifier.weight(1f),
                                    ) { Text("Reject") }
                                    Button(
                                        onClick = { onUpdatePlotStatus(plot.id, PlotStatus.APPROVED) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("admin_approve_${plot.id}"),
                                    ) { Text("Approve") }
                                }
                                PlotStatus.APPROVED -> {
                                    OutlinedButton(
                                        onClick = { onUpdatePlotStatus(plot.id, PlotStatus.SOLD) },
                                        modifier = Modifier.weight(1f),
                                    ) { Text("Mark Sold") }
                                    OutlinedButton(
                                        onClick = { onUpdatePlotStatus(plot.id, PlotStatus.PENDING) },
                                        modifier = Modifier.weight(1f),
                                    ) { Text("Move to Pending") }
                                }
                                else -> {
                                    Button(
                                        onClick = { onUpdatePlotStatus(plot.id, PlotStatus.APPROVED) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                        ),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) { Text("Re-Activate Listing") }
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminLeadsTab(
    leads: List<LeadEntity>,
    statusFilter: String,
    onFilterChange: (String) -> Unit,
    onUpdateLeadStatus: (Long, String) -> Unit,
    onOpenPlotDetail: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val filters = listOf("ALL", LeadStatus.NEW, LeadStatus.CONTACTED, LeadStatus.VISIT_SCHEDULED, LeadStatus.CLOSED)
    val visibleLeads = if (statusFilter == "ALL") leads else leads.filter { it.status == statusFilter }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            filters.forEach { st ->
                FilterChip(
                    selected = statusFilter == st,
                    onClick = { onFilterChange(st) },
                    label = { Text(st.replace("_", " ")) },
                )
            }
        }

        if (visibleLeads.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "No buyer leads in this stage yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxSize(),
            ) {
                items(visibleLeads, key = { it.id }) { lead ->
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(lead.buyerName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = Formatters.formatTimestamp(lead.createdAtMillis),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            Surface(
                                onClick = { onOpenPlotDetail(lead.plotId) },
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(8.dp),
                            ) {
                                Text(
                                    text = "${lead.plotCode} • ${lead.plotTitle} (${lead.purpose})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(Icons.Filled.Phone, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = lead.buyerPhone,
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Text(lead.buyerEmail, style = MaterialTheme.typography.bodySmall)
                                }
                            }

                            if (lead.budgetNote.isNotBlank()) {
                                Text(
                                    text = "\"${lead.budgetNote}\"",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            Text("Pipeline Stage", style = MaterialTheme.typography.labelSmall)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                listOf(
                                    LeadStatus.NEW to "New",
                                    LeadStatus.CONTACTED to "Contacted",
                                    LeadStatus.VISIT_SCHEDULED to "Site Visit",
                                    LeadStatus.CLOSED to "Closed",
                                ).forEach { (statusCode, label) ->
                                    FilterChip(
                                        selected = lead.status == statusCode,
                                        onClick = { onUpdateLeadStatus(lead.id, statusCode) },
                                        label = { Text(label) },
                                        modifier = Modifier.testTag("lead_stage_${lead.id}_$statusCode"),
                                    )
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun KpiCard(
    label: String,
    value: String,
    sub: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.22f)),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                ),
                color = accentColor,
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun StatusPill(status: String) {
    val (bg, fg) = when (status) {
        PlotStatus.APPROVED -> VerifiedEmerald.copy(alpha = 0.14f) to VerifiedEmerald
        PlotStatus.PENDING -> PendingAmber.copy(alpha = 0.16f) to PendingAmber
        PlotStatus.SOLD -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.error.copy(alpha = 0.14f) to MaterialTheme.colorScheme.error
    }
    Surface(color = bg, shape = RoundedCornerShape(6.dp)) {
        Text(
            text = status,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}
