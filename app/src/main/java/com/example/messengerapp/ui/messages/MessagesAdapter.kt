package com.example.messengerapp.ui.messages

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.messengerapp.R
import com.example.messengerapp.data.model.Message
import com.example.messengerapp.databinding.ItemMessageBinding
import com.example.messengerapp.databinding.ItemMessageSentBinding
import com.example.messengerapp.utils.TimeFormatter
import kotlin.math.abs

class MessagesAdapter(
    private val onLikeClick: (Message) -> Unit = {}
) : ListAdapter<Message, MessagesAdapter.MessageViewHolder>(MessageDiffCallback()) {

    companion object {
        private const val VIEW_TYPE_RECEIVED = 0
        private const val VIEW_TYPE_SENT = 1
    }

    override fun getItemViewType(position: Int): Int {
        return if (getItem(position).isFromMe) VIEW_TYPE_SENT else VIEW_TYPE_RECEIVED
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        return when (viewType) {
            VIEW_TYPE_SENT -> {
                val binding = ItemMessageSentBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
                SentMessageViewHolder(binding)
            }
            else -> {
                val binding = ItemMessageBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
                ReceivedMessageViewHolder(binding)
            }
        }
    }

    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    abstract class MessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        abstract fun bind(message: Message)
    }

    inner class ReceivedMessageViewHolder(
        private val binding: ItemMessageBinding
    ) : MessageViewHolder(binding.root) {

        override fun bind(message: Message) {
            binding.apply {
                senderName.text = message.senderName.ifEmpty { "User ${message.senderId}" }

                messageText.text = message.text

                timestamp.text = formatTimestamp(message.timestamp)

                loadAvatar(message)

                updateLikeButton(message)

                readIndicator.visibility = if (message.isRead) View.VISIBLE else View.GONE

                likeButton.setOnClickListener {
                    onLikeClick(message)
                }

                root.setOnClickListener {
                    root.animate()
                        .scaleX(0.98f)
                        .scaleY(0.98f)
                        .setDuration(100)
                        .withEndAction {
                            root.animate()
                                .scaleX(1.0f)
                                .scaleY(1.0f)
                                .setDuration(100)
                                .start()
                        }
                        .start()
                }
            }
        }

        private fun loadAvatar(message: Message) {
            setupAvatar(message.senderName, message.senderId)
        }

        private fun setupAvatar(senderName: String, senderId: String) {
            val drawableResource = getAvatarDrawableResource(senderName)

            if (drawableResource != null) {
                try {
                    val drawable = ContextCompat.getDrawable(binding.root.context, drawableResource)
                    binding.avatarImage.setImageDrawable(drawable)
                    binding.avatarImage.visibility = View.VISIBLE
                    binding.avatarBackground.visibility = View.GONE
                    binding.avatarInitials.visibility = View.GONE
                } catch (e: Exception) {
                    setupGradientAvatar(senderName, senderId)
                }
            } else {
                setupGradientAvatar(senderName, senderId)
            }
        }

        private fun setupGradientAvatar(senderName: String, senderId: String) {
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
            return name.split(" ")
                .mapNotNull { it.firstOrNull()?.toString() }
                .take(2)
                .joinToString("")
                .uppercase()
                .ifEmpty { "?" }
        }

        private fun updateLikeButton(message: Message) {
            binding.apply {
                likeButton.setImageResource(
                    if (message.isLikedByMe) R.drawable.ic_heart_filled
                    else R.drawable.ic_heart_outline
                )

                likeButton.imageTintList = itemView.context.getColorStateList(
                    if (message.isLikedByMe) android.R.color.holo_red_light
                    else R.color.purple_500
                )

                likesCount.text = when (message.likesCount) {
                    0 -> ""
                    1 -> "1 like"
                    else -> "${message.likesCount} likes"
                }

                if (message.isLikedByMe) {
                    likeButton.animate()
                        .scaleX(1.2f)
                        .scaleY(1.2f)
                        .setDuration(150)
                        .withEndAction {
                            likeButton.animate()
                                .scaleX(1.0f)
                                .scaleY(1.0f)
                                .setDuration(150)
                                .start()
                        }
                        .start()
                }
            }
        }

        private fun formatTimestamp(timestamp: Long): String {
            return TimeFormatter.formatChatTime(timestamp)
        }
    }

    inner class SentMessageViewHolder(
        private val binding: ItemMessageSentBinding
    ) : MessageViewHolder(binding.root) {

        override fun bind(message: Message) {
            binding.apply {
                messageText.text = message.text

                timestamp.text = formatTimestamp(message.timestamp)

                setupAvatar(message.senderName, message.senderId)

                updateLikeButton(message)

                readIndicator.visibility = if (message.isRead) View.VISIBLE else View.GONE

                likeButton.setOnClickListener {
                    onLikeClick(message)
                }
            }
        }

        private fun setupAvatar(senderName: String, senderId: String) {
            val drawableResource = getAvatarDrawableResource(senderName)

            if (drawableResource != null) {
                try {
                    val drawable = ContextCompat.getDrawable(binding.root.context, drawableResource)
                    binding.avatarImage.setImageDrawable(drawable)
                    binding.avatarImage.visibility = View.VISIBLE
                    binding.avatarBackground.visibility = View.GONE
                    binding.avatarInitials.visibility = View.GONE
                } catch (e: Exception) {
                    setupGradientAvatar(senderName, senderId)
                }
            } else {
                setupGradientAvatar(senderName, senderId)
            }
        }

        private fun setupGradientAvatar(senderName: String, senderId: String) {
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
            return name.split(" ")
                .mapNotNull { it.firstOrNull()?.toString() }
                .take(2)
                .joinToString("")
                .uppercase()
                .ifEmpty { "?" }
        }

        private fun updateLikeButton(message: Message) {
            binding.apply {
                likeButton.setImageResource(
                    if (message.isLikedByMe) R.drawable.ic_heart_filled
                    else R.drawable.ic_heart_outline
                )

                likeButton.imageTintList = itemView.context.getColorStateList(
                    if (message.isLikedByMe) android.R.color.holo_red_light
                    else R.color.purple_500
                )

                likesCount.text = when (message.likesCount) {
                    0 -> ""
                    1 -> "1 like"
                    else -> "${message.likesCount} likes"
                }

                // Add animation on like
                if (message.isLikedByMe) {
                    likeButton.animate()
                        .scaleX(1.2f)
                        .scaleY(1.2f)
                        .setDuration(150)
                        .withEndAction {
                            likeButton.animate()
                                .scaleX(1.0f)
                                .scaleY(1.0f)
                                .setDuration(150)
                                .start()
                        }
                        .start()
                }
            }
        }

        private fun formatTimestamp(timestamp: Long): String {
            return TimeFormatter.formatChatTime(timestamp)
        }
    }

    class MessageDiffCallback : DiffUtil.ItemCallback<Message>() {
        override fun areItemsTheSame(oldItem: Message, newItem: Message): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Message, newItem: Message): Boolean {
            return oldItem == newItem
        }
    }
}