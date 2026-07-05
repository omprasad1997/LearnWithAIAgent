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

    /**
     * Fetches posts from the repository and updates the UI state.
     */
    fun fetchPosts() {
        _postsState.value = Resource.Loading
        viewModelScope.launch {
            try {
                val posts = repository.getPosts()
                originalPosts = posts
                _postsState.postValue(Resource.Success(posts))
            } catch (e: Exception) {
                _postsState.postValue(Resource.Error(e.message ?: "An unknown error occurred"))
            }
        }
    }

    /**
     * Filters the original list based on the search query.
     * Matches title or body (case-insensitive, partial match).
     */
    fun filterPosts(query: String?) {
        if (query.isNullOrBlank()) {
            _postsState.value = Resource.Success(originalPosts)
            return
        }

        val trimmedQuery = query.trim().lowercase()
        val filteredList = originalPosts.filter { post ->
            post.title.lowercase().contains(trimmedQuery) ||
                    post.body.lowercase().contains(trimmedQuery)
        }
        _postsState.value = Resource.Success(filteredList)
    }
}
