/*
 * Copyright 2026 Roozbeh Zarei
 *
 * Licensed under the GNU General Public License, Version 3.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.gnu.org/licenses/gpl-3.0.en.html
 */

package com.roozbehzarei.filester.domain.repository

import com.roozbehzarei.filester.domain.model.File
import com.roozbehzarei.filester.domain.model.UploadRequest
import com.roozbehzarei.filester.domain.model.UploadResult
import kotlinx.coroutines.flow.Flow

interface FileRepository {
    fun getFiles(): Flow<List<File>>

    /**
     * Returns `true` if at least one uploaded file record exists in local history.
     */
    suspend fun hasFiles(): Boolean

    fun uploadFile(req: UploadRequest): Flow<UploadResult<String>>

    suspend fun saveFile(file: File)

    /**
     * Deletes [file] from the remote host when supported, then removes it from local history.
     *
     * Any remote deletion error aborts before removing the local record.
     */
    suspend fun deleteFile(file: File)

    /**
     * Removes [file] from local history without contacting the remote host.
     */
    suspend fun deleteLocalFile(file: File)
}
