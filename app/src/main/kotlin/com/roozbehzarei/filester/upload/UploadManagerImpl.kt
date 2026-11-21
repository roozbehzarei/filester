/*
 * Copyright 2026 Roozbeh Zarei
 *
 * Licensed under the GNU General Public License, Version 3.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.gnu.org/licenses/gpl-3.0.en.html
 */

package com.roozbehzarei.filester.upload

import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.roozbehzarei.filester.data.mapper.toWorkData
import com.roozbehzarei.filester.domain.model.UploadRequest
import com.roozbehzarei.filester.upload.UploadWorker.Companion.KEY_WORK_NAME
import com.roozbehzarei.filester.upload.UploadWorker.Companion.KEY_WORK_PROGRESS
import io.github.vinceglb.filekit.bookmarkData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UploadManagerImpl(
    private val workManager: WorkManager,
) : UploadManager {
    override val status: Flow<UploadStatus> =
        workManager.getWorkInfosForUniqueWorkFlow(KEY_WORK_NAME).map { workInfos ->
            val workInfo = workInfos.firstOrNull()
            if (workInfo != null) {
                val state =
                    when (workInfo.state) {
                        WorkInfo.State.SUCCEEDED -> UploadState.SUCCEEDED
                        WorkInfo.State.FAILED -> UploadState.FAILED
                        WorkInfo.State.CANCELLED -> UploadState.CANCELLED
                        WorkInfo.State.RUNNING -> UploadState.RUNNING
                        else -> UploadState.INACTIVE
                    }
                val progress = workInfo.progress.getInt(KEY_WORK_PROGRESS, 0)
                UploadStatus(state, progress)
            } else {
                UploadStatus(UploadState.INACTIVE, 0)
            }
        }

    override suspend fun start(req: UploadRequest) {
        runCatching { req.file.bookmarkData() }
        val workRequest = OneTimeWorkRequestBuilder<UploadWorker>().setInputData(req.toWorkData()).build()
        workManager.enqueueUniqueWork(
            KEY_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            workRequest,
        )
    }

    override fun cancel() {
        workManager.cancelUniqueWork(KEY_WORK_NAME)
    }

    override fun prune() {
        workManager.pruneWork()
    }
}
