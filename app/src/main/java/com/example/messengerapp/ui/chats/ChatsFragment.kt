package com.example.messengerapp.ui.chats

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.messengerapp.databinding.FragmentChatsBinding
import com.example.messengerapp.data.model.Chat
import com.example.messengerapp.ui.chats.ChatsAdapter

class ChatsFragment : Fragment() {

    private lateinit var chatsViewModel: ChatsViewModel
    private var _binding: FragmentChatsBinding? = null
    private lateinit var chatsAdapter: ChatsAdapter

    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        chatsViewModel = ViewModelProvider(this)[ChatsViewModel::class.java]
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentChatsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        observeChats()
    }

    private fun setupRecyclerView() {
        chatsAdapter = ChatsAdapter { chat ->
            onChatClick(chat)
        }

        binding.recyclerChats.apply {
            adapter = chatsAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }
    }

    private fun observeChats() {
        chatsViewModel.chats.observe(viewLifecycleOwner) { chats ->
            if (chats.isEmpty()) {
                binding.recyclerChats.visibility = View.GONE
                binding.textEmptyState.visibility = View.VISIBLE
            } else {
                binding.recyclerChats.visibility = View.VISIBLE
                binding.textEmptyState.visibility = View.GONE
                chatsAdapter.submitList(chats)
            }
        }
    }

    private fun onChatClick(chat: Chat) {
        val bundle = Bundle().apply {
            putString("chatId", chat.id)
            putString("userName", chat.user.name)
        }
        findNavController().navigate(
            com.example.messengerapp.R.id.action_chats_to_chat,
            bundle
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}