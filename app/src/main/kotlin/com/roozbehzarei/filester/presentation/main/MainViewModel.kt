/*
 * Copyright 2026 Roozbeh Zarei
 *
 * Licensed under the GNU General Public License, Version 3.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.gnu.org/licenses/gpl-3.0.en.html
 */

package com.roozbehzarei.filester.presentation.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.roozbehzarei.filester.domain.model.Host
import com.roozbehzarei.filester.domain.model.Theme
import com.roozbehzarei.filester.domain.repository.FileRepository
import com.roozbehzarei.filester.domain.repository.HostRepository
import com.roozbehzarei.filester.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn

class MainViewModel(
    userPreferencesRepository: UserPreferencesRepository,
    hostRepository: HostRepository,
    fileRepository: FileRepository,
) : ViewModel() {
    private val shouldShowOnboarding =
        flow {
            val activeHost = hostRepository.getActiveHostPreference().first()
            val completed = userPreferencesRepository.isOnboardingCompleted().first()
            if (activeHost != null) {
                if (!completed) {
                    userPreferencesRepository.setOnboardingCompleted(true)
                }
                emit(false)
            } else if (!completed && fileRepository.hasFiles()) {
                // Legacy install (<= 3.4.0) that used the implicit default host without persisting
                // host_provider; save Litterbox explicitly so future removals still trigger onboarding.
                hostRepository.saveActiveHostPreference(Host.Hosted.LITTERBOX.id)
                userPreferencesRepository.setOnboardingCompleted(true)
                emit(false)
            } else {
                emit(true)
            }
        }

    val uiState: StateFlow<MainUiState> =
        combine(
            userPreferencesRepository.getDynamicColorsPreference(),
            userPreferencesRepository.getThemePreference(),
            shouldShowOnboarding,
        ) { isDynamicColor, theme, showOnboarding ->
            MainUiState(
                isDynamicColor = isDynamicColor,
                theme = theme,
                shouldShowOnboarding = showOnboarding,
                isLoading = false,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue =
                MainUiState(
                    isLoading = true,
                    isDynamicColor = false,
                    theme = Theme.Default,
                    shouldShowOnboarding = false,
                ),
        )
}
