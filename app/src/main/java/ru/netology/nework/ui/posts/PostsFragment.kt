package ru.netology.nework.ui.posts

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import jakarta.inject.Inject
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import ru.netology.nework.R
import ru.netology.nework.data.auth.AuthStore
import ru.netology.nework.databinding.FragmentPostsBinding

@AndroidEntryPoint
class PostsFragment : Fragment() {

    private var _binding: FragmentPostsBinding? = null
    private val binding get() = _binding ?: throw IllegalStateException("Binding is null")

    private val viewModel: PostsViewModel by viewModels()

    @Inject
    lateinit var authStore: AuthStore

    private val adapter = PostsAdapter { post ->
        Toast.makeText(requireContext(), "Клик по посту ${post.id}", Toast.LENGTH_SHORT).show()
    }

    private var authenticated: Boolean = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentPostsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.list.layoutManager = LinearLayoutManager(requireContext())
        binding.list.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                authStore.auth.collect { state ->
                    val newState = state.authenticated
                    if (newState != authenticated) {
                        authenticated = newState
                    }
                }
            }
        }

        viewModel.state.onEach { state ->
            binding.progress.isVisible = state is FeedState.Loading
            binding.errorText.isVisible = state is FeedState.Error
            if (state is FeedState.Success) {
                adapter.submitList(state.data.posts)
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}