package com.example.integrateclaude.data.repository

import com.example.integrateclaude.data.api.PostApiService
import com.example.integrateclaude.data.model.Post
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.verify

class PostRepositoryTest {

    @Mock
    private lateinit var apiService: PostApiService

    private lateinit var repository: PostRepository

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        repository = PostRepository(apiService)
    }

    @Test
    fun getPosts_successfulResponse_returnsPostsList() = runTest {
        // Arrange
        val expectedPosts = listOf(
            Post(1, 1, "Title 1", "Body 1"),
            Post(1, 2, "Title 2", "Body 2")
        )
        `when`(apiService.getPosts()).thenReturn(expectedPosts)

        // Act
        val result = repository.getPosts()

        // Assert
        assertEquals(expectedPosts, result)
        verify(apiService).getPosts()
    }

    @Test
    fun getPosts_emptyResponse_returnsEmptyList() = runTest {
        // Arrange
        `when`(apiService.getPosts()).thenReturn(emptyList())

        // Act
        val result = repository.getPosts()

        // Assert
        assertEquals(0, result.size)
        verify(apiService).getPosts()
    }

    @Test(expected = Exception::class)
    fun getPosts_apiError_throwsException() = runTest {
        // Arrange
        `when`(apiService.getPosts()).thenThrow(RuntimeException("API Error"))

        // Act
        repository.getPosts()

        // Assert - handled by expected annotation
    }
}
