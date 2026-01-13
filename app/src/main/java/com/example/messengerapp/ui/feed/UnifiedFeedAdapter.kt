package com.example.messengerapp.ui.feed

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.messengerapp.R
import com.example.messengerapp.data.model.FeedItem
import com.example.messengerapp.data.model.FeedItemType
import com.example.messengerapp.data.model.FeedSource
import com.example.messengerapp.databinding.ItemFeedBinding
import com.example.messengerapp.utils.TimeFormatter
import kotlin.math.abs

class UnifiedFeedAdapter(
    private val onItemClick: (FeedItem) -> Unit = {}
) : ListAdapter<FeedItem, UnifiedFeedAdapter.FeedViewHolder>(FeedDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FeedViewHolder {
        val binding = ItemFeedBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FeedViewHolder(binding, onItemClick)
    }

    override fun onBindViewHolder(holder: FeedViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class FeedViewHolder(
        private val binding: ItemFeedBinding,
        private val onItemClick: (FeedItem) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: FeedItem) {
            binding.textTitle.text = item.title
            binding.textBody.text = item.body
            binding.textTimestamp.text = formatTimestamp(item.timestamp)

            when (item.type) {
                FeedItemType.API_POST -> {
                    binding.textType.text = "API Message"
                    binding.badgeUnread.visibility = View.GONE
                    setupApiAvatar(item.title, item.authorId.toString())
                }
                FeedItemType.LOCAL_CHAT -> {
                    binding.textType.text = "Chat"
                    setupLocalChatAvatar(item.title)

                    if (item.unreadCount > 0) {
                        binding.badgeUnread.visibility = View.VISIBLE
                        binding.badgeUnread.text = item.unreadCount.toString()
                    } else {
                        binding.badgeUnread.visibility = View.GONE
                    }
                }
            }

            when {
                item.type == FeedItemType.LOCAL_CHAT -> {
                    binding.iconSync.visibility = View.GONE
                }
                item.source == FeedSource.API -> {
                    binding.iconSync.visibility = View.GONE
                }
                item.source == FeedSource.SYNCED -> {
                    binding.iconSync.setImageResource(R.drawable.ic_check)
                    binding.iconSync.visibility = View.VISIBLE
                }
                else -> {
                    binding.iconSync.visibility = View.GONE
                }
            }

            binding.root.setOnClickListener {
                onItemClick(item)
            }
        }

        private fun setupApiAvatar(senderName: String, senderId: String) {
            val initials = getInitials(senderName)
            binding.avatarInitials.text = initials
            binding.avatarInitials.visibility = View.VISIBLE

            val gradientResources = listOf(
                R.drawable.avatar_gradient_1,
                R.drawable.avatar_gradient_2,
                R.drawable.avatar_gradient_3,
                R.drawable.avatar_gradient_4,
                R.drawable.avatar_gradient_5
            )
            val gradientIndex = abs(senderId.hashCode()) % gradientResources.size
            binding.avatarBackground.setBackgroundResource(gradientResources[gradientIndex])
            binding.avatarBackground.visibility = View.VISIBLE

            binding.avatarImage.visibility = View.GONE
        }

        private fun setupLocalChatAvatar(chatName: String) {
            val drawableResource = getAvatarDrawableResource(chatName)

            if (drawableResource != null) {
                try {
                    val drawable = ContextCompat.getDrawable(binding.root.context, drawableResource)
                    binding.avatarImage.setImageDrawable(drawable)
                    binding.avatarImage.visibility = View.VISIBLE
                    binding.avatarBackground.visibility = View.GONE
                    binding.avatarInitials.visibility = View.GONE
                } catch (e: Exception) {
                    setupFallbackAvatar(chatName)
                }
            } else {
                setupFallbackAvatar(chatName)
            }
        }

        private fun setupFallbackAvatar(chatName: String) {
            val initials = getInitials(chatName)
            binding.avatarInitials.text = initials
            binding.avatarInitials.visibility = View.VISIBLE
            binding.avatarBackground.setBackgroundResource(R.drawable.avatar_gradient_1)
            binding.avatarBackground.visibility = View.VISIBLE
            binding.avatarImage.visibility = View.GONE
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

        private fun getAvatarDrawableResource(chatName: String): Int? {
            return when (chatName) {
                "jagermeister" -> R.drawable.avatar_jagermeister
                "LenS" -> R.drawable.avatar_lens
                "МАГА" -> R.drawable.avatar_maga
                "HR" -> R.drawable.avatar_hr
                "Eva" -> R.drawable.avatar_eva
                else -> null
            }
        }

        private fun formatTimestamp(timestamp: Long): String {
            return TimeFormatter.formatRelativeTime(timestamp)
        }
    }

    class FeedDiffCallback : DiffUtil.ItemCallback<FeedItem>() {
        override fun areItemsTheSame(oldItem: FeedItem, newItem: FeedItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: FeedItem, newItem: FeedItem): Boolean {
            return oldItem == newItem
        }
    }
}