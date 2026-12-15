package ru.netology.nework.ui.users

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
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.tabs.TabLayout
import dagger.hilt.android.AndroidEntryPoint
import jakarta.inject.Inject
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import ru.netology.nework.R
import ru.netology.nework.data.auth.AuthStore
import ru.netology.nework.databinding.FragmentUserViewBinding
import ru.netology.nework.ui.jobs.JobsAdapter
import ru.netology.nework.ui.posts.PostsAdapter

@AndroidEntryPoint
class UserViewFragment : Fragment() {

    private var _binding: FragmentUserViewBinding? = null
    private val binding get() = _binding ?: throw IllegalStateException("Binding is null")

    private val viewModel: UserViewViewModel by viewModels()

    @Inject
    lateinit var authStore: AuthStore

    private var authenticated: Boolean = false

    private val postsAdapter = PostsAdapter(
        onPostClick = { post ->
            findNavController().navigate(
                R.id.action_postsFragment_to_postDetailFragment,
                bundleOf("postId" to post.id)
            )
        },
        onLikeClick = { post ->
            if (!authenticated) {
                showSignInDialog()
            } else {
                if (post.likedByMe) viewModel.dislikeById(post) else viewModel.likeById(post)
            }
        },
        onEditClick = { post ->
            findNavController().navigate(
                R.id.action_to_postCreateFragment,
                bundleOf(
                    "postId" to post.id,
                    "authorId" to post.authorId,
                    "author" to post.author,
                    "published" to post.published,
                    "content" to post.content,
                    "link" to post.link,
                    "attachmentUrl" to post.attachment?.url,
                )
            )
        },
        onRemoveClick = { post -> viewModel.removeById(post) },
    )
    private val jobsAdapter = JobsAdapter()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentUserViewBinding.inflate(inflater, container, false)
        return binding.root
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

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val userId = requireArguments().getLong("userId")
        binding.name.text = requireArguments().getString("userName").orEmpty()
        binding.login.text = requireArguments().getString("login").orEmpty()

        binding.list.layoutManager = LinearLayoutManager(requireContext())
        binding.list.adapter = postsAdapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                authStore.auth.collect { state ->
                    authenticated = state.authenticated
                    postsAdapter.currentUserId = state.id
                }
            }
        }

        binding.tabs.addTab(binding.tabs.newTab().setText("Стена"))
        binding.tabs.addTab(binding.tabs.newTab().setText("Работы"))
        binding.tabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                if (tab.position == 0) {
                    binding.list.adapter = postsAdapter
                    viewModel.loadWall(userId)
                } else {
                    binding.list.adapter = jobsAdapter
                    viewModel.loadJobs(userId)
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })

        viewModel.state.onEach { state ->
            binding.progress.isVisible = state is UserViewState.Loading
            binding.errorText.isVisible = state is UserViewState.Error
            when (state) {
                is UserViewState.Wall -> postsAdapter.submitList(state.posts)
                is UserViewState.Jobs -> jobsAdapter.submitList(state.jobs)
                else -> {}
            }
        }.launchIn(viewLifecycleOwner.lifecycleScope)

        viewModel.loadWall(userId)

        binding.photo.load(requireArguments().getString("avatar")) {
            placeholder(R.drawable.ic_account)
            error(R.drawable.ic_account)
        }
    }

    override fun onResume() {
        super.onResume()
        (activity as? AppCompatActivity)?.supportActionBar?.title = null
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}