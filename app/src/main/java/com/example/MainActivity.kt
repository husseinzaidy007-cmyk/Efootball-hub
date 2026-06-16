package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppShell()
            }
        }
    }
}

enum class NavigationTab {
    MARKETPLACE,
    SELL,
    COMMUNITY,
    ADMIN
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MainAppShell() {
    val viewModel: MarketplaceViewModel = viewModel()
    var currentTab by remember { mutableStateOf(NavigationTab.MARKETPLACE) }
    
    val isAdminMode by viewModel.isAdminMode.collectAsState()
    val pendingAccounts by viewModel.pendingAccounts.collectAsState()
    val syncStatus by viewModel.syncStatus.collectAsState()

    Scaffold(
        bottomBar = {
            Column {
                HorizontalDivider(color = Color(0xFF43474E), thickness = 1.dp)
                NavigationBar(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .testTag("app_bottom_nav"),
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    val tabColors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    )

                    // Marketplace Tab
                    NavigationBarItem(
                        selected = currentTab == NavigationTab.MARKETPLACE,
                        onClick = { currentTab = NavigationTab.MARKETPLACE },
                        icon = { Icon(Icons.Default.Storefront, contentDescription = "Marketplace") },
                        label = { Text("Market", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("nav_market_tab"),
                        colors = tabColors
                    )

                    // Sell Tab
                    NavigationBarItem(
                        selected = currentTab == NavigationTab.SELL,
                        onClick = { currentTab = NavigationTab.SELL },
                        icon = { Icon(Icons.Default.FileUpload, contentDescription = "Sell") },
                        label = { Text("Submit Offer", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("nav_sell_tab"),
                        colors = tabColors
                    )

                    // Community Tab
                    NavigationBarItem(
                        selected = currentTab == NavigationTab.COMMUNITY,
                        onClick = { currentTab = NavigationTab.COMMUNITY },
                        icon = { Icon(Icons.Default.Forum, contentDescription = "Community") },
                        label = { Text("Community", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("nav_community_tab"),
                        colors = tabColors
                    )

                    // Admin Tab (Always visible but has badge and custom styled borders)
                    NavigationBarItem(
                        selected = currentTab == NavigationTab.ADMIN,
                        onClick = { currentTab = NavigationTab.ADMIN },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (pendingAccounts.isNotEmpty()) {
                                        Badge(
                                            containerColor = MaterialTheme.colorScheme.error,
                                            contentColor = Color.White
                                        ) {
                                            Text(pendingAccounts.size.toString())
                                        }
                                    }
                                }
                            ) {
                                Icon(Icons.Default.AdminPanelSettings, contentDescription = "Admin")
                            }
                        },
                        label = { Text("Admin Console", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("nav_admin_tab"),
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = if (isAdminMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                            selectedTextColor = if (isAdminMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            indicatorColor = if (isAdminMode) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                        )
                    )
                }
            }
        },
        topBar = {
            // Simulated Role / Mode Banner at the absolute top
            Surface(
                color = if (isAdminMode) MaterialTheme.colorScheme.error.copy(alpha = 0.2f) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.Start
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (isAdminMode) Icons.Default.Security else Icons.Default.AccountCircle,
                                contentDescription = "Role Mode",
                                tint = if (isAdminMode) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isAdminMode) "Simulated Role: ADMINISTRATOR" else "Simulated Role: CLIENT BUYER/SELLER",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isAdminMode) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(2.dp))
                        
                        // Cloud Sync Badge
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clickable { viewModel.refreshFromCloud() }
                                .padding(vertical = 1.dp)
                        ) {
                            val (indicatorColor, statusText, isSyncing) = when (syncStatus) {
                                MarketplaceViewModel.SyncStatus.SYNCING -> Triple(Color(0xFFF1C40F), "Refreshing cloud...", true)
                                MarketplaceViewModel.SyncStatus.SUCCESS -> Triple(Color(0xFF2ECC71), "Cloud DB [Synced Live]", false)
                                MarketplaceViewModel.SyncStatus.ERROR -> Triple(Color(0xFFE74C3C), "Local SQLite Mode", false)
                                else -> Triple(Color(0xFF3498DB), "Cloud Connected", false)
                            }
                            
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(indicatorColor, androidx.compose.foundation.shape.CircleShape)
                            )
                            Text(
                                text = statusText,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                            )
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Force manual refresh",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.size(10.dp)
                            )
                        }
                    }

                    // Role Switching Toggle (Allows trying both seller & reviewer flow in same app easily!)
                    Button(
                        onClick = { viewModel.toggleRole() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isAdminMode) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                            contentColor = if (isAdminMode) Color.White else MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier
                            .height(28.dp)
                            .testTag("toggle_admin_role_btn")
                    ) {
                        Text(
                            text = if (isAdminMode) "Switch User" else "Switch Admin",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (currentTab) {
                NavigationTab.MARKETPLACE -> {
                    MarketplaceScreen(
                        viewModel = viewModel,
                        onNavigateToSell = { currentTab = NavigationTab.SELL }
                    )
                }
                NavigationTab.SELL -> {
                    ApplyToSellScreen(
                        viewModel = viewModel,
                        onNavigateToMarket = { currentTab = NavigationTab.MARKETPLACE }
                    )
                }
                NavigationTab.COMMUNITY -> {
                    CommunityScreen(
                        viewModel = viewModel
                    )
                }
                NavigationTab.ADMIN -> {
                    AdminScreen(
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

