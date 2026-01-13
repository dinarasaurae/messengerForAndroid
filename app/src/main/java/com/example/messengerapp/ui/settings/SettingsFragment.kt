package com.example.messengerapp.ui.settings

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.messengerapp.R
import com.google.android.material.switchmaterial.SwitchMaterial

class SettingsFragment : Fragment() {

    private val TAG = "SettingsFragmentLifecycle"

    private lateinit var viewModel: SettingsViewModel
    private lateinit var themeSwitch: SwitchMaterial
    private var isUpdatingFromViewModel = false

    override fun onAttach(context: Context) {
        super.onAttach(context)
        Log.d(TAG, "onAttach called")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate called")

        viewModel = ViewModelProvider(this)[SettingsViewModel::class.java]
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        Log.d(TAG, "onCreateView called")
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d(TAG, "onViewCreated called")

        initViews(view)
        setupObservers()
        setupClickListeners()
    }

    private fun initViews(view: View) {
        themeSwitch = view.findViewById(R.id.switch_theme)
        isUpdatingFromViewModel = true
        themeSwitch.isChecked = viewModel.isDarkMode.value ?: false
        isUpdatingFromViewModel = false
    }

    private fun setupObservers() {
        viewModel.isDarkMode.observe(viewLifecycleOwner) { isDarkMode ->
            if (!isUpdatingFromViewModel && themeSwitch.isChecked != isDarkMode) {
                isUpdatingFromViewModel = true
                themeSwitch.setOnCheckedChangeListener(null)
                themeSwitch.isChecked = isDarkMode
                setupSwitchListener()
                isUpdatingFromViewModel = false
                Log.d(TAG, "Theme switch updated to: ${if (isDarkMode) "dark" else "light"}")
            }
        }
    }

    private fun setupClickListeners() {
        setupSwitchListener()
    }

    private fun setupSwitchListener() {
        themeSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (!isUpdatingFromViewModel) {
                Log.d(TAG, "User toggled theme switch to: ${if (isChecked) "dark" else "light"}")
                themeSwitch.isEnabled = false

                viewModel.toggleTheme(isChecked)
                themeSwitch.post {
                    activity?.recreate()
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart called")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume called")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause called")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop called")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        Log.d(TAG, "onDestroyView called")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy called")
    }

    override fun onDetach() {
        super.onDetach()
        Log.d(TAG, "onDetach called")
    }
}