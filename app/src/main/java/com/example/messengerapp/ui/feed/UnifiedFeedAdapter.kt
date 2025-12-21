package com.example.messengerapp.ui.feed

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.messengerapp.R
import com.example.messengerapp.data.model.FeedItem
import com.example.messengerapp.data.model.FeedItemType
import com.example.messengerapp.data.model.FeedSource
import com.example.messengerapp.databinding.ItemFeedBinding
import java.text.SimpleDateFormat
import java.util.*

class UnifiedFeedAdapter : ListAdapter<FeedItem, UnifiedFeedAdapter.FeedViewHolder>(FeedDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FeedViewHolder {
        val binding = ItemFeedBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FeedViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FeedViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class FeedViewHolder(private val binding: ItemFeedBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: FeedItem) {
            binding.textTitle.text = item.title
            binding.textBody.text = item.body
            binding.textTimestamp.text = formatTimestamp(item.timestamp)

            when (item.type) {
                FeedItemType.API_POST -> {
                    binding.iconType.setImageResource(R.drawable.ic_chat)
                    binding.textType.text = "Chat"
                    binding.badgeUnread.visibility = View.GONE
                }
                FeedItemType.LOCAL_CHAT -> {
                    binding.iconType.setImageResource(R.drawable.ic_chat)
                    binding.textType.text = "Chat"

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
        }

        private fun formatTimestamp(timestamp: Long): String {
            val now = System.currentTimeMillis()
            val diff = now - timestamp

            return when {
                diff < 60 * 1000 -> "Just now"
                diff < 60 * 60 * 1000 -> "${diff / (60 * 1000)}m ago"
                diff < 24 * 60 * 60 * 1000 -> "${diff / (60 * 60 * 1000)}h ago"
                else -> SimpleDateFormat("MMM dd", Locale.getDefault()).format(Date(timestamp))
            }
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