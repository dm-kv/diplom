package ru.netology.nework.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import coil.load
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import ru.netology.nework.R
import ru.netology.nework.data.auth.AuthStore
import ru.netology.nework.databinding.FragmentProfileBinding
import javax.inject.Inject
import androidx.core.view.isVisible
import androidx.navigation.fragment.findNavController

@AndroidEntryPoint
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding ?: throw IllegalStateException("Binding is null")

    private val viewModel: ProfileViewModel by viewModels()

    @Inject
    lateinit var authStore: AuthStore

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.state.onEach { state ->
            binding.progress.isVisible = state is ProfileState.Loading
            binding.errorText.isVisible = state is ProfileState.Error
            if (state is ProfileState.Error) {
                binding.errorText.text = state.message
            }
            if (state is ProfileState.Success) {
                binding.nameEdit.setText(state.user.name)
                binding.jobEdit.setText(state.user.job.orEmpty())
                state.user.avatar?.let { binding.avatar.load(it) }
            }
        }.launchIn(viewLifecycleOwner.lifecycleScope)

        viewModel.saved.onEach {
            Toast.makeText(requireContext(), R.string.saved, Toast.LENGTH_SHORT).show()
        }.launchIn(viewLifecycleOwner.lifecycleScope)

        binding.saveButton.setOnClickListener {
            viewModel.save(
                name = binding.nameEdit.text?.toString().orEmpty(),
                job = binding.jobEdit.text?.toString().orEmpty(),
            )
        }

        binding.logoutButton.setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                authStore.clear()
                findNavController().navigate(R.id.postsFragment)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}