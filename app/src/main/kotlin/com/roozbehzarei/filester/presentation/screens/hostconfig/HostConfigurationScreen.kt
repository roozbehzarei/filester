/*
 * Copyright 2026 Roozbeh Zarei
 *
 * Licensed under the GNU General Public License, Version 3.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.gnu.org/licenses/gpl-3.0.en.html
 */

package com.roozbehzarei.filester.presentation.screens.hostconfig

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.roozbehzarei.filester.R
import com.roozbehzarei.filester.presentation.components.AppBar
import com.roozbehzarei.filester.presentation.theme.FilesterAppTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HostConfigurationScreen(
    hostId: String,
    onNavigateUp: () -> Unit,
    onSaveComplete: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HostConfigurationViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val latestOnSaveComplete by rememberUpdatedState(onSaveComplete)

    LaunchedEffect(hostId) {
        viewModel.loadHost(hostId)
    }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            latestOnSaveComplete()
        }
    }

    HostConfigurationContent(
        uiState = uiState,
        onBaseUrlChange = viewModel::onBaseUrlChange,
        onApiKeyChange = viewModel::onApiKeyChange,
        onUsernameChange = viewModel::onUsernameChange,
        onPasswordChange = viewModel::onPasswordChange,
        onSaveClick = viewModel::saveConfiguration,
        onNavigateUp = onNavigateUp,
        modifier = modifier,
    )
}

@Composable
private fun HostConfigurationContent(
    uiState: HostConfigurationUiState,
    onBaseUrlChange: (String) -> Unit,
    onApiKeyChange: (String) -> Unit,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isApiKeyVisible by remember { mutableStateOf(false) }
    var isPasswordVisible by remember { mutableStateOf(false) }
    val hasAuthFields = uiState.supportsApiKeyAuth || uiState.supportsBasicAuth

    val title =
        if (uiState.hostLabel.isNotBlank()) {
            stringResource(R.string.host_config_title_with_name, uiState.hostLabel)
        } else {
            stringResource(R.string.host_config_title)
        }

    Scaffold(
        modifier.fillMaxSize().padding(8.dp),
        topBar = {
            AppBar(
                title = title,
                onNavigateUp = onNavigateUp,
            )
        },
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .consumeWindowInsets(innerPadding)
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OutlinedTextField(
                value = uiState.baseUrl,
                onValueChange = onBaseUrlChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(text = stringResource(R.string.host_config_label_instance_url)) },
                placeholder = { Text(text = stringResource(R.string.host_config_placeholder_base_url)) },
                leadingIcon = { Icon(imageVector = Icons.Outlined.Link, contentDescription = null) },
                supportingText = {
                    Text(
                        text =
                            uiState.baseUrlError?.asString()
                                ?: stringResource(R.string.host_config_supporting_base_url, uiState.hostLabel),
                    )
                },
                isError = uiState.baseUrlError != null,
                singleLine = true,
                keyboardOptions =
                    KeyboardOptions(
                        keyboardType = KeyboardType.Uri,
                        imeAction = if (hasAuthFields) ImeAction.Next else ImeAction.Done,
                    ),
            )

            if (hasAuthFields) {
                Text(
                    text =
                        stringResource(
                            if (uiState.isAuthOptional) {
                                R.string.host_config_section_authentication_optional
                            } else {
                                R.string.host_config_section_authentication
                            },
                        ),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            if (uiState.supportsApiKeyAuth) {
                OutlinedTextField(
                    value = uiState.apiKey,
                    onValueChange = onApiKeyChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(text = stringResource(R.string.host_config_label_api_key)) },
                    leadingIcon = { Icon(imageVector = Icons.Outlined.Key, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { isApiKeyVisible = !isApiKeyVisible }) {
                            Icon(
                                imageVector =
                                    if (isApiKeyVisible) {
                                        Icons.Outlined.VisibilityOff
                                    } else {
                                        Icons.Outlined.Visibility
                                    },
                                contentDescription = null,
                            )
                        }
                    },
                    visualTransformation =
                        if (isApiKeyVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                    singleLine = true,
                    keyboardOptions =
                        KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = if (uiState.supportsBasicAuth) ImeAction.Next else ImeAction.Done,
                        ),
                )
            }

            if (uiState.supportsBasicAuth) {
                OutlinedTextField(
                    value = uiState.username,
                    onValueChange = onUsernameChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(text = stringResource(R.string.host_config_label_username)) },
                    leadingIcon = { Icon(imageVector = Icons.Outlined.Person, contentDescription = null) },
                    singleLine = true,
                    keyboardOptions =
                        KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next,
                        ),
                )

                OutlinedTextField(
                    value = uiState.password,
                    onValueChange = onPasswordChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(text = stringResource(R.string.host_config_label_password)) },
                    leadingIcon = { Icon(imageVector = Icons.Outlined.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                            Icon(
                                imageVector =
                                    if (isPasswordVisible) {
                                        Icons.Outlined.VisibilityOff
                                    } else {
                                        Icons.Outlined.Visibility
                                    },
                                contentDescription = null,
                            )
                        }
                    },
                    visualTransformation =
                        if (isPasswordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                    singleLine = true,
                    keyboardOptions =
                        KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done,
                        ),
                )
            }

            if (uiState.supportedVersions.isNotEmpty()) {
                HostRequirementsCard(supportedVersions = uiState.supportedVersions)
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onSaveClick,
                enabled = !uiState.isSaving,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
            ) {
                Text(text = stringResource(R.string.save))
            }
        }
    }
}

@Composable
private fun HostRequirementsCard(
    supportedVersions: Set<String>,
    modifier: Modifier = Modifier,
) {
    if (supportedVersions.isEmpty()) return
    val versionRequirementText =
        if (supportedVersions.size == 1) {
            stringResource(
                R.string.host_config_requirement_version,
                supportedVersions.first(),
            )
        } else {
            stringResource(
                R.string.host_config_requirement_version_range,
                supportedVersions.first(),
                supportedVersions.last(),
            )
        }
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = stringResource(R.string.host_config_section_requirements),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "•",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = versionRequirementText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HostConfigurationContentUrlOnlyPreview() {
    FilesterAppTheme {
        Surface {
            HostConfigurationContent(
                uiState =
                    HostConfigurationUiState(
                        hostLabel = "Uguu",
                        supportedVersions = setOf("2.0.0"),
                        baseUrl = "https://files.example.com",
                    ),
                onBaseUrlChange = {},
                onApiKeyChange = {},
                onUsernameChange = {},
                onPasswordChange = {},
                onSaveClick = {},
                onNavigateUp = {},
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HostConfigurationContentWithAuthPreview() {
    FilesterAppTheme {
        Surface {
            HostConfigurationContent(
                uiState =
                    HostConfigurationUiState(
                        hostLabel = "Custom Host",
                        supportedVersions = setOf("1.9.0", "2.0.0"),
                        baseUrl = "https://files.example.com",
                        supportsApiKeyAuth = true,
                        supportsBasicAuth = true,
                        username = "admin",
                    ),
                onBaseUrlChange = {},
                onApiKeyChange = {},
                onUsernameChange = {},
                onPasswordChange = {},
                onSaveClick = {},
                onNavigateUp = {},
            )
        }
    }
}
