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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

class Navigator(
    val backStack: NavBackStack<NavKey>,
) {
    fun navigate(route: Route) {
        if (backStack.lastOrNull() == route) return
        backStack.add(route)
    }

    fun goBack() {
        if (backStack.size > 1) {
            backStack.removeLastOrNull()
        }
    }

    fun replaceAll(route: Route) {
        if (backStack.size == 1 && backStack.lastOrNull() == route) return
        backStack.add(route)
        while (backStack.size > 1) {
            backStack.removeAt(0)
        }
    }
}

@Composable
fun rememberNavigator(startRoute: Route = UploadsRoute): Navigator {
    val backStack = rememberNavBackStack(navSavedStateConfiguration, startRoute)
    return remember(backStack) { Navigator(backStack) }
}

@OptIn(ExperimentalSerializationApi::class)
private val navSavedStateConfiguration =
    SavedStateConfiguration {
        serializersModule =
            SerializersModule {
                polymorphic(NavKey::class) {
                    subclassesOfSealed<Route>()
                }
            }
    }
