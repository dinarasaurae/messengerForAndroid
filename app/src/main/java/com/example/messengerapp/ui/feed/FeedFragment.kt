package com.example.messengerapp.ui.feed

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.messengerapp.R
import com.example.messengerapp.databinding.FragmentFeedBinding
import com.google.android.material.snackbar.Snackbar

class FeedFragment : Fragment() {

    private val tag = "FeedFragmentLifecycle"
    private lateinit var feedViewModel: FeedViewModel
    private var _binding: FragmentFeedBinding? = null
    private lateinit var feedAdapter: UnifiedFeedAdapter

    private val binding get() = _binding!!

    override fun onAttach(context: Context) {
        super.onAttach(context)
        Log.d(tag, "onAttach called")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(tag, "onCreate called")
        feedViewModel = ViewModelProvider(this)[FeedViewModel::class.java]
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        Log.d(tag, "onCreateView called")
        _binding = FragmentFeedBinding.inflate(inflater, container, false)
        return binding.root as View
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d(tag, "onViewCreated called")

        setupRecyclerViews()
        setupRefreshButton()
        setupConnectionStatusIndicator()
        observeData()
    }

    private fun setupRecyclerViews() {
        feedAdapter = UnifiedFeedAdapter()

        binding.recyclerFeed.apply {
            adapter = feedAdapter
            layoutManager = LinearLayoutManager(requireContext())

            // Добавляем улучшенный pull-to-refresh
            var isRefreshing = false
            addOnScrollListener(object : androidx.recyclerview.widget.RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: androidx.recyclerview.widget.RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)
                    val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                    val firstVisiblePosition = layoutManager.findFirstVisibleItemPosition()

                    // Pull-to-refresh только при потягивании вверх на первом элементе
                    if (firstVisiblePosition == 0 && dy < -50 && !isRefreshing) {
                        isRefreshing = true
                        Log.d("PullToRefresh", "Triggered pull to refresh")

                        // Показываем pull-to-refresh индикатор
                        binding.progressPullRefresh.visibility = View.VISIBLE

                        feedViewModel.refreshFeed()

                        // Сбрасываем флаг через 2 секунды
                        recyclerView.postDelayed({
                            isRefreshing = false
                        }, 2000)
                    }
                }
            })
        }
    }


    private fun setupRefreshButton() {
        binding.fabRefresh.setOnClickListener {
            feedViewModel.refreshFeed()
        }
    }

    // Публичная функция для обновления из MainActivity
    fun refreshFeedFromNavigation() {
        Log.d(tag, "Refresh triggered from navigation")
        // Показываем анимацию и обновляем
        binding.progressPullRefresh.visibility = View.VISIBLE
        feedViewModel.refreshFeed()

        // Прокручиваем к началу для показа новых сообщений
        binding.recyclerFeed.scrollToPosition(0)
    }

    private fun setupConnectionStatusIndicator() {
        try {
            updateConnectionStatus()
        } catch (e: Exception) {
            Log.e(tag, "Error setting up connection status indicator", e)
            // If there's an error, just continue without the connection status
        }
    }

    private fun updateConnectionStatus() {
        try {
            val isConnected = isNetworkAvailable()
            if (!isConnected) {
                binding.textConnectionStatus.visibility = View.VISIBLE
                binding.textConnectionStatus.text = "●  Offline"
                binding.textConnectionStatus.setBackgroundColor(
                    resources.getColor(android.R.color.holo_red_dark, null)
                )
            } else {
                binding.textConnectionStatus.visibility = View.GONE
            }
        } catch (e: Exception) {
            Log.e(tag, "Error updating connection status", e)
            // Fallback: hide connection status if there's an error
            try {
                binding.textConnectionStatus.visibility = View.GONE
            } catch (bindingError: Exception) {
                Log.e(tag, "Error accessing binding views", bindingError)
            }
        }
    }

    private fun isNetworkAvailable(): Boolean {
        return try {
            val context = context ?: return false
            val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
            val network = connectivityManager.activeNetwork ?: return false
            val activeNetwork = connectivityManager.getNetworkCapabilities(network) ?: return false

            when {
                activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
                activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
                activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true
                else -> false
            }
        } catch (e: Exception) {
            Log.e(tag, "Error checking network availability", e)
            false
        }
    }

    private fun observeData() {
        feedViewModel.feedItems.observe(viewLifecycleOwner) { items ->
            Log.d(tag, "Received ${items.size} feed items")

            val wasEmpty = feedAdapter.currentList.isEmpty()
            feedAdapter.submitList(items) {
                // После обновления списка прокручиваем к началу, чтобы показать новые сообщения
                if (items.isNotEmpty() && (!wasEmpty || feedViewModel.isLoading.value == true)) {
                    binding.recyclerFeed.scrollToPosition(0)
                }
            }

            if (items.isEmpty()) {
                binding.textEmpty.visibility = View.VISIBLE
            } else {
                binding.textEmpty.visibility = View.GONE
            }
        }

        feedViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            if (isLoading) {
                // Если есть данные - показываем pull-to-refresh индикатор сверху
                if (feedAdapter.currentList.isNotEmpty()) {
                    binding.progressPullRefresh.visibility = View.VISIBLE
                    binding.progressLoading.visibility = View.GONE
                } else {
                    // Если данных нет - показываем центральный индикатор
                    binding.progressLoading.visibility = View.VISIBLE
                    binding.progressPullRefresh.visibility = View.GONE
                }

                // Анимируем FAB при загрузке
                binding.fabRefresh.animate()
                    .rotationBy(360f)
                    .setDuration(1000)
                    .start()
            } else {
                binding.progressLoading.visibility = View.GONE
                binding.progressPullRefresh.visibility = View.GONE
            }
        }

        feedViewModel.error.observe(viewLifecycleOwner) { error ->
            if (!error.isNullOrEmpty()) {
                Snackbar.make(binding.recyclerFeed, error, Snackbar.LENGTH_LONG).show()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(tag, "onStart called")
    }

    override fun onResume() {
        super.onResume()
        Log.d(tag, "onResume called")
        if (_binding != null) {
            try {
                updateConnectionStatus()
                // Прокручиваем к началу списка при возвращении на вкладку
                if (feedAdapter.currentList.isNotEmpty()) {
                    binding.recyclerFeed.scrollToPosition(0)
                }
            } catch (e: Exception) {
                Log.e(tag, "Error updating connection status on resume", e)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        Log.d(tag, "onPause called")
    }

    override fun onStop() {
        super.onStop()
        Log.d(tag, "onStop called")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        Log.d(tag, "onDestroyView called")
        _binding = null
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(tag, "onDestroy called")
    }

    override fun onDetach() {
        super.onDetach()
        Log.d(tag, "onDetach called")
    }
}