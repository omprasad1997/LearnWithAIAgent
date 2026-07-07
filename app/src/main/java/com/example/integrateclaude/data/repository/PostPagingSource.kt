package com.example.integrateclaude.data.repository

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.integrateclaude.data.api.PostApiService
import com.example.integrateclaude.data.model.Post

private const val STARTING_PAGE_INDEX = 1

/**
 * PagingSource for fetching posts from the API with pagination support.
 */
class PostPagingSource(
    private val apiService: PostApiService,
    private val query: String? = null
) : PagingSource<Int, Post>() {

    override fun getRefreshKey(state: PagingState<Int, Post>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Post> {
        val position = params.key ?: STARTING_PAGE_INDEX
        return try {
            val response = apiService.getPosts(
                page = position,
                limit = params.loadSize,
                query = query
            )
            val nextKey = if (response.isEmpty()) {
                null
            } else {
                // Since we don't have total count, we assume there's more if we got a full page
                // Or just increment since JSONPlaceholder is simple.
                position + (params.loadSize / 20).coerceAtLeast(1)
            }
            LoadResult.Page(
                data = response,
                prevKey = if (position == STARTING_PAGE_INDEX) null else position - 1,
                nextKey = nextKey
            )
        } catch (exception: Exception) {
            LoadResult.Error(exception)
        }
    }
}
