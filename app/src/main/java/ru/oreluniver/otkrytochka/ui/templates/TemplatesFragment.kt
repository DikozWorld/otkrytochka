package ru.oreluniver.otkrytochka.ui.templates

import androidx.fragment.app.viewModels
import ru.oreluniver.otkrytochka.R
import ru.oreluniver.otkrytochka.data.model.Template
import ru.oreluniver.otkrytochka.ui.common.CrudListFragment
import ru.oreluniver.otkrytochka.ui.common.CrudViewModel
import ru.oreluniver.otkrytochka.ui.common.Row

/** Список шаблонов открыток. */
class TemplatesFragment : CrudListFragment<Template>(
    intro = R.string.templates_intro,
    addLabel = R.string.templates_add,
    editScreen = R.id.templateEditFragment
) {

    override val viewModel: CrudViewModel<Template> by viewModels {
        CrudViewModel.factory { it.templateDao() }
    }

    override fun toRow(item: Template) = Row(
        id = item.id,
        title = item.name,
        subtitle = item.defaultText,
        color = item.background.color
    )
}
