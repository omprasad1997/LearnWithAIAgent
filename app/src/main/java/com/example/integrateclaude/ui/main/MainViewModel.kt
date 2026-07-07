package com.example.integrateclaude.ui.main

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.integrateclaude.data.model.Post
import com.example.integrateclaude.data.repository.PostRepository

/**
 * ViewModel class in MVVM using Paging 3.
 * Manages the search query and exposes paginated post data.
 */
class MainViewModel(private val repository: PostRepository) : ViewModel() {

    private val currentQuery = MutableLiveData<String?>(null)

    /**
     * Exposes a LiveData of PagingData.
     * switchMap is used to react to query changes by creating a new Pager.
     * cachedIn(viewModelScope) persists the paging state during configuration changes.
     */
    val posts: LiveData<PagingData<Post>> = currentQuery.switchMap { query ->
        repository.getPosts(query)
            .cachedIn(viewModelScope)
            .asLiveData()
    }

    /**
     * Updates the search query. This triggers a new data load via switchMap.
     */
    fun searchPosts(query: String?) {
        val trimmedQuery = if (query.isNullOrBlank()) null else query.trim()
        if (currentQuery.value != trimmedQuery) {
            currentQuery.value = trimmedQuery
        }
    }

    /**
     * Triggers a refresh of the current query.
     */
    fun refresh() {
        currentQuery.value = currentQuery.value
    }
}
