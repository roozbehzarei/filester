/*
 * Copyright 2026 Roozbeh Zarei
 *
 * Licensed under the GNU General Public License, Version 3.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.gnu.org/licenses/gpl-3.0.en.html
 */

package com.roozbehzarei.filester.presentation.screens.uploads

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.roozbehzarei.filester.BuildConfig
import com.roozbehzarei.filester.R
import com.roozbehzarei.filester.domain.model.File
import com.roozbehzarei.filester.domain.model.Host
import com.roozbehzarei.filester.domain.model.HostCapability
import com.roozbehzarei.filester.domain.model.UploadPolicy
import com.roozbehzarei.filester.domain.model.UploadRequest
import com.roozbehzarei.filester.domain.repository.FileRepository
import com.roozbehzarei.filester.domain.repository.HostRepository
import com.roozbehzarei.filester.presentation.UiText
import com.roozbehzarei.filester.upload.UploadManager
import com.roozbehzarei.filester.upload.UploadState
import com.roozbehzarei.filester.upload.UploadStatus
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.name
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days

class UploadsViewModel(
    private val fileRepository: FileRepository,
    private val hostRepository: HostRepository,
    private val uploadManager: UploadManager,
) : ViewModel() {
    private val _uploadsUiState = MutableStateFlow(UploadsUiState())
    val uploadsUiState: StateFlow<UploadsUiState> = _uploadsUiState.asStateFlow()

    init {
        getFiles()
        updateUploadStatus()
        observeActiveHost()
    }

    private fun observeActiveHost() {
        viewModelScope.launch {
            hostRepository.getActiveHostPreference().collect { activeHost ->
                _uploadsUiState.update {
                    it.copy(isNetworkStatusVisible = activeHost is Host.Hosted)
                }
            }
        }
    }

    private fun updateUploadStatus() {
        viewModelScope.launch {
            uploadManager.status.collect { newStatus ->
                _uploadsUiState.update {
                    it.copy(uploadStatus = newStatus)
                }
            }
        }
    }

    fun resetUploadStatus() {
        uploadManager.prune()
        _uploadsUiState.update {
            it.copy(
                uploadStatus =
                    UploadStatus(
                        state = UploadState.INACTIVE,
                        progress = 0,
                    ),
            )
        }
    }

    private fun getFiles() {
        viewModelScope.launch {
            fileRepository.getFiles().collect { filesList ->
                _uploadsUiState.update { it.copy(files = filesList) }
            }
        }
    }

    fun deleteFile(file: File) {
        if (file.id in _uploadsUiState.value.deletingFileIds) return
        viewModelScope.launch {
            _uploadsUiState.update { it.copy(deletingFileIds = it.deletingFileIds + file.id) }
            try {
                fileRepository.deleteFile(file)
                _uploadsUiState.update {
                    it.copy(message = UiText.StringResource(R.string.main_snackbar_delete_successful))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (BuildConfig.DEBUG) e.printStackTrace()
                _uploadsUiState.update { state ->
                    val updatedPending =
                        if (state.pendingLocalDeleteFiles.any { it.id == file.id }) {
                            state.pendingLocalDeleteFiles
                        } else {
                            state.pendingLocalDeleteFiles + file
                        }
                    state.copy(pendingLocalDeleteFiles = updatedPending)
                }
            } finally {
                _uploadsUiState.update { it.copy(deletingFileIds = it.deletingFileIds - file.id) }
            }
        }
    }

    fun confirmLocalOnlyDelete() {
        val file = _uploadsUiState.value.pendingLocalDeleteFiles.firstOrNull() ?: return
        if (file.id in _uploadsUiState.value.deletingFileIds) return
        viewModelScope.launch {
            _uploadsUiState.update { state ->
                state.copy(
                    pendingLocalDeleteFiles = state.pendingLocalDeleteFiles.filterNot { it.id == file.id },
                    deletingFileIds = state.deletingFileIds + file.id,
                )
            }
            try {
                fileRepository.deleteLocalFile(file)
                _uploadsUiState.update {
                    it.copy(message = UiText.StringResource(R.string.main_snackbar_delete_successful))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (BuildConfig.DEBUG) e.printStackTrace()
                _uploadsUiState.update {
                    it.copy(message = UiText.StringResource(R.string.main_snackbar_delete_failed))
                }
            } finally {
                _uploadsUiState.update { it.copy(deletingFileIds = it.deletingFileIds - file.id) }
            }
        }
    }

    fun dismissLocalOnlyDelete() {
        _uploadsUiState.update { state ->
            state.copy(pendingLocalDeleteFiles = state.pendingLocalDeleteFiles.drop(1))
        }
    }

    fun queueUpload(file: PlatformFile) {
        if (_uploadsUiState.value.uploadStatus.state == UploadState.RUNNING) return
        viewModelScope.launch {
            val activeHost = hostRepository.getActiveHostPreference().first()
            if (activeHost == null) {
                _uploadsUiState.update {
                    it.copy(message = UiText.StringResource(R.string.main_snackbar_no_host_selected))
                }
                return@launch
            }
            if (activeHost.server.supportedPolicies.isNotEmpty()) {
                val initialPolicy = UploadPolicy()
                _uploadsUiState.update {
                    it.copy(
                        pendingUpload =
                            UploadRequest(
                                file = file,
                                host = activeHost,
                                policy = initialPolicy,
                            ),
                        isPendingUploadPolicyValid = validatePendingUploadPolicy(activeHost, initialPolicy),
                    )
                }
            } else {
                startUpload(
                    file = file,
                    host = activeHost,
                    policy = UploadPolicy(),
                )
            }
        }
    }

    private suspend fun startUpload(
        file: PlatformFile,
        host: Host,
        policy: UploadPolicy,
    ) {
        _uploadsUiState.update {
            it.copy(
                uploadingFileName = file.name,
                pendingUpload = null,
                isPendingUploadPolicyValid = false,
            )
        }
        uploadManager.start(
            UploadRequest(
                file = file,
                host = host,
                policy = policy,
            ),
        )
    }

    fun changePendingUploadTtl(ttl: Duration) {
        updatePendingPolicy { it.copy(ttl = ttl) }
    }

    fun changePendingUploadCustomTtl(input: String) {
        val trimmed = input.trim()
        val parsed = trimmed.toIntOrNull()
        val ttl =
            when {
                parsed == 0 -> null
                parsed != null && parsed in 1..MAX_CUSTOM_TTL_DAYS -> parsed.days
                parsed != null && parsed > MAX_CUSTOM_TTL_DAYS -> (-2).days
                trimmed.isNotEmpty() && trimmed.all { it.isDigit() } -> (-2).days
                else -> (-1).days
            }
        updatePendingPolicy { it.copy(ttl = ttl) }
    }

    fun changePendingUploadOneShot(enabled: Boolean) {
        updatePendingPolicy { it.copy(oneShot = enabled) }
    }

    fun changePendingUploadMaxDownloads(input: String) {
        val parsed = input.trim().toIntOrNull()
        val maxDownloads = if (parsed != null && parsed >= 0) parsed else -1
        updatePendingPolicy { it.copy(maxDownloads = maxDownloads) }
    }

    fun confirmPendingUpload() {
        val state = _uploadsUiState.value
        val pending = state.pendingUpload ?: return
        if (!state.isPendingUploadPolicyValid) return
        val effectivePolicy =
            if (pending.policy.oneShot) {
                pending.policy.copy(maxDownloads = 0)
            } else {
                pending.policy
            }
        viewModelScope.launch {
            startUpload(
                file = pending.file,
                host = pending.host,
                policy = effectivePolicy,
            )
        }
    }

    fun dismissPendingUpload() {
        _uploadsUiState.update {
            it.copy(
                pendingUpload = null,
                isPendingUploadPolicyValid = false,
            )
        }
    }

    private inline fun updatePendingPolicy(transform: (UploadPolicy) -> UploadPolicy) {
        _uploadsUiState.update { state ->
            val pending = state.pendingUpload ?: return@update state
            val updatedPending = pending.copy(policy = transform(pending.policy))
            state.copy(
                pendingUpload = updatedPending,
                isPendingUploadPolicyValid = validatePendingUploadPolicy(updatedPending.host, updatedPending.policy),
            )
        }
    }

    private fun validatePendingUploadPolicy(
        host: Host,
        policy: UploadPolicy,
    ): Boolean =
        host.server.supportedPolicies.all { capability ->
            when (capability) {
                HostCapability.TTL -> {
                    if (host.server.ttlOptions.isEmpty()) {
                        policy.ttl == null || policy.ttl.isPositive()
                    } else {
                        policy.ttl in host.server.ttlOptions
                    }
                }

                HostCapability.ONESHOT -> {
                    true
                }

                HostCapability.MAX_DOWNLOADS -> {
                    policy.oneShot || policy.maxDownloads >= 0
                }
            }
        }

    fun messageShown() {
        _uploadsUiState.update { it.copy(message = null) }
    }

    fun cancelUpload() {
        uploadManager.cancel()
    }

    companion object {
        const val MAX_CUSTOM_TTL_DAYS = 100_000
    }
}
