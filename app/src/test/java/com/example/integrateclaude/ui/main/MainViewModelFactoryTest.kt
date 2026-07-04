package com.example.integrateclaude.ui.main

import com.example.integrateclaude.data.repository.PostRepository
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations

class MainViewModelFactoryTest {

    @Mock
    private lateinit var repository: PostRepository

    private lateinit var factory: MainViewModelFactory

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        factory = MainViewModelFactory(repository)
    }

    @Test
    fun create_validViewModelClass_returnsViewModelInstance() {
        // Act
        val viewModel = factory.create(MainViewModel::class.java)

        // Assert
        assertNotNull(viewModel)
        assertTrue(viewModel is MainViewModel)
    }

    @Test(expected = IllegalArgumentException::class)
    fun create_invalidViewModelClass_throwsException() {
        // Act
        factory.create(InvalidViewModel::class.java)
    }

    // Dummy class for testing invalid ViewModel creation
    private class InvalidViewModel : androidx.lifecycle.ViewModel()
}
