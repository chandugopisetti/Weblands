package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.VerifiedEmerald
import com.example.util.Formatters

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ListLandScreen(
    onSubmitListing: (
        title: String,
        locality: String,
        city: String,
        areaSqYards: Double,
        pricePerSqYard: Double,
        dimensions: String,
        facing: String,
        roadWidthFt: Int,
        approvalType: String,
        plotCategory: String,
        isCornerPlot: Boolean,
        description: String,
        amenities: String,
        ownerName: String,
        ownerPhone: String,
        ownerEmail: String,
        imageKey: String,
    ) -> Unit,
    onGoToAdmin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var title by rememberSaveable { mutableStateOf("") }
    var locality by rememberSaveable { mutableStateOf("") }
    var city by rememberSaveable { mutableStateOf("Hyderabad") }
    var areaInput by rememberSaveable { mutableStateOf("") }
    var rateInput by rememberSaveable { mutableStateOf("") }
    var dimensions by rememberSaveable { mutableStateOf("") }
    var roadWidthInput by rememberSaveable { mutableStateOf("40") }
    var facing by rememberSaveable { mutableStateOf("North-East") }
    var approvalType by rememberSaveable { mutableStateOf("HMDA") }
    var plotCategory by rememberSaveable { mutableStateOf("Gated Villa") }
    var isCornerPlot by rememberSaveable { mutableStateOf(false) }
    var description by rememberSaveable { mutableStateOf("") }
    var amenities by rememberSaveable { mutableStateOf("Blacktop Roads,Underground Power,Clear Title") }
    var ownerName by rememberSaveable { mutableStateOf("") }
    var ownerPhone by rememberSaveable { mutableStateOf("") }
    var ownerEmail by rememberSaveable { mutableStateOf("") }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var submittedSuccess by rememberSaveable { mutableStateOf(false) }

    val cities = listOf("Hyderabad", "Bengaluru", "Pune", "Chennai", "Mumbai")
    val approvals = listOf("HMDA", "DTCP", "RERA", "BMRDA", "PMRDA")
    val categories = listOf("Gated Villa", "Commercial", "Hillview Estate", "Farmhouse")
    val facings = listOf("North-East", "East", "North", "West", "South-East")

    val areaSqYards = areaInput.toDoubleOrNull() ?: 0.0
    val ratePerSqYd = rateInput.toDoubleOrNull() ?: 0.0
    val estTotal = areaSqYards * ratePerSqYd

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Text(
                    text = "List Your Land",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "Submit parcel specs for Admin verification & buyer discovery",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 700.dp)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (submittedSuccess) {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f),
                    ),
                    border = BorderStroke(1.dp, VerifiedEmerald.copy(alpha = 0.4f)),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = VerifiedEmerald,
                            )
                            Text(
                                text = "Parcel Submitted for Review!",
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                        Text(
                            text = "Your land listing is now in the Admin Approval Queue. Once approved, buyers can explore it on the map and submit inquiries.",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onGoToAdmin,
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("Open Admin Queue")
                            }
                            OutlinedButton(
                                onClick = { submittedSuccess = false },
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("Add Another")
                            }
                        }
                    }
                }
            }

            // Live Valuation Banner
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "ESTIMATED LISTING VALUE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f),
                        )
                        Text(
                            text = if (estTotal > 0) Formatters.formatCompactPrice(estTotal) else "Enter Sq.Yd & Rate",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    if (areaSqYards > 0) {
                        Text(
                            text = "${(areaSqYards * 9).toInt()} Sq.Ft",
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }

            // Section 1: Parcel Identity
            FormSectionCard(title = "1. Parcel Location & Identity") {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; errorMessage = null },
                    label = { Text("Plot / Project Title *") },
                    placeholder = { Text("e.g., Green Valley East Corner Plot") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("list_title_input"),
                )

                Text("City Corridor", style = MaterialTheme.typography.titleSmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    cities.forEach { cityOption ->
                        FilterChip(
                            selected = city == cityOption,
                            onClick = { city = cityOption },
                            label = { Text(cityOption) },
                        )
                    }
                }

                OutlinedTextField(
                    value = locality,
                    onValueChange = { locality = it; errorMessage = null },
                    label = { Text("Micro-Market / Locality *") },
                    placeholder = { Text("e.g., Mokila, Whitefield, Baner") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("list_locality_input"),
                )
            }

            // Section 2: Area, Dimensions & Pricing
            FormSectionCard(title = "2. Size & Pricing") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = areaInput,
                        onValueChange = {
                            areaInput = it.filter { ch -> ch.isDigit() || ch == '.' }
                            errorMessage = null
                        },
                        label = { Text("Area (Sq. Yards) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("list_area_input"),
                    )
                    OutlinedTextField(
                        value = rateInput,
                        onValueChange = {
                            rateInput = it.filter { ch -> ch.isDigit() || ch == '.' }
                            errorMessage = null
                        },
                        label = { Text("Price / Sq.Yd (₹) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("list_rate_input"),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = dimensions,
                        onValueChange = { dimensions = it },
                        label = { Text("Dimensions (ft)") },
                        placeholder = { Text("40 ft × 60 ft") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = roadWidthInput,
                        onValueChange = { roadWidthInput = it.filter(Char::isDigit) },
                        label = { Text("Road Width (ft)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.75f),
                    )
                }
            }

            // Section 3: Approvals, Category & Facing
            FormSectionCard(title = "3. Legal Approval & Attributes") {
                Text("Approval Authority", style = MaterialTheme.typography.titleSmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    approvals.forEach { option ->
                        FilterChip(
                            selected = approvalType == option,
                            onClick = { approvalType = option },
                            label = { Text(option) },
                        )
                    }
                }

                Text("Plot Category", style = MaterialTheme.typography.titleSmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = plotCategory == cat,
                            onClick = { plotCategory = cat },
                            label = { Text(cat) },
                        )
                    }
                }

                Text("Plot Facing", style = MaterialTheme.typography.titleSmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    facings.forEach { dir ->
                        FilterChip(
                            selected = facing == dir,
                            onClick = { facing = dir },
                            label = { Text(dir) },
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("Corner Plot", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Dual road frontage",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = isCornerPlot,
                        onCheckedChange = { isCornerPlot = it },
                    )
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it; errorMessage = null },
                    label = { Text("Parcel Highlights & Surroundings *") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = amenities,
                    onValueChange = { amenities = it },
                    label = { Text("Infrastructure Tags (comma separated)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Section 4: Landowner Contact
            FormSectionCard(title = "4. Landowner Contact (Lead-Protected)") {
                OutlinedTextField(
                    value = ownerName,
                    onValueChange = { ownerName = it; errorMessage = null },
                    label = { Text("Owner / Representative Name *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("list_owner_name_input"),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = ownerPhone,
                        onValueChange = { ownerPhone = it; errorMessage = null },
                        label = { Text("Phone *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("list_owner_phone_input"),
                    )
                    OutlinedTextField(
                        value = ownerEmail,
                        onValueChange = { ownerEmail = it; errorMessage = null },
                        label = { Text("Email *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("list_owner_email_input"),
                    )
                }
            }

            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            Button(
                onClick = {
                    when {
                        title.trim().length < 4 -> errorMessage = "Please enter a descriptive plot title."
                        locality.trim().isEmpty() -> errorMessage = "Please enter the locality or corridor."
                        areaSqYards <= 0.0 -> errorMessage = "Please enter a valid plot area in Sq. Yards."
                        ratePerSqYd <= 0.0 -> errorMessage = "Please enter a valid rate per Sq. Yard."
                        description.trim().length < 10 -> errorMessage = "Please add a short parcel description."
                        ownerName.trim().length < 2 -> errorMessage = "Please enter the owner's name."
                        ownerPhone.trim().length < 8 -> errorMessage = "Please enter a valid phone number."
                        !ownerEmail.contains("@") -> errorMessage = "Please enter a valid email address."
                        else -> {
                            val imageKey = when (plotCategory) {
                                "Commercial" -> "commercial"
                                "Hillview Estate" -> "hillview"
                                "Farmhouse" -> "farmhouse"
                                else -> "estate"
                            }
                            onSubmitListing(
                                title,
                                locality,
                                city,
                                areaSqYards,
                                ratePerSqYd,
                                dimensions,
                                facing,
                                roadWidthInput.toIntOrNull() ?: 40,
                                approvalType,
                                plotCategory,
                                isCornerPlot,
                                description,
                                amenities,
                                ownerName,
                                ownerPhone,
                                ownerEmail,
                                imageKey,
                            )
                            title = ""
                            locality = ""
                            areaInput = ""
                            rateInput = ""
                            dimensions = ""
                            description = ""
                            ownerName = ""
                            ownerPhone = ""
                            ownerEmail = ""
                            errorMessage = null
                            submittedSuccess = true
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("list_submit_button"),
            ) {
                Icon(Icons.Filled.AddBusiness, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(8.dp))
                Text("Submit Land for Verification")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun FormSectionCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            content()
        }
    }
}
