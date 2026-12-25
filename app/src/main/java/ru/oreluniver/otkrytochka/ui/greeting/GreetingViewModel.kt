package ru.oreluniver.otkrytochka.ui.greeting

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.oreluniver.otkrytochka.OtkrytochkaApp
import ru.oreluniver.otkrytochka.data.network.Greeting
import ru.oreluniver.otkrytochka.data.network.GreetingApi
import ru.oreluniver.otkrytochka.data.network.LoadState
import ru.oreluniver.otkrytochka.data.network.load

data class GreetingUiState(val categories: List<String>, val current: Greeting)

/** Загружает поздравления один раз и выбирает из них случайные. */
class GreetingViewModel(private val api: GreetingApi) : ViewModel() {

    private var greetings: List<Greeting> = emptyList()

    private val _state = MutableStateFlow<LoadState<GreetingUiState>>(LoadState.Loading)
    val state: StateFlow<LoadState<GreetingUiState>> = _state.asStateFlow()

    init {
        reload()
    }

    fun reload() {
        viewModelScope.launch {
            _state.value = LoadState.Loading
            _state.value = load {
                greetings = api.greetings()
                GreetingUiState(greetings.map { it.category }.distinct(), greetings.random())
            }
        }
    }

    /** Случайное поздравление на ту же тему, но не то, что уже на экране. */
    fun next() {
        currentState()?.let { show(it, it.current.category) }
    }

    fun selectCategory(category: String) {
        val state = currentState() ?: return
        if (state.current.category != category) show(state, category)
    }

    private fun show(state: GreetingUiState, category: String) {
        val greeting = greetings
            .filter { it.category == category && it != state.current }
            .randomOrNull() ?: return
        _state.value = LoadState.Content(state.copy(current = greeting))
    }

    private fun currentState(): GreetingUiState? = (_state.value as? LoadState.Content)?.data

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as OtkrytochkaApp
                GreetingViewModel(app.greetingApi)
            }
        }
    }
}
