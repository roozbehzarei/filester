/*
 * Copyright 2027 Roozbeh Zarei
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
import io.ktor.client.plugins.timeout
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.delete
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
import io.ktor.http.HttpStatusCode
import io.ktor.http.URLBuilder
import io.ktor.http.URLProtocol
import io.ktor.http.encodedPath
import io.ktor.http.isSuccess
import io.ktor.http.parseUrl
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.io.buffered
import java.io.IOException
import kotlin.io.encoding.Base64
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days

private const val DIRECT_DOWNLOAD_SEGMENT = "get"

/**
 * Ktor client for uploading and deleting files on self-hosted `dutchcoders/transfer.sh` instances.
 */
class TransferShApi(
    private val client: HttpClient,
) {
    /**
     * Uploads [file] via multipart `POST` to [baseUrl] with optional Basic authentication,
     * retention days ([ttl]), and download limit ([maxDownloads]), emitting progress and result.
     *
     * Returned download URLs are normalized to direct `/get/` links to skip the landing page.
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

            try {
                val response: HttpResponse =
                    client.post(baseUrl.trimEnd('/')) {
                        applyBasicAuth(authentication)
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
                    val deleteUrl = extractDeleteUrl(response.headers)
                    val downloadUrl = toDirectDownloadUrl(rawUrl = body, baseUrl = baseUrl)
                    send(UploadResult.Success(downloadUrl, expiresAt, deleteUrl))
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

    /**
     * Deletes an uploaded file from a `transfer.sh` instance using its secret [deleteUrl]
     * returned in the `X-Url-Delete` upload response header.
     *
     * Treats `2xx` responses and `404`/`410` (already missing or expired) as completed removals.
     *
     * @throws IllegalArgumentException if [deleteUrl] is not a valid HTTP(S) URL.
     * @throws IOException if the server returns any other HTTP error status or the request fails.
     */
    suspend fun deleteFile(
        deleteUrl: String,
        authentication: Set<HostAuthentication> = emptySet(),
    ) {
        require(isValidHttpUrl(deleteUrl)) { "Invalid delete URL" }
        val response: HttpResponse =
            client.delete(deleteUrl) {
                timeout {
                    requestTimeoutMillis = DELETE_REQUEST_TIMEOUT_MS
                }
                applyBasicAuth(authentication)
            }
        if (
            !response.status.isSuccess() &&
            response.status != HttpStatusCode.NotFound &&
            response.status != HttpStatusCode.Gone
        ) {
            throw IOException("Failed to delete file on transfer.sh: HTTP ${response.status.value}")
        }
    }

    private fun HttpRequestBuilder.applyBasicAuth(authentication: Set<HostAuthentication>) {
        val basicAuth = authentication.filterIsInstance<HostAuthentication.Basic>().firstOrNull() ?: return
        val credentials = "${basicAuth.username}:${basicAuth.password}"
        val encoded = Base64.encode(credentials.encodeToByteArray())
        header(HttpHeaders.Authorization, "Basic $encoded")
    }

    private fun extractDeleteUrl(headers: Headers): String? {
        val direct = headers[DELETE_URL_HEADER]?.trim()
        if (direct != null && isValidHttpUrl(direct)) {
            return direct
        }
        return headers
            .entries()
            .asSequence()
            .filter { (name, _) -> name.startsWith(DELETE_URL_HEADER_PREFIX, ignoreCase = true) }
            .flatMap { (_, values) -> values.asSequence() }
            .map { it.trim() }
            .firstOrNull { isValidHttpUrl(it) }
    }

    private fun isValidHttpUrl(url: String): Boolean {
        val parsed = parseUrl(url) ?: return false
        return when (parsed.protocolOrNull) {
            URLProtocol.HTTP, URLProtocol.HTTPS -> parsed.host.isNotBlank()
            else -> false
        }
    }

    private companion object {
        const val DELETE_URL_HEADER = "X-Url-Delete"
        const val DELETE_URL_HEADER_PREFIX = "X-Url-Delete-"
        const val DELETE_REQUEST_TIMEOUT_MS = 30_000L
    }
}

private fun toDirectDownloadUrl(
    rawUrl: String,
    baseUrl: String,
): String {
    val parsedUrl = parseUrl(rawUrl) ?: return rawUrl
    val baseSegments = parseUrl(baseUrl)?.encodedPath?.splitPathSegments().orEmpty()
    val urlSegments = parsedUrl.encodedPath.splitPathSegments()
    if (urlSegments.size < baseSegments.size + 2 || urlSegments.take(baseSegments.size) != baseSegments) {
        return rawUrl
    }

    val relativeSegments = urlSegments.drop(baseSegments.size)
    if (relativeSegments.size >= 3 && relativeSegments[0] == DIRECT_DOWNLOAD_SEGMENT) {
        return rawUrl
    }

    val trailingSlash = if (parsedUrl.encodedPath.endsWith('/')) "/" else ""
    val newEncodedPath =
        "/" + (baseSegments + DIRECT_DOWNLOAD_SEGMENT + relativeSegments).joinToString("/") + trailingSlash
    return URLBuilder(parsedUrl)
        .apply {
            encodedPath = newEncodedPath
        }.buildString()
}

private fun String.splitPathSegments(): List<String> = trim('/').split('/').filter { it.isNotEmpty() }
