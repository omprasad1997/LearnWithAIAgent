package com.example.integrateclaude.ui.main

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.integrateclaude.data.model.Post
import com.example.integrateclaude.data.repository.PostRepository
import com.example.integrateclaude.utils.Resource
import kotlinx.coroutines.launch

/**
 * ViewModel class in MVVM.
 * It communicates with the Repository to fetch data and exposes it to the View via LiveData.
 * It survives configuration changes like screen rotations.
 */
class MainViewModel(private val repository: PostRepository) : ViewModel() {

    // Internal MutableLiveData to update state
    private val _postsState = MutableLiveData<Resource<List<Post>>>()
    
    // External LiveData that the View observes
    val postsState: LiveData<Resource<List<Post>>> get() = _postsState

    // Cache the original list for filtering
    private var originalPosts: List<Post> = emptyList()
    
    // Store current search query to persist across refreshes
    private var currentQuery: String? = null

    /**
     * Fetches posts from the repository for the first time.
     */
    fun fetchPosts() {
        loadPosts(isRefresh = false)
    }

    /**
     * Refreshes posts from the repository.
     */
    fun refreshPosts() {
        loadPosts(isRefresh = true)
    }

    /**
     * Core logic for loading posts.
     * @param isRefresh If true, skips the initial Resource.Loading state.
     */
    private fun loadPosts(isRefresh: Boolean) {
        if (!isRefresh) {
            _postsState.value = Resource.Loading
        }
        viewModelScope.launch {
            try {
                val posts = repository.getPosts()
                originalPosts = posts
                // Re-apply current filter to the new data
                applyFilter()
            } catch (e: Exception) {
                _postsState.postValue(Resource.Error(e.message ?: "An unknown error occurred"))
            }
        }
    }

    /**
     * Updates the current search query and applies the filter.
     */
    fun filterPosts(query: String?) {
        currentQuery = query
        applyFilter()
    }

    /**
     * Filters the original list based on [currentQuery].
     */
    private fun applyFilter() {
        if (currentQuery.isNullOrBlank()) {
            _postsState.postValue(Resource.Success(originalPosts))
            return
        }

        val trimmedQuery = currentQuery!!.trim().lowercase()
        val filteredList = originalPosts.filter { post ->
            post.title.lowercase().contains(trimmedQuery) ||
                    post.body.lowercase().contains(trimmedQuery)
        }
        _postsState.postValue(Resource.Success(filteredList))
    }
}
