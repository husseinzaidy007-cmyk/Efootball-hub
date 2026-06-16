package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [MarketplaceAccount::class, CommunityPost::class, User::class],
    version = 2,
    exportSchema = false
)
abstract class MarketplaceDatabase : RoomDatabase() {

    abstract fun marketplaceDao(): MarketplaceDao

    companion object {
        @Volatile
        private var INSTANCE: MarketplaceDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): MarketplaceDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MarketplaceDatabase::class.java,
                    "efootball_marketplace_db"
                )
                .fallbackToDestructiveMigration()
                .addCallback(DatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {

        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    val dao = database.marketplaceDao()
                    seedData(dao)
                }
            }
        }

        private suspend fun seedData(dao: MarketplaceDao) {
            val currentTime = System.currentTimeMillis()

            // Seed Marketplace Accounts
            dao.insertAccount(
                MarketplaceAccount(
                    sellerName = "Admin",
                    sellerContact = "255712345678", // Sample Tanzanian Whatsapp
                    accountLevel = 145,
                    squadStrength = 3280,
                    epicPlayersCount = 18,
                    platform = "Both",
                    description = "Premium Epic Account containing Lionel Messi (Big Time 2015), Adriano (Epic), and Patrick Vieira. Perfect for competing in Division 1. Verified and fully secure.",
                    sellerAmount = 24000.0,
                    adminTax = 6000.0,
                    displayedPrice = 30000.0,
                    isPublished = true,
                    isSold = false,
                    appliedAt = currentTime - (3600000 * 2), // 2 hours ago
                    screenshotName = "avatar_1"
                )
            )

            dao.insertAccount(
                MarketplaceAccount(
                    sellerName = "Omari Playz",
                    sellerContact = "255788888888",
                    accountLevel = 90,
                    squadStrength = 3080,
                    epicPlayersCount = 6,
                    platform = "Android",
                    description = "Cozy starter account with Epic Neymar Jr, Epic Kaká, and standard GP squad. Over 1,000,000 GP left inside the wallet.",
                    sellerAmount = 9000.0,
                    adminTax = 6000.0,
                    displayedPrice = 15000.0,
                    isPublished = true,
                    isSold = false,
                    appliedAt = currentTime - (3600000 * 5), // 5 hours ago
                    screenshotName = "avatar_2"
                )
            )

            dao.insertAccount(
                MarketplaceAccount(
                    sellerName = "Kassim G.",
                    sellerContact = "255655555444",
                    accountLevel = 182,
                    squadStrength = 3340,
                    epicPlayersCount = 28,
                    platform = "iOS",
                    description = "MAXED OUT accounts! Has the new Blitz Curler Son, Show Time Bellingham, and Epic Maldini with full booster. Sold because I am quitting gaming.",
                    sellerAmount = 59000.0,
                    adminTax = 6000.0,
                    displayedPrice = 65000.0,
                    isPublished = true,
                    isSold = true, // ALREADY SOLD
                    appliedAt = currentTime - (3600000 * 24), // 1 day ago
                    screenshotName = "avatar_3"
                )
            )

            // Dynamic review scenario: 1 pending application for Admin review
            dao.insertAccount(
                MarketplaceAccount(
                    sellerName = "Salim Mussa",
                    sellerContact = "255711223344",
                    accountLevel = 75,
                    squadStrength = 2950,
                    epicPlayersCount = 3,
                    platform = "Android",
                    description = "Decent account featuring Epic Casillas and Epic Roberto Carlos. Want a quick sale to buy the new pack.",
                    sellerAmount = 14000.0, // Seller requested price
                    adminTax = 6000.0,
                    displayedPrice = 20000.0, // Displays as 20000 TSh
                    isPublished = false, // PENDING ADMIN REVIEW
                    isSold = false,
                    appliedAt = currentTime - (3600000 * 1), // 1 hour ago
                    screenshotName = "avatar_4"
                )
            )

            // Seed Community Updates & News
            dao.insertPost(
                CommunityPost(
                    title = "🚨 Scheduled Server Maintenance: June 18",
                    content = "KONAMI has announced the regular weekly server maintenance scheduled for June 18, 2026, from 02:00 to 08:00 (UTC). All match services, auction house lookups, and division campaigns will be temporarily offline. Please finish your active division matches before maintenance starts to avoid match losses.",
                    category = "Maintenance",
                    author = "Admin",
                    likesCount = 42,
                    createdAt = currentTime - (3600000 * 3), // 3 hours ago
                    isPinned = true
                )
            )

            dao.insertPost(
                CommunityPost(
                    title = "🔥 Epic Card Pack Released: Italian League Legends",
                    content = "The long-awaited Italian League Legends card pack is finally here! Available in this week's special agent draw. The highlight players are Milan Maldini (Extra Frontman Booster), Pirlo (Orchestrator Booster), and Juventus Del Piero. In-game feedback suggests Pirlo possesses unmatched pass precision. Share your pulls in the comments!",
                    category = "Official Update",
                    author = "Admin",
                    likesCount = 89,
                    createdAt = currentTime - (3600000 * 12), // 12 hours ago
                    isPinned = false
                )
            )

            dao.insertPost(
                CommunityPost(
                    title = "How to play with Possession Game in the new version?",
                    content = "Hi eFootball community! Since the recent update, Quick Counter seems less effective because defenders get tired easily. I tried Possession Playstyle under Xabi Alonso and found that AMF players track back properly. Highly recommend using 4-3-3 with one orchestrator DMF and two Hole Player AMFs. Let me know your thoughts!",
                    category = "Meta Chat",
                    author = "Juma_TZ",
                    likesCount = 15,
                    createdAt = currentTime - (3600000 * 6), // 6 hours ago
                    isPinned = false
                )
            )

            dao.insertPost(
                CommunityPost(
                    title = "Standard GP Players that are secretly Epic level",
                    content = "If you don't have enough coins, buy standard GP Declan Rice and max out his defensive awareness and physical contact. He plays exactly like the Epic Patrick Vieira card! Another hack is the POTW version of Saliba. Absolute absolute wall in defense.",
                    category = "Meta Chat",
                    author = "Subi_King",
                    likesCount = 37,
                    createdAt = currentTime - (3600000 * 18), // 18 hours ago
                    isPinned = false
                )
            )

            // Seed Users
            dao.insertUser(
                User(
                    uid = "current_user_999",
                    username = "John Doe",
                    email = "johndoe@efootball.co.tz",
                    whatsappNumber = "255712999000",
                    isVerified = true,
                    isAdmin = false,
                    walletBalanceTsh = 45000.0,
                    joinedAt = currentTime - (86400000L * 30)
                )
            )

            dao.insertUser(
                User(
                    uid = "admin_user_777",
                    username = "Juma Pro Admin",
                    email = "admin@efootball.co.tz",
                    whatsappNumber = "255711223344",
                    isVerified = true,
                    isAdmin = true,
                    walletBalanceTsh = 1250000.0,
                    joinedAt = currentTime - (86400000L * 365)
                )
            )
        }
    }
}
