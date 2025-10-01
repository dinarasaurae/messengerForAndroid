package com.example.messengerapp.ui.feed

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.messengerapp.databinding.FragmentFeedBinding // Import ViewBinding class

class FeedFragment : Fragment() {

    private val tag = "FeedFragmentLifecycle"
    private lateinit var feedViewModel: FeedViewModel
    private var _binding: FragmentFeedBinding? = null

    private val binding get() = _binding!!

    override fun onAttach(context: Context) {
        super.onAttach(context)
        Log.d(tag, "onAttach called")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(tag, "onCreate called")
        // ViewModel Initialization
        feedViewModel = ViewModelProvider(this)[FeedViewModel::class.java]
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        Log.d(tag, "onCreateView called")
        _binding = FragmentFeedBinding.inflate(inflater, container, false)
        // DO NOT observe LiveData that interacts with views here.
        // Views are not guaranteed to be fully initialized for all observers at this exact point.
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d(tag, "onViewCreated called")

        // It's safer to observe LiveData that updates UI in onViewCreated
        // as the view hierarchy is fully available.
        // Check if feedViewModel is initialized, though it should be by now.
        if (::feedViewModel.isInitialized) {
            feedViewModel.text.observe(viewLifecycleOwner) {
                // Ensure binding is not null, though it shouldn't be in onViewCreated if onCreateView succeeded.
                _binding?.textFeed?.text = it
            }
        } else {
            Log.e(tag, "feedViewModel was not initialized in onViewCreated!")
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(tag, "onStart called")
    }

    override fun onResume() {
        super.onResume()
        Log.d(tag, "onResume called")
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