/*
 * Copyright 2026 Roozbeh Zarei
 *
 * Licensed under the GNU General Public License, Version 3.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.gnu.org/licenses/gpl-3.0.en.html
 */

package com.roozbehzarei.filester.domain.model

import kotlinx.serialization.Serializable

@Serializable
sealed interface HostAuthentication {
    @Serializable
    data class Basic(
        val username: String,
        val password: String,
    ) : HostAuthentication

    @Serializable
    data class ApiKey(
        val key: String,
    ) : HostAuthentication

    @Serializable
    data object None : HostAuthentication
}
