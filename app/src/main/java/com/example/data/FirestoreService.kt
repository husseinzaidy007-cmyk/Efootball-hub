package com.example.data

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.android.gms.tasks.Tasks
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object FirestoreService {
    private const val TAG = "FirestoreService"
    private var firestoreInstance: FirebaseFirestore? = null

    fun getFirestore(context: Context): FirebaseFirestore {
        if (firestoreInstance == null) {
            val app = if (FirebaseApp.getApps(context).isEmpty()) {
                val options = FirebaseOptions.Builder()
                    .setProjectId("efootball-market-tz")
                    .setApplicationId("1:431285824299:android:f9bfd06ca888")
                    .setApiKey("mock-unrestricted-api-key-tz")
                    .build()
                FirebaseApp.initializeApp(context, options)
            } else {
                FirebaseApp.getInstance()
            }
            firestoreInstance = FirebaseFirestore.getInstance(app)
        }
        return firestoreInstance!!
    }

    // Convert Account to Map
    private fun accountToMap(acc: MarketplaceAccount): Map<String, Any> {
        return mapOf(
            "id" to acc.id,
            "sellerName" to acc.sellerName,
            "sellerContact" to acc.sellerContact,
            "accountLevel" to acc.accountLevel,
            "squadStrength" to acc.squadStrength,
            "epicPlayersCount" to acc.epicPlayersCount,
            "platform" to acc.platform,
            "description" to acc.description,
            "sellerAmount" to acc.sellerAmount,
            "adminTax" to acc.adminTax,
            "displayedPrice" to acc.displayedPrice,
            "isPublished" to acc.isPublished,
            "isSold" to acc.isSold,
            "appliedAt" to acc.appliedAt,
            "screenshotName" to acc.screenshotName
        )
    }

    // Convert Map to Account
    private fun mapToAccount(map: Map<String, Any>): MarketplaceAccount {
        return MarketplaceAccount(
            id = (map["id"] as? Long)?.toInt() ?: 0,
            sellerName = map["sellerName"] as? String ?: "",
            sellerContact = map["sellerContact"] as? String ?: "",
            accountLevel = (map["accountLevel"] as? Long)?.toInt() ?: 0,
            squadStrength = (map["squadStrength"] as? Long)?.toInt() ?: 0,
            epicPlayersCount = (map["epicPlayersCount"] as? Long)?.toInt() ?: 0,
            platform = map["platform"] as? String ?: "",
            description = map["description"] as? String ?: "",
            sellerAmount = (map["sellerAmount"] as? Double) ?: ((map["sellerAmount"] as? Long)?.toDouble() ?: 0.0),
            adminTax = (map["adminTax"] as? Double) ?: ((map["adminTax"] as? Long)?.toDouble() ?: 6000.0),
            displayedPrice = (map["displayedPrice"] as? Double) ?: ((map["displayedPrice"] as? Long)?.toDouble() ?: 0.0),
            isPublished = map["isPublished"] as? Boolean ?: false,
            isSold = map["isSold"] as? Boolean ?: false,
            appliedAt = map["appliedAt"] as? Long ?: System.currentTimeMillis(),
            screenshotName = map["screenshotName"] as? String ?: "ic_launcher_foreground"
        )
    }

    // Convert Post to Map
    private fun postToMap(post: CommunityPost): Map<String, Any> {
        return mapOf(
            "id" to post.id,
            "title" to post.title,
            "content" to post.content,
            "category" to post.category,
            "author" to post.author,
            "likesCount" to post.likesCount,
            "createdAt" to post.createdAt,
            "isPinned" to post.isPinned
        )
    }

    // Convert Map to Post
    private fun mapToPost(map: Map<String, Any>): CommunityPost {
        return CommunityPost(
            id = (map["id"] as? Long)?.toInt() ?: 0,
            title = map["title"] as? String ?: "",
            content = map["content"] as? String ?: "",
            category = map["category"] as? String ?: "",
            author = map["author"] as? String ?: "",
            likesCount = (map["likesCount"] as? Long)?.toInt() ?: 0,
            createdAt = map["createdAt"] as? Long ?: System.currentTimeMillis(),
            isPinned = map["isPinned"] as? Boolean ?: false
        )
    }

    // Convert User to Map
    private fun userToMap(user: User): Map<String, Any> {
        return mapOf(
            "uid" to user.uid,
            "username" to user.username,
            "email" to user.email,
            "whatsappNumber" to user.whatsappNumber,
            "isVerified" to user.isVerified,
            "isAdmin" to user.isAdmin,
            "walletBalanceTsh" to user.walletBalanceTsh,
            "joinedAt" to user.joinedAt
        )
    }

    // Convert Map to User
    private fun mapToUser(map: Map<String, Any>): User {
        return User(
            uid = map["uid"] as? String ?: "",
            username = map["username"] as? String ?: "eFootball Coach",
            email = map["email"] as? String ?: "",
            whatsappNumber = map["whatsappNumber"] as? String ?: "",
            isVerified = map["isVerified"] as? Boolean ?: false,
            isAdmin = map["isAdmin"] as? Boolean ?: false,
            walletBalanceTsh = (map["walletBalanceTsh"] as? Double) ?: ((map["walletBalanceTsh"] as? Long)?.toDouble() ?: 0.0),
            joinedAt = map["joinedAt"] as? Long ?: System.currentTimeMillis()
        )
    }

    // Sync API
    suspend fun saveAccount(context: Context, acc: MarketplaceAccount) = withContext(Dispatchers.IO) {
        try {
            val db = getFirestore(context)
            Tasks.await(
                db.collection("accounts").document("acc_${acc.id}")
                    .set(accountToMap(acc), SetOptions.merge())
            )
            Log.d(TAG, "Account acc_${acc.id} successfully synced to Cloud Firestore")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to sync account: ${e.message}")
        }
    }

    suspend fun deleteAccount(context: Context, id: Int) = withContext(Dispatchers.IO) {
        try {
            val db = getFirestore(context)
            Tasks.await(
                db.collection("accounts").document("acc_$id").delete()
            )
            Log.d(TAG, "Account acc_$id successfully deleted from Cloud Firestore")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete account from cloud: ${e.message}")
        }
    }

    suspend fun savePost(context: Context, post: CommunityPost) = withContext(Dispatchers.IO) {
        try {
            val db = getFirestore(context)
            Tasks.await(
                db.collection("posts").document("post_${post.id}")
                    .set(postToMap(post), SetOptions.merge())
            )
            Log.d(TAG, "Post post_${post.id} successfully synced to Cloud Firestore")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to sync post in Firestore: ${e.message}")
        }
    }

    suspend fun deletePost(context: Context, id: Int) = withContext(Dispatchers.IO) {
        try {
            val db = getFirestore(context)
            Tasks.await(
                db.collection("posts").document("post_$id").delete()
            )
            Log.d(TAG, "Post post_$id deleted successfully from Cloud Firestore")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete post from cloud: ${e.message}")
        }
    }

    suspend fun saveUser(context: Context, user: User) = withContext(Dispatchers.IO) {
        try {
            val db = getFirestore(context)
            Tasks.await(
                db.collection("users").document("user_${user.uid}")
                    .set(userToMap(user), SetOptions.merge())
            )
            Log.d(TAG, "User user_${user.uid} successfully written to Cloud Firestore")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save user in Firestore: ${e.message}")
        }
    }

    suspend fun getUser(context: Context, uid: String): User? = withContext(Dispatchers.IO) {
        try {
            val db = getFirestore(context)
            val doc = Tasks.await(db.collection("users").document("user_$uid").get())
            if (doc.exists()) {
                doc.data?.let { mapToUser(it) }
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch user from cloud: ${e.message}")
            null
        }
    }

    suspend fun syncAllFromCloud(context: Context, dao: MarketplaceDao): List<User> = withContext(Dispatchers.IO) {
        val db = getFirestore(context)
        
        // 1. Fetch Accounts
        try {
            val accSnap = Tasks.await(db.collection("accounts").get())
            for (doc in accSnap.documents) {
                val data = doc.data
                if (data != null) {
                    val acc = mapToAccount(data)
                    dao.insertAccount(acc)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Accounts Firestore fetch failed: ${e.message}")
        }

        // 2. Fetch Posts
        try {
            val postSnap = Tasks.await(db.collection("posts").get())
            for (doc in postSnap.documents) {
                val data = doc.data
                if (data != null) {
                    val post = mapToPost(data)
                    dao.insertPost(post)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Posts Firestore fetch failed: ${e.message}")
        }

        // 3. Fetch Users
        val users = mutableListOf<User>()
        try {
            val userSnap = Tasks.await(db.collection("users").get())
            for (doc in userSnap.documents) {
                val data = doc.data
                if (data != null) {
                    val user = mapToUser(data)
                    users.add(user)
                    dao.insertUser(user)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Users Firestore fetch failed: ${e.message}")
        }

        users
    }
}
