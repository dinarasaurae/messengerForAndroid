package com.example.messengerapp.ui.chat

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.messengerapp.databinding.FragmentChatBinding
import com.example.messengerapp.data.model.Message
import com.example.messengerapp.ui.messages.MessagesAdapter

class ChatFragment : Fragment() {

    private val tag = "ChatFragmentLifecycle"
    private lateinit var chatViewModel: ChatViewModel
    private var _binding: FragmentChatBinding? = null
    private lateinit var messagesAdapter: MessagesAdapter

    private val binding get() = _binding!!

    override fun onAttach(context: Context) {
        super.onAttach(context)
        Log.d(tag, "onAttach called")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(tag, "onCreate called")
        chatViewModel = ViewModelProvider(
            this,
            ViewModelProvider.AndroidViewModelFactory.getInstance(requireActivity().application)
        )[ChatViewModel::class.java]
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        Log.d(tag, "onCreateView called")
        _binding = FragmentChatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d(tag, "onViewCreated called")

        setupRecyclerView()
        setupMessageInput()
        observeMessages()

        val chatId = arguments?.getString("chatId") ?: "default"
        val chatTitle = arguments?.getString("chatTitle")

        if (!chatTitle.isNullOrEmpty()) {
            requireActivity().title = chatTitle
        }

        chatViewModel.loadMessages(chatId)
    }

    private fun setupRecyclerView() {
        messagesAdapter = MessagesAdapter { message ->
            onMessageLike(message)
        }

        binding.recyclerMessages.apply {
            adapter = messagesAdapter
            layoutManager = LinearLayoutManager(requireContext()).apply {
                stackFromEnd = true
            }
        }
    }

    private fun onMessageLike(message: Message) {
        Log.d(tag, "Message liked: ${message.id}")
        chatViewModel.toggleMessageLike(message)
    }

    private fun setupMessageInput() {
        binding.buttonSend.setOnClickListener {
            sendMessage()
        }

        binding.editMessage.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendMessage()
                true
            } else {
                false
            }
        }
    }

    private fun sendMessage() {
        val messageText = binding.editMessage.text.toString().trim()
        if (messageText.isNotEmpty()) {
            val chatId = arguments?.getString("chatId") ?: "default"
            chatViewModel.sendMessage(chatId, messageText)
            binding.editMessage.text.clear()
        }
    }

    private fun observeMessages() {
        chatViewModel.messages.observe(viewLifecycleOwner) { messages ->
            messagesAdapter.submitList(messages) {
                if (messages.isNotEmpty()) {
                    binding.recyclerMessages.scrollToPosition(messages.size - 1)
                }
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