/*
 * Copyright 2026 Roozbeh Zarei
 *
 * Licensed under the GNU General Public License, Version 3.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.gnu.org/licenses/gpl-3.0.en.html
 */

package com.roozbehzarei.filester.presentation.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.roozbehzarei.filester.presentation.screens.about.AboutScreen
import com.roozbehzarei.filester.presentation.screens.hostconfig.HostConfigurationScreen
import com.roozbehzarei.filester.presentation.screens.settings.SettingsScreen
import com.roozbehzarei.filester.presentation.screens.uploads.UploadsScreen
import com.roozbehzarei.filester.presentation.screens.welcome.WelcomeScreen
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun FilesterNavHost(
    navigator: Navigator,
    modifier: Modifier = Modifier,
) {
    NavDisplay(
        backStack = navigator.backStack,
        modifier = modifier,
        onBack = navigator::goBack,
        entryDecorators =
            listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
        transitionSpec = {
            slideInHorizontally(initialOffsetX = { it }) + fadeIn() togetherWith
                slideOutHorizontally(targetOffsetX = { -it }) + fadeOut()
        },
        popTransitionSpec = {
            slideInHorizontally(initialOffsetX = { -it }) + fadeIn() togetherWith
                slideOutHorizontally(targetOffsetX = { it }) + fadeOut()
        },
        predictivePopTransitionSpec = { _ ->
            slideInHorizontally(initialOffsetX = { -it }) + fadeIn() togetherWith
                slideOutHorizontally(targetOffsetX = { it }) + fadeOut()
        },
        entryProvider =
            entryProvider {
                entry<WelcomeRoute> {
                    WelcomeScreen(
                        onOnboardingComplete = { navigator.replaceAll(UploadsRoute) },
                        onConfigureSelfHostedInstance = { host ->
                            navigator.navigate(
                                HostConfigurationRoute(
                                    hostId = host.id,
                                    isOnboarding = true,
                                ),
                            )
                        },
                    )
                }
                entry<UploadsRoute> {
                    UploadsScreen(
                        onNavigateToSettings = { navigator.navigate(SettingsRoute) },
                        onNavigateToAbout = { navigator.navigate(AboutRoute) },
                    )
                }
                entry<SettingsRoute> {
                    SettingsScreen(
                        onNavigateUp = navigator::goBack,
                        onConfigureHost = { host ->
                            navigator.navigate(HostConfigurationRoute(host.id))
                        },
                    )
                }
                entry<HostConfigurationRoute> { key ->
                    HostConfigurationScreen(
                        hostId = key.hostId,
                        viewModel = koinViewModel(),
                        onNavigateUp = navigator::goBack,
                        onSaveComplete = {
                            if (key.isOnboarding) {
                                navigator.replaceAll(UploadsRoute)
                            } else {
                                navigator.goBack()
                            }
                        },
                    )
                }
                entry<AboutRoute> {
                    AboutScreen(
                        onNavigateUp = navigator::goBack,
                    )
                }
            },
    )
}
