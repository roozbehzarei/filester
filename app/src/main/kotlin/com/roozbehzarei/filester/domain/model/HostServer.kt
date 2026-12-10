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
import kotlin.reflect.KClass
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours

@Serializable
enum class HostServer(
    val label: String,
    val supportedAuth: Set<KClass<out HostAuthentication>> = emptySet(),
    val supportedPolicies: Set<HostCapability>,
    val ttlOptions: List<Duration> = emptyList(),
    val canSelfHost: Boolean,
    val supportedVersions: Set<String> = emptySet(),
) {
    LITTERBOX(
        label = "Litterbox",
        supportedPolicies = setOf(HostCapability.TTL),
        ttlOptions = listOf(1.hours, 12.hours, 24.hours, 72.hours),
        canSelfHost = false,
    ),
    UGUU(
        label = "Uguu",
        supportedPolicies = emptySet(),
        canSelfHost = true,
        supportedVersions = setOf("1.9.0", "1.9.1-0", "1.9.2", "1.9.3", "1.9.4", "1.9.5", "1.9.6", "1.9.7", "1.9.8", "1.9.9", "2.0.0"),
    ),
    X0(
        label = "0x",
        supportedPolicies = emptySet(),
        canSelfHost = false,
    ),
    TRANSFERSH(
        label = "transfer.sh",
        supportedAuth = setOf(HostAuthentication.None::class, HostAuthentication.Basic::class),
        supportedPolicies = setOf(HostCapability.TTL, HostCapability.MAX_DOWNLOADS),
        canSelfHost = true,
        supportedVersions = setOf("1.6.0", "1.6.1", "1.7.0"),
    ),
}
