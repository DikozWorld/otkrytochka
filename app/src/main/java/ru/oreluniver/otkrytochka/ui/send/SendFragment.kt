package ru.oreluniver.otkrytochka.ui.send

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import ru.oreluniver.otkrytochka.R
import ru.oreluniver.otkrytochka.databinding.FragmentSendBinding
import ru.oreluniver.otkrytochka.ui.common.showComingSoon

/** Отправка открытки. Открывается из редактора. */
class SendFragment : Fragment(R.layout.fragment_send) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentSendBinding.bind(view)

        // Отправка через Intent появится позже
        binding.sendButton.setOnClickListener { it.showComingSoon() }
    }
}
