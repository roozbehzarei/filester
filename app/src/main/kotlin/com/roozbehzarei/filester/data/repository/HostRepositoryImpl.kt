/*
 * Copyright 2026 Roozbeh Zarei
 *
 * Licensed under the GNU General Public License, Version 3.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.gnu.org/licenses/gpl-3.0.en.html
 */

package com.roozbehzarei.filester.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.roozbehzarei.filester.domain.model.Host
import com.roozbehzarei.filester.domain.model.HostAuthentication
import com.roozbehzarei.filester.domain.model.HostConfiguration
import com.roozbehzarei.filester.domain.model.HostServer
import com.roozbehzarei.filester.domain.repository.HostRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

class HostRepositoryImpl(
    private val dataStore: DataStore<Preferences>,
) : HostRepository {
    private companion object {
        // Use the same key name as your previous release so existing installs keep their choice
        val ACTIVE_HOST_ID_KEY = stringPreferencesKey("host_provider")
        val DEFAULT_HOST = Host.Hosted.LITTERBOX

        fun selfHostedIdKey(server: HostServer): String = "self_hosted_${server.name.lowercase()}_id"

        fun selfHostedConfigKey(server: HostServer): Preferences.Key<String> =
            stringPreferencesKey("self_hosted_${server.name.lowercase()}_config")
    }

    override suspend fun getHosts(): List<Host> {
        val preferences = dataStore.data.first()
        return buildCatalog(preferences)
    }

    override fun getActiveHostPreference(): Flow<Host> =
        dataStore.data.map { preferences ->
            val activeId = preferences[ACTIVE_HOST_ID_KEY]
            buildCatalog(preferences).find { it.id == activeId } ?: DEFAULT_HOST
        }

    override suspend fun saveActiveHostPreference(hostId: String) {
        dataStore.edit { preferences ->
            preferences[ACTIVE_HOST_ID_KEY] = hostId
        }
    }

    override suspend fun saveHostConfiguration(
        server: HostServer,
        configuration: HostConfiguration,
    ) {
        dataStore.edit { preferences ->
            preferences[selfHostedConfigKey(server)] = Json.encodeToString(configuration)
        }
    }

    override suspend fun getById(id: String): Host? = getHosts().find { it.id == id }

    private fun buildCatalog(preferences: Preferences): List<Host> {
        val selfHosted =
            HostServer.entries
                .filter { it.canSelfHost }
                .map { server ->
                    val configuration =
                        preferences[selfHostedConfigKey(server)]?.let { json ->
                            runCatching { Json.decodeFromString<HostConfiguration>(json) }.getOrNull()
                        } ?: HostConfiguration(
                            baseUrl = "",
                            authentication = setOf(HostAuthentication.None),
                        )
                    val label =
                        Host.Hosted.entries
                            .firstOrNull { it.server == server }
                            ?.label ?: server.name

                    Host.SelfHosted(
                        id = selfHostedIdKey(server),
                        label = label,
                        server = server,
                        configuration = configuration,
                    )
                }

        return Host.Hosted.entries + selfHosted
    }
}
