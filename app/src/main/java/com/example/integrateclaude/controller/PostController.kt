package com.example.integrateclaude.controller

import com.example.integrateclaude.model.Post
import com.example.integrateclaude.model.RetrofitClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Controller class in MVC.
 * Handles the logic of fetching data from the model and updating the view.
 */
class PostController(private val view: PostView) {

    /**
     * Interface defining the contract for the View in MVC.
     */
    interface PostView {
        fun showLoading()
        fun hideLoading()
        fun showPosts(posts: List<Post>)
        fun showError(message: String)
    }

    /**
     * Fetches posts using the API service and notifies the view of the results.
     * Uses Coroutines to perform networking on a background thread.
     */
    fun fetchPosts(scope: CoroutineScope) {
        view.showLoading()
        scope.launch {
            try {
                val response = RetrofitClient.apiService.getPosts()
                withContext(Dispatchers.Main) {
                    view.hideLoading()
                    view.showPosts(response)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    view.hideLoading()
                    view.showError(e.message ?: "An unknown error occurred")
                }
            }
        }
    }
}
