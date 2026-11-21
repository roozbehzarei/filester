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
sealed interface Host {
    val id: String
    val label: String
    val server: HostServer
    val configuration: HostConfiguration

    @Serializable
    enum class Hosted(
        override val id: String,
        override val label: String,
        override val server: HostServer,
        override val configuration: HostConfiguration,
        val websiteUrl: String,
    ) : Host {
        LITTERBOX(
            id = "litterbox",
            label = "Litterbox",
            server = HostServer.LITTERBOX,
            configuration =
                HostConfiguration(
                    baseUrl = "https://litterbox.catbox.moe",
                    authentication = setOf(HostAuthentication.None),
                ),
            websiteUrl = "https://litterbox.catbox.moe",
        ),
        UGUU(
            id = "uguu",
            label = "Uguu",
            server = HostServer.UGUU,
            configuration =
                HostConfiguration(
                    baseUrl = "https://uguu.se",
                    authentication = setOf(HostAuthentication.None),
                ),
            websiteUrl = "https://uguu.se",
        ),
        X0(
            id = "x0",
            label = "0x",
            server = HostServer.X0,
            configuration =
                HostConfiguration(
                    baseUrl = "https://x0.at",
                    authentication = setOf(HostAuthentication.None),
                ),
            websiteUrl = "https://x0.at",
        ),
    }

    @Serializable
    data class SelfHosted(
        override val id: String,
        override val label: String,
        override val server: HostServer,
        override val configuration: HostConfiguration,
    ) : Host
}
