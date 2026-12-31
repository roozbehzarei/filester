/*
 * Copyright 2027 Roozbeh Zarei
 *
 * Licensed under the GNU General Public License, Version 3.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.gnu.org/licenses/gpl-3.0.en.html
 */

package com.roozbehzarei.filester.presentation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import com.roozbehzarei.filester.presentation.navigation.FilesterNavHost
import com.roozbehzarei.filester.presentation.navigation.Route
import com.roozbehzarei.filester.presentation.navigation.UploadsRoute
import com.roozbehzarei.filester.presentation.navigation.rememberNavigator

/**
 * CompositionLocal providing [SnackbarHostState] to composable screens within the app hierarchy.
 */
val LocalSnackbarHostState =
    staticCompositionLocalOf<SnackbarHostState> {
        error("No SnackbarHostState provided")
    }

/**
 * Main composable function that serves as the entry point for the Filester application.
 * Sets up the navigation structure, top app bar, and floating action button (FAB).
 *
 * @param modifier Optional [Modifier] applied to the root [Scaffold].
 * @param startRoute Initial navigation destination displayed when launching the app.
 * @see Scaffold
 * @see FilesterNavHost
 */
@Composable
fun FilesterApp(
    modifier: Modifier = Modifier,
    startRoute: Route = UploadsRoute,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val navigator = rememberNavigator(startRoute = startRoute)

    CompositionLocalProvider(LocalSnackbarHostState provides snackbarHostState) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        ) { innerPadding ->
            FilesterNavHost(
                navigator = navigator,
                modifier = Modifier.consumeWindowInsets(innerPadding).padding(innerPadding),
            )
        }
    }
}
