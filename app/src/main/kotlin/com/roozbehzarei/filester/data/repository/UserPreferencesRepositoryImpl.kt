/*
 * Copyright 2027 Roozbeh Zarei
 *
 * Licensed under the GNU General Public License, Version 3.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.gnu.org/licenses/gpl-3.0.en.html
 */

package com.roozbehzarei.filester.data.repository

import com.roozbehzarei.filester.domain.model.Theme
import com.roozbehzarei.filester.domain.repository.UserPreferencesRepository
import eu.anifantakis.lib.ksafe.KSafePlain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UserPreferencesRepositoryImpl(
    private val store: KSafePlain,
) : UserPreferencesRepository {
    private companion object {
        const val DYNAMIC_COLOR_KEY = "is_dynamic_colors"
        const val THEME_KEY = "theme_mode"
        const val TELEMETRY_KEY = "telemetry"
    }

    override fun getDynamicColorsPreference(): Flow<Boolean> = store.getFlow(DYNAMIC_COLOR_KEY, false)

    override fun getThemePreference(): Flow<Theme> =
        store
            .getFlow(THEME_KEY, Theme.Default.index)
            .map(Theme::fromIndexOrDefault)

    override fun getTelemetryPreference(): Flow<Boolean> = store.getFlow(TELEMETRY_KEY, false)

    override suspend fun saveDynamicColorsPreference(isDynamic: Boolean) {
        store.put(DYNAMIC_COLOR_KEY, isDynamic)
    }

    override suspend fun saveThemePreference(theme: Theme) {
        store.put(THEME_KEY, theme.index)
    }

    override suspend fun saveTelemetryPreference(isEnabled: Boolean) {
        store.put(TELEMETRY_KEY, isEnabled)
    }
}
