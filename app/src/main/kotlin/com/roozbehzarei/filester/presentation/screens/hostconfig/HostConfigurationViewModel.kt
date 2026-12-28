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

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.roozbehzarei.filester.BuildConfig
import com.roozbehzarei.filester.R
import com.roozbehzarei.filester.domain.model.Host
import com.roozbehzarei.filester.domain.model.HostAuthentication
import com.roozbehzarei.filester.domain.model.HostConfiguration
import com.roozbehzarei.filester.domain.repository.HostRepository
import com.roozbehzarei.filester.domain.repository.UserPreferencesRepository
import com.roozbehzarei.filester.presentation.UiText
import io.ktor.http.URLProtocol
import io.ktor.http.parseUrl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HostConfigurationViewModel(
    private val hostRepository: HostRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(HostConfigurationUiState())
    val uiState: StateFlow<HostConfigurationUiState> = _uiState.asStateFlow()

    private var targetHost: Host.SelfHosted? = null

    fun loadHost(hostId: String) {
        if (targetHost?.id == hostId) return
        viewModelScope.launch {
            val host = hostRepository.getById(hostId) as? Host.SelfHosted ?: return@launch
            targetHost = host

            val supportedAuth = host.server.supportedAuth
            val existingBasic =
                host.configuration.authentication
                    .filterIsInstance<HostAuthentication.Basic>()
                    .firstOrNull()
            val existingApiKey =
                host.configuration.authentication
                    .filterIsInstance<HostAuthentication.ApiKey>()
                    .firstOrNull()

            _uiState.update {
                it.copy(
                    hostLabel = host.label,
                    supportedVersions = host.server.supportedVersions,
                    baseUrl = host.configuration.baseUrl,
                    baseUrlError = null,
                    supportsBasicAuth = HostAuthentication.Basic::class in supportedAuth,
                    supportsApiKeyAuth = HostAuthentication.ApiKey::class in supportedAuth,
                    isAuthOptional = HostAuthentication.None::class in supportedAuth,
                    username = existingBasic?.username.orEmpty(),
                    password = existingBasic?.password.orEmpty(),
                    apiKey = existingApiKey?.key.orEmpty(),
                )
            }
        }
    }

    fun onBaseUrlChange(value: String) {
        _uiState.update {
            it.copy(
                baseUrl = value,
                baseUrlError = null,
            )
        }
    }

    fun onApiKeyChange(value: String) {
        _uiState.update { it.copy(apiKey = value) }
    }

    fun onUsernameChange(value: String) {
        _uiState.update { it.copy(username = value) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value) }
    }

    fun saveConfiguration() {
        val host = targetHost ?: return
        val state = _uiState.value
        val normalizedUrl = state.baseUrl.trim().trimEnd('/')

        val urlError = validateBaseUrl(normalizedUrl)

        if (urlError != null) {
            _uiState.update { it.copy(baseUrlError = urlError) }
            return
        }

        val authentication =
            buildSet {
                if (state.supportsBasicAuth && (state.username.isNotBlank() || state.password.isNotBlank())) {
                    add(
                        HostAuthentication.Basic(
                            username = state.username.trim(),
                            password = state.password,
                        ),
                    )
                }
                if (state.supportsApiKeyAuth && state.apiKey.isNotBlank()) {
                    add(HostAuthentication.ApiKey(key = state.apiKey.trim()))
                }
                if (isEmpty()) {
                    add(HostAuthentication.None)
                }
            }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            hostRepository.saveHostConfiguration(
                server = host.server,
                configuration =
                    HostConfiguration(
                        baseUrl = normalizedUrl,
                        authentication = authentication,
                    ),
            )
            hostRepository.saveActiveHostPreference(host.id)
            userPreferencesRepository.setOnboardingCompleted(true)
            _uiState.update { it.copy(isSaving = false, isSaved = true) }
        }
    }

    private fun validateBaseUrl(
        url: String,
        allowCleartextHttp: Boolean = BuildConfig.DEBUG,
    ): UiText? {
        if (url.isBlank()) {
            return UiText.StringResource(R.string.host_config_error_url_required)
        }
        val parsed = parseUrl(url) ?: return UiText.StringResource(R.string.host_config_error_url_invalid)
        if (parsed.host.isBlank()) {
            return UiText.StringResource(R.string.host_config_error_url_invalid)
        }
        return when (parsed.protocolOrNull) {
            URLProtocol.HTTPS -> {
                null
            }

            URLProtocol.HTTP -> {
                if (allowCleartextHttp) {
                    null
                } else {
                    UiText.StringResource(R.string.host_config_error_url_https_required)
                }
            }

            else -> {
                UiText.StringResource(R.string.host_config_error_url_invalid)
            }
        }
    }
}
