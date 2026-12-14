package ru.netology.nework.ui.jobs

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import ru.netology.nework.databinding.ItemJobBinding
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import ru.netology.nework.data.dto.JobDto
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class JobsAdapter : ListAdapter<JobDto, JobViewHolder>(JobDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JobViewHolder {
        val binding = ItemJobBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return JobViewHolder(binding)
    }

    override fun onBindViewHolder(holder: JobViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}

class JobViewHolder(
    private val binding: ItemJobBinding,
) : RecyclerView.ViewHolder(binding.root) {

    private val fmt = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale("ru"))

    private fun formatDate(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        return runCatching { LocalDate.parse(raw.substring(0, 10)).format(fmt) }
            .getOrElse { raw }
    }

    fun bind(job: JobDto) = with(binding) {
        company.text = job.name
        position.text = job.position
        period.text = buildString {
            append(formatDate(job.start))
            append(" — ")
            append(
                job.finish?.let { finish ->
                    formatDate(finish).ifBlank { finish }
                } ?: "до сих пор"
            )
        }
    }
}

class JobDiffCallback : DiffUtil.ItemCallback<JobDto>() {
    override fun areItemsTheSame(oldItem: JobDto, newItem: JobDto) = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: JobDto, newItem: JobDto) = oldItem == newItem
}