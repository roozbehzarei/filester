/*
 * Copyright 2027 Roozbeh Zarei
 *
 * Licensed under the GNU General Public License, Version 3.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.gnu.org/licenses/gpl-3.0.en.html
 */

package com.roozbehzarei.filester.data.repository

import com.roozbehzarei.filester.domain.model.Host
import com.roozbehzarei.filester.domain.model.HostAuthentication
import com.roozbehzarei.filester.domain.model.HostConfiguration
import com.roozbehzarei.filester.domain.model.HostServer
import com.roozbehzarei.filester.domain.repository.HostRepository
import eu.anifantakis.lib.ksafe.KSafeEncrypted
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class HostRepositoryImpl(
    private val store: KSafeEncrypted,
) : HostRepository {
    private companion object {
        const val ACTIVE_HOST_ID_KEY = "host_provider"
        val selfHostedServers = HostServer.entries.filter { it.canSelfHost }

        fun selfHostedIdKey(server: HostServer): String = "self_hosted_${server.name.lowercase()}_id"

        fun selfHostedConfigKey(server: HostServer): String = "self_hosted_${server.name.lowercase()}_config"
    }

    override suspend fun getHosts(): List<Host> {
        val configs =
            selfHostedServers.associateWith { server ->
                store.get<HostConfiguration?>(selfHostedConfigKey(server), null)
            }
        return buildCatalog(configs)
    }

    override fun getActiveHostPreference(): Flow<Host?> {
        val configFlows =
            selfHostedServers.map { server ->
                store
                    .getFlow<HostConfiguration?>(selfHostedConfigKey(server), null)
                    .map { config -> server to config }
            }
        val configsFlow = combine(configFlows) { entries -> entries.toMap() }
        return combine(
            store.getFlow<String?>(ACTIVE_HOST_ID_KEY, null),
            configsFlow,
        ) { activeId, configs ->
            if (activeId == null) return@combine null
            buildCatalog(configs).find { it.id == activeId }
        }
    }

    override suspend fun saveActiveHostPreference(hostId: String) {
        store.put(ACTIVE_HOST_ID_KEY, hostId)
    }

    override suspend fun saveHostConfiguration(
        server: HostServer,
        configuration: HostConfiguration,
    ) {
        store.put(selfHostedConfigKey(server), configuration)
    }

    override suspend fun getById(id: String): Host? = getHosts().find { it.id == id }

    private fun buildCatalog(configs: Map<HostServer, HostConfiguration?>): List<Host> {
        val selfHosted =
            selfHostedServers.map { server ->
                val configuration =
                    configs[server]
                        ?: HostConfiguration(
                            baseUrl = "",
                            authentication = setOf(HostAuthentication.None),
                        )
                Host.SelfHosted(
                    id = selfHostedIdKey(server),
                    label = server.label,
                    server = server,
                    configuration = configuration,
                )
            }
        return Host.Hosted.entries + selfHosted
    }
}
