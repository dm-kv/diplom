package ru.netology.nework.ui.jobs

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import ru.netology.nework.R
import ru.netology.nework.databinding.FragmentJobCreateBinding
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@AndroidEntryPoint
class JobCreateFragment : Fragment() {

    private var _binding: FragmentJobCreateBinding? = null
    private val binding get() = _binding ?: throw IllegalStateException("Binding is null")

    private val viewModel: JobCreateViewModel by viewModels()

    private var startDate: String? = null
    private var finishDate: String? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentJobCreateBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val isEditing = requireArguments().getLong("jobId", -1L) != -1L

        binding.pickStart.setOnClickListener {
            val initial = startDate?.let(::parseAsLocalDate) ?: LocalDate.now()
            DatePickerDialog(
                requireContext(),
                { _, y, m, d ->
                    startDate = toIso(y, m + 1, d)
                    binding.startDate.text = formatDate(startDate)
                },
                initial.year, initial.monthValue - 1, initial.dayOfMonth,
            ).show()
        }

        binding.pickFinish.setOnClickListener {
            val initial = finishDate?.let(::parseAsLocalDate) ?: LocalDate.now()
            DatePickerDialog(
                requireContext(),
                { _, y, m, d ->
                    finishDate = toIso(y, m + 1, d)
                    binding.finishDate.text = formatDate(finishDate)
                },
                initial.year, initial.monthValue - 1, initial.dayOfMonth,
            ).show()
        }

        binding.clearFinish.setOnClickListener {
            finishDate = null
            binding.finishDate.text = getString(R.string.until_now)
        }

        binding.saveButton.setOnClickListener {
            viewModel.save(
                name = binding.company.text?.toString()?.trim().orEmpty(),
                position = binding.position.text?.toString()?.trim().orEmpty(),
                link = binding.link.text?.toString()?.trim().orEmpty(),
                start = startDate,
                finish = finishDate,
            )
        }

        viewModel.saved.onEach {
            findNavController().navigateUp()
        }.launchIn(viewLifecycleOwner.lifecycleScope)

        if (isEditing) {
            viewModel.loadJob(requireArguments().getLong("jobId"))
            viewLifecycleOwner.lifecycleScope.launch {
                viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                    viewModel.job.collect { job ->
                        if (job != null) {
                            binding.company.setText(job.name)
                            binding.position.setText(job.position)
                            binding.link.setText(job.link.orEmpty())
                            startDate = job.start
                            finishDate = job.finish
                            binding.startDate.text = formatDate(startDate)
                            binding.finishDate.text = finishDate?.let(::formatDate)
                                ?: getString(R.string.until_now)
                        }
                    }
                }
            }
        }
    }

    private fun toIso(year: Int, month: Int, day: Int): String =
        LocalDate.of(year, month, day)
            .atStartOfDay(java.time.ZoneOffset.UTC)
            .toInstant()
            .toString()

    private fun parseAsLocalDate(raw: String): LocalDate? =
        runCatching { Instant.parse(raw).atZone(ZoneId.systemDefault()).toLocalDate() }
            .getOrNull()

    private fun formatDate(raw: String?): String {
        val instant = raw?.let { runCatching { Instant.parse(it) }.getOrNull() } ?: return ""
        return DateTimeFormatter.ofPattern("dd MMM yyyy", Locale("ru"))
            .withZone(ZoneId.systemDefault())
            .format(instant)
    }

    override fun onResume() {
        super.onResume()
        (activity as? AppCompatActivity)?.supportActionBar?.title =
            getString(if (requireArguments().getLong("jobId", -1L) == -1L) R.string.job_create else R.string.job_edit)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}