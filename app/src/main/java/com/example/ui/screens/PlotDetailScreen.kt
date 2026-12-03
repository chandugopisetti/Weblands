package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CompassCalibration
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.SquareFoot
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.PlotEntity
import com.example.data.PlotStatus
import com.example.ui.components.AccentBadge
import com.example.ui.components.ApprovalBadge
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.VerifiedEmerald
import com.example.util.Formatters
import com.example.util.LandUnit
import com.example.util.plotDrawableRes

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlotDetailScreen(
    plot: PlotEntity?,
    isUnlocked: Boolean,
    onBack: () -> Unit,
    onToggleSaved: (PlotEntity) -> Unit,
    onSubmitLead: (
        plot: PlotEntity,
        name: String,
        phone: String,
        email: String,
        purpose: String,
        note: String,
    ) -> Unit,
) {
    if (plot == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Plot listing not found", style = MaterialTheme.typography.titleMedium)
                Button(onClick = onBack) { Text("Back to Explore") }
            }
        }
        return
    }

    var showLeadGateDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                shadowElevation = 8.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "TOTAL PARCEL VALUE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = Formatters.formatCompactPrice(plot.totalPrice),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }

                    Button(
                        onClick = { showLeadGateDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("bottom_lead_gate_button"),
                    ) {
                        Icon(
                            imageVector = if (isUnlocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isUnlocked) "Request Site Visit" else "Unlock Seller Info")
                    }
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
        ) {
            // Hero Image with Back & Save controls
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(276.dp),
            ) {
                Image(
                    painter = painterResource(id = plotDrawableRes(plot.imageKey)),
                    contentDescription = plot.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.45f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.72f),
                                )
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.48f))
                            .testTag("detail_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                        )
                    }

                    IconButton(
                        onClick = { onToggleSaved(plot) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.48f))
                            .testTag("detail_save_button"),
                    ) {
                        Icon(
                            imageVector = if (plot.isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Toggle shortlist",
                            tint = if (plot.isSaved) Color(0xFFFBBF24) else Color.White,
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ApprovalBadge(text = plot.approvalType)
                        if (plot.isCornerPlot) {
                            AccentBadge(
                                text = "CORNER PLOT",
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = Color.White,
                            )
                        }
                        if (plot.status == PlotStatus.SOLD) {
                            AccentBadge(
                                text = "SOLD",
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = Color.White,
                            )
                        }
                    }
                    Text(
                        text = plot.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = Color(0xFFFBBF24),
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${plot.locality}, ${plot.city}  •  ${plot.plotCode}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.92f),
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Key Price & Area Strip
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        MetricColumn(
                            label = "AREA",
                            value = "${plot.areaSqYards.toInt()} Sq.Yd",
                            sub = "${plot.areaSqFeet.toInt()} Sq.Ft",
                        )
                        MetricColumn(
                            label = "RATE",
                            value = Formatters.formatExactRupees(plot.pricePerSqYard),
                            sub = "per Sq. Yard",
                        )
                        MetricColumn(
                            label = "TOTAL",
                            value = Formatters.formatCompactPrice(plot.totalPrice),
                            sub = "Base Valuation",
                            highlight = true,
                        )
                    }
                }

                // 2x2 Architectural Spec Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SpecTile(
                        icon = Icons.Outlined.Straighten,
                        label = "Dimensions",
                        value = plot.dimensions,
                        modifier = Modifier.weight(1f),
                    )
                    SpecTile(
                        icon = Icons.Outlined.CompassCalibration,
                        label = "Facing",
                        value = plot.facing,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SpecTile(
                        icon = Icons.Outlined.Route,
                        label = "Road Frontage",
                        value = "${plot.roadWidthFt} ft Wide",
                        modifier = Modifier.weight(1f),
                    )
                    SpecTile(
                        icon = Icons.Outlined.SquareFoot,
                        label = "Land Type",
                        value = plot.plotCategory,
                        modifier = Modifier.weight(1f),
                    )
                }

                // Overview & Amenities
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text("Parcel Overview", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = plot.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Text("Infrastructure & Highlights", style = MaterialTheme.typography.titleSmall)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            plot.amenityList.forEach { amenity ->
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                    shape = RoundedCornerShape(8.dp),
                                ) {
                                    Text(
                                        text = amenity,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // Interactive Sq. Yard & Land Valuation Calculator
                SqYardCalculatorCard(
                    defaultSqYards = plot.areaSqYards,
                    defaultRatePerSqYard = plot.pricePerSqYard,
                )

                // Lead-Gated Owner Contact Card
                OwnerContactGateCard(
                    plot = plot,
                    isUnlocked = isUnlocked,
                    onOpenLeadGate = { showLeadGateDialog = true },
                )

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showLeadGateDialog) {
        LeadGateModalDialog(
            plot = plot,
            onDismiss = { showLeadGateDialog = false },
            onSubmit = { name, phone, email, purpose, note ->
                onSubmitLead(plot, name, phone, email, purpose, note)
                showLeadGateDialog = false
            },
        )
    }
}

@Composable
private fun MetricColumn(
    label: String,
    value: String,
    sub: String,
    highlight: Boolean = false,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
            ),
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = sub,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SpecTile(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                modifier = Modifier.size(38.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun SqYardCalculatorCard(
    defaultSqYards: Double,
    defaultRatePerSqYard: Double,
) {
    var selectedUnit by remember { mutableStateOf(LandUnit.SQ_YARDS) }
    var areaInput by remember { mutableStateOf(defaultSqYards.toInt().toString()) }
    var rateInput by remember { mutableStateOf(defaultRatePerSqYard.toInt().toString()) }
    var loanPercent by remember { mutableFloatStateOf(70f) }

    LaunchedEffect(defaultSqYards, defaultRatePerSqYard) {
        areaInput = defaultSqYards.toInt().toString()
        rateInput = defaultRatePerSqYard.toInt().toString()
    }

    val enteredValue = areaInput.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val sqYards = enteredValue * selectedUnit.sqYardsPerUnit
    val sqFeet = sqYards * 9.0
    val guntas = sqYards / 121.0
    val acres = sqYards / 4840.0
    val sqMeters = sqYards * 0.836127

    val ratePerSqYd = rateInput.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val baseCost = sqYards * ratePerSqYd
    val stampDutyAndReg = baseCost * 0.065
    val totalLandedCost = baseCost + stampDutyAndReg
    val loanAmount = baseCost * (loanPercent / 100.0)
    val estMonthlyEmi = Formatters.calculateMonthlyEmi(loanAmount, annualRatePct = 8.9, tenureYears = 15)

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sq_yard_calculator_card"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Calculate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Column {
                        Text("Sq. Yard & Cost Calculator", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Convert land units & estimate registration + EMI",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                TextButton(
                    onClick = {
                        selectedUnit = LandUnit.SQ_YARDS
                        areaInput = defaultSqYards.toInt().toString()
                        rateInput = defaultRatePerSqYard.toInt().toString()
                    },
                ) {
                    Text("Reset")
                }
            }

            // Unit selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                LandUnit.entries.forEach { unit ->
                    FilterChip(
                        selected = selectedUnit == unit,
                        onClick = {
                            val currentSqYd = (areaInput.toDoubleOrNull() ?: 0.0) * selectedUnit.sqYardsPerUnit
                            selectedUnit = unit
                            val converted = currentSqYd / unit.sqYardsPerUnit
                            areaInput = if (unit == LandUnit.ACRES || unit == LandUnit.GUNTAS) {
                                Formatters.formatNumber(converted, 2)
                            } else {
                                Formatters.formatNumber(converted, 0)
                            }
                        },
                        label = { Text(unit.label) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = areaInput,
                    onValueChange = { areaInput = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Area (${selectedUnit.label})") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("calc_area_input"),
                )
                OutlinedTextField(
                    value = rateInput,
                    onValueChange = { rateInput = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Rate (₹ / Sq.Yd)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("calc_rate_input"),
                )
            }

            // Conversion Matrix
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(12.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        CalcCell("Sq. Yards", Formatters.formatNumber(sqYards, 1))
                        CalcCell("Sq. Feet", Formatters.formatNumber(sqFeet, 0))
                        CalcCell("Sq. Meters", Formatters.formatNumber(sqMeters, 1))
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        CalcCell("Guntas", Formatters.formatNumber(guntas, 2))
                        CalcCell("Cents", Formatters.formatNumber(sqYards / 48.4, 2))
                        CalcCell("Acres", Formatters.formatNumber(acres, 3))
                    }
                }
            }

            // Cost & EMI Breakdown
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                shape = RoundedCornerShape(12.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    CostLine("Base Plot Cost", Formatters.formatExactRupees(baseCost))
                    CostLine("Est. Stamp Duty & Reg. (6.5%)", Formatters.formatExactRupees(stampDutyAndReg))
                    HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Total Landed Cost",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            text = Formatters.formatCompactPrice(totalLandedCost),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("calc_total_cost_value"),
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Plot Loan LTV (${loanPercent.toInt()}% @ 8.9% / 15y)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            text = "${Formatters.formatExactRupees(estMonthlyEmi)}/mo",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                    Slider(
                        value = loanPercent,
                        onValueChange = { loanPercent = it },
                        valueRange = 0f..80f,
                        steps = 7,
                    )
                }
            }
        }
    }
}

@Composable
private fun CalcCell(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun CostLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.SemiBold,
            ),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun OwnerContactGateCard(
    plot: PlotEntity,
    isUnlocked: Boolean,
    onOpenLeadGate: () -> Unit,
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (isUnlocked) {
                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.48f)
            },
        ),
        border = BorderStroke(
            1.dp,
            if (isUnlocked) VerifiedEmerald.copy(alpha = 0.4f) else MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = if (isUnlocked) Icons.Filled.CheckCircle else Icons.Filled.Lock,
                    contentDescription = null,
                    tint = if (isUnlocked) VerifiedEmerald else MaterialTheme.colorScheme.secondary,
                )
                Text(
                    text = if (isUnlocked) "Seller Contact & Dossier Unlocked" else "Direct Seller Contact (Lead Protected)",
                    style = MaterialTheme.typography.titleMedium,
                )
            }

            if (isUnlocked) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(plot.ownerName, style = MaterialTheme.typography.titleSmall)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Filled.Phone, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(
                        text = plot.ownerPhone,
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(plot.ownerEmail, style = MaterialTheme.typography.bodyMedium)
                }
                OutlinedButton(
                    onClick = onOpenLeadGate,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Text("Schedule Another Site Visit")
                }
            } else {
                Text(
                    text = "Owner: ${plot.ownerName.take(3)}••••  •  Phone: +91 98••• ••••",
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Submit your inquiry in 15 seconds to reveal the verified landowner's phone, email, and layout approval papers.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(
                    onClick = onOpenLeadGate,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("open_lead_gate_button"),
                ) {
                    Icon(Icons.Filled.LockOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Unlock Contact & Book Site Visit")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LeadGateModalDialog(
    plot: PlotEntity,
    onDismiss: () -> Unit,
    onSubmit: (
        name: String,
        phone: String,
        email: String,
        purpose: String,
        note: String,
    ) -> Unit,
) {
    var buyerName by remember { mutableStateOf("") }
    var buyerPhone by remember { mutableStateOf("") }
    var buyerEmail by remember { mutableStateOf("") }
    var purpose by remember { mutableStateOf("Self-Build") }
    var note by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val purposes = listOf("Self-Build", "Investment", "Commercial", "Site Visit")

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .widthIn(max = 520.dp)
                .testTag("lead_gate_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Unlock ${plot.plotCode} Seller Details",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = "${plot.title} • ${plot.areaSqYards.toInt()} Sq.Yd",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close Lead Gate")
                    }
                }

                OutlinedTextField(
                    value = buyerName,
                    onValueChange = {
                        buyerName = it
                        errorText = null
                    },
                    label = { Text("Full Name *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lead_name_input"),
                )

                OutlinedTextField(
                    value = buyerPhone,
                    onValueChange = {
                        buyerPhone = it
                        errorText = null
                    },
                    label = { Text("Mobile Number *") },
                    placeholder = { Text("+91 98765 43210") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lead_phone_input"),
                )

                OutlinedTextField(
                    value = buyerEmail,
                    onValueChange = {
                        buyerEmail = it
                        errorText = null
                    },
                    label = { Text("Email Address *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lead_email_input"),
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Buying Purpose", style = MaterialTheme.typography.titleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        purposes.forEach { option ->
                            FilterChip(
                                selected = purpose == option,
                                onClick = { purpose = option },
                                label = { Text(option) },
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Preferred Visit Day / Questions") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lead_notes_input"),
                )

                if (errorText != null) {
                    Text(
                        text = errorText!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                Button(
                    onClick = {
                        when {
                            buyerName.trim().length < 2 -> errorText = "Please enter your full name."
                            buyerPhone.trim().length < 8 -> errorText = "Please enter a valid mobile number."
                            !buyerEmail.contains("@") -> errorText = "Please enter a valid email address."
                            else -> onSubmit(buyerName, buyerPhone, buyerEmail, purpose, note)
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("lead_submit_button"),
                ) {
                    Icon(Icons.Filled.LockOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Submit & Unlock Owner Contact")
                }
            }
        }
    }
}
