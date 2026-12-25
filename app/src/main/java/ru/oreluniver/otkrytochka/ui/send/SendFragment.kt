package ru.oreluniver.otkrytochka.ui.send

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import coil.request.Disposable
import com.google.android.material.snackbar.Snackbar
import java.io.IOException
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import ru.oreluniver.otkrytochka.R
import ru.oreluniver.otkrytochka.data.model.Postcard
import ru.oreluniver.otkrytochka.databinding.FragmentSendBinding
import ru.oreluniver.otkrytochka.share.PostcardSharer
import ru.oreluniver.otkrytochka.ui.common.collectWhenStarted
import ru.oreluniver.otkrytochka.ui.common.show
import ru.oreluniver.otkrytochka.ui.common.showStickers

/** Показывает готовую открытку и отправляет её картинкой через другое приложение. */
class SendFragment : Fragment(R.layout.fragment_send) {

    private val viewModel: SendViewModel by viewModels { SendViewModel.Factory }
    private var loadingImages: List<Disposable> = emptyList()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentSendBinding.bind(view)
        loadingImages = emptyList()
        binding.sendButton.isEnabled = false

        collectWhenStarted(viewModel.state) { state ->
            if (state == null) return@collectWhenStarted
            loadingImages += binding.postcard.show(state.postcard)
            binding.postcard.showStickers(state.stickers)
            binding.sendButton.isEnabled = true
            binding.sendButton.setOnClickListener { send(binding, state.postcard) }
        }
    }

    private fun send(binding: FragmentSendBinding, postcard: Postcard) {
        val sharer = PostcardSharer(requireContext())
        binding.sendButton.isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                loadingImages.map { it.job }.joinAll() // иначе вместо фото было бы пустое место
                val image = sharer.save(sharer.render(binding.postcard.root), postcard.id)
                startActivity(sharer.createIntent(image, postcard))
            } catch (_: IOException) {
                Snackbar.make(binding.root, R.string.error_send, Snackbar.LENGTH_LONG).show()
            } finally {
                binding.sendButton.isEnabled = true
            }
        }
    }
}
