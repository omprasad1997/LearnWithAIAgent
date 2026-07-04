package com.example.integrateclaude.ui.main

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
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

    /**
     * Observes the LiveData from ViewModel to update UI states.
     */
    private fun observeViewModel() {
        viewModel.postsState.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    showLoading()
                }
                is Resource.Success -> {
                    hideLoading()
                    binding.recyclerViewPosts.visibility = View.VISIBLE
                    binding.errorContainer.visibility = View.GONE
                    postAdapter.submitList(resource.data)
                }
                is Resource.Error -> {
                    hideLoading()
                    binding.recyclerViewPosts.visibility = View.GONE
                    binding.errorContainer.visibility = View.VISIBLE
                    binding.textViewError.text = resource.message
                }
            }
        }
    }

    private fun showLoading() {
        binding.progressBar.visibility = View.VISIBLE
        binding.recyclerViewPosts.visibility = View.GONE
        binding.errorContainer.visibility = View.GONE
    }

    private fun hideLoading() {
        binding.progressBar.visibility = View.GONE
    }
}
