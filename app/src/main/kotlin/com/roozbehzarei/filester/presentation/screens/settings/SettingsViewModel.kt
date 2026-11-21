/*
 * Copyright 2026 Roozbeh Zarei
 *
 * Licensed under the GNU General Public License, Version 3.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.gnu.org/licenses/gpl-3.0.en.html
 */

package com.roozbehzarei.filester.presentation.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.roozbehzarei.filester.domain.model.Host
import com.roozbehzarei.filester.domain.model.Theme
import com.roozbehzarei.filester.domain.repository.HostRepository
import com.roozbehzarei.filester.domain.repository.UserPreferencesRepository
import com.roozbehzarei.filester.getMonitoringConsent
import com.roozbehzarei.filester.setMonitoringConsent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val hostRepository: HostRepository,
) : ViewModel() {
    // The monitoring SDK persists consent itself, so it is the source of truth rather than a
    // preference of our own; this only mirrors it so the switch can recompose.
    private val monitoringConsent = MutableStateFlow(getMonitoringConsent())

    val uiState: StateFlow<SettingsUiState> =
        with(userPreferencesRepository) {
            combine(
                getDynamicColorsPreference(),
                getThemePreference(),
                getTelemetryPreference(),
                monitoringConsent,
                hostRepository.getActiveHostPreference(),
            ) { isDynamicColor, themeMode, isTelemetryEnabled, isMonitoringEnabled, activeHost ->
                SettingsUiState(
                    themeMode = themeMode,
                    isDynamicColor = isDynamicColor,
                    isTelemetryEnabled = isTelemetryEnabled,
                    isMonitoringEnabled = isMonitoringEnabled,
                    activeHost = activeHost,
                    hostsList = hostRepository.getHosts(),
                )
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue =
                    SettingsUiState(
                        themeMode = Theme.Default,
                        isDynamicColor = false,
                        isTelemetryEnabled = false,
                        isMonitoringEnabled = monitoringConsent.value,
                        activeHost = Host.Hosted.LITTERBOX,
                    ),
            )
        }

    fun saveDynamicColorPref(enabled: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.saveDynamicColorsPreference(enabled)
        }
    }

    fun saveThemeModePref(theme: Theme) {
        viewModelScope.launch {
            userPreferencesRepository.saveThemePreference(theme)
        }
    }

    fun saveTelemetryPref(enabled: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.saveTelemetryPreference(enabled)
        }
    }

    fun saveMonitoringPref(enabled: Boolean) {
        // Off the main thread: recording consent flushes to storage synchronously.
        viewModelScope
            .launch(Dispatchers.IO) {
                setMonitoringConsent(enabled)
            }.invokeOnCompletion {
                monitoringConsent.value = getMonitoringConsent()
            }
    }

    fun saveHostProviderPref(host: Host) {
        viewModelScope.launch {
            hostRepository.saveActiveHostPreference(host.id)
        }
    }
}
