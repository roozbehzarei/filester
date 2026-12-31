/*
 * Copyright 2027 Roozbeh Zarei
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
        override val server: HostServer,
        override val configuration: HostConfiguration,
        val websiteUrl: String,
    ) : Host {
        LITTERBOX(
            id = "litterbox",
            server = HostServer.LITTERBOX,
            configuration =
                HostConfiguration(
                    baseUrl = "https://litterbox.catbox.moe",
                    authentication = setOf(HostAuthentication.None),
                ),
            websiteUrl = "https://litterbox.catbox.moe",
        ),
        ;

        override val label: String
            get() = server.label
    }

    @Serializable
    data class SelfHosted(
        override val id: String,
        override val label: String,
        override val server: HostServer,
        override val configuration: HostConfiguration,
    ) : Host
}
