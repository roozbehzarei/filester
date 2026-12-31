/*
 * Copyright 2027 Roozbeh Zarei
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
import com.roozbehzarei.filester.domain.model.Theme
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
) : ViewModel() {
    private val shouldShowOnboarding =
        flow {
            emit(hostRepository.getActiveHostPreference().first() == null)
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
