package ru.netology.nework.ui.events

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import jakarta.inject.Inject
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import ru.netology.nework.R
import ru.netology.nework.data.auth.AuthStore
import ru.netology.nework.databinding.FragmentEventsBinding
import ru.netology.nework.data.dto.Event
import androidx.navigation.fragment.findNavController

@AndroidEntryPoint
class EventsFragment : Fragment() {

    private var _binding: FragmentEventsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: EventsViewModel by viewModels()
    private var lastFirstId: Long = -1L

    private val adapter = EventsAdapter(
        onEventClick = { event ->
            findNavController().navigate(
                R.id.action_eventsFragment_to_eventDetailFragment,
                bundleOf("eventId" to event.id)
            )
        },
        onLikeClick = { event ->
            if (!authenticated) {
                showSignInDialog()
            } else if (event.likedByMe) viewModel.dislikeById(event) else viewModel.likeById(event)
        },
        onEditClick = { event ->
            findNavController().navigate(
                R.id.action_eventsFragment_to_eventCreateFragment,
                bundleOf(
                    "eventId" to event.id,
                    "authorId" to event.authorId,
                    "author" to event.author,
                    "published" to event.published,
                    "content" to event.content,
                    "link" to event.link,
                    "datetime" to event.datetime,
                    "type" to event.type,
                    "attachmentUrl" to event.attachment?.url,
                    "speakerIds" to event.speakerIds.toLongArray(),
                )
            )
        },
        onRemoveClick = { event -> showRemoveDialog(event) },
    )

    private var authenticated: Boolean = false

    @Inject
    lateinit var authStore: AuthStore

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentEventsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.list.layoutManager = LinearLayoutManager(requireContext())
        binding.list.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                authStore.auth.collect { state ->
                    authenticated = state.authenticated
                    adapter.currentUserId = state.id
                }
            }
        }

        viewModel.state.onEach { state ->
            binding.progress.isVisible = state is EventsFeedState.Loading
            binding.errorText.isVisible = state is EventsFeedState.Error
            if (state is EventsFeedState.Success) {
                val newFirstId = state.data.events.firstOrNull()?.id ?: -1L
                val needScrollTop = newFirstId != lastFirstId
                lastFirstId = newFirstId

                adapter.submitList(state.data.events) {
                    if (needScrollTop) binding.list.scrollToPosition(0)
                }
            }
        }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private fun showSignInDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.sign_in_required)
            .setMessage(R.string.sign_in_required_text)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.sign_in) { _, _ ->
                findNavController().navigate(R.id.loginFragment)
            }
            .show()
    }

    private fun showRemoveDialog(event: Event) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.remove_event)
            .setMessage(R.string.remove_event_confirm)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.remove) { _, _ ->
                viewModel.removeById(event)
            }
            .show()
    }

    override fun onResume() {
        super.onResume()
        (activity as? AppCompatActivity)?.supportActionBar?.title = getString(R.string.events)
        viewModel.loadEvents()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}