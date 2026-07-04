package com.example.integrateclaude.view

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.integrateclaude.controller.PostController
import com.example.integrateclaude.databinding.ActivityMainBinding
import com.example.integrateclaude.model.Post

/**
 * View component in MVC.
 * Implements the PostView interface to receive updates from the Controller.
 */
class MainActivity : AppCompatActivity(), PostController.PostView {

    private lateinit var binding: ActivityMainBinding
    private lateinit var controller: PostController
    private val postAdapter = PostAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize View Binding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize Controller
        controller = PostController(this)

        setupRecyclerView()
        setupListeners()

        // Initial data fetch
        fetchData()
    }

    private fun setupRecyclerView() {
        binding.recyclerViewPosts.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = postAdapter
        }
    }

    private fun setupListeners() {
        binding.buttonRetry.setOnClickListener {
            fetchData()
        }
    }

    private fun fetchData() {
        controller.fetchPosts(lifecycleScope)
    }

    // --- PostView Implementation ---

    override fun showLoading() {
        binding.progressBar.visibility = View.VISIBLE
        binding.recyclerViewPosts.visibility = View.GONE
        binding.errorContainer.visibility = View.GONE
    }

    override fun hideLoading() {
        binding.progressBar.visibility = View.GONE
    }

    override fun showPosts(posts: List<Post>) {
        binding.recyclerViewPosts.visibility = View.VISIBLE
        binding.errorContainer.visibility = View.GONE
        postAdapter.submitList(posts)
    }

    override fun showError(message: String) {
        binding.recyclerViewPosts.visibility = View.GONE
        binding.errorContainer.visibility = View.VISIBLE
        binding.textViewError.text = message
    }
}
