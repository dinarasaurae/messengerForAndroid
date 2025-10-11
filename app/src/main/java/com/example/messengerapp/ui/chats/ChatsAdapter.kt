package com.example.messengerapp.ui.chats

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.messengerapp.R
import com.example.messengerapp.data.model.Chat
import java.text.SimpleDateFormat
import java.util.*

class ChatsAdapter(
    private val onChatClick: (Chat) -> Unit
) : ListAdapter<Chat, ChatsAdapter.ChatViewHolder>(ChatDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_chat, parent, false)
        return ChatViewHolder(view, onChatClick)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ChatViewHolder(
        itemView: View,
        private val onChatClick: (Chat) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {

        private val textName: TextView = itemView.findViewById(R.id.text_name)
        private val textLastMessage: TextView = itemView.findViewById(R.id.text_last_message)
        private val textTime: TextView = itemView.findViewById(R.id.text_time)
        private val unreadBadge: TextView = itemView.findViewById(R.id.unread_badge)
        private val onlineIndicator: View = itemView.findViewById(R.id.online_indicator)

        @SuppressLint("SetTextI18n")
        fun bind(chat: Chat) {
            textName.text = chat.user.name

            chat.lastMessage?.let { message ->
                textLastMessage.text = message.text
                textTime.text = formatTime(message.timestamp)
            } ?: run {
                textLastMessage.text = "No messages yet"
                textTime.text = ""
            }

            if (chat.unreadCount > 0) {
                unreadBadge.visibility = View.VISIBLE
                unreadBadge.text = chat.unreadCount.toString()
            } else {
                unreadBadge.visibility = View.GONE
            }

            onlineIndicator.visibility = if (chat.user.isOnline) View.VISIBLE else View.GONE

            itemView.setOnClickListener { onChatClick(chat) }
        }

        private fun formatTime(timestamp: Long): String {
            val now = System.currentTimeMillis()
            val diff = now - timestamp

            return when {
                diff < 24 * 60 * 60 * 1000 -> {
                    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))
                }
                diff < 7 * 24 * 60 * 60 * 1000 -> {
                    SimpleDateFormat("EEE", Locale.getDefault()).format(Date(timestamp))
                }
                else -> {
                    SimpleDateFormat("dd.MM.yy", Locale.getDefault()).format(Date(timestamp))
                }
            }
        }
    }

    class ChatDiffCallback : DiffUtil.ItemCallback<Chat>() {
        override fun areItemsTheSame(oldItem: Chat, newItem: Chat): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Chat, newItem: Chat): Boolean {
            return oldItem == newItem
        }
    }
}