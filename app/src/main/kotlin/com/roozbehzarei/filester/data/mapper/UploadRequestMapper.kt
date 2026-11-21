/*
 * Copyright 2026 Roozbeh Zarei
 *
 * Licensed under the GNU General Public License, Version 3.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.gnu.org/licenses/gpl-3.0.en.html
 */

package com.roozbehzarei.filester.data.mapper

import androidx.work.Data
import androidx.work.workDataOf
import com.roozbehzarei.filester.domain.model.UploadPolicy
import com.roozbehzarei.filester.domain.model.UploadRequest
import com.roozbehzarei.filester.domain.repository.HostRepository
import io.github.vinceglb.filekit.PlatformFile
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

private const val KEY_UPLOAD_REQUEST = "upload_request"

@Serializable
private data class UploadWorkPayload(
    val file: PlatformFile,
    val hostId: String,
    val policy: UploadPolicy,
)

fun UploadRequest.toWorkData(): Data {
    val payload =
        UploadWorkPayload(
            file = file,
            hostId = host.id,
            policy = policy,
        )
    return workDataOf(KEY_UPLOAD_REQUEST to Json.encodeToString(payload))
}

suspend fun Data.toUploadRequest(hostRepository: HostRepository): UploadRequest? {
    val json = getString(KEY_UPLOAD_REQUEST) ?: return null
    val payload = Json.decodeFromString<UploadWorkPayload>(json)
    val host = hostRepository.getById(payload.hostId) ?: return null
    return UploadRequest(
        file = payload.file,
        host = host,
        policy = payload.policy,
    )
}
