package com.example.ui

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApplyToSellScreen(
    viewModel: MarketplaceViewModel,
    onNavigateToMarket: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var sellerName by remember { mutableStateOf("") }
    var sellerContact by remember { mutableStateOf("") }
    var accountLevel by remember { mutableStateOf("100") }
    var squadStrength by remember { mutableStateOf("3100") }
    var epicCount by remember { mutableStateOf(5f) }
    var platform by remember { mutableStateOf("Android") }
    var description by remember { mutableStateOf("") }
    var sellerAmount by remember { mutableStateOf("") }

    var isSubmitting by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }

    // Dynamic calculus variables
    val taxAmount = 6000.0
    val parsedAmount = sellerAmount.toDoubleOrNull() ?: 0.0
    val displayedPrice = parsedAmount + taxAmount

    val currencyFormatter = remember { NumberFormat.getNumberInstance(Locale.US) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Submit Sell Offer", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onNavigateToMarket) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Card guiding the user
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = "Review Notice",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                    Column {
                        Text(
                            "Seller Application Review",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            "Every custom application is securely held and reviewed by the Admin queue. Upon approval, your account is pushed instantly onto the live market feed.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 14.sp
                        )
                    }
                }
            }

            Text("SOCIODEMOGRAPHIC & CONTACT INFO", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

            // Seller Name
            OutlinedTextField(
                value = sellerName,
                onValueChange = { sellerName = it },
                label = { Text("Seller Username/Nickname") },
                placeholder = { Text("e.g., SubiTZ") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Name") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_seller_name"),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            // Seller Phone
            OutlinedTextField(
                value = sellerContact,
                onValueChange = { sellerContact = it },
                label = { Text("WhatsApp Contact Number") },
                placeholder = { Text("e.g., 255711223344") },
                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = "Phone") },
                supportingText = { Text("Include country code (e.g., 255 for Tanzania)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_seller_contact"),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Text("EFOOTBALL GAME ACCOUNT COMPLEXITY", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Account level
                OutlinedTextField(
                    value = accountLevel,
                    onValueChange = { accountLevel = it },
                    label = { Text("Account Level") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_account_level"),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                // Squad strength
                OutlinedTextField(
                    value = squadStrength,
                    onValueChange = { squadStrength = it },
                    label = { Text("Squad Power") },
                    placeholder = { Text("e.g. 3120") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_squad_strength"),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // Platform Picker
            Column {
                Text("Select Platform", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val platforms = listOf("Android", "iOS", "Both")
                    platforms.forEach { p ->
                        val isSel = platform == p
                        Button(
                            onClick = { platform = p },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                contentColor = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            ),
                            border = BorderStroke(1.dp, if (isSel) Color.Transparent else MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("platform_btn_$p"),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(p, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Epic/Iconic Slider
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Epic/Iconic Boosted Players count", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${epicCount.toInt()} Players", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                Slider(
                    value = epicCount,
                    onValueChange = { epicCount = it },
                    valueRange = 0f..50f,
                    steps = 49,
                    colors = SliderDefaults.colors(
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                        thumbColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("epic_player_slider")
                )
            }

            // Description
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Listing Description / Details") },
                placeholder = { Text("e.g. Features epic Ronaldinho Booster, Big Time Cristiano, over 300,000 GP, and 12 spare skill tokens. All standard players maxed out.") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .testTag("input_description"),
                maxLines = 4,
                shape = RoundedCornerShape(12.dp)
            )

            Text("TRANSACTION PRICING (TANZANIAN SHILLINGS)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

            // Price Field
            OutlinedTextField(
                value = sellerAmount,
                onValueChange = { sellerAmount = it },
                label = { Text("Your Requested Payout Price (TSh)") },
                placeholder = { Text("e.g., 15000") },
                leadingIcon = { Icon(Icons.Default.Payments, contentDescription = "Price") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_seller_amount"),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            // Pricing Invoice Breakdown Panel
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Dynamic Listing Bill Breakdown", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Base Seller Request:", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "${currencyFormatter.format(parsedAmount)} TSh",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Admin Constant Tax:", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Default.Verified, contentDescription = "Verfied Fee", modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.secondary)
                        }
                        Text(
                            "${currencyFormatter.format(taxAmount.toInt())} TSh",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    Divider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Marketplace Display Price:", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text(
                            "${currencyFormatter.format(displayedPrice)} TSh",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Submit Button
            Button(
                onClick = {
                    val amountVal = sellerAmount.toDoubleOrNull()
                    if (sellerName.isBlank() || sellerContact.isBlank() || description.isBlank()) {
                        Toast.makeText(context, "Please fill in all details first!", Toast.LENGTH_SHORT).show()
                    } else if (amountVal == null || amountVal <= 0.0) {
                        Toast.makeText(context, "Enter a valid pricing payout", Toast.LENGTH_SHORT).show()
                    } else {
                        isSubmitting = true
                        viewModel.submitSellApplication(
                            sellerName = sellerName,
                            sellerContact = sellerContact,
                            accountLevel = accountLevel.toIntOrNull() ?: 0,
                            squadStrength = squadStrength.toIntOrNull() ?: 0,
                            epicPlayersCount = epicCount.toInt(),
                            platform = platform,
                            description = description,
                            sellerAmount = amountVal,
                            onSuccess = {
                                isSubmitting = false
                                showSuccessDialog = true
                            },
                            onError = { err ->
                                isSubmitting = false
                                Toast.makeText(context, "Error: $err", Toast.LENGTH_LONG).show()
                            }
                        )
                    }
                },
                enabled = !isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_form_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp))
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CloudUpload, contentDescription = "Apply")
                        Spacer(Modifier.width(8.dp))
                        Text("Submit Listing For Review", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }

            Spacer(Modifier.height(48.dp))
        }

        if (showSuccessDialog) {
            AlertDialog(
                onDismissRequest = {
                    showSuccessDialog = false
                    onNavigateToMarket()
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showSuccessDialog = false
                            onNavigateToMarket()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Text("Back to Marketplace", color = Color.White)
                    }
                },
                title = {
                    Text("✅ Application Submitted!", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                },
                text = {
                    Text(
                        "Your eFootball account listing (#${sellerName}) was added to the secure escrow queue. Admin reviews each offer carefully before publishing it to the web marketplace. Standard Constant Tax of 6,000 TSh is appended to preserve safe operations.",
                        fontSize = 14.sp
                    )
                },
                shape = RoundedCornerShape(20.dp),
                containerColor = MaterialTheme.colorScheme.surface
            )
        }
    }
}
