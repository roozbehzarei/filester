/*
 * Copyright 2027 Roozbeh Zarei
 *
 * Licensed under the GNU General Public License, Version 3.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.gnu.org/licenses/gpl-3.0.en.html
 */

package com.roozbehzarei.filester.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * Sealed interface representing all navigation routes in the application.
 */
@Serializable
sealed interface Route : NavKey

/**
 * Serializable route object representing the first-launch welcome and host selection screen.
 *
 * @see FilesterNavHost for usage in navigation graph
 */
@Serializable
data object WelcomeRoute : Route

/**
 * Serializable route object representing the uploads screen destination.
 * Used for type-safe navigation.
 *
 * @see FilesterNavHost for usage in navigation graph
 */
@Serializable
data object UploadsRoute : Route

/**
 * Serializable route object representing the settings screen destination.
 * Used for type-safe navigation.
 *
 * @see FilesterNavHost for usage in navigation graph
 */
@Serializable
data object SettingsRoute : Route

/**
 * Serializable route representing the self-hosted host configuration screen destination.
 *
 * @property hostId Stable identifier of the self-hosted [com.roozbehzarei.filester.domain.model.Host] to configure.
 * @property isOnboarding Whether the configuration flow originated from first-launch onboarding.
 * @see FilesterNavHost for usage in navigation graph
 */
@Serializable
data class HostConfigurationRoute(
    val hostId: String,
    val isOnboarding: Boolean = false,
) : Route

/**
 * Serializable route object representing the about screen destination.
 * Used for type-safe navigation.
 *
 * @see FilesterNavHost for usage in navigation graph
 */
@Serializable
data object AboutRoute : Route
