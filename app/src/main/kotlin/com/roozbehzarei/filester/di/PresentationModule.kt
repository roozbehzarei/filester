/*
 * Copyright 2026 Roozbeh Zarei
 *
 * Licensed under the GNU General Public License, Version 3.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.gnu.org/licenses/gpl-3.0.en.html
 */

package com.roozbehzarei.filester.di

import com.roozbehzarei.filester.presentation.main.MainViewModel
import com.roozbehzarei.filester.presentation.screens.hostconfig.HostConfigurationViewModel
import com.roozbehzarei.filester.presentation.screens.settings.SettingsViewModel
import com.roozbehzarei.filester.presentation.screens.uploads.UploadsViewModel
import com.roozbehzarei.filester.presentation.screens.welcome.WelcomeViewModel
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.module
import org.koin.plugin.module.dsl.viewModel

val presentationModule =
    module {
        viewModel<MainViewModel>()
        viewModel<UploadsViewModel>()
        viewModel<SettingsViewModel>()
        viewModel<HostConfigurationViewModel>()
        viewModel<WelcomeViewModel>()
    }
