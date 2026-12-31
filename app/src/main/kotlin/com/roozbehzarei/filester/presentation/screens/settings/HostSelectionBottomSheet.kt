/*
 * Copyright 2026 Roozbeh Zarei
 *
 * Licensed under the GNU General Public License, Version 3.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.gnu.org/licenses/gpl-3.0.en.html
 */

package com.roozbehzarei.filester.presentation.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.roozbehzarei.filester.R
import com.roozbehzarei.filester.domain.model.Host
import com.roozbehzarei.filester.domain.model.HostAuthentication
import com.roozbehzarei.filester.domain.model.HostConfiguration
import com.roozbehzarei.filester.domain.model.HostServer
import com.roozbehzarei.filester.presentation.components.HostCategorySegmentedRow
import com.roozbehzarei.filester.presentation.components.HostOptionsList
import com.roozbehzarei.filester.presentation.theme.FilesterAppTheme
import kotlinx.coroutines.launch

/**
 * Modal bottom sheet for choosing between hosted and self-hosted file hosting services.
 *
 * Selection stays local until the user confirms with Apply (for hosted services) or Next
 * (for self-hosted hosts).
 *
 * @param hosts Available hosts returned by the repository, partitioned by category.
 * @param activeHost Currently active host preference used to seed the initial selection, or `null` if none is active.
 * @param onDismissRequest Invoked when the sheet is dismissed or Cancel is pressed.
 * @param onApplyHostedHost Invoked when the user confirms a hosted service via Apply.
 * @param onConfigureSelfHostedInstance Invoked when the user proceeds with a self-hosted option via Next.
 * @param onHostWebsiteClick Invoked when the user taps a hosted service's external website action.
 * @param modifier Optional modifier applied to the [ModalBottomSheet].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HostSelectionBottomSheet(
    hosts: List<Host>,
    activeHost: Host?,
    onDismissRequest: () -> Unit,
    onApplyHostedHost: (Host.Hosted) -> Unit,
    onConfigureSelfHostedInstance: (Host.SelfHosted) -> Unit,
    onHostWebsiteClick: (Host.Hosted) -> Unit,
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
        val hostedHosts = remember(hosts) { hosts.filterIsInstance<Host.Hosted>() }
        val selfHostedHosts = remember(hosts) { hosts.filterIsInstance<Host.SelfHosted>() }

        var isSelfHostedSegmentSelected by remember(activeHost) {
            mutableStateOf(activeHost is Host.SelfHosted)
        }

        var selectedHostedHost by remember(activeHost) {
            mutableStateOf(activeHost as? Host.Hosted)
        }
        var selectedSelfHostedHost by remember(activeHost) {
            mutableStateOf(activeHost as? Host.SelfHosted)
        }

        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 24.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_label_hosting_service),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Spacer(modifier = Modifier.height(16.dp))

            HostCategorySegmentedRow(
                isSelfHostedSelected = isSelfHostedSegmentSelected,
                onCategoryChange = { isSelfHostedSegmentSelected = it },
            )

            Spacer(modifier = Modifier.height(16.dp))

            HostOptionsList(
                hostedHosts = hostedHosts,
                selfHostedHosts = selfHostedHosts,
                isSelfHostedSelected = isSelfHostedSegmentSelected,
                selectedHostedHost = selectedHostedHost,
                selectedSelfHostedHost = selectedSelfHostedHost,
                onSelectHostedHost = { selectedHostedHost = it },
                onSelectSelfHostedHost = { selectedSelfHostedHost = it },
                onHostWebsiteClick = onHostWebsiteClick,
                modifier = Modifier.weight(1f, fill = false),
                isListScrollable = true,
            )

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

                if (isSelfHostedSegmentSelected) {
                    Button(
                        modifier =
                            Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                        enabled = selectedSelfHostedHost != null,
                        onClick = {
                            selectedSelfHostedHost?.let(onConfigureSelfHostedInstance)
                        },
                    ) {
                        Text(text = stringResource(R.string.next))
                    }
                } else {
                    Button(
                        modifier =
                            Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                        enabled = selectedHostedHost != null,
                        onClick = {
                            val host = selectedHostedHost ?: return@Button
                            dismissWithAnimation { onApplyHostedHost(host) }
                        },
                    ) {
                        Text(text = stringResource(R.string.apply))
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HostSelectionSheetHostedPreview() {
    val previewHosts =
        Host.Hosted.entries +
            Host.SelfHosted(
                id = "self_hosted_uguu",
                label = "Uguu",
                server = HostServer.UGUU,
                configuration =
                    HostConfiguration(
                        baseUrl = "",
                        authentication = setOf(HostAuthentication.None),
                    ),
            )
    FilesterAppTheme {
        Surface {
            HostSelectionBottomSheet(
                hosts = previewHosts,
                activeHost = Host.Hosted.LITTERBOX,
                onDismissRequest = {},
                onApplyHostedHost = {},
                onConfigureSelfHostedInstance = {},
                onHostWebsiteClick = {},
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HostSelectionSheetSelfHostedPreview() {
    val selfHostedUguu =
        Host.SelfHosted(
            id = "self_hosted_uguu",
            label = "Uguu",
            server = HostServer.UGUU,
            configuration =
                HostConfiguration(
                    baseUrl = "",
                    authentication = setOf(HostAuthentication.None),
                ),
        )
    FilesterAppTheme {
        Surface {
            HostSelectionBottomSheet(
                hosts = Host.Hosted.entries + selfHostedUguu,
                activeHost = selfHostedUguu,
                onDismissRequest = {},
                onApplyHostedHost = {},
                onConfigureSelfHostedInstance = {},
                onHostWebsiteClick = {},
            )
        }
    }
}
