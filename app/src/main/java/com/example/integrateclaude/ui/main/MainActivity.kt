package com.example.integrateclaude.ui.main

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.paging.LoadState
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.integrateclaude.data.api.RetrofitClient
import com.example.integrateclaude.data.repository.PostRepository
import com.example.integrateclaude.databinding.ActivityMainBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Main Activity using Paging 3.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    
    private val viewModel: MainViewModel by viewModels {
        MainViewModelFactory(PostRepository(RetrofitClient.apiService))
    }
    
    private val postAdapter = PostAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupListeners()
        setupSearch()
        setupSwipeRefresh()
        observeViewModel()
        setupLoadState()
    }

    private fun setupRecyclerView() {
        binding.recyclerViewPosts.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            // Add LoadStateAdapter for footer loading/retry
            adapter = postAdapter.withLoadStateFooter(
                footer = PostsLoadStateAdapter { postAdapter.retry() }
            )
        }
    }

    private fun setupListeners() {
        binding.buttonRetry.setOnClickListener {
            postAdapter.retry()
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener {
            postAdapter.refresh()
        }
    }

    private fun setupSearch() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.searchPosts(newText)
                return true
            }
        })
    }

    private fun observeViewModel() {
        viewModel.posts.observe(this) { pagingData ->
            lifecycleScope.launch {
                postAdapter.submitData(pagingData)
            }
        }
    }

    private fun setupLoadState() {
        lifecycleScope.launch {
            postAdapter.loadStateFlow.collectLatest { loadStates ->
                val isListEmpty = loadStates.refresh is LoadState.NotLoading && postAdapter.itemCount == 0
                
                // Show/hide empty state
                binding.textViewNoResults.isVisible = isListEmpty
                
                // Show/hide main list
                binding.recyclerViewPosts.isVisible = loadStates.source.refresh is LoadState.NotLoading || loadStates.mediator?.refresh is LoadState.NotLoading
                
                // Show/hide initial loading progress bar
                binding.progressBar.isVisible = loadStates.source.refresh is LoadState.Loading
                
                // Show/hide initial error state
                val errorState = loadStates.source.append as? LoadState.Error
                    ?: loadStates.source.prepend as? LoadState.Error
                    ?: loadStates.append as? LoadState.Error
                    ?: loadStates.prepend as? LoadState.Error
                    ?: loadStates.refresh as? LoadState.Error

                binding.errorContainer.isVisible = loadStates.source.refresh is LoadState.Error
                errorState?.let {
                    binding.textViewError.text = it.error.localizedMessage
                }

                // Stop swipe refresh animation
                if (loadStates.refresh !is LoadState.Loading) {
                    binding.swipeRefreshLayout.isRefreshing = false
                }
            }
        }
    }
}
