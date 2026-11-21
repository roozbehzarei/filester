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

import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

/**
 * Sealed interface representing all navigation routes in the application.
 */
@Serializable
sealed interface Route : NavKey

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
 * @see FilesterNavHost for usage in navigation graph
 */
@Serializable
data class HostConfigurationRoute(
    val hostId: String,
) : Route

/**
 * Serializable route object representing the about screen destination.
 * Used for type-safe navigation.
 *
 * @see FilesterNavHost for usage in navigation graph
 */
@Serializable
data object AboutRoute : Route
