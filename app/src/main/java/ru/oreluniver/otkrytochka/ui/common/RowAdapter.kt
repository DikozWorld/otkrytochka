package ru.oreluniver.otkrytochka.ui.common

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import ru.oreluniver.otkrytochka.R
import ru.oreluniver.otkrytochka.databinding.ItemRowBinding

/** Одна строка списка: картинка, цвет под ней, заголовок и подпись. */
data class Row(
    val id: Long,
    val title: String,
    val subtitle: String,
    @param:DrawableRes val image: Int = 0,
    @param:ColorRes val color: Int = android.R.color.transparent
)

/** Адаптер RecyclerView для наклеек, шаблонов и праздников. */
class RowAdapter(
    private val onClick: (Long) -> Unit,
    /** Если null, кнопки удаления в строке нет. */
    private val onDelete: ((Long) -> Unit)? = null
) : ListAdapter<Row, RowAdapter.RowViewHolder>(RowDiff) {

    class RowViewHolder(val binding: ItemRowBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RowViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return RowViewHolder(ItemRowBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: RowViewHolder, position: Int) {
        val row = getItem(position)
        with(holder.binding) {
            image.setImageResource(row.image)
            image.setBackgroundResource(row.color)
            title.text = row.title
            subtitle.text = row.subtitle
            deleteButton.contentDescription =
                root.context.getString(R.string.delete_named, row.title)
            root.setOnClickListener { onClick(row.id) }
            deleteButton.isVisible = onDelete != null
            deleteButton.setOnClickListener { onDelete?.invoke(row.id) }
        }
    }

    /** Помогает списку перерисовывать только изменившиеся строки. */
    private object RowDiff : DiffUtil.ItemCallback<Row>() {
        override fun areItemsTheSame(oldItem: Row, newItem: Row) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Row, newItem: Row) = oldItem == newItem
    }
}
