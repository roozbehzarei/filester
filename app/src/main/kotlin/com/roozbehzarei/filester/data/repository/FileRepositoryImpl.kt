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

import com.roozbehzarei.filester.data.local.FileDao
import com.roozbehzarei.filester.data.mapper.toFile
import com.roozbehzarei.filester.data.mapper.toFileEntity
import com.roozbehzarei.filester.data.network.litterbox.LitterboxApi
import com.roozbehzarei.filester.data.network.transfersh.TransferShApi
import com.roozbehzarei.filester.data.network.uguu.UguuApi
import com.roozbehzarei.filester.data.network.x0.X0Api
import com.roozbehzarei.filester.domain.model.File
import com.roozbehzarei.filester.domain.model.HostServer
import com.roozbehzarei.filester.domain.model.UploadRequest
import com.roozbehzarei.filester.domain.model.UploadResult
import com.roozbehzarei.filester.domain.repository.FileRepository
import com.roozbehzarei.filester.domain.repository.HostRepository
import io.ktor.http.parseUrl
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Duration.Companion.hours

class FileRepositoryImpl(
    private val fileDao: FileDao,
    private val litterBoxApi: Lazy<LitterboxApi>,
    private val uguuApi: Lazy<UguuApi>,
    private val x0Api: Lazy<X0Api>,
    private val transferShApi: Lazy<TransferShApi>,
    private val hostRepository: Lazy<HostRepository>,
) : FileRepository {
    override fun getFiles(): Flow<List<File>> = fileDao.getAll().map { entities -> entities.map { entity -> entity.toFile() } }

    override suspend fun hasFiles(): Boolean = fileDao.hasFiles()

    override fun uploadFile(req: UploadRequest): Flow<UploadResult<String>> =
        when (req.host.server) {
            HostServer.LITTERBOX -> {
                litterBoxApi.value.uploadFile(
                    req.file,
                    req.host.configuration.baseUrl,
                    req.policy.ttl ?: 72.hours,
                )
            }

            HostServer.UGUU -> {
                uguuApi.value.uploadFile(req.file, req.host.configuration.baseUrl)
            }

            HostServer.X0 -> {
                x0Api.value.uploadFile(req.file, req.host.configuration.baseUrl)
            }

            HostServer.TRANSFERSH -> {
                transferShApi.value.uploadFile(
                    file = req.file,
                    baseUrl = req.host.configuration.baseUrl,
                    authentication = req.host.configuration.authentication,
                    ttl = req.policy.ttl,
                    maxDownloads = req.policy.maxDownloads,
                )
            }
        }

    override suspend fun saveFile(file: File) {
        fileDao.insert(file.toFileEntity())
    }

    override suspend fun deleteFile(file: File) {
        if (file.hostServer == HostServer.TRANSFERSH && !file.deleteUrl.isNullOrBlank()) {
            val auth =
                hostRepository.value
                    .getHosts()
                    .find { it.server == HostServer.TRANSFERSH }
                    ?.takeIf { hasSameOrigin(it.configuration.baseUrl, file.deleteUrl) }
                    ?.configuration
                    ?.authentication
                    ?: emptySet()
            transferShApi.value.deleteFile(
                deleteUrl = file.deleteUrl,
                authentication = auth,
            )
        }
        fileDao.delete(file.toFileEntity())
    }

    override suspend fun deleteLocalFile(file: File) {
        fileDao.delete(file.toFileEntity())
    }

    private fun hasSameOrigin(
        baseUrl: String,
        targetUrl: String,
    ): Boolean {
        val base = parseUrl(baseUrl) ?: return false
        val target = parseUrl(targetUrl) ?: return false
        return base.host.isNotBlank() &&
            base.protocolOrNull == target.protocolOrNull &&
            base.host.equals(target.host, ignoreCase = true) &&
            base.port == target.port
    }
}
