package id.my.gradien.cloud.login.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.my.gradien.cloud.core.network.utils.onError
import id.my.gradien.cloud.core.network.utils.onSuccess
import id.my.gradien.cloud.core.session.SessionManager
import id.my.gradien.cloud.core.ui.snackbar.SnackbarManager
import id.my.gradien.cloud.core.ui.utils.asUiText
import id.my.gradien.cloud.login.domain.LoginRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val repository: LoginRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _state = MutableStateFlow(LoginState())
    val state = _state.asStateFlow()

    fun onEvent(event: LoginEvent) {
        when (event) {
            is LoginEvent.OnEmailChanged -> changeEmail(event.email)
            is LoginEvent.OnPasswordChanged -> changePassword(event.password)
            is LoginEvent.OnPasswordVisibleChanged -> changePasswordVisibility(event.isVisible)
            LoginEvent.ClearState -> clearState()
            LoginEvent.OnLoginClicked -> login()
        }
    }

    private fun login() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, isError = false) }
            repository.login(
                email = state.value.email,
                password = state.value.password
            )
                .onSuccess { user ->
                    sessionManager.saveSession(
                        name = user.name,
                        email = state.value.email,
                        password = state.value.password,
                        nodeIds = user.nodeIds,
                        clusterIds = user.clusterIds,
                        username = user.username,
                        role = user.role
                    )
                    _state.update { it.copy(isLoading = false, isSuccess = true, isError = false) }
                }
                .onError { error ->
                    _state.update { it.copy(isError = true, isLoading = false, message = error.asUiText()) }
                    viewModelScope.launch {
                        SnackbarManager.showSnackbar(error.asUiText().asString())
                    }
                }
        }
    }

    private fun clearState() {
        _state.value = LoginState()
    }

    private fun changePasswordVisibility(visible: Boolean) {
        _state.update { it.copy(passwordVisible = visible) }
    }

    private fun changePassword(password: String) {
        _state.update { it.copy(password = password, isError = false) }
    }

    private fun changeEmail(email: String) {
        _state.update { it.copy(email = email, isError = false) }
    }

}