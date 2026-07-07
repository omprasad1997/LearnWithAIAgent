package com.example.integrateclaude.ui.main

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.asFlow
import androidx.paging.PagingData
import androidx.paging.testing.asSnapshot
import com.example.integrateclaude.data.model.Post
import com.example.integrateclaude.data.repository.PostRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.Mockito.clearInvocations
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.any
import org.mockito.kotlin.atLeastOnce
import org.mockito.kotlin.verify

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @Mock
    private lateinit var repository: PostRepository

    private lateinit var viewModel: MainViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(testDispatcher)
        
        // Default mock behavior for initialization
        `when`(repository.getPosts(any())).thenReturn(flowOf(PagingData.empty()))
        
        viewModel = MainViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun searchPosts_updatesQueryAndTriggersNewLoad() = runTest {
        // Arrange
        val query = "android"
        val expectedPosts = listOf(Post(1, 1, "Android", "Body"))
        val pagingData = PagingData.from(expectedPosts)
        
        `when`(repository.getPosts(query)).thenReturn(flowOf(pagingData))

        // Act
        viewModel.searchPosts(query)
        advanceUntilIdle()

        // Assert
        verify(repository).getPosts(query)
        val snapshot = viewModel.posts.asFlow().asSnapshot()
        assertEquals(expectedPosts, snapshot)
    }

    @Test
    fun searchPosts_nullOrBlankQuery_convertsToNull() = runTest {
        // Arrange
        `when`(repository.getPosts(null)).thenReturn(flowOf(PagingData.empty()))

        // Act
        viewModel.searchPosts("")
        advanceUntilIdle()

        // Assert
        verify(repository, atLeastOnce()).getPosts(null)
    }

    @Test
    fun refresh_triggersReEmissionOfCurrentQuery() = runTest {
        // Arrange
        val query = "test"
        viewModel.searchPosts(query)
        advanceUntilIdle()
        clearInvocations(repository)
        
        `when`(repository.getPosts(query)).thenReturn(flowOf(PagingData.empty()))

        // Act
        viewModel.refresh()
        advanceUntilIdle()

        // Assert
        verify(repository).getPosts(query)
    }
}
