package com.example.messengerapp.ui.profile

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.messengerapp.R

class ProfileFragment : Fragment() {

    private val TAG = "ProfileFragmentLifecycle"

    private lateinit var viewModel: ProfileViewModel
    private lateinit var editUserName: EditText
    private lateinit var editUserStatus: EditText
    private lateinit var btnSaveProfile: Button
    private lateinit var textDisplayName: TextView
    private lateinit var textDisplayStatus: TextView

    override fun onAttach(context: Context) {
        super.onAttach(context)
        Log.d(TAG, "onAttach called")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate called")

        viewModel = ViewModelProvider(this)[ProfileViewModel::class.java]
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        Log.d(TAG, "onCreateView called")
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d(TAG, "onViewCreated called")

        initViews(view)
        setupObservers()
        setupClickListeners()
    }

    private fun initViews(view: View) {
        editUserName = view.findViewById(R.id.edit_user_name)
        editUserStatus = view.findViewById(R.id.edit_user_status)
        btnSaveProfile = view.findViewById(R.id.btn_save_profile)

        textDisplayName = view.findViewById(R.id.text_display_name)
        textDisplayStatus = view.findViewById(R.id.text_display_status)
    }

    private fun setupObservers() {
        viewModel.userName.observe(viewLifecycleOwner) { name ->
            editUserName.setText(name)
            textDisplayName.text = name
        }

        viewModel.userStatus.observe(viewLifecycleOwner) { status ->
            editUserStatus.setText(status)
            textDisplayStatus.text = status
        }

        viewModel.userProfile.observe(viewLifecycleOwner) { profile ->
            Log.d(TAG, "Profile updated in UI: ${profile.name}, ${profile.status}")
            textDisplayName.text = profile.name
            textDisplayStatus.text = profile.status
        }
    }

    private fun setupClickListeners() {
        btnSaveProfile.setOnClickListener {
            val name = editUserName.text.toString().trim()
            val status = editUserStatus.text.toString().trim()

            if (name.isNotEmpty()) {
                viewModel.updateUserName(name)
            }
            if (status.isNotEmpty()) {
                viewModel.updateUserStatus(status)
            }

            Log.d(TAG, "Profile saved: name=$name, status=$status")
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