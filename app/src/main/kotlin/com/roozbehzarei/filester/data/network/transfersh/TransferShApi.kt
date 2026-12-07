/*
 * Copyright 2026 Roozbeh Zarei
 *
 * Licensed under the GNU General Public License, Version 3.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.gnu.org/licenses/gpl-3.0.en.html
 */

package com.roozbehzarei.filester.data.network.transfersh

import com.roozbehzarei.filester.BuildConfig
import com.roozbehzarei.filester.domain.model.HostAuthentication
import com.roozbehzarei.filester.domain.model.UploadResult
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.mimeType
import io.github.vinceglb.filekit.name
import io.github.vinceglb.filekit.size
import io.github.vinceglb.filekit.source
import io.ktor.client.HttpClient
import io.ktor.client.plugins.onUpload
import io.ktor.client.request.forms.InputProvider
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.URLProtocol
import io.ktor.http.isSuccess
import io.ktor.http.parseUrl
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.io.buffered
import kotlin.io.encoding.Base64
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days

/**
 * Ktor client for uploading files to self-hosted `dutchcoders/transfer.sh` instances.
 */
class TransferShApi(
    private val client: HttpClient,
) {
    /**
     * Uploads [file] via multipart `POST` to [baseUrl] with optional Basic authentication,
     * retention days ([ttl]), and download limit ([maxDownloads]), emitting progress and result.
     */
    fun uploadFile(
        file: PlatformFile,
        baseUrl: String,
        authentication: Set<HostAuthentication>,
        ttl: Duration?,
        maxDownloads: Int,
    ): Flow<UploadResult<String>> =
        channelFlow {
            val mimeType = file.mimeType()?.toString() ?: "application/octet-stream"
            val fileSize = file.size()
            val safeFileName =
                file.name
                    .ifBlank { "file_${System.currentTimeMillis()}" }
                    .replace("\r", "")
                    .replace("\n", "")
                    .replace("\"", "\\\"")
            val ttlDays = ttl?.inWholeDays?.takeIf { it > 0L }
            val basicAuth = authentication.filterIsInstance<HostAuthentication.Basic>().firstOrNull()

            try {
                val response: HttpResponse =
                    client.post(baseUrl.trimEnd('/')) {
                        if (basicAuth != null) {
                            val credentials = "${basicAuth.username}:${basicAuth.password}"
                            val encoded = Base64.encode(credentials.encodeToByteArray())
                            header(HttpHeaders.Authorization, "Basic $encoded")
                        }
                        if (ttlDays != null) {
                            header("Max-Days", ttlDays.toString())
                        }
                        if (maxDownloads > 0) {
                            header("Max-Downloads", maxDownloads.toString())
                        }
                        setBody(
                            MultiPartFormDataContent(
                                formData {
                                    append(
                                        "file",
                                        InputProvider(fileSize) {
                                            file.source().buffered()
                                        },
                                        Headers.build {
                                            append(HttpHeaders.ContentType, mimeType)
                                            append(
                                                HttpHeaders.ContentDisposition,
                                                "filename=\"$safeFileName\"",
                                            )
                                        },
                                    )
                                },
                            ),
                        )
                        onUpload { bytesSentTotal, contentLength ->
                            if (contentLength != null && contentLength > 0) {
                                val percentage = (bytesSentTotal * 100 / contentLength).toInt()
                                trySend(UploadResult.Loading(percentage))
                            }
                        }
                    }

                val body = response.bodyAsText().trim()
                if (response.status.isSuccess() && isValidHttpUrl(body)) {
                    val expiresAt =
                        if (ttlDays != null) {
                            Clock.System.now().toEpochMilliseconds() + ttlDays.days.inWholeMilliseconds
                        } else {
                            0L
                        }
                    send(UploadResult.Success(body, expiresAt))
                } else {
                    send(UploadResult.Error(body.takeIf { it.isNotBlank() }))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (BuildConfig.DEBUG) e.printStackTrace()
                send(UploadResult.Error(e.message.toString()))
            } finally {
                close()
            }
        }.distinctUntilChanged()

    private fun isValidHttpUrl(url: String): Boolean {
        val parsed = parseUrl(url) ?: return false
        return when (parsed.protocolOrNull) {
            URLProtocol.HTTP, URLProtocol.HTTPS -> parsed.host.isNotBlank()
            else -> false
        }
    }
}
