package id.my.gradien.cloud.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.my.gradien.cloud.core.session.SessionManager
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ProfileState(
    val name: String = "",
    val email: String = "",
    val nodeCount: Int = 0,
    val clusterCount: Int = 0,
    val isLoggedOut: Boolean = false
)

class ProfileViewModel(
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileState())
    val state = _state.asStateFlow()

    init {
        loadProfile()
    }

    private fun loadProfile() {
        combine(
            sessionManager.name,
            sessionManager.email,
            sessionManager.nodeIds,
            sessionManager.clusterIds
        ) { name, email, nodeIds, clusterIds ->
            _state.update {
                it.copy(
                    name = name ?: "Unknown",
                    email = email ?: "No email",
                    nodeCount = nodeIds.size,
                    clusterCount = clusterIds.size
                )
            }
        }.launchIn(viewModelScope)
    }

    fun logout() {
        viewModelScope.launch {
            sessionManager.clearSession()
            _state.update { it.copy(isLoggedOut = true) }
        }
    }
}
