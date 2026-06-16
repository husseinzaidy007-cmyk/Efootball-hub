package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MarketplaceDao {
    // === Marketplace Accounts ===
    @Query("SELECT * FROM marketplace_accounts WHERE isPublished = 1 ORDER BY appliedAt DESC")
    fun getPublishedAccounts(): Flow<List<MarketplaceAccount>>

    @Query("SELECT * FROM marketplace_accounts ORDER BY appliedAt DESC")
    fun getAllAccounts(): Flow<List<MarketplaceAccount>>

    @Query("SELECT * FROM marketplace_accounts WHERE isPublished = 0 ORDER BY appliedAt DESC")
    fun getPendingAccounts(): Flow<List<MarketplaceAccount>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: MarketplaceAccount): Long

    @Query("SELECT * FROM marketplace_accounts WHERE id = :accountId")
    suspend fun getAccountById(accountId: Int): MarketplaceAccount?

    @Update
    suspend fun updateAccount(account: MarketplaceAccount)

    @Delete
    suspend fun deleteAccount(account: MarketplaceAccount)

    @Query("UPDATE marketplace_accounts SET isSold = 1 WHERE id = :accountId")
    suspend fun markAsSold(accountId: Int)

    @Query("UPDATE marketplace_accounts SET isPublished = 1 WHERE id = :accountId")
    suspend fun publishAccount(accountId: Int)

    // === Community Posts ===
    @Query("SELECT * FROM community_posts ORDER BY isPinned DESC, createdAt DESC")
    fun getCommunityPosts(): Flow<List<CommunityPost>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: CommunityPost): Long

    @Query("SELECT * FROM community_posts WHERE id = :postId")
    suspend fun getPostById(postId: Int): CommunityPost?

    @Query("UPDATE community_posts SET likesCount = likesCount + 1 WHERE id = :postId")
    suspend fun incrementPostLikes(postId: Int)

    @Delete
    suspend fun deletePost(post: CommunityPost)

    // === Users ===
    @Query("SELECT * FROM users ORDER BY joinedAt DESC")
    fun getAllUsers(): Flow<List<User>>

    @Query("SELECT * FROM users WHERE uid = :uid")
    suspend fun getUserById(uid: String): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User): Long

    @Delete
    suspend fun deleteUser(user: User)
}
