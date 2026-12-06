package ru.netology.nework.ui.posts

import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.core.view.MenuProvider
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import ru.netology.nework.R
import ru.netology.nework.databinding.FragmentPostsBinding
import android.widget.Toast
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import ru.netology.nework.data.auth.AuthStore
import jakarta.inject.Inject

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
                        requireActivity().invalidateOptionsMenu()
                    }
                }
            }
        }

        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.menu_main, menu)
                menu.findItem(R.id.nav_registration)?.isVisible = !authenticated
                menu.findItem(R.id.nav_login)?.isVisible = !authenticated
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean =
                when (menuItem.itemId) {
                    R.id.nav_profile ->
                        if (authenticated) {
                            findNavController().navigate(R.id.profileFragment)
                            true
                        } else {
                            false
                        }
                    R.id.nav_registration -> {
                        findNavController().navigate(R.id.registrationFragment)
                        true
                    }
                    R.id.nav_login -> {
                        findNavController().navigate(R.id.loginFragment)
                        true
                    }
                    else -> false
                }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)

        viewModel.state.onEach { state ->
            binding.progress.isVisible = state is FeedState.Loading
            binding.errorText.isVisible = state is FeedState.Error
            if (state is FeedState.Success) {
                adapter.submitList(state.data.posts)
            }
        }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}