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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.roozbehzarei.filester.R
import com.roozbehzarei.filester.domain.model.HostCapability
import com.roozbehzarei.filester.domain.model.UploadPolicy
import com.roozbehzarei.filester.presentation.theme.FilesterAppTheme
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours

/**
 * Modal bottom sheet for configuring per-upload policy options before starting an upload.
 *
 * Only rendered for hosts whose server exposes one or more [HostCapability] policies.
 *
 * @param fileName Display name of the file queued for upload.
 * @param hostLabel Display name of the target host.
 * @param supportedPolicies Upload policy capabilities supported by the host.
 * @param ttlOptions Preset expiration durations supported by the host.
 * @param policy Current draft upload policy being configured.
 * @param isUploadEnabled Whether all required upload policies are valid and upload can start.
 * @param ttlError Optional validation error message for the custom TTL days field.
 * @param maxDownloadsError Optional validation error message for the download limit field.
 * @param onTtlChange Invoked when the user picks a TTL preset.
 * @param onCustomTtlChange Invoked when the user edits the custom TTL days field.
 * @param onOneShotChange Invoked when the user toggles one-time download.
 * @param onMaxDownloadsChange Invoked when the user edits the download limit field.
 * @param onDismissRequest Invoked when the sheet is dismissed or Cancel is pressed.
 * @param onConfirmUpload Invoked when the user confirms upload with the configured policy.
 * @param modifier Optional modifier applied to the [ModalBottomSheet].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadPolicyBottomSheet(
    fileName: String,
    hostLabel: String,
    supportedPolicies: Set<HostCapability>,
    ttlOptions: List<Duration>,
    policy: UploadPolicy,
    isUploadEnabled: Boolean,
    ttlError: String?,
    maxDownloadsError: String?,
    onTtlChange: (Duration) -> Unit,
    onCustomTtlChange: (String) -> Unit,
    onOneShotChange: (Boolean) -> Unit,
    onMaxDownloadsChange: (String) -> Unit,
    onDismissRequest: () -> Unit,
    onConfirmUpload: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()
    var isDismissing by remember { mutableStateOf(false) }

    fun dismissWithAnimation(onDismissed: () -> Unit = onDismissRequest) {
        if (isDismissing) return
        isDismissing = true
        coroutineScope
            .launch { sheetState.hide() }
            .invokeOnCompletion {
                if (!sheetState.isVisible) {
                    onDismissed()
                } else {
                    isDismissing = false
                }
            }
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        modifier = modifier,
    ) {
        var customTtlText by rememberSaveable(fileName, hostLabel) {
            mutableStateOf(
                when {
                    policy.ttl == null -> "0"
                    policy.ttl.isPositive() -> policy.ttl.inWholeDays.toString()
                    else -> ""
                },
            )
        }
        var maxDownloadsText by rememberSaveable(fileName, hostLabel) {
            mutableStateOf(
                if (policy.maxDownloads >= 0) policy.maxDownloads.toString() else "",
            )
        }

        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 24.dp),
        ) {
            Text(
                text = stringResource(R.string.upload_policy_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = stringResource(R.string.upload_policy_subtitle, fileName, hostLabel),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (HostCapability.TTL in supportedPolicies) {
                    if (ttlOptions.isNotEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.upload_policy_ttl_label),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )

                            FlowRow(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .selectableGroup(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                ttlOptions.forEach { option ->
                                    val isSelected = policy.ttl == option
                                    val totalHours = option.inWholeHours
                                    val optionLabel =
                                        when {
                                            totalHours > 72L && totalHours % 24L == 0L -> {
                                                val days = (totalHours / 24L).toInt()
                                                pluralStringResource(R.plurals.upload_policy_ttl_days, days, days)
                                            }

                                            totalHours >= 1L -> {
                                                val hours = totalHours.toInt()
                                                pluralStringResource(R.plurals.upload_policy_ttl_hours, hours, hours)
                                            }

                                            else -> {
                                                val minutes = option.inWholeMinutes.coerceAtLeast(1L).toInt()
                                                pluralStringResource(R.plurals.upload_policy_ttl_minutes, minutes, minutes)
                                            }
                                        }

                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { onTtlChange(option) },
                                        label = { Text(text = optionLabel) },
                                        leadingIcon =
                                            if (isSelected) {
                                                {
                                                    Icon(
                                                        imageVector = Icons.Outlined.Check,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(FilterChipDefaults.IconSize),
                                                    )
                                                }
                                            } else {
                                                null
                                            },
                                    )
                                }
                            }
                        }
                    } else {
                        PolicyNumberField(
                            value = customTtlText,
                            onValueChange = { normalized ->
                                customTtlText = normalized
                                onCustomTtlChange(normalized)
                            },
                            label = stringResource(R.string.upload_policy_ttl_days_label),
                            placeholder = stringResource(R.string.upload_policy_ttl_days_placeholder),
                            supportingText = stringResource(R.string.upload_policy_ttl_days_supporting),
                            clearContentDescription = stringResource(R.string.upload_policy_clear_ttl),
                            imeAction =
                                if (HostCapability.MAX_DOWNLOADS in supportedPolicies) {
                                    ImeAction.Next
                                } else {
                                    ImeAction.Done
                                },
                            modifier = Modifier.fillMaxWidth(),
                            errorText = ttlError,
                        )
                    }
                }

                if (HostCapability.ONESHOT in supportedPolicies) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .toggleable(
                                        value = policy.oneShot,
                                        onValueChange = onOneShotChange,
                                        role = Role.Switch,
                                    ).defaultMinSize(minHeight = 48.dp)
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.upload_policy_oneshot_label),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = stringResource(R.string.upload_policy_oneshot_description),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = policy.oneShot,
                                onCheckedChange = null,
                            )
                        }
                    }
                }

                if (HostCapability.MAX_DOWNLOADS in supportedPolicies) {
                    PolicyNumberField(
                        value = maxDownloadsText,
                        onValueChange = { normalized ->
                            maxDownloadsText = normalized
                            onMaxDownloadsChange(normalized)
                        },
                        label = stringResource(R.string.upload_policy_max_downloads_label),
                        placeholder = stringResource(R.string.upload_policy_max_downloads_placeholder),
                        supportingText =
                            if (policy.oneShot) {
                                stringResource(R.string.upload_policy_max_downloads_disabled_oneshot)
                            } else {
                                stringResource(R.string.upload_policy_max_downloads_supporting)
                            },
                        clearContentDescription = stringResource(R.string.upload_policy_clear_max_downloads),
                        imeAction = ImeAction.Done,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !policy.oneShot,
                        errorText = if (policy.oneShot) null else maxDownloadsError,
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    modifier =
                        Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                    onClick = { dismissWithAnimation() },
                ) {
                    Text(text = stringResource(R.string.cancel))
                }

                Button(
                    modifier =
                        Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                    enabled = isUploadEnabled,
                    onClick = { dismissWithAnimation { onConfirmUpload() } },
                ) {
                    Text(text = stringResource(R.string.upload))
                }
            }
        }
    }
}

@Composable
private fun PolicyNumberField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    supportingText: String,
    clearContentDescription: String,
    imeAction: ImeAction,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    errorText: String? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { newValue ->
            onValueChange(normalizeNonNegativeDigits(newValue))
        },
        modifier = modifier,
        enabled = enabled,
        label = { Text(text = label) },
        placeholder = { Text(text = placeholder) },
        trailingIcon =
            if (value != "0" && enabled) {
                {
                    IconButton(onClick = { onValueChange("0") }) {
                        Icon(
                            imageVector = Icons.Outlined.Clear,
                            contentDescription = clearContentDescription,
                        )
                    }
                }
            } else {
                null
            },
        supportingText = {
            Text(text = errorText ?: supportingText)
        },
        isError = errorText != null,
        singleLine = true,
        keyboardOptions =
            KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = imeAction,
            ),
    )
}

private fun normalizeNonNegativeDigits(input: String): String {
    val digitsOnly = input.filter { it.isDigit() }
    return if (digitsOnly.length > 1) {
        digitsOnly.trimStart('0').ifEmpty { "0" }
    } else {
        digitsOnly
    }
}

@Preview(showBackground = true)
@Composable
private fun UploadPolicyBottomSheetTtlPreview() {
    FilesterAppTheme {
        Surface {
            UploadPolicyBottomSheet(
                fileName = "archive.tar.gz",
                hostLabel = "Litterbox",
                supportedPolicies = setOf(HostCapability.TTL),
                ttlOptions = listOf(1.hours, 12.hours, 24.hours, 72.hours),
                policy = UploadPolicy(),
                isUploadEnabled = false,
                ttlError = null,
                maxDownloadsError = null,
                onTtlChange = {},
                onCustomTtlChange = {},
                onOneShotChange = {},
                onMaxDownloadsChange = {},
                onDismissRequest = {},
                onConfirmUpload = {},
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun UploadPolicyBottomSheetCustomTtlAndDownloadsPreview() {
    FilesterAppTheme {
        Surface {
            UploadPolicyBottomSheet(
                fileName = "backup.zip",
                hostLabel = "transfer.sh",
                supportedPolicies = setOf(HostCapability.TTL, HostCapability.MAX_DOWNLOADS),
                ttlOptions = emptyList(),
                policy = UploadPolicy(),
                isUploadEnabled = true,
                ttlError = null,
                maxDownloadsError = null,
                onTtlChange = {},
                onCustomTtlChange = {},
                onOneShotChange = {},
                onMaxDownloadsChange = {},
                onDismissRequest = {},
                onConfirmUpload = {},
            )
        }
    }
}
