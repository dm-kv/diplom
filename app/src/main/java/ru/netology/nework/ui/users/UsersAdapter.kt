package ru.netology.nework.ui.users

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import ru.netology.nework.R
import ru.netology.nework.data.dto.UserDto
import ru.netology.nework.databinding.ItemUserBinding

class UsersAdapter(
    private val onUserClick: (UserDto) -> Unit,
) : ListAdapter<UserDto, UserViewHolder>(UserDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val binding = ItemUserBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return UserViewHolder(binding, onUserClick)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}

class UserViewHolder(
    private val binding: ItemUserBinding,
    private val onUserClick: (UserDto) -> Unit,
) : RecyclerView.ViewHolder(binding.root) {

    private var currentUser: UserDto? = null

    init {
        binding.root.setOnClickListener {
            currentUser?.let(onUserClick)
        }
    }

    fun bind(user: UserDto) = with(binding) {
        currentUser = user
        avatar.load(user.avatar) {
            placeholder(R.drawable.ic_account)
            error(R.drawable.ic_account)
        }
        name.text = user.name
        job.text = user.job.orEmpty()
    }
}

class UserDiffCallback : DiffUtil.ItemCallback<UserDto>() {
    override fun areItemsTheSame(oldItem: UserDto, newItem: UserDto) = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: UserDto, newItem: UserDto) = oldItem == newItem
}