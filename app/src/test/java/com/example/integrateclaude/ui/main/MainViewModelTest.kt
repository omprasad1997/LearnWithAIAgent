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
import org.mockito.Mockito.*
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

    private val samplePosts = listOf(
        Post(1, 1, "Android Development", "Learning MVVM with Kotlin"),
        Post(1, 2, "Retrofit Basics", "Networking in Android"),
        Post(1, 3, "Unit Testing", "Testing ViewModels and Repositories")
    )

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
        `when`(repository.getPosts()).thenReturn(samplePosts)
        viewModel.postsState.observeForever(observer)

        // Act
        viewModel.fetchPosts()
        
        // Assert loading
        verify(observer).onChanged(Resource.Loading)
        
        advanceUntilIdle()

        // Assert success
        val captor = argumentCaptor<Resource<List<Post>>>()
        verify(observer, atLeastOnce()).onChanged(captor.capture())
        assertEquals(Resource.Success(samplePosts), captor.lastValue)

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
    fun filterPosts_emptyQuery_returnsOriginalList() = runTest {
        // Arrange
        `when`(repository.getPosts()).thenReturn(samplePosts)
        viewModel.fetchPosts()
        advanceUntilIdle()
        viewModel.postsState.observeForever(observer)
        clearInvocations(observer)

        // Act
        viewModel.filterPosts("")

        // Assert
        val captor = argumentCaptor<Resource<List<Post>>>()
        verify(observer).onChanged(captor.capture())
        assertEquals(Resource.Success(samplePosts), captor.lastValue)

        viewModel.postsState.removeObserver(observer)
    }

    @Test
    fun filterPosts_exactMatchTitle_returnsMatchingPost() = runTest {
        // Arrange
        `when`(repository.getPosts()).thenReturn(samplePosts)
        viewModel.fetchPosts()
        advanceUntilIdle()
        viewModel.postsState.observeForever(observer)
        clearInvocations(observer)

        // Act
        viewModel.filterPosts("Android Development")

        // Assert
        val captor = argumentCaptor<Resource<List<Post>>>()
        verify(observer).onChanged(captor.capture())
        val successResult = captor.lastValue as Resource.Success
        assertEquals(1, successResult.data.size)
        assertEquals("Android Development", successResult.data[0].title)

        viewModel.postsState.removeObserver(observer)
    }

    @Test
    fun filterPosts_partialMatchBody_returnsMatchingPosts() = runTest {
        // Arrange
        `when`(repository.getPosts()).thenReturn(samplePosts)
        viewModel.fetchPosts()
        advanceUntilIdle()
        viewModel.postsState.observeForever(observer)
        clearInvocations(observer)

        // Act
        viewModel.filterPosts("Android") 

        // Assert
        val captor = argumentCaptor<Resource<List<Post>>>()
        verify(observer).onChanged(captor.capture())
        val successResult = captor.lastValue as Resource.Success
        assertEquals(2, successResult.data.size)

        viewModel.postsState.removeObserver(observer)
    }

    @Test
    fun filterPosts_caseInsensitive_returnsMatchingPost() = runTest {
        // Arrange
        `when`(repository.getPosts()).thenReturn(samplePosts)
        viewModel.fetchPosts()
        advanceUntilIdle()
        viewModel.postsState.observeForever(observer)
        clearInvocations(observer)

        // Act
        viewModel.filterPosts("retrofit")

        // Assert
        val captor = argumentCaptor<Resource<List<Post>>>()
        verify(observer).onChanged(captor.capture())
        val successResult = captor.lastValue as Resource.Success
        assertEquals(1, successResult.data.size)
        assertTrue(successResult.data[0].title.contains("Retrofit", ignoreCase = true))

        viewModel.postsState.removeObserver(observer)
    }

    @Test
    fun filterPosts_noMatch_returnsEmptyList() = runTest {
        // Arrange
        `when`(repository.getPosts()).thenReturn(samplePosts)
        viewModel.fetchPosts()
        advanceUntilIdle()
        viewModel.postsState.observeForever(observer)
        clearInvocations(observer)

        // Act
        viewModel.filterPosts("NonExistentQuery")

        // Assert
        val captor = argumentCaptor<Resource<List<Post>>>()
        verify(observer).onChanged(captor.capture())
        val successResult = captor.lastValue as Resource.Success
        assertTrue(successResult.data.isEmpty())

        viewModel.postsState.removeObserver(observer)
    }

    @Test
    fun refreshPosts_successfulResponse_updatesDataAndAppliesExistingFilter() = runTest {
        // Arrange
        `when`(repository.getPosts()).thenReturn(samplePosts)
        viewModel.fetchPosts()
        advanceUntilIdle()
        
        // Set a filter
        viewModel.filterPosts("Android")
        advanceUntilIdle()

        val newPosts = listOf(
            Post(1, 1, "Android Development Refreshed", "New content"),
            Post(1, 4, "Something else", "Other content")
        )
        `when`(repository.getPosts()).thenReturn(newPosts)
        viewModel.postsState.observeForever(observer)
        clearInvocations(observer)

        // Act
        viewModel.refreshPosts()
        
        // Assert: Resource.Loading should NOT be emitted for refresh
        verify(observer, never()).onChanged(Resource.Loading)
        
        advanceUntilIdle()

        // Assert: Success emitted with filtered new data (matches "Android")
        val captor = argumentCaptor<Resource<List<Post>>>()
        verify(observer).onChanged(captor.capture())
        val result = captor.lastValue as Resource.Success
        assertEquals(1, result.data.size)
        assertEquals("Android Development Refreshed", result.data[0].title)

        viewModel.postsState.removeObserver(observer)
    }

    @Test
    fun refreshPosts_errorResponse_emitsError() = runTest {
        // Arrange
        `when`(repository.getPosts()).thenReturn(samplePosts)
        viewModel.fetchPosts()
        advanceUntilIdle()

        val errorMessage = "Refresh Failed"
        `when`(repository.getPosts()).thenThrow(RuntimeException(errorMessage))
        viewModel.postsState.observeForever(observer)
        clearInvocations(observer)

        // Act
        viewModel.refreshPosts()
        advanceUntilIdle()

        // Assert
        val captor = argumentCaptor<Resource<List<Post>>>()
        verify(observer).onChanged(captor.capture())
        assertTrue(captor.lastValue is Resource.Error)
        assertEquals(errorMessage, (captor.lastValue as Resource.Error).message)

        viewModel.postsState.removeObserver(observer)
    }
}
