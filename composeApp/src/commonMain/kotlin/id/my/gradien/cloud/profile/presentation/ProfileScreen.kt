package id.my.gradien.cloud.profile.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.my.gradien.cloud.core.ui.theme.AppTheme
import id.my.gradien.cloud.core.ui.theme.Dimens
import id.my.gradien.cloud.profile.presentation.components.ProfileAssignedStatCard
import id.my.gradien.cloud.profile.presentation.components.ProfileIdentityCard
import id.my.gradien.cloud.profile.presentation.components.ProfileLogoutButton
import id.my.gradien.cloud.profile.presentation.components.ProfileSettingsCard
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import trapgradienmobile.composeapp.generated.resources.Res
import trapgradienmobile.composeapp.generated.resources.about_description
import trapgradienmobile.composeapp.generated.resources.about_label
import trapgradienmobile.composeapp.generated.resources.app_version_display
import trapgradienmobile.composeapp.generated.resources.assigned_clusters_label
import trapgradienmobile.composeapp.generated.resources.assigned_nodes_label
import trapgradienmobile.composeapp.generated.resources.default_user_name
import trapgradienmobile.composeapp.generated.resources.ok_button
import trapgradienmobile.composeapp.generated.resources.profile_title
import trapgradienmobile.composeapp.generated.resources.timezone_info_description
import trapgradienmobile.composeapp.generated.resources.timezone_label

@Composable
fun ProfileScreen(
    state: ProfileState,
    onLogout: () -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(state.isLoggedOut) {
        if (state.isLoggedOut) {
            onNavigateToLogin()
        }
    }

    var showTimezoneDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(
                top = statusBarTop + 12.dp,
                start = Dimens.PageMargin,
                end = Dimens.PageMargin,
                bottom = Dimens.GutterLg
            ),
        verticalArrangement = Arrangement.spacedBy(Dimens.GutterMd)
    ) {
        Text(
            text = stringResource(Res.string.profile_title),
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onBackground
        )

        ProfileIdentityCard(
            name = state.name.ifBlank { stringResource(Res.string.default_user_name) },
            username = state.username,
            email = state.email,
            role = state.role
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProfileAssignedStatCard(
                label = stringResource(Res.string.assigned_nodes_label),
                value = state.nodeCount.toString(),
                icon = Icons.Outlined.Air,
                modifier = Modifier.weight(1f)
            )
            ProfileAssignedStatCard(
                label = stringResource(Res.string.assigned_clusters_label),
                value = state.clusterCount.toString(),
                icon = Icons.Outlined.Hub,
                modifier = Modifier.weight(1f)
            )
        }

        ProfileSettingsCard(
            onTimezoneClick = { showTimezoneDialog = true },
            onAboutClick = { showAboutDialog = true }
        )

        ProfileLogoutButton(onClick = onLogout)
    }

    if (showTimezoneDialog) {
        AlertDialog(
            onDismissRequest = { showTimezoneDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            title = {
                Text(
                    text = stringResource(Res.string.timezone_label),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
            },
            text = {
                Text(
                    text = stringResource(Res.string.timezone_info_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(onClick = { showTimezoneDialog = false }) {
                    Text(stringResource(Res.string.ok_button))
                }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            title = {
                Text(
                    text = stringResource(Res.string.about_label),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(Res.string.about_description),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(Res.string.app_version_display),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text(stringResource(Res.string.ok_button))
                }
            }
        )
    }
}

@Preview
@Composable
private fun ProfileScreenPreview() {
    AppTheme(darkTheme = false) {
        ProfileScreen(
            state = ProfileState(
                name = "User",
                username = "user_gradien",
                email = "ops@cloudgradien.io",
                role = "user",
                nodeCount = 12,
                clusterCount = 3
            ),
            onLogout = {},
            onNavigateToLogin = {}
        )
    }
}
