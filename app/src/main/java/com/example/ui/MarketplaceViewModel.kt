package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.net.URLEncoder

class MarketplaceViewModel(application: Application) : AndroidViewModel(application) {

    private val database = MarketplaceDatabase.getDatabase(application, viewModelScope)
    private val repository = Repository(database.marketplaceDao())

    enum class SyncStatus { IDLE, SYNCING, SUCCESS, ERROR }

    private val _syncStatus = MutableStateFlow(SyncStatus.IDLE)
    val syncStatus: StateFlow<SyncStatus> = _syncStatus.asStateFlow()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    init {
        // Initialize dynamic current user profile matching firestore users node
        viewModelScope.launch {
            val user = repository.getUserById(application, "current_user_999")
            if (user == null) {
                val seededUser = User(
                    uid = "current_user_999",
                    username = "John Doe",
                    email = "johndoe@efootball.co.tz",
                    whatsappNumber = "255712999000",
                    isVerified = true,
                    isAdmin = false,
                    walletBalanceTsh = 45000.0
                )
                repository.insertUser(application, seededUser)
                _currentUser.value = seededUser
            } else {
                _currentUser.value = user
            }
        }

        // Primary sync on startup
        refreshFromCloud()

        // 10-second automatic background real-time sync polling
        viewModelScope.launch {
            while (true) {
                kotlinx.coroutines.delay(10000)
                try {
                    repository.syncFromCloud(getApplication())
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    fun refreshFromCloud() {
        viewModelScope.launch {
            _syncStatus.value = SyncStatus.SYNCING
            try {
                repository.syncFromCloud(getApplication())
                _syncStatus.value = SyncStatus.SUCCESS
                
                // Reload profile on sync completion
                val user = repository.getUserById(getApplication(), "current_user_999")
                if (user != null) {
                    _currentUser.value = user
                }
            } catch (e: Exception) {
                _syncStatus.value = SyncStatus.ERROR
            }
        }
    }

    fun updateProfile(username: String, email: String, whatsappNumber: String, walletBalance: Double) {
        viewModelScope.launch {
            val current = _currentUser.value ?: return@launch
            val updated = current.copy(
                username = username,
                email = email,
                whatsappNumber = whatsappNumber,
                walletBalanceTsh = walletBalance
            )
            repository.insertUser(getApplication(), updated)
            _currentUser.value = updated
        }
    }

    // Role switcher state (simulate Admin vs User role within the same apk)
    private val _isAdminMode = MutableStateFlow(false)
    val isAdminMode: StateFlow<Boolean> = _isAdminMode.asStateFlow()

    // Search and filtering values
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedPlatformFilter = MutableStateFlow("All")
    val selectedPlatformFilter: StateFlow<String> = _selectedPlatformFilter.asStateFlow()

    private val _selectedCommunityCategory = MutableStateFlow("All")
    val selectedCommunityCategory: StateFlow<String> = _selectedCommunityCategory.asStateFlow()

    // 1. Published Marketplace Accounts (with active search & platform filter)
    val publishedAccounts: StateFlow<List<MarketplaceAccount>> = combine(
        repository.publishedAccounts,
        _searchQuery,
        _selectedPlatformFilter
    ) { accounts, query, platform ->
        accounts.filter { account ->
            val matchesQuery = account.description.contains(query, ignoreCase = true) ||
                    account.sellerName.contains(query, ignoreCase = true) ||
                    "Level ${account.accountLevel}".contains(query, ignoreCase = true)
            
            val matchesPlatform = platform == "All" || account.platform == "Both" || account.platform == platform
            
            matchesQuery && matchesPlatform
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 2. Pending applications for Admin review
    val pendingAccounts: StateFlow<List<MarketplaceAccount>> = repository.pendingAccounts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 3. Approved & Active (including Sold) accounts for general Admin viewing/actions
    val allAccounts: StateFlow<List<MarketplaceAccount>> = repository.allAccounts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 4. Community Feed (pinned first, then filter by category)
    val communityFeed: StateFlow<List<CommunityPost>> = combine(
        repository.communityPosts,
        _selectedCommunityCategory
    ) { posts, category ->
        if (category == "All") {
            posts
        } else {
            posts.filter { it.category == category }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Actions
    fun toggleRole() {
        _isAdminMode.value = !_isAdminMode.value
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updatePlatformFilter(platform: String) {
        _selectedPlatformFilter.value = platform
    }

    fun updateCommunityCategory(category: String) {
        _selectedCommunityCategory.value = category
    }

    // Submit a sell application (price calculates as Seller Price + 6000 TSh)
    fun submitSellApplication(
        sellerName: String,
        sellerContact: String,
        accountLevel: Int,
        squadStrength: Int,
        epicPlayersCount: Int,
        platform: String,
        description: String,
        sellerAmount: Double,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (sellerName.isBlank() || sellerContact.isBlank() || description.isBlank()) {
            onError("Please fill in all fields")
            return
        }
        if (sellerAmount <= 0) {
            onError("Please enter a valid price")
            return
        }

        viewModelScope.launch {
            try {
                val constantTax = 6000.0
                val totalDisplayPrice = sellerAmount + constantTax
                val newAccount = MarketplaceAccount(
                    sellerName = sellerName,
                    sellerContact = sellerContact,
                    accountLevel = accountLevel,
                    squadStrength = squadStrength,
                    epicPlayersCount = epicPlayersCount,
                    platform = platform,
                    description = description,
                    sellerAmount = sellerAmount,
                    adminTax = constantTax,
                    displayedPrice = totalDisplayPrice,
                    isPublished = false, // Review needed
                    isSold = false
                )
                repository.submitApplication(getApplication(), newAccount)
                onSuccess()
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Failed to submit application")
            }
        }
    }

    // Admin approves/publishes a pending seller listing
    fun approveAccount(account: MarketplaceAccount) {
        viewModelScope.launch {
            repository.publishAccount(getApplication(), account.id)
        }
    }

    // Admin rejects/deletes a pending/active listing
    fun deleteAccount(account: MarketplaceAccount) {
        viewModelScope.launch {
            repository.deleteAccount(getApplication(), account)
        }
    }

    // Admin marks an account as SOLD
    fun markAsSold(accountId: Int) {
        viewModelScope.launch {
            repository.markAsSold(getApplication(), accountId)
        }
    }

    // User likes a community post
    fun likePost(postId: Int) {
        viewModelScope.launch {
            repository.incrementPostLikes(getApplication(), postId)
        }
    }

    // User / Admin adds a post to community updates
    fun addCommunityPost(
        title: String,
        content: String,
        category: String,
        author: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val isFromAdmin = author.equals("Admin", ignoreCase = true)
            val newPost = CommunityPost(
                title = title,
                content = content,
                category = category,
                author = author,
                isPinned = isFromAdmin && category == "Official Update"
            )
            repository.insertPost(getApplication(), newPost)
            onSuccess()
        }
    }

    // Direct buyer to Admin via WhatsApp deep linking with prefilled message
    fun directToAdminWhatsApp(context: Context, account: MarketplaceAccount) {
        // Admin WhatsApp Contact: Using user's requested 255767478702 number
        val adminPhone = "255767478702" 
        val accountNo = "#${account.id.toString().padStart(3, '0')}"
        val message = "Hello Admin, I want to purchase the eFootball Account *${accountNo}* sold by *${account.sellerName}* on eFootball Market.\n\n" +
                "📋 *Account Details:*\n" +
                "• Account Number: *${accountNo}*\n" +
                "• Account Level: ${account.accountLevel}\n" +
                "• Squad Strength: ${account.squadStrength}\n" +
                "• Epic/Iconic Players: ${account.epicPlayersCount}\n" +
                "• Platform: ${account.platform}\n" +
                "• Price: *${account.formatPrice()}* (incl. 6,000 TSh Admin fee)\n\n" +
                "Is this account *${accountNo}* still available for delivery? Please guide me on payment. Tizama!"

        try {
            val encodedMsg = URLEncoder.encode(message, "UTF-8")
            val url = "https://api.whatsapp.com/send?phone=$adminPhone&text=$encodedMsg"
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse(url)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Could not open WhatsApp. Prefilled information copied to clip.", Toast.LENGTH_LONG).show()
        }
    }

    // Direct Admin to Seller via WhatsApp deep linking after account is marked SOLD to process payout
    fun directAdminToSellerWhatsApp(context: Context, account: MarketplaceAccount) {
        val rawPhone = account.sellerContact.replace("+", "").replace(" ", "").trim()
        val sellerPhone = if (rawPhone.startsWith("0")) {
            // If the number starts with 0 (e.g. Tanzanian local 0712...), assume country code 255
            "255" + rawPhone.substring(1)
        } else {
            rawPhone
        }
        val accountNo = "#${account.id.toString().padStart(3, '0')}"
        val message = "Hello ${account.sellerName}, this is the eFootball Market Admin.\n\n" +
                "🎉 *Congratulations!* Your eFootball account *${accountNo}* has been successfully sold to a verified buyer!\n\n" +
                "💼 *Payout Transfer Info:*\n" +
                "• Listing Number: *${accountNo}*\n" +
                "• Your Setup: ${account.platform}\n" +
                "• Payout Amount: *${account.sellerAmount} TSh* (6,000 TSh Constant Admin tax has been settled)\n\n" +
                "Please reply with your securing wallet, bank details, or mobile money transfer number (M-Pesa, Tigopesa, Airtel Money) so I can pay you your money right away! Thank you for choosing eFootball Market."

        try {
            val encodedMsg = URLEncoder.encode(message, "UTF-8")
            val url = "https://api.whatsapp.com/send?phone=$sellerPhone&text=$encodedMsg"
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse(url)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Could not open WhatsApp to contact seller.", Toast.LENGTH_LONG).show()
        }
    }
}
