package ru.netology.nework.ui.posts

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
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import jakarta.inject.Inject
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import ru.netology.nework.R
import ru.netology.nework.data.auth.AuthStore
import ru.netology.nework.data.dto.Post
import ru.netology.nework.databinding.FragmentPostsBinding

@AndroidEntryPoint
class PostsFragment : Fragment() {

    private var _binding: FragmentPostsBinding? = null
    private val binding get() = _binding ?: throw IllegalStateException("Binding is null")

    private val viewModel: PostsViewModel by viewModels()
    private var lastFirstId: Long = -1L

    @Inject
    lateinit var authStore: AuthStore

    private var authenticated: Boolean = false

    private val adapter = PostsAdapter(
        onPostClick = { post ->
            findNavController().navigate(
                R.id.action_postsFragment_to_postDetailFragment,
                bundleOf("postId" to post.id)
            )
        },
        onLikeClick = { post ->
            if (!authenticated) {
                showSignInDialog()
            } else if (post.likedByMe) viewModel.dislikeById(post) else viewModel.likeById(post)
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
        onRemoveClick = { post -> showRemoveDialog(post) },
    )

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
                    authenticated = state.authenticated
                    adapter.currentUserId = state.id
                }
            }
        }

        viewModel.state.onEach { state ->
            binding.progress.isVisible = state is FeedState.Loading
            binding.errorText.isVisible = state is FeedState.Error
            if (state is FeedState.Success) {
                val newFirstId = state.data.posts.firstOrNull()?.id ?: -1L
                val needScrollTop = newFirstId != lastFirstId
                lastFirstId = newFirstId

                adapter.submitList(state.data.posts) {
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

    private fun showRemoveDialog(post: Post) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.remove_post)
            .setMessage(R.string.remove_post_confirm)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.remove) { _, _ ->
                viewModel.removeById(post)
            }
            .show()
    }

    override fun onResume() {
        super.onResume()
        (activity as? AppCompatActivity)?.supportActionBar?.title = getString(R.string.posts)
        viewModel.loadPosts()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}