package com.example.messengerapp.ui.chats

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.messengerapp.R
import com.example.messengerapp.data.model.Chat
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.abs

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

        private val avatarBackground: View = itemView.findViewById(R.id.avatar_background)
        private val avatarInitials: TextView = itemView.findViewById(R.id.avatar_initials)
        private val avatarImage: ImageView = itemView.findViewById(R.id.avatar_image)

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

            setupAvatar(chat.user.name, chat.id)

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

        private fun setupAvatar(userName: String, chatId: String) {
            val drawableResource = getAvatarDrawableResource(userName)

            if (drawableResource != null) {
                try {
                    val drawable = ContextCompat.getDrawable(itemView.context, drawableResource)
                    avatarImage.setImageDrawable(drawable)
                    avatarImage.visibility = View.VISIBLE
                    avatarBackground.visibility = View.GONE
                    avatarInitials.visibility = View.GONE
                } catch (e: Exception) {
                    setupGradientAvatar(userName, chatId)
                }
            } else {
                setupGradientAvatar(userName, chatId)
            }
        }

        private fun setupGradientAvatar(userName: String, chatId: String) {
            val initials = getInitials(userName)
            avatarInitials.text = initials
            avatarInitials.visibility = View.VISIBLE

            val gradientResources = listOf(
                R.drawable.avatar_gradient_1,
                R.drawable.avatar_gradient_2,
                R.drawable.avatar_gradient_3,
                R.drawable.avatar_gradient_4,
                R.drawable.avatar_gradient_5
            )

            val gradientIndex = abs(chatId.hashCode()) % gradientResources.size
            avatarBackground.setBackgroundResource(gradientResources[gradientIndex])
            avatarBackground.visibility = View.VISIBLE
            avatarImage.visibility = View.GONE
        }

        private fun getAvatarDrawableResource(userName: String): Int? {
            return when (userName) {
                "jagermeister" -> R.drawable.avatar_jagermeister
                "LenS" -> R.drawable.avatar_lens
                "МАГА" -> R.drawable.avatar_maga
                "HR" -> R.drawable.avatar_hr
                "Eva" -> R.drawable.avatar_eva
                else -> null
            }
        }

        private fun getInitials(name: String): String {
            val parts = name.split(" ")
            return when {
                parts.size >= 2 -> "${parts[0].firstOrNull()?.uppercaseChar() ?: ""}${parts[1].firstOrNull()?.uppercaseChar() ?: ""}"
                parts.size == 1 && parts[0].length >= 2 -> "${parts[0][0].uppercaseChar()}${parts[0][1].uppercaseChar()}"
                parts.size == 1 && parts[0].isNotEmpty() -> "${parts[0][0].uppercaseChar()}"
                else -> "??"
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