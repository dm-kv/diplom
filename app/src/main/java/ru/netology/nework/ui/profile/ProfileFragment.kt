package ru.netology.nework.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.MenuProvider
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import com.google.android.material.tabs.TabLayout
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import ru.netology.nework.R
import ru.netology.nework.data.auth.AuthStore
import ru.netology.nework.databinding.FragmentProfileBinding
import ru.netology.nework.ui.jobs.JobsAdapter
import ru.netology.nework.ui.posts.PostsAdapter
import javax.inject.Inject

@AndroidEntryPoint
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding ?: throw IllegalStateException("Binding is null")

    private val viewModel: ProfileViewModel by viewModels()

    @Inject
    lateinit var authStore: AuthStore

    private val postsAdapter = PostsAdapter(
        onLikeClick = { /* у себя на стене лайк на пост: обработчик по желанию */ },
        onEditClick = { post ->
            findNavController().navigate(
                R.id.action_to_postCreateFragment,
                androidx.core.os.bundleOf(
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
        onRemoveClick = { /* удаление своих постов со стены — по желанию */ },
    )
    private val jobsAdapter = JobsAdapter(
        onRemoveClick = { job -> viewModel.removeJob(job) },
    )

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

        binding.list.layoutManager = LinearLayoutManager(requireContext())
        binding.list.adapter = postsAdapter

        binding.tabs.addTab(binding.tabs.newTab().setText(R.string.tab_wall))
        binding.tabs.addTab(binding.tabs.newTab().setText(R.string.tab_jobs))
        binding.tabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                if (tab.position == 0) {
                    binding.list.swapAdapter(postsAdapter, false)
                    binding.addJob.isVisible = false
                    viewModel.loadWall()
                } else {
                    binding.list.swapAdapter(jobsAdapter, false)
                    binding.addJob.isVisible = true
                    viewModel.loadJobs()
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })

        binding.addJob.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_jobCreateFragment)
        }

        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.menu_profile, menu)
            }

            override fun onMenuItemSelected(item: MenuItem): Boolean =
                when (item.itemId) {
                    R.id.action_logout -> {
                        viewLifecycleOwner.lifecycleScope.launch {
                            authStore.clear()
                            findNavController().navigate(R.id.postsFragment)
                        }
                        true
                    }
                    else -> false
                }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)

        viewModel.state.onEach { state ->
            binding.progress.isVisible = state is ProfileState.Loading
            binding.errorText.isVisible = state is ProfileState.Error
            if (state is ProfileState.Error) {
                binding.errorText.text = state.message
            }
            if (state is ProfileState.Success) {
                binding.name.text = state.user.name
                binding.login.text = state.user.login.orEmpty()
                state.user.avatar?.let { binding.avatar.load(it) }
            }
        }.launchIn(viewLifecycleOwner.lifecycleScope)

        viewModel.content.onEach { content ->
            binding.progress.isVisible = content is ProfileContentState.Loading
            binding.errorText.isVisible = content is ProfileContentState.Error
            when (content) {
                is ProfileContentState.Wall -> postsAdapter.submitList(content.posts)
                is ProfileContentState.Jobs -> jobsAdapter.submitList(content.jobs)
                else -> {}
            }
        }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

    override fun onResume() {
        super.onResume()
        (activity as? AppCompatActivity)?.supportActionBar?.title = getString(R.string.profile)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}