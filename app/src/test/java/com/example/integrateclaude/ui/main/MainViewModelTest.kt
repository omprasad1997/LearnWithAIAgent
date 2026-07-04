package com.example.integrateclaude.ui.main

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import com.example.integrateclaude.data.model.Post
import com.example.integrateclaude.data.repository.PostRepository
import com.example.integrateclaude.utils.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.atLeastOnce
import org.mockito.kotlin.verify

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @Mock
    private lateinit var repository: PostRepository

    @Mock
    private lateinit var observer: Observer<Resource<List<Post>>>

    private lateinit var viewModel: MainViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(testDispatcher)
        viewModel = MainViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun fetchPosts_initialState_isNotSet() {
        // Assert
        assertTrue(viewModel.postsState.value == null)
    }

    @Test
    fun fetchPosts_successfulResponse_emitsLoadingThenSuccess() = runTest {
        // Arrange
        val expectedPosts = listOf(Post(1, 1, "Title", "Body"))
        `when`(repository.getPosts()).thenReturn(expectedPosts)
        viewModel.postsState.observeForever(observer)

        // Act
        viewModel.fetchPosts()
        
        // Assert loading
        verify(observer).onChanged(Resource.Loading)
        
        advanceUntilIdle()

        // Assert success
        val captor = argumentCaptor<Resource<List<Post>>>()
        verify(observer, atLeastOnce()).onChanged(captor.capture())
        assertEquals(Resource.Success(expectedPosts), captor.lastValue)

        viewModel.postsState.removeObserver(observer)
    }

    @Test
    fun fetchPosts_errorResponse_emitsLoadingThenError() = runTest {
        // Arrange
        val errorMessage = "Network Error"
        `when`(repository.getPosts()).thenThrow(RuntimeException(errorMessage))
        viewModel.postsState.observeForever(observer)

        // Act
        viewModel.fetchPosts()

        // Assert loading
        verify(observer).onChanged(Resource.Loading)

        advanceUntilIdle()

        // Assert error
        val captor = argumentCaptor<Resource<List<Post>>>()
        verify(observer, atLeastOnce()).onChanged(captor.capture())
        assertTrue(captor.lastValue is Resource.Error)
        assertEquals(errorMessage, (captor.lastValue as Resource.Error).message)

        viewModel.postsState.removeObserver(observer)
    }

    @Test
    fun fetchPosts_emptyResponse_emitsLoadingThenSuccessWithEmptyList() = runTest {
        // Arrange
        val expectedPosts = emptyList<Post>()
        `when`(repository.getPosts()).thenReturn(expectedPosts)
        viewModel.postsState.observeForever(observer)

        // Act
        viewModel.fetchPosts()

        advanceUntilIdle()

        // Assert
        val captor = argumentCaptor<Resource<List<Post>>>()
        verify(observer, atLeastOnce()).onChanged(captor.capture())
        assertEquals(Resource.Success(expectedPosts), captor.lastValue)

        viewModel.postsState.removeObserver(observer)
    }
}
