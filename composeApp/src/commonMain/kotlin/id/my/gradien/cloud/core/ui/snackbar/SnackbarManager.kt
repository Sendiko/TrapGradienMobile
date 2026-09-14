package id.my.gradien.cloud.core.ui.snackbar

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

sealed interface SnackbarEvent {
    data class ShowSnackbar(
        val message: String,
        val actionLabel: String? = "Dismiss",
        val duration: SnackbarDuration = SnackbarDuration.Short
    ) : SnackbarEvent
}

enum class SnackbarDuration {
    Short, Long, Indefinite
}

object SnackbarManager {
    private val _events = MutableSharedFlow<SnackbarEvent>()
    val events = _events.asSharedFlow()

    suspend fun showSnackbar(
        message: String,
        actionLabel: String? = "Dismiss",
        duration: SnackbarDuration = SnackbarDuration.Short
    ) {
        _events.emit(SnackbarEvent.ShowSnackbar(message, actionLabel, duration))
    }
}
