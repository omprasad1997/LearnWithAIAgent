package com.example.integrateclaude.ui.main

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.integrateclaude.data.api.RetrofitClient
import com.example.integrateclaude.data.repository.PostRepository
import com.example.integrateclaude.databinding.ActivityMainBinding
import com.example.integrateclaude.utils.Resource

/**
 * View component in MVVM.
 * It observes the ViewModel's LiveData and updates the UI accordingly.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    
    // ViewModel initialization using the factory
    private val viewModel: MainViewModel by viewModels {
        MainViewModelFactory(PostRepository(RetrofitClient.apiService))
    }
    
    private val postAdapter = PostAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize View Binding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupListeners()
        setupSearch()
        setupSwipeRefresh()
        observeViewModel()

        // Initial data fetch
        if (savedInstanceState == null) {
            viewModel.fetchPosts()
        }
    }

    private fun setupRecyclerView() {
        binding.recyclerViewPosts.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = postAdapter
        }
    }

    private fun setupListeners() {
        binding.buttonRetry.setOnClickListener {
            viewModel.fetchPosts()
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener {
            viewModel.refreshPosts()
        }
    }

    private fun setupSearch() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.filterPosts(newText)
                return true
            }
        })
    }

    /**
     * Observes the LiveData from ViewModel to update UI states.
     */
    private fun observeViewModel() {
        viewModel.postsState.observe(this) { resource ->
            // Stop refresh indicator if it was active
            binding.swipeRefreshLayout.isRefreshing = false

            when (resource) {
                is Resource.Loading -> {
                    showLoading()
                }
                is Resource.Success -> {
                    hideLoading()
                    val posts = resource.data
                    if (posts.isEmpty()) {
                        binding.recyclerViewPosts.visibility = View.GONE
                        binding.textViewNoResults.visibility = View.VISIBLE
                    } else {
                        binding.recyclerViewPosts.visibility = View.VISIBLE
                        binding.textViewNoResults.visibility = View.GONE
                    }
                    binding.errorContainer.visibility = View.GONE
                    postAdapter.submitList(posts)
                }
                is Resource.Error -> {
                    hideLoading()
                    // If we already have data, don't hide the list, just show a toast or keep the list
                    // The requirement says "Keep displaying the previously loaded list" on refresh failure.
                    // If errorContainer is already visible, keep it. If list is visible, keep it.
                    if (postAdapter.itemCount == 0) {
                        binding.recyclerViewPosts.visibility = View.GONE
                        binding.textViewNoResults.visibility = View.GONE
                        binding.errorContainer.visibility = View.VISIBLE
                        binding.textViewError.text = resource.message
                    } else {
                        // Optionally show a Toast or Snackbar here for refresh errors
                        android.widget.Toast.makeText(this, resource.message, android.widget.Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun showLoading() {
        binding.progressBar.visibility = View.VISIBLE
        binding.recyclerViewPosts.visibility = View.GONE
        binding.errorContainer.visibility = View.GONE
        binding.textViewNoResults.visibility = View.GONE
    }

    private fun hideLoading() {
        binding.progressBar.visibility = View.GONE
    }
}
