package ru.netology.nework.ui.posts

import android.view.LayoutInflater
import android.view.ViewGroup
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
) : ListAdapter<Post, PostsAdapter.PostViewHolder>(PostDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val binding = ItemPostBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PostViewHolder(binding, onLikeClick)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class PostViewHolder(
        private val binding: ItemPostBinding,
        private val onLikeClick: (Post) -> Unit,
    ) : RecyclerView.ViewHolder(binding.root) {

        private val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
            .withZone(ZoneId.systemDefault())

        fun bind(post: Post) {
            binding.apply {
                author.text = post.author
                content.text = post.content
                likes.text = post.likes.toString()
                published.text = formatter.format(Instant.parse(post.published))

                avatar.load(post.authorAvatar) {
                    placeholder(R.drawable.ic_account)
                    error(R.drawable.ic_account)
                }

                like.setImageResource(
                    if (post.likedByMe) R.drawable.ic_liked
                    else R.drawable.ic_like
                )
                like.setOnClickListener { onLikeClick(post) }
            }
        }
    }

    class PostDiffCallback : DiffUtil.ItemCallback<Post>() {
        override fun areItemsTheSame(oldItem: Post, newItem: Post) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Post, newItem: Post) = oldItem == newItem
    }
}