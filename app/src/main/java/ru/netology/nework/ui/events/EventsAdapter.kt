package ru.netology.nework.ui.events

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import ru.netology.nework.R
import ru.netology.nework.data.dto.Event
import ru.netology.nework.databinding.ItemEventBinding
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class EventsAdapter(
    private val onEventClick: (Event) -> Unit,
    private val onLikeClick: (Event) -> Unit,
    private val onEditClick: (Event) -> Unit,
    private val onRemoveClick: (Event) -> Unit,
) : ListAdapter<Event, EventsAdapter.EventViewHolder>(EventDiffCallback()) {

    var currentUserId: Long? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val binding = ItemEventBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return EventViewHolder(binding, onEventClick, onLikeClick, onEditClick, onRemoveClick)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        holder.bind(getItem(position), currentUserId)
    }

    class EventViewHolder(
        private val binding: ItemEventBinding,
        private val onEventClick: (Event) -> Unit,
        private val onLikeClick: (Event) -> Unit,
        private val onEditClick: (Event) -> Unit,
        private val onRemoveClick: (Event) -> Unit,
    ) : RecyclerView.ViewHolder(binding.root) {

        private val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
            .withZone(ZoneId.systemDefault())

        fun bind(event: Event, currentUserId: Long?) {
            binding.apply {
                author.text = event.author
                published.text = formatter.format(Instant.parse(event.published))
                datetime.text = formatter.format(Instant.parse(event.datetime))
                content.text = event.content
                likes.text = event.likes.toString()

                type.setText(
                    if (event.type == "ONLINE") R.string.event_online else R.string.event_offline
                )

                avatar.load(event.authorAvatar) {
                    placeholder(R.drawable.ic_account)
                    error(R.drawable.ic_account)
                }

                if (event.attachment != null) {
                    attachment.isVisible = true
                    attachment.load(event.attachment.url) {
                        placeholder(R.drawable.ic_account)
                        error(R.drawable.ic_account)
                    }
                } else {
                    attachment.isVisible = false
                }

                if (event.link.isNullOrBlank()) {
                    link.isVisible = false
                } else {
                    link.isVisible = true
                    link.text = event.link
                    link.setOnClickListener { openInBrowser(event.link!!) }
                }

                like.setImageResource(
                    if (event.likedByMe) R.drawable.ic_liked else R.drawable.ic_like
                )
                like.setOnClickListener { onLikeClick(event) }

                menu.isVisible = event.authorId == currentUserId
                menu.setOnClickListener {
                    PopupMenu(it.context, it).apply {
                        inflate(R.menu.post_menu)
                        setOnMenuItemClickListener { item ->
                            when (item.itemId) {
                                R.id.edit -> { onEditClick(event); true }
                                R.id.remove -> { onRemoveClick(event); true }
                                else -> false
                            }
                        }
                    }.show()
                }

                root.setOnClickListener { onEventClick(event) }
            }
        }

        private fun openInBrowser(url: String) {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            binding.root.context.startActivity(intent)
        }
    }

    class EventDiffCallback : DiffUtil.ItemCallback<Event>() {
        override fun areItemsTheSame(oldItem: Event, newItem: Event) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Event, newItem: Event) = oldItem == newItem
    }
}