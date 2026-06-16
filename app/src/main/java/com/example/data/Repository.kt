package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext

class Repository(private val dao: MarketplaceDao) {

    // Accounts flows
    val publishedAccounts: Flow<List<MarketplaceAccount>> = dao.getPublishedAccounts()
    val allAccounts: Flow<List<MarketplaceAccount>> = dao.getAllAccounts()
    val pendingAccounts: Flow<List<MarketplaceAccount>> = dao.getPendingAccounts()

    // Community flow
    val communityPosts: Flow<List<CommunityPost>> = dao.getCommunityPosts()

    // Users flow
    val allUsers: Flow<List<User>> = dao.getAllUsers()

    // Real-Time Firestore & Firebase Sync Method
    suspend fun syncFromCloud(context: Context) = withContext(Dispatchers.IO) {
        try {
            // Sync with Cloud Firestore
            val remoteUsers = FirestoreService.syncAllFromCloud(context, dao)
            
            // Re-sync local to Cloud Firestore if Cloud was empty (Seed operation)
            val localAccounts = dao.getAllAccounts().firstOrNull() ?: emptyList()
            val localPosts = dao.getCommunityPosts().firstOrNull() ?: emptyList()
            val localUsers = dao.getAllUsers().firstOrNull() ?: emptyList()

            // Seed cloud database with initial content if firestore snap was barren
            localAccounts.forEach { acc ->
                FirestoreService.saveAccount(context, acc)
            }
            localPosts.forEach { post ->
                FirestoreService.savePost(context, post)
            }
            localUsers.forEach { user ->
                FirestoreService.saveUser(context, user)
            }

            // Sync with Realtime Database (Fallback/redundant REST logger)
            try {
                FirebaseClient.api.getAccounts()?.values?.forEach { dao.insertAccount(it) }
                FirebaseClient.api.getPosts()?.values?.forEach { dao.insertPost(it) }
            } catch (rtdbEx: Exception) {
                rtdbEx.printStackTrace()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Actions with Online Sync propagation to Cloud Firestore
    suspend fun submitApplication(context: Context, account: MarketplaceAccount) = withContext(Dispatchers.IO) {
        val newId = dao.insertAccount(account).toInt()
        val syncedAccount = account.copy(id = newId)
        FirestoreService.saveAccount(context, syncedAccount)
        
        // RTDB Fallback Sync
        try {
            FirebaseClient.api.putAccount(newId, syncedAccount)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun updateAccount(context: Context, account: MarketplaceAccount) = withContext(Dispatchers.IO) {
        dao.updateAccount(account)
        FirestoreService.saveAccount(context, account)
        
        // RTDB Fallback Sync
        try {
            FirebaseClient.api.putAccount(account.id, account)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun markAsSold(context: Context, accountId: Int) = withContext(Dispatchers.IO) {
        dao.markAsSold(accountId)
        val updated = dao.getAccountById(accountId)
        if (updated != null) {
            FirestoreService.saveAccount(context, updated)
            
            // RTDB Fallback Sync
            try {
                FirebaseClient.api.putAccount(accountId, updated)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun publishAccount(context: Context, accountId: Int) = withContext(Dispatchers.IO) {
        dao.publishAccount(accountId)
        val updated = dao.getAccountById(accountId)
        if (updated != null) {
            FirestoreService.saveAccount(context, updated)
            
            // RTDB Fallback Sync
            try {
                FirebaseClient.api.putAccount(accountId, updated)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun deleteAccount(context: Context, account: MarketplaceAccount) = withContext(Dispatchers.IO) {
        dao.deleteAccount(account)
        FirestoreService.deleteAccount(context, account.id)
        
        // RTDB Fallback Sync
        try {
            FirebaseClient.api.deleteAccount(account.id)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun insertPost(context: Context, post: CommunityPost) = withContext(Dispatchers.IO) {
        val newId = dao.insertPost(post).toInt()
        val syncedPost = post.copy(id = newId)
        FirestoreService.savePost(context, syncedPost)
        
        // RTDB Fallback Sync
        try {
            FirebaseClient.api.putPost(newId, syncedPost)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun incrementPostLikes(context: Context, postId: Int) = withContext(Dispatchers.IO) {
        dao.incrementPostLikes(postId)
        val updated = dao.getPostById(postId)
        if (updated != null) {
            FirestoreService.savePost(context, updated)
            
            // RTDB Fallback Sync
            try {
                FirebaseClient.api.putPost(postId, updated)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Direct User operations
    suspend fun insertUser(context: Context, user: User) = withContext(Dispatchers.IO) {
        dao.insertUser(user)
        FirestoreService.saveUser(context, user)
    }

    suspend fun getUserById(context: Context, uid: String): User? = withContext(Dispatchers.IO) {
        val local = dao.getUserById(uid)
        if (local != null) return@withContext local
        
        val remote = FirestoreService.getUser(context, uid)
        if (remote != null) {
            dao.insertUser(remote)
            return@withContext remote
        }
        return@withContext null
    }
}

