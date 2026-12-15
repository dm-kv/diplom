package ru.netology.nework.ui.events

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
import ru.netology.nework.databinding.FragmentEventDetailBinding
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@AndroidEntryPoint
class EventDetailFragment : Fragment() {

    private var _binding: FragmentEventDetailBinding? = null
    private val binding get() = _binding ?: throw IllegalStateException("Binding is null")

    private val viewModel: EventDetailViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentEventDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
            .withZone(ZoneId.systemDefault())

        viewModel.event.onEach { event ->
            if (event == null) return@onEach
            binding.progress.isVisible = false

            binding.avatar.load(event.authorAvatar) {
                placeholder(R.drawable.ic_account)
                error(R.drawable.ic_account)
            }
            binding.author.text = event.author
            binding.published.text = formatter.format(Instant.parse(event.published))
            binding.content.text = event.content

            binding.eventType.text = if (event.type == "ONLINE") {
                getString(R.string.event_type_online)
            } else {
                getString(R.string.event_type_offline)
            }
            binding.eventDatetime.text = getString(
                R.string.event_datetime,
                formatter.format(Instant.parse(event.datetime))
            )

            binding.authorJob.text = event.authorJob?.takeIf { it.isNotBlank() }
                ?: getString(R.string.searching_job)

            event.link?.takeIf { it.isNotBlank() }?.let {
                binding.link.isVisible = true
                binding.link.text = it
            }

            event.attachment?.url?.let {
                binding.attachment.isVisible = true
                binding.attachment.load(it) {
                    placeholder(R.drawable.ic_account)
                    error(R.drawable.ic_account)
                }
            }
        }.launchIn(viewLifecycleOwner.lifecycleScope)

        viewModel.speakerNames.onEach { names ->
            if (names.isNotEmpty()) {
                binding.speakersTitle.isVisible = true
                binding.speakers.isVisible = true
                binding.speakers.text = names.joinToString(", ")
            }
        }.launchIn(viewLifecycleOwner.lifecycleScope)

        viewModel.event.onEach { event ->
            if (event == null) return@onEach
            if (event.participants > 0) {
                binding.participantsTitle.isVisible = true
                binding.participants.isVisible = true
                binding.participants.text =
                    getString(R.string.participants_count, event.participants)
            }
            event.coords?.let {
                binding.coords.isVisible = true
                binding.coords.text = getString(R.string.location, it.lat, it.long)
            }
        }.launchIn(viewLifecycleOwner.lifecycleScope)

        viewModel.error.onEach { hasError ->
            binding.errorText.isVisible = hasError
            if (hasError) binding.progress.isVisible = false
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