package id.my.gradien.cloud.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.my.gradien.cloud.clusters.domain.ClusterRepository
import id.my.gradien.cloud.core.network.utils.getOrNull
import id.my.gradien.cloud.core.session.SessionManager
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileState(
    val name: String = "",
    val username: String = "",
    val email: String = "",
    val role: String = "user",
    val nodeCount: Int = 0,
    val clusterCount: Int = 0,
    val isLoggedOut: Boolean = false
)

class ProfileViewModel(
    private val sessionManager: SessionManager,
    private val clusterRepository: ClusterRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileState())
    val state = _state.asStateFlow()

    init {
        loadProfile()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            val baseUserFlow = combine(
                sessionManager.name,
                sessionManager.username,
                sessionManager.email,
                sessionManager.password,
                sessionManager.role
            ) { name, username, email, password, role ->
                BaseUserSession(name, username, email, password, role)
            }

            combine(
                baseUserFlow,
                sessionManager.nodeIds,
                sessionManager.clusterIds
            ) { user, nodeIds, clusterIds ->
                ProfileSessionSnapshot(user, nodeIds, clusterIds)
            }.collectLatest { snapshot ->
                val rawEmail = snapshot.user.email.orEmpty()
                val rawName = snapshot.user.name?.takeIf { it.isNotBlank() } ?: "User"
                val rawUsername = snapshot.user.username?.takeIf { it.isNotBlank() }
                    ?: rawEmail.substringBefore("@").ifBlank { rawName.lowercase().replace(" ", "_") }
                val rawRole = snapshot.user.role?.takeIf { it.isNotBlank() } ?: "user"

                _state.update {
                    it.copy(
                        name = rawName,
                        username = rawUsername,
                        email = rawEmail.ifBlank { "No email" },
                        role = rawRole,
                        nodeCount = snapshot.nodeIds.size,
                        clusterCount = snapshot.clusterIds.size
                    )
                }

                val email = snapshot.user.email
                val password = snapshot.user.password
                if (!email.isNullOrBlank() && !password.isNullOrBlank() && snapshot.clusterIds.isNotEmpty()) {
                    val clusterNodeIds = resolveClusterNodes(snapshot.clusterIds, email, password)
                    val distinctNodes = (snapshot.nodeIds + clusterNodeIds).distinct()
                    _state.update { it.copy(nodeCount = distinctNodes.size) }
                }
            }
        }
    }

    private suspend fun resolveClusterNodes(
        clusterIds: List<String>,
        email: String,
        password: String
    ): List<String> = coroutineScope {
        clusterIds.map { id ->
            async {
                clusterRepository.getClusterDetails(email, password, id).getOrNull()?.nodes.orEmpty()
            }
        }.awaitAll().flatten()
    }

    fun logout() {
        viewModelScope.launch {
            sessionManager.clearSession()
            _state.update { it.copy(isLoggedOut = true) }
        }
    }

    private data class BaseUserSession(
        val name: String?,
        val username: String?,
        val email: String?,
        val password: String?,
        val role: String?
    )

    private data class ProfileSessionSnapshot(
        val user: BaseUserSession,
        val nodeIds: List<String>,
        val clusterIds: List<String>
    )
}
