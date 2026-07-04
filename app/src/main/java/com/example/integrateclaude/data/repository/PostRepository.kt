package com.example.integrateclaude.data.repository

import com.example.integrateclaude.data.api.PostApiService
import com.example.integrateclaude.data.model.Post

/**
 * Repository class that abstracts the data source.
 * It provides a clean API for data access to the rest of the application.
 */
class PostRepository(private val apiService: PostApiService) {

    /**
     * Fetches posts from the remote API.
     */
    suspend fun getPosts(): List<Post> {
        return apiService.getPosts()
    }
}
