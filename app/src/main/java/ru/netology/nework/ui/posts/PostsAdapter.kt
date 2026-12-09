package ru.netology.nework.ui.posts

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import ru.netology.nework.R
import ru.netology.nework.data.dto.Post
import ru.netology.nework.databinding.ItemPostBinding
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class PostsAdapter(
    private val onLikeClick: (Post) -> Unit,
    private val onEditClick: (Post) -> Unit,
    private val onRemoveClick: (Post) -> Unit,
) : ListAdapter<Post, PostsAdapter.PostViewHolder>(PostDiffCallback()) {

    var currentUserId: Long? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val binding = ItemPostBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PostViewHolder(binding, onLikeClick, onEditClick, onRemoveClick)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        holder.bind(getItem(position), currentUserId)
    }

    class PostViewHolder(
        private val binding: ItemPostBinding,
        private val onLikeClick: (Post) -> Unit,
        private val onEditClick: (Post) -> Unit,
        private val onRemoveClick: (Post) -> Unit,
    ) : RecyclerView.ViewHolder(binding.root) {

        private val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
            .withZone(ZoneId.systemDefault())

        fun bind(post: Post, currentUserId: Long?) {
            binding.apply {
                author.text = post.author
                content.text = post.content
                likes.text = post.likes.toString()
                published.text = formatter.format(Instant.parse(post.published))

                avatar.load(post.authorAvatar) {
                    placeholder(R.drawable.ic_account)
                    error(R.drawable.ic_account)
                }

                Log.d("PostAdapter", "attachment url = '${post.attachment?.url}'")

                if (post.attachment != null) {
                    attachment.isVisible = true
                    attachment.load(post.attachment.url) {
                        placeholder(R.drawable.ic_account)
                        error(R.drawable.ic_account)
                        listener(onError = { _, result ->
                            Log.e("PostAdapter", "image load failed: ${post.attachment.url}", result.throwable)
                        })
                    }
                } else {
                    attachment.isVisible = false
                }

                like.setImageResource(
                    if (post.likedByMe) R.drawable.ic_liked
                    else R.drawable.ic_like
                )
                like.setOnClickListener { onLikeClick(post) }

                menu.isVisible = post.authorId != null && post.authorId == currentUserId
                menu.setOnClickListener {
                    PopupMenu(it.context, it).apply {
                        inflate(R.menu.post_menu)
                        setOnMenuItemClickListener { item ->
                            when (item.itemId) {
                                R.id.edit -> { onEditClick(post); true }
                                R.id.remove -> { onRemoveClick(post); true }
                                else -> false
                            }
                        }
                    }.show()
                }
            }
        }
    }

    class PostDiffCallback : DiffUtil.ItemCallback<Post>() {
        override fun areItemsTheSame(oldItem: Post, newItem: Post) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Post, newItem: Post) = oldItem == newItem
    }
}