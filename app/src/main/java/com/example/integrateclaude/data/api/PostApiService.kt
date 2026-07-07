package com.example.integrateclaude.data.api

import com.example.integrateclaude.data.model.Post
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit API Service definition for accessing the remote server.
 */
interface PostApiService {
    @GET("posts")
    suspend fun getPosts(
        @Query("_page") page: Int,
        @Query("_limit") limit: Int,
        @Query("q") query: String? = null
    ): List<Post>
}
