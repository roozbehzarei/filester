/*
 * Copyright 2026 Roozbeh Zarei
 *
 * Licensed under the GNU General Public License, Version 3.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.gnu.org/licenses/gpl-3.0.en.html
 */

package com.roozbehzarei.filester.domain.repository

import com.roozbehzarei.filester.domain.model.Host
import com.roozbehzarei.filester.domain.model.HostConfiguration
import com.roozbehzarei.filester.domain.model.HostServer
import kotlinx.coroutines.flow.Flow

interface HostRepository {
    suspend fun getHosts(): List<Host>

    /**
     * Emits the currently selected [Host], or `null` if none is saved or the saved ID is no longer available.
     */
    fun getActiveHostPreference(): Flow<Host?>

    suspend fun saveActiveHostPreference(hostId: String)

    suspend fun saveHostConfiguration(
        server: HostServer,
        configuration: HostConfiguration,
    )

    suspend fun getById(id: String): Host?
}
