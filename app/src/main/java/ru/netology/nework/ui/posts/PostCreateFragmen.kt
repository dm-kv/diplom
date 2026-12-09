package ru.netology.nework.ui.posts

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
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import ru.netology.nework.databinding.FragmentPostCreateBinding
import ru.netology.nework.utils.AndroidUtils

@AndroidEntryPoint
class PostCreateFragment : Fragment() {

    private var _binding: FragmentPostCreateBinding? = null
    private val binding get() = _binding ?: throw IllegalStateException("Binding is null")

    private val viewModel: PostCreateViewModel by viewModels()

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
        _binding = FragmentPostCreateBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val postId = requireArguments().getLong("postId", 0L)
        val authorId = requireArguments().getLong("authorId", 0L)
        val author = requireArguments().getString("author").orEmpty()
        val published = requireArguments().getString("published").orEmpty()
        val content = requireArguments().getString("content").orEmpty()
        val link = requireArguments().getString("link")
        val attachmentUrl = requireArguments().getString("attachmentUrl")

        if (postId != 0L) {
            viewModel.loadForEdit(
                postId = postId,
                authorId = authorId,
                author = author,
                published = published,
                contentValue = content,
                linkValue = link,
                attachmentUrl = attachmentUrl,
            )
        }

        viewModel.content.onEach { text ->
            if (binding.content.text.toString() != text) {
                binding.content.setText(text)
            }
        }.launchIn(viewLifecycleOwner.lifecycleScope)

        viewModel.link.onEach { text ->
            if (binding.link.text.toString() != text) {
                binding.link.setText(text)
            }
        }.launchIn(viewLifecycleOwner.lifecycleScope)

        binding.content.setOnEditorActionListener { _, _, _ -> true }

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

    private fun observeState() {
        viewModel.state.onEach { state ->
            binding.progress.isVisible = state is PostCreateState.Loading
            binding.errorText.isVisible = state is PostCreateState.Error
            binding.save.isVisible = state !is PostCreateState.Loading
            if (state is PostCreateState.Success) {
                viewModel.attachment.value = null
                findNavController().navigateUp()
            }
        }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

    override fun onResume() {
        super.onResume()
        (activity as? AppCompatActivity)?.supportActionBar?.title =
            if (viewModel.editingId != null) "Редактирование" else "Новый пост"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}