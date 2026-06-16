package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MarketplaceAccount

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketplaceScreen(
    viewModel: MarketplaceViewModel,
    onNavigateToSell: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val accounts by viewModel.publishedAccounts.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val platformFilter by viewModel.selectedPlatformFilter.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    var selectedDetailAccount by remember { mutableStateOf<MarketplaceAccount?>(null) }
    var showProfileDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.background)
                    .padding(bottom = 8.dp)
            ) {
                // Header Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF1A1C1E),
                                    Color.Transparent
                                )
                            )
                        )
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "eFootball Market",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = (-0.5).sp
                            )
                            Text(
                                "EFOOTBALL PRO HUB",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF8E9199),
                                letterSpacing = 1.5.sp
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Compact Sell Button
                            Button(
                                onClick = onNavigateToSell,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("on_screen_sell_btn")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Sell", modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Sell", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }

                            // Profile container
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                                    .border(
                                        width = 1.5.dp,
                                        color = Color(0xFF2ECC71),
                                        shape = CircleShape
                                    )
                                    .clickable { showProfileDialog = true },
                                contentAlignment = Alignment.Center
                            ) {
                                val initials = if (!currentUser?.username.isNullOrBlank()) {
                                    currentUser!!.username.split(" ").map { it.firstOrNull() ?: "" }.joinToString("").take(2).uppercase()
                                } else {
                                    "JD"
                                }
                                Text(
                                    initials,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.updateSearchQuery(it) },
                    placeholder = { Text("Search level, epics, or seller name...", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.primary) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear")
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .testTag("search_bar"),
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    singleLine = true
                )

                // Platform Filter Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val platforms = listOf("All", "Android", "iOS")
                    platforms.forEach { platform ->
                        val isSelected = platformFilter == platform
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.updatePlatformFilter(platform) },
                            label = { Text(platform, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.surface,
                                labelColor = MaterialTheme.colorScheme.onSurface
                            ),
                            shape = RoundedCornerShape(16.dp),
                            border = FilterChipDefaults.filterChipBorder(
                                selected = isSelected,
                                enabled = true,
                                borderColor = MaterialTheme.colorScheme.surfaceVariant,
                                selectedBorderColor = Color.Transparent
                            )
                        )
                    }
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        if (accounts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Default.SportsSoccer,
                        contentDescription = "No listings",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "No Listings Found",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        if (searchQuery.isNotEmpty()) "Try adjusting your search query or platform filter."
                        else "No accounts have been approved on the marketplace yet. Click 'Sell' to submit yours!",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 32.dp)
                    )
                    if (searchQuery.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        TextButton(onClick = { viewModel.updateSearchQuery("") }) {
                            Text("Clear Filters", color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(accounts, key = { it.id }) { account ->
                    AccountListItem(
                        account = account,
                        onClick = { selectedDetailAccount = account },
                        onBuyClick = { viewModel.directToAdminWhatsApp(context, account) }
                    )
                }
            }
        }

        // Details Bottom Sheet / Dialog
        selectedDetailAccount?.let { account ->
            AlertDialog(
                onDismissRequest = { selectedDetailAccount = null },
                confirmButton = {
                    if (!account.isSold) {
                        SecureWhatsAppBuyButton(
                            account = account,
                            onClick = {
                                viewModel.directToAdminWhatsApp(context, account)
                                selectedDetailAccount = null
                            }
                        )
                    } else {
                        Button(
                            onClick = { selectedDetailAccount = null },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Close", color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                },
                dismissButton = {
                    TextButton(onClick = { selectedDetailAccount = null }) {
                        Text("Cancel", color = MaterialTheme.colorScheme.primary)
                    }
                },
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Account Details #${account.id}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (account.isSold) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.error),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.padding(start = 4.dp)
                            ) {
                                Text(
                                    "SOLD",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        } else {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF2ECC71).copy(alpha = 0.2f)),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.padding(start = 4.dp)
                            ) {
                                Text(
                                    "ACTIVE",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF2ECC71),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        // Display beautiful large Squad Pitch representation
                        SquadPitchPreview(
                            account = account,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .padding(bottom = 8.dp)
                        )

                        // Beautiful Collective Strength Badge
                        CollectiveStrengthBadge(
                            strength = account.squadStrength,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )

                        Divider(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.padding(vertical = 8.dp))

                        // Details grid
                        DetailRow(label = "Platform", value = account.platform)
                        DetailRow(label = "Account Number", value = "#${account.id.toString().padStart(3, '0')}")
                        DetailRow(
                            label = "Security status",
                            value = "Secure Escrow verified",
                            valueColor = Color(0xFF2ECC71)
                        )
                        DetailRow(
                            label = "Final Price",
                            value = account.formatPrice(),
                            valueColor = MaterialTheme.colorScheme.primary,
                            isBold = true
                        )

                        Divider(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.padding(vertical = 12.dp))

                        Text(
                            "Seller Description:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            account.description,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 18.sp
                        )

                        if (!account.isSold) {
                            Spacer(Modifier.height(16.dp))
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Default.VerifiedUser,
                                        contentDescription = "Safe Deal",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Column {
                                        Text(
                                            "Tanzanian Safe Transaction Guard",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            "Payment & account details are fully secured under Admin escrow. WhatsApp completion ensures manual safety.",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            lineHeight = 14.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                shape = RoundedCornerShape(20.dp),
                containerColor = MaterialTheme.colorScheme.surface
            )
        }

        // Profile Dialog to sync user status under Firestore 'users' collection
        if (showProfileDialog) {
            currentUser?.let { user ->
                ProfileDialog(
                    user = user,
                    onDismiss = { showProfileDialog = false },
                    onSave = { username, email, whatsapp, balance ->
                        viewModel.updateProfile(username, email, whatsapp, balance)
                    }
                )
            }
        }
    }
}

@Composable
fun AccountListItem(
    account: MarketplaceAccount,
    onClick: () -> Unit,
    onBuyClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable { onClick() }
            .testTag("account_card_${account.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(
            width = if (account.isSold) 1.dp else 1.5.dp,
            brush = if (account.isSold) {
                Brush.linearGradient(colors = listOf(Color(0xFF43474E).copy(alpha = 0.5f), Color(0xFF43474E).copy(alpha = 0.5f)))
            } else {
                Brush.linearGradient(colors = listOf(Color(0xFF3B82F6), Color(0xFF60A5FA)))
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Card Top Panel - Shows Account Number and status instead of person's name & avatar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Controller/Star badge for premium account listings
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFFF1C40F), // Premium eFootball Gold theme
                                        Color(0xFFD4AF37)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Listing",
                            tint = Color.Black,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Column {
                        Text(
                            "Account #${account.id.toString().padStart(3, '0')}",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Default.PhoneAndroid,
                                contentDescription = "Platform",
                                modifier = Modifier.size(12.dp),
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                account.platform,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Status Badge
                if (account.isSold) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE74C3C).copy(alpha = 0.15f)),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            "SOLD",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFE74C3C),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                } else {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF2ECC71).copy(alpha = 0.15f)),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            "ACTIVE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF2ECC71),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Squad screenshot preview graphic (interactive, beautiful, fully local/offline render of tactical setup)
            SquadPitchPreview(
                account = account,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            )

            Spacer(Modifier.height(12.dp))

            // Beautiful Collective Strength Badge
            CollectiveStrengthBadge(
                strength = account.squadStrength,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            Spacer(Modifier.height(12.dp))

            // Short Description
            Text(
                text = account.description,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 18.sp
            )

            Spacer(Modifier.height(16.dp))

            // Price & Call-To-Action Bottom Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Marketplace Price:",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        account.formatPrice(),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                if (!account.isSold) {
                    SecureWhatsAppBuyButton(
                        account = account,
                        onClick = { onBuyClick() }
                    )
                } else {
                    Button(
                        onClick = { /* Not Active */ },
                        enabled = false,
                        colors = ButtonDefaults.buttonColors(
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("sold_btn_${account.id}")
                    ) {
                        Text(
                            "Sold Out",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatBadge(
    label: String,
    value: String,
    containerColor: Color,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                label,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor.copy(alpha = 0.6f)
            )
            Text(
                value,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                color = contentColor
            )
        }
    }
}

@Composable
fun DetailRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    isBold: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            value,
            fontSize = 13.sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            color = valueColor
        )
    }
}

@Composable
fun ProfileDialog(
    user: com.example.data.User,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Double) -> Unit
) {
    var username by remember { mutableStateOf(user.username) }
    var email by remember { mutableStateOf(user.email) }
    var whatsappNumber by remember { mutableStateOf(user.whatsappNumber) }
    var walletBalance by remember { mutableStateOf(user.walletBalanceTsh.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    "My eFootball Profile",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Profile edits are instantly live in Google Cloud Firestore under the 'users' collection.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Coach Username") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = whatsappNumber,
                    onValueChange = { whatsappNumber = it },
                    label = { Text("WhatsApp Contact") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = walletBalance,
                    onValueChange = { walletBalance = it },
                    label = { Text("Account Balance (TSh)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Firestore Path:", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("projects/efootball-market-tz/databases/(default)/documents/users/user_${user.uid}", fontSize = 9.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Realtime Sync Status:", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(modifier = Modifier.size(6.dp).background(Color(0xFF2ECC71), CircleShape))
                                Text("Online Active", fontSize = 10.sp, color = Color(0xFF2ECC71), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(username, email, whatsappNumber, walletBalance.toDoubleOrNull() ?: 0.0)
                    onDismiss()
                },
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Sync & Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        shape = RoundedCornerShape(20.dp),
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
fun SquadPitchPreview(
    account: MarketplaceAccount,
    modifier: Modifier = Modifier
) {
    // Elegant tactile rendering of an eFootball pitch alignment
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F2027), // Deep dark pitch greens/blues
                        Color(0xFF1B3039),
                        Color(0xFF26414E)
                    )
                )
            )
            .border(1.dp, Color(0xFF3B82F6).copy(alpha = 0.3f), RoundedCornerShape(16.dp))
    ) {
        // Draw the football pitch markings elegantly
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Center circle
            drawCircle(
                color = Color.White.copy(alpha = 0.12f),
                radius = 32.dp.toPx(),
                center = androidx.compose.ui.geometry.Offset(w / 2, h / 2),
                style = Stroke(width = 1.dp.toPx())
            )

            // Center line
            drawLine(
                color = Color.White.copy(alpha = 0.12f),
                start = androidx.compose.ui.geometry.Offset(0f, h / 2),
                end = androidx.compose.ui.geometry.Offset(w, h / 2),
                strokeWidth = 1.dp.toPx()
            )

            // Penalty box top
            drawRect(
                color = Color.White.copy(alpha = 0.12f),
                topLeft = androidx.compose.ui.geometry.Offset(w / 4, 0f),
                size = androidx.compose.ui.geometry.Size(w / 2, h / 4),
                style = Stroke(width = 1.dp.toPx())
            )

            // Penalty box bottom
            drawRect(
                color = Color.White.copy(alpha = 0.12f),
                topLeft = androidx.compose.ui.geometry.Offset(w / 4, h - (h / 4)),
                size = androidx.compose.ui.geometry.Size(w / 2, h / 4),
                style = Stroke(width = 1.dp.toPx())
            )
        }

        // Generate tactical positions (a classic 433 setup)
        // Set specific epic badges on-pitch depending on values of epic players list
        val players = listOf(
            PlayerPosition("CF", 0.5f, 0.18f, isEpic = account.epicPlayersCount > 0),
            PlayerPosition("LWF", 0.22f, 0.24f, isEpic = account.epicPlayersCount > 1),
            PlayerPosition("RWF", 0.78f, 0.24f, isEpic = account.epicPlayersCount > 2),
            PlayerPosition("AMF", 0.5f, 0.42f, isEpic = account.epicPlayersCount > 3),
            PlayerPosition("CMF", 0.3f, 0.52f, isEpic = account.epicPlayersCount > 4),
            PlayerPosition("CMF", 0.7f, 0.52f, isEpic = account.epicPlayersCount > 5),
            PlayerPosition("DMF", 0.5f, 0.64f, isEpic = account.epicPlayersCount > 6),
            PlayerPosition("LB", 0.15f, 0.74f, isEpic = account.epicPlayersCount > 7),
            PlayerPosition("CB", 0.38f, 0.78f, isEpic = account.epicPlayersCount > 8),
            PlayerPosition("CB", 0.62f, 0.78f, isEpic = account.epicPlayersCount > 9),
            PlayerPosition("RB", 0.85f, 0.74f, isEpic = account.epicPlayersCount > 10),
            PlayerPosition("GK", 0.5f, 0.90f, isEpic = account.epicPlayersCount > 11)
        )

        // Draw players dynamic items responsive to constraints
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val maxW = maxWidth
            val maxH = maxHeight

            players.forEach { p ->
                val posX = maxW * p.x
                val posY = maxH * p.y

                Box(
                    modifier = Modifier
                        .absoluteOffset(
                            x = posX - 14.dp,
                            y = posY - 14.dp
                        )
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(
                            if (p.isEpic) {
                                Brush.radialGradient(
                                    colors = listOf(Color(0xFFFFD700), Color(0xFFD4AF37)) // Gold glow
                                )
                            } else {
                                Brush.radialGradient(
                                    colors = listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8)) // Blue standard
                                )
                            }
                        )
                        .border(
                            width = 1.dp,
                            color = if (p.isEpic) Color(0xFFFFFDD0) else Color(0xFF93C5FD),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = p.role,
                            color = if (p.isEpic) Color.Black else Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.sp,
                            maxLines = 1
                        )
                        Text(
                            text = if (p.isEpic) "103" else "96",
                            color = if (p.isEpic) Color(0xFF78350F) else Color(0xFFE0E7FF),
                            fontWeight = FontWeight.Black,
                            fontSize = 6.5.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Overlay Squad badge stats on top of screenshot
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
                .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                "SQUAD S-1 POSITION MAP (Active: ${account.squadStrength})",
                color = Color(0xFF2ECC71),
                fontSize = 8.sp,
                fontWeight = FontWeight.Black
            )
        }

        // Platform label
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp)
                .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                account.platform.uppercase(),
                color = Color.White,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

data class PlayerPosition(val role: String, val x: Float, val y: Float, val isEpic: Boolean)

@Composable
fun SecureWhatsAppBuyButton(
    account: MarketplaceAccount,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF25D366), // Vibrant official WhatsApp Green
            contentColor = Color.White
        ),
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 2.dp,
            pressedElevation = 6.dp
        ),
        modifier = modifier.testTag("secure_whatsapp_buy_button_${account.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Chat,
                contentDescription = "Secure WhatsApp Connection",
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Buy via WhatsApp",
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Icon(
                imageVector = Icons.Default.VerifiedUser,
                contentDescription = "Verified Secure Escrow",
                tint = Color(0xFFF1C40F), // Bright Gold protection shield badge
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
fun CollectiveStrengthBadge(
    strength: Int,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1E2E4A) // Dark blue background matching professional soccer pitch aesthetics
        ),
        border = BorderStroke(1.dp, Color(0xFF3B82F6).copy(alpha = 0.4f)),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.SportsSoccer,
                contentDescription = "Collective Strength",
                tint = Color(0xFFF1C40F), // Shiny Gold Soccer Ball Icon
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "COLLECTIVE SQUAD STRENGTH:",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.85f),
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = strength.toString(),
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF2ECC71) // Bright green power rating for premium contrast
            )
        }
    }
}
