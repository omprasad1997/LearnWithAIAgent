package com.example.integrateclaude.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.example.integrateclaude.data.api.PostApiService
import com.example.integrateclaude.data.model.Post
import kotlinx.coroutines.flow.Flow

/**
 * Repository class that abstracts the data source.
 * It provides a clean API for data access to the rest of the application using Paging 3.
 */
class PostRepository(private val apiService: PostApiService) {

    /**
     * Returns a Flow of PagingData for posts.
     * Supports optional search query.
     */
    fun getPosts(query: String? = null): Flow<PagingData<Post>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false,
                initialLoadSize = 20
            ),
            pagingSourceFactory = { PostPagingSource(apiService, query) }
        ).flow
    }
}
