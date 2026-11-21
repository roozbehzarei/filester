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

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.roozbehzarei.filester.R
import com.roozbehzarei.filester.domain.model.Host
import com.roozbehzarei.filester.domain.model.HostAuthentication
import com.roozbehzarei.filester.domain.model.HostConfiguration
import com.roozbehzarei.filester.domain.model.HostServer
import com.roozbehzarei.filester.presentation.theme.FilesterAppTheme
import kotlinx.coroutines.launch

/**
 * Modal bottom sheet for choosing between hosted and self-hosted file hosting services.
 *
 * Selection stays local until the user confirms with Apply (for hosted services) or Next
 * (for self-hosted hosts).
 *
 * @param hosts Available hosts returned by the repository, partitioned by category.
 * @param activeHost Currently active host preference used to seed the initial selection.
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
    activeHost: Host,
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

        var selectedHostedHost by remember(activeHost, hostedHosts) {
            mutableStateOf(activeHost as? Host.Hosted ?: hostedHosts.firstOrNull())
        }
        var selectedSelfHostedHost by remember(activeHost, selfHostedHosts) {
            mutableStateOf(activeHost as? Host.SelfHosted ?: selfHostedHosts.firstOrNull())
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

            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.fillMaxWidth(),
            ) {
                SegmentedButton(
                    shape =
                        SegmentedButtonDefaults.itemShape(
                            index = 0,
                            count = 2,
                        ),
                    onClick = { isSelfHostedSegmentSelected = false },
                    selected = !isSelfHostedSegmentSelected,
                    label = {
                        Text(
                            text = stringResource(R.string.settings_host_category_hosted),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                )

                SegmentedButton(
                    shape =
                        SegmentedButtonDefaults.itemShape(
                            index = 1,
                            count = 2,
                        ),
                    onClick = { isSelfHostedSegmentSelected = true },
                    selected = isSelfHostedSegmentSelected,
                    label = {
                        Text(
                            text = stringResource(R.string.settings_host_category_self_hosted),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            AnimatedContent(
                targetState = isSelfHostedSegmentSelected,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "hostCategoryTransition",
            ) { isSelfHosted ->
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .selectableGroup(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (isSelfHosted) {
                        selfHostedHosts.forEach { host ->
                            val description =
                                host.configuration.baseUrl.ifBlank {
                                    stringResource(
                                        R.string.settings_host_self_hosted_description,
                                        host.label,
                                    )
                                }
                            val supportedVersions = host.server.supportedVersions
                            val versionTag =
                                when (supportedVersions.size) {
                                    0 -> null
                                    1 -> supportedVersions.first()
                                    else -> "${supportedVersions.first()} – ${supportedVersions.last()}"
                                }
                            HostCard(
                                title = host.label,
                                description = description,
                                icon = Icons.Outlined.Dns,
                                isSelected = selectedSelfHostedHost == host,
                                onClick = { selectedSelfHostedHost = host },
                                versionTag = versionTag,
                            )
                        }
                    } else {
                        hostedHosts.forEach { host ->
                            HostCard(
                                title = host.label,
                                description = stringResource(host.descriptionRes()),
                                icon = Icons.Outlined.Cloud,
                                isSelected = selectedHostedHost == host,
                                onClick = { selectedHostedHost = host },
                                onWebsiteClick = { onHostWebsiteClick(host) },
                            )
                        }
                    }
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

@Composable
private fun HostCard(
    title: String,
    description: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    versionTag: String? = null,
    onWebsiteClick: (() -> Unit)? = null,
) {
    val containerColor by animateColorAsState(
        targetValue =
            if (isSelected) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            },
        label = "hostCardContainerColor",
    )
    val contentColor by animateColorAsState(
        targetValue =
            if (isSelected) {
                MaterialTheme.colorScheme.onSecondaryContainer
            } else {
                MaterialTheme.colorScheme.onSurface
            },
        label = "hostCardContentColor",
    )
    val iconContainerColor by animateColorAsState(
        targetValue =
            if (isSelected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.surfaceContainerHighest
            },
        label = "hostCardIconContainerColor",
    )
    val iconTint by animateColorAsState(
        targetValue =
            if (isSelected) {
                MaterialTheme.colorScheme.onPrimary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        label = "hostCardIconTint",
    )
    val borderColor by animateColorAsState(
        targetValue =
            if (isSelected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        label = "hostCardBorderColor",
    )
    val borderWidth by animateDpAsState(
        targetValue = if (isSelected) 2.dp else 1.dp,
        label = "hostCardBorderWidth",
    )
    val descriptionColor =
        if (isSelected) {
            MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        }

    Surface(
        selected = isSelected,
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        contentColor = contentColor,
        border = null, // BorderStroke(width = borderWidth, color = borderColor),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = iconContainerColor,
                    contentColor = iconTint,
                ) {
                    Box(
                        modifier = Modifier.size(40.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = title,
                        modifier = Modifier.weight(1f, fill = false),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (versionTag != null) {
                        VersionTagCard(
                            version = versionTag,
                            isSelected = isSelected,
                        )
                    }
                }

                if (onWebsiteClick != null) {
                    IconButton(
                        onClick = onWebsiteClick,
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_filled_link_2),
                            contentDescription =
                                stringResource(
                                    R.string.settings_action_open_website,
                                    title,
                                ),
                        )
                    }
                }
            }

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = descriptionColor,
            )
        }
    }
}

@Composable
private fun VersionTagCard(
    version: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
) {
    val containerColor by animateColorAsState(
        targetValue =
            if (isSelected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.surfaceContainerHighest
            },
        label = "versionTagContainerColor",
    )
    val contentColor by animateColorAsState(
        targetValue =
            if (isSelected) {
                MaterialTheme.colorScheme.onPrimary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        label = "versionTagContentColor",
    )

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        colors =
            CardDefaults.cardColors(
                containerColor = containerColor,
                contentColor = contentColor,
            ),
    ) {
        Text(
            text = version,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
        )
    }
}

@StringRes
private fun Host.Hosted.descriptionRes(): Int =
    when (this) {
        Host.Hosted.LITTERBOX -> R.string.settings_hosting_service_litterbox_description
        Host.Hosted.UGUU -> R.string.settings_hosting_service_uguu_description
        Host.Hosted.X0 -> R.string.settings_hosting_service_x0_description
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
                activeHost = Host.Hosted.UGUU,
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
