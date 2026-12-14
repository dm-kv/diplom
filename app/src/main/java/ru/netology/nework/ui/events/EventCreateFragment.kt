package ru.netology.nework.ui.events

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import coil.load
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import ru.netology.nework.R
import ru.netology.nework.databinding.FragmentEventCreateBinding
import ru.netology.nework.utils.AndroidUtils
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

@AndroidEntryPoint
class EventCreateFragment : Fragment() {

    private var _binding: FragmentEventCreateBinding? = null
    private val binding get() = _binding ?: throw IllegalStateException("Binding is null")

    private val viewModel: EventCreateViewModel by viewModels()

    private val pickImage = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.attachment.value = uri
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentEventCreateBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val eventId = requireArguments().getLong("eventId", 0L)
        val authorId = requireArguments().getLong("authorId", 0L)
        val author = requireArguments().getString("author").orEmpty()
        val published = requireArguments().getString("published").orEmpty()
        val content = requireArguments().getString("content").orEmpty()
        val link = requireArguments().getString("link")
        val datetime = requireArguments().getString("datetime").orEmpty()
        val type = requireArguments().getString("type") ?: "ONLINE"
        val attachmentUrl = requireArguments().getString("attachmentUrl")
        val speakerIds = requireArguments().getLongArray("speakerIds")?.toList() ?: emptyList()

        if (eventId != 0L) {
            viewModel.loadForEdit(
                eventId = eventId,
                authorId = authorId,
                author = author,
                published = published,
                contentValue = content,
                linkValue = link,
                datetimeValue = datetime,
                typeValue = type,
                attachmentUrl = attachmentUrl,
                speakerIds = speakerIds,
            )
        }

        viewModel.content.onEach { text ->
            if (binding.content.text.toString() != text) binding.content.setText(text)
        }.launchIn(viewLifecycleOwner.lifecycleScope)

        viewModel.link.onEach { text ->
            if (binding.link.text.toString() != text) binding.link.setText(text)
        }.launchIn(viewLifecycleOwner.lifecycleScope)

        viewModel.type.onEach { value ->
            binding.typeOnline.isChecked = value == "ONLINE"
            binding.typeOffline.isChecked = value == "OFFLINE"
        }.launchIn(viewLifecycleOwner.lifecycleScope)

        binding.typeOnline.setOnCheckedChangeListener { _, checked ->
            if (checked) viewModel.type.value = "ONLINE"
        }
        binding.typeOffline.setOnCheckedChangeListener { _, checked ->
            if (checked) viewModel.type.value = "OFFLINE"
        }

        viewModel.datetime.onEach { instant ->
            binding.pickDatetime.text = if (instant != null) {
                DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
                    .withZone(ZoneId.systemDefault())
                    .format(instant)
            } else {
                getString(R.string.pick_datetime)
            }
        }.launchIn(viewLifecycleOwner.lifecycleScope)

        viewModel.selectedSpeakerIds.onEach { ids ->
            binding.pickSpeakers.text = if (ids.isEmpty()) getString(R.string.pick_speakers)
            else getString(R.string.pick_speakers) + " (${ids.size})"
        }.launchIn(viewLifecycleOwner.lifecycleScope)

        binding.pickDatetime.setOnClickListener { showDateTimePicker() }
        binding.pickSpeakers.setOnClickListener { showSpeakersDialog() }

        binding.content.doAfterTextChanged { viewModel.content.value = it?.toString().orEmpty() }
        binding.link.doAfterTextChanged { viewModel.link.value = it?.toString().orEmpty() }

        binding.pickAttachment.setOnClickListener { pickImage.launch("image/*") }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.attachment.collect { uri ->
                if (uri != null) {
                    binding.attachmentPreview.load(uri)
                    binding.attachmentPreview.isVisible = true
                }
            }
        }

        binding.save.setOnClickListener {
            AndroidUtils.hideKeyboard(view)
            viewModel.save()
        }

        observeState()
    }

    private fun showDateTimePicker() {
        val initial = viewModel.datetime.value
        val current: ZonedDateTime = initial?.atZone(ZoneId.systemDefault())
            ?: ZonedDateTime.now()
        val zone = current.zone

        DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                val date = LocalDate.of(year, month + 1, dayOfMonth)
                TimePickerDialog(
                    requireContext(),
                    { _, hour, minute ->
                        val time = LocalTime.of(hour, minute)
                        viewModel.datetime.value = ZonedDateTime.of(date, time, zone).toInstant()
                    },
                    current.hour, current.minute, true
                ).show()
            },
            current.year, current.monthValue - 1, current.dayOfMonth
        ).show()
    }

    private fun showSpeakersDialog() {
        val users = viewModel.users.value
        if (users.isEmpty()) return

        val names = users.map { it.name }.toTypedArray()
        val checked = users.map { it.id in viewModel.selectedSpeakerIds.value }.toBooleanArray()

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.pick_speakers)
            .setMultiChoiceItems(names, checked) { _, which, isChecked ->
                checked[which] = isChecked
            }
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                viewModel.setSpeakers(
                    users.filterIndexed { index, _ -> checked[index] }.map { it.id }
                )
            }
            .show()
    }

    private fun observeState() {
        viewModel.state.onEach { state ->
            binding.progress.isVisible = state is EventCreateState.Loading
            binding.errorText.isVisible = state is EventCreateState.Error
            binding.save.isVisible = state !is EventCreateState.Loading
            if (state is EventCreateState.Success) {
                viewModel.attachment.value = null
                findNavController().navigateUp()
            }
        }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

    override fun onResume() {
        super.onResume()
        (activity as? AppCompatActivity)?.supportActionBar?.title =
            if (viewModel.editingId != null) "Редактирование" else "Новое событие"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}