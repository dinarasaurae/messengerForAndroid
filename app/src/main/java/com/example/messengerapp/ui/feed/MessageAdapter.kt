package com.example.messengerapp.ui.feed

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.messengerapp.data.model.ApiMessage
import com.example.messengerapp.databinding.ItemMessageBinding
import java.text.SimpleDateFormat
import java.util.*

class MessageAdapter : ListAdapter<ApiMessage, MessageAdapter.MessageViewHolder>(MessageDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val binding = ItemMessageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MessageViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class MessageViewHolder(private val binding: ItemMessageBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(message: ApiMessage) {
            binding.senderName.text = message.senderName
            binding.messageText.text = message.text
            binding.timestamp.text = formatTimestamp(message.timestamp)
            binding.likesCount.text = "${message.likes} likes"

            setupAvatar(message.senderName, message.senderId)

            binding.likeButton.setOnClickListener {
            }
        }

        private fun setupAvatar(senderName: String, senderId: String) {
            val initials = getInitials(senderName)
            binding.avatarInitials.text = initials

            val gradientResources = listOf(
                com.example.messengerapp.R.drawable.avatar_gradient_1,
                com.example.messengerapp.R.drawable.avatar_gradient_2,
                com.example.messengerapp.R.drawable.avatar_gradient_3,
                com.example.messengerapp.R.drawable.avatar_gradient_4,
                com.example.messengerapp.R.drawable.avatar_gradient_5
            )

            val gradientIndex = Math.abs(senderId.hashCode()) % gradientResources.size
            binding.avatarBackground.setBackgroundResource(gradientResources[gradientIndex])
        }

        private fun getInitials(name: String): String {
            return name.split(" ")
                .mapNotNull { it.firstOrNull()?.toString() }
                .take(2)
                .joinToString("")
                .uppercase()
                .ifEmpty { "?" }
        }

        private fun formatTimestamp(timestamp: Long): String {
            val now = System.currentTimeMillis()
            val diff = now - timestamp

            return when {
                diff < 60 * 1000 -> "Just now"
                diff < 60 * 60 * 1000 -> "${diff / (60 * 1000)} minutes ago"
                diff < 24 * 60 * 60 * 1000 -> "${diff / (60 * 60 * 1000)} hours ago"
                else -> SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(timestamp))
            }
        }
    }

    class MessageDiffCallback : DiffUtil.ItemCallback<ApiMessage>() {
        override fun areItemsTheSame(oldItem: ApiMessage, newItem: ApiMessage): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: ApiMessage, newItem: ApiMessage): Boolean {
            return oldItem == newItem
        }
    }
}