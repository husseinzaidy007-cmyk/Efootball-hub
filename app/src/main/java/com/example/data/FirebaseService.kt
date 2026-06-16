package com.example.data

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit

interface FirebaseApi {
    @GET("accounts.json")
    suspend fun getAccounts(): Map<String, MarketplaceAccount>?

    @PUT("accounts/acc_{id}.json")
    suspend fun putAccount(
        @Path("id") id: Int,
        @Body account: MarketplaceAccount
    ): MarketplaceAccount

    @DELETE("accounts/acc_{id}.json")
    suspend fun deleteAccount(
        @Path("id") id: Int
    ): retrofit2.Response<Unit>

    @GET("posts.json")
    suspend fun getPosts(): Map<String, CommunityPost>?

    @PUT("posts/post_{id}.json")
    suspend fun putPost(
        @Path("id") id: Int,
        @Body post: CommunityPost
    ): CommunityPost

    @DELETE("posts/post_{id}.json")
    suspend fun deletePost(
        @Path("id") id: Int
    ): retrofit2.Response<Unit>
}

object FirebaseClient {
    private const val BASE_URL = "https://efootball-market-tz-default-rtdb.firebaseio.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    val api: FirebaseApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(FirebaseApi::class.java)
    }
}
