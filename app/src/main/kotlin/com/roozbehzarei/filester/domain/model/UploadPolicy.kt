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
import kotlin.time.Duration

@Serializable
data class UploadPolicy(
    val ttl: Duration? = null,
    val oneShot: Boolean = false,
    val maxDownloads: Int = 0,
)
