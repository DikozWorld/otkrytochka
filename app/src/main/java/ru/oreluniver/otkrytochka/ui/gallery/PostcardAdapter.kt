package ru.oreluniver.otkrytochka.ui.gallery

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import ru.oreluniver.otkrytochka.R
import ru.oreluniver.otkrytochka.data.model.Postcard
import ru.oreluniver.otkrytochka.databinding.ItemPostcardBinding
import ru.oreluniver.otkrytochka.ui.common.fullDate

/** Показывает открытки в RecyclerView. */
class PostcardAdapter(
    private val onClick: (Postcard) -> Unit,
    private val onSend: (Postcard) -> Unit,
    private val onDelete: (Postcard) -> Unit
) : ListAdapter<Postcard, PostcardAdapter.PostcardViewHolder>(PostcardDiff) {

    class PostcardViewHolder(val binding: ItemPostcardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostcardViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return PostcardViewHolder(ItemPostcardBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: PostcardViewHolder, position: Int) {
        val postcard = getItem(position)
        with(holder.binding) {
            val context = root.context
            val name = postcard.title.ifEmpty { context.getString(R.string.postcard_untitled) }
            root.setCardBackgroundColor(ContextCompat.getColor(context, postcard.background.color))
            val image = postcard.photoUri ?: postcard.backgroundImageUri
            photo.isVisible = image != null
            photo.load(image)
            title.text = name
            text.text = postcard.text
            date.text = postcard.sentAt?.let {
                context.getString(R.string.postcard_sent, it.format(fullDate))
            } ?: context.getString(R.string.postcard_created, postcard.createdAt.format(fullDate))
            sendButton.contentDescription = context.getString(R.string.send_named, name)
            sendButton.setOnClickListener { onSend(postcard) }
            deleteButton.contentDescription = context.getString(R.string.delete_named, name)
            root.setOnClickListener { onClick(postcard) }
            deleteButton.setOnClickListener { onDelete(postcard) }
        }
    }

    private object PostcardDiff : DiffUtil.ItemCallback<Postcard>() {
        override fun areItemsTheSame(oldItem: Postcard, newItem: Postcard) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Postcard, newItem: Postcard) = oldItem == newItem
    }
}
