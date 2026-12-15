package ru.netology.nework.ui.posts

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import coil.load
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import ru.netology.nework.R
import ru.netology.nework.databinding.FragmentPostDetailBinding
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@AndroidEntryPoint
class PostDetailFragment : Fragment() {

    private var _binding: FragmentPostDetailBinding? = null
    private val binding get() = _binding ?: throw IllegalStateException("Binding is null")

    private val viewModel: PostDetailViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentPostDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
            .withZone(ZoneId.systemDefault())

        viewModel.post.onEach { post ->
            if (post == null) return@onEach

            binding.avatar.load(post.authorAvatar) {
                placeholder(R.drawable.ic_account)
                error(R.drawable.ic_account)
            }
            binding.author.text = post.author
            binding.published.text = formatter.format(Instant.parse(post.published))
            binding.content.text = post.content

            binding.authorJob.text = post.authorJob?.takeIf { it.isNotBlank() }
                ?: getString(R.string.searching_job)

            val mentionedNames = post.mentionIds
                .mapNotNull { id -> post.users[id.toString()]?.name }
            if (mentionedNames.isNotEmpty()) {
                binding.mentionsTitle.isVisible = true
                binding.mentions.isVisible = true
                binding.mentions.text = mentionedNames.joinToString(", ")
            }

            post.coords?.let {
                binding.coords.isVisible = true
                binding.coords.text = getString(R.string.location, it.lat, it.long)
            }
        }.launchIn(viewLifecycleOwner.lifecycleScope)

        viewModel.error.onEach { hasError ->
            binding.errorText.isVisible = hasError
            binding.progress.isVisible = false
        }.launchIn(viewLifecycleOwner.lifecycleScope)

        viewModel.loading.onEach { loading ->
            binding.progress.isVisible = loading
        }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}