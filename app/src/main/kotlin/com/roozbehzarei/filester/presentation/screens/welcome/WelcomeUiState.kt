/*
 * Copyright 2027 Roozbeh Zarei
 *
 * Licensed under the GNU General Public License, Version 3.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.gnu.org/licenses/gpl-3.0.en.html
 */

package com.roozbehzarei.filester.presentation.screens.welcome

import com.roozbehzarei.filester.domain.model.Host

data class WelcomeUiState(
    val hosts: List<Host> = emptyList(),
    val isSelfHostedSelected: Boolean = false,
    val selectedHostedHost: Host.Hosted? = null,
    val selectedSelfHostedHost: Host.SelfHosted? = null,
    val isSaving: Boolean = false,
    val isOnboardingCompleted: Boolean = false,
)
