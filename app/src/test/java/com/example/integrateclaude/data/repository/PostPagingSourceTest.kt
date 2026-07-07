package com.example.integrateclaude.data.repository

import androidx.paging.PagingSource
import com.example.integrateclaude.data.api.PostApiService
import com.example.integrateclaude.data.model.Post
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations

@OptIn(ExperimentalCoroutinesApi::class)
class PostPagingSourceTest {

    @Mock
    private lateinit var apiService: PostApiService

    private lateinit var pagingSource: PostPagingSource

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        pagingSource = PostPagingSource(apiService, null)
    }

    @Test
    fun load_successfulPage_returnsPage() = runTest {
        // Arrange
        val posts = listOf(Post(1, 1, "Title", "Body"))
        `when`(apiService.getPosts(page = 1, limit = 2, query = null)).thenReturn(posts)

        val params = PagingSource.LoadParams.Refresh<Int>(
            key = null,
            loadSize = 2,
            placeholdersEnabled = false
        )

        // Act
        val result = pagingSource.load(params)

        // Assert
        assertTrue(result is PagingSource.LoadResult.Page)
        val page = result as PagingSource.LoadResult.Page<Int, Post>
        assertEquals(posts, page.data)
        assertEquals(null, page.prevKey)
        assertEquals(2, page.nextKey)
    }

    @Test
    fun load_emptyPage_returnsPageWithNullNextKey() = runTest {
        // Arrange
        `when`(apiService.getPosts(page = 1, limit = 2, query = null)).thenReturn(emptyList())

        val params = PagingSource.LoadParams.Refresh<Int>(
            key = null,
            loadSize = 2,
            placeholdersEnabled = false
        )

        // Act
        val result = pagingSource.load(params)

        // Assert
        assertTrue(result is PagingSource.LoadResult.Page)
        val page = result as PagingSource.LoadResult.Page<Int, Post>
        assertEquals(null, page.nextKey)
    }

    @Test
    fun load_error_returnsLoadResultError() = runTest {
        // Arrange
        val exception = RuntimeException("Network Error")
        `when`(apiService.getPosts(page = 1, limit = 2, query = null)).thenThrow(exception)

        val params = PagingSource.LoadParams.Refresh<Int>(
            key = null,
            loadSize = 2,
            placeholdersEnabled = false
        )

        // Act
        val result = pagingSource.load(params)

        // Assert
        assertTrue(result is PagingSource.LoadResult.Error)
        assertEquals(exception, (result as PagingSource.LoadResult.Error).throwable)
    }
}
