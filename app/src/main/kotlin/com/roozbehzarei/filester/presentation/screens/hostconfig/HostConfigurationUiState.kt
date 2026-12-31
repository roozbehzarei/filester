/*
 * Copyright 2027 Roozbeh Zarei
 *
 * Licensed under the GNU General Public License, Version 3.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.gnu.org/licenses/gpl-3.0.en.html
 */

package com.roozbehzarei.filester.presentation.screens.hostconfig

import com.roozbehzarei.filester.presentation.UiText

data class HostConfigurationUiState(
    val hostLabel: String = "",
    val supportedVersions: Set<String> = emptySet(),
    val baseUrl: String = "",
    val baseUrlError: UiText? = null,
    val supportsBasicAuth: Boolean = false,
    val supportsApiKeyAuth: Boolean = false,
    val isAuthOptional: Boolean = false,
    val username: String = "",
    val password: String = "",
    val apiKey: String = "",
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
)
