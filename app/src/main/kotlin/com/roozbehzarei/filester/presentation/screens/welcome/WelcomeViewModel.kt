/*
 * Copyright 2026 Roozbeh Zarei
 *
 * Licensed under the GNU General Public License, Version 3.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.gnu.org/licenses/gpl-3.0.en.html
 */

package com.roozbehzarei.filester.presentation.screens.welcome

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.roozbehzarei.filester.domain.model.Host
import com.roozbehzarei.filester.domain.repository.HostRepository
import com.roozbehzarei.filester.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WelcomeViewModel(
    private val hostRepository: HostRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(WelcomeUiState())
    val uiState: StateFlow<WelcomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val hosts = hostRepository.getHosts()
            _uiState.update { it.copy(hosts = hosts) }
        }
    }

    fun selectCategory(isSelfHosted: Boolean) {
        _uiState.update { it.copy(isSelfHostedSelected = isSelfHosted) }
    }

    fun selectHostedHost(host: Host.Hosted) {
        _uiState.update { it.copy(selectedHostedHost = host) }
    }

    fun selectSelfHostedHost(host: Host.SelfHosted) {
        _uiState.update { it.copy(selectedSelfHostedHost = host) }
    }

    fun confirmHostedHost() {
        val state = _uiState.value
        val selectedHost = state.selectedHostedHost ?: return
        if (state.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            hostRepository.saveActiveHostPreference(selectedHost.id)
            userPreferencesRepository.setOnboardingCompleted(true)
            _uiState.update { it.copy(isSaving = false, isOnboardingCompleted = true) }
        }
    }
}
