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

sealed interface UploadResult<out T> {
    /**
     * @param expiresAt when the uploaded file expires, as epoch milliseconds: derived from the
     * server response when reported, falling back to the client-requested TTL when the host
     * supports setting one, or `0L` otherwise.
     * @param deleteUrl optional host-provided URL used to delete the uploaded file from the
     * server, or `null` if the host does not support deletion or did not return one.
     */
    data class Success<T>(
        val data: T,
        val expiresAt: Long = 0L,
        val deleteUrl: String? = null,
    ) : UploadResult<T>

    data class Loading(
        val progress: Int,
    ) : UploadResult<Nothing>

    data class Error(
        val message: String? = null,
    ) : UploadResult<Nothing>
}
