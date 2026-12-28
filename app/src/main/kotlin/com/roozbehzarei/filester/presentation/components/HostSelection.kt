/*
 * Copyright 2026 Roozbeh Zarei
 *
 * Licensed under the GNU General Public License, Version 3.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.gnu.org/licenses/gpl-3.0.en.html
 */

package com.roozbehzarei.filester.presentation.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.roozbehzarei.filester.R
import com.roozbehzarei.filester.domain.model.Host
import com.roozbehzarei.filester.domain.model.HostAuthentication
import com.roozbehzarei.filester.domain.model.HostConfiguration
import com.roozbehzarei.filester.domain.model.HostServer
import com.roozbehzarei.filester.presentation.theme.FilesterAppTheme

/**
 * Two-segment toggle switching between hosted and self-hosted file hosting providers.
 *
 * @param isSelfHostedSelected Whether the self-hosted segment is currently active.
 * @param onCategoryChange Invoked with `true` for self-hosted or `false` for hosted.
 * @param modifier Optional [Modifier] applied to the [SingleChoiceSegmentedButtonRow].
 */
@Composable
fun HostCategorySegmentedRow(
    isSelfHostedSelected: Boolean,
    onCategoryChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    SingleChoiceSegmentedButtonRow(
        modifier = modifier.fillMaxWidth(),
    ) {
        SegmentedButton(
            shape =
                SegmentedButtonDefaults.itemShape(
                    index = 0,
                    count = 2,
                ),
            onClick = { onCategoryChange(false) },
            selected = !isSelfHostedSelected,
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
            onClick = { onCategoryChange(true) },
            selected = isSelfHostedSelected,
            label = {
                Text(
                    text = stringResource(R.string.settings_host_category_self_hosted),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
        )
    }
}

/**
 * Animated list of selectable hosted or self-hosted host cards.
 *
 * @param hostedHosts Available hosted providers.
 * @param selfHostedHosts Available self-hosted server definitions.
 * @param isSelfHostedSelected Whether to display [selfHostedHosts] instead of [hostedHosts].
 * @param selectedHostedHost Currently selected hosted provider, or `null` if none is selected.
 * @param selectedSelfHostedHost Currently selected self-hosted provider, or `null` if none is selected.
 * @param onSelectHostedHost Invoked when the user taps a hosted provider card.
 * @param onSelectSelfHostedHost Invoked when the user taps a self-hosted provider card.
 * @param onHostWebsiteClick Invoked when the user taps the external link button on a hosted provider card.
 * @param modifier Optional [Modifier] applied to the [AnimatedContent] container.
 * @param isListScrollable Whether the card column scrolls independently (set `true` inside bounded containers like bottom sheets).
 */
@Composable
fun HostOptionsList(
    hostedHosts: List<Host.Hosted>,
    selfHostedHosts: List<Host.SelfHosted>,
    isSelfHostedSelected: Boolean,
    selectedHostedHost: Host.Hosted?,
    selectedSelfHostedHost: Host.SelfHosted?,
    onSelectHostedHost: (Host.Hosted) -> Unit,
    onSelectSelfHostedHost: (Host.SelfHosted) -> Unit,
    onHostWebsiteClick: (Host.Hosted) -> Unit,
    modifier: Modifier = Modifier,
    isListScrollable: Boolean = false,
) {
    AnimatedContent(
        targetState = isSelfHostedSelected,
        modifier = modifier.fillMaxWidth(),
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "hostCategoryTransition",
    ) { isSelfHosted ->
        val scrollModifier =
            if (isListScrollable) {
                Modifier.verticalScroll(rememberScrollState())
            } else {
                Modifier
            }
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .then(scrollModifier)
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
                        onClick = { onSelectSelfHostedHost(host) },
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
                        onClick = { onSelectHostedHost(host) },
                        onWebsiteClick = { onHostWebsiteClick(host) },
                    )
                }
            }
        }
    }
}

/**
 * Opens [host]'s website in an external browser, showing a toast if no browser app is available.
 */
fun openHostWebsite(
    context: Context,
    host: Host.Hosted,
) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, host.websiteUrl.toUri()))
    } catch (_: ActivityNotFoundException) {
        Toast
            .makeText(
                context,
                context.getString(R.string.toast_app_not_found),
                Toast.LENGTH_SHORT,
            ).show()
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
private fun HostOptionsListPreview() {
    val previewSelfHosted =
        listOf(
            Host.SelfHosted(
                id = "self_hosted_uguu",
                label = "Uguu",
                server = HostServer.UGUU,
                configuration =
                    HostConfiguration(
                        baseUrl = "",
                        authentication = setOf(HostAuthentication.None),
                    ),
            ),
        )
    FilesterAppTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                HostCategorySegmentedRow(
                    isSelfHostedSelected = false,
                    onCategoryChange = {},
                )
                HostOptionsList(
                    hostedHosts = Host.Hosted.entries,
                    selfHostedHosts = previewSelfHosted,
                    isSelfHostedSelected = false,
                    selectedHostedHost = Host.Hosted.UGUU,
                    selectedSelfHostedHost = null,
                    onSelectHostedHost = {},
                    onSelectSelfHostedHost = {},
                    onHostWebsiteClick = {},
                )
            }
        }
    }
}
