package ru.netology.nework.ui.jobs

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import ru.netology.nework.R
import ru.netology.nework.data.dto.JobDto
import ru.netology.nework.databinding.ItemJobBinding
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class JobsAdapter(
    private val onRemoveClick: ((JobDto) -> Unit)? = null,
) : ListAdapter<JobDto, JobViewHolder>(JobDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JobViewHolder {
        val binding = ItemJobBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return JobViewHolder(binding, onRemoveClick)
    }

    override fun onBindViewHolder(holder: JobViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}

class JobViewHolder(
    private val binding: ItemJobBinding,
    private val onRemoveClick: ((JobDto) -> Unit)?,
) : RecyclerView.ViewHolder(binding.root) {

    private val fmt = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale("ru"))

    private fun formatDate(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        return runCatching { LocalDate.parse(raw.substring(0, 10)).format(fmt) }
            .getOrElse { raw }
    }

    fun bind(job: JobDto) = with(binding) {
        val context = root.context

        company.text = job.name
        position.text = job.position
        period.text = buildString {
            append(formatDate(job.start))
            append(" — ")
            append(
                job.finish?.let { finish -> formatDate(finish).ifBlank { finish } }
                    ?: context.getString(R.string.until_now)
            )
        }

        menu.isVisible = onRemoveClick != null
        menu.setOnClickListener { view ->
            onRemoveClick ?: return@setOnClickListener
            PopupMenu(view.context, view).apply {
                inflate(R.menu.menu_job_item)
                setOnMenuItemClickListener { item ->
                    when (item.itemId) {
                        R.id.remove -> { onRemoveClick(job); true }
                        else -> false
                    }
                }
            }.show()
        }
    }
}

class JobDiffCallback : DiffUtil.ItemCallback<JobDto>() {
    override fun areItemsTheSame(oldItem: JobDto, newItem: JobDto) = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: JobDto, newItem: JobDto) = oldItem == newItem
}