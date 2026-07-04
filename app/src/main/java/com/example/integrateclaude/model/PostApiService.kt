package com.example.integrateclaude.model

import retrofit2.http.GET

/**
 * Retrofit API Service definition for accessing the remote server.
 */
interface PostApiService {
    @GET("posts")
    suspend fun getPosts(): List<Post>
}
