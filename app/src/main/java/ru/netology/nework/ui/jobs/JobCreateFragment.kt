package ru.netology.nework.ui.jobs

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.MenuProvider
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
import java.time.LocalDate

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
            val initial = startDate?.let {
                runCatching { LocalDate.parse(it.substring(0, 10)) }.getOrDefault(LocalDate.now())
            } ?: LocalDate.now()
            DatePickerDialog(
                requireContext(),
                { _, y, m, d ->
                    startDate = LocalDate.of(y, m + 1, d).toString()
                    binding.startDate.text = startDate
                },
                initial.year, initial.monthValue - 1, initial.dayOfMonth,
            ).show()
        }

        binding.pickFinish.setOnClickListener {
            val initial = finishDate?.let {
                runCatching { LocalDate.parse(it.substring(0, 10)) }.getOrDefault(LocalDate.now())
            } ?: LocalDate.now()
            DatePickerDialog(
                requireContext(),
                { _, y, m, d ->
                    finishDate = LocalDate.of(y, m + 1, d).toString()
                    binding.finishDate.text = finishDate
                },
                initial.year, initial.monthValue - 1, initial.dayOfMonth,
            ).show()
        }

        binding.clearFinish.setOnClickListener {
            finishDate = null
            binding.finishDate.text = getString(R.string.until_now)
        }

        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.menu_save, menu)
            }

            override fun onMenuItemSelected(item: MenuItem): Boolean =
                when (item.itemId) {
                    R.id.save -> {
                        viewModel.save(
                            name = binding.company.text?.toString()?.trim().orEmpty(),
                            position = binding.position.text?.toString()?.trim().orEmpty(),
                            link = binding.link.text?.toString()?.trim().orEmpty(),
                            start = startDate,
                            finish = finishDate,
                        )
                        true
                    }
                    else -> false
                }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)

        viewModel.saved.onEach {
            findNavController().navigateUp()
        }.launchIn(viewLifecycleOwner.lifecycleScope)

        if (isEditing) {
            val jobId = requireArguments().getLong("jobId")
            viewModel.loadJob(jobId)
            viewLifecycleOwner.lifecycleScope.launch {
                viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                    viewModel.job.collect { job ->
                        if (job != null) {
                            binding.company.setText(job.name)
                            binding.position.setText(job.position)
                            binding.link.setText(job.link.orEmpty())
                            startDate = job.start
                            finishDate = job.finish
                            binding.startDate.text = startDate.orEmpty()
                            binding.finishDate.text = finishDate ?: getString(R.string.until_now)
                        }
                    }
                }
            }
        }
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