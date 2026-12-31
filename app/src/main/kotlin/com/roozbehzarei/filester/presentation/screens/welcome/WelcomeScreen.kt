/*
 * Copyright 2027 Roozbeh Zarei
 *
 * Licensed under the GNU General Public License, Version 3.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.gnu.org/licenses/gpl-3.0.en.html
 */

package com.roozbehzarei.filester.presentation.screens.welcome

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.roozbehzarei.filester.R
import com.roozbehzarei.filester.domain.model.Host
import com.roozbehzarei.filester.domain.model.HostAuthentication
import com.roozbehzarei.filester.domain.model.HostConfiguration
import com.roozbehzarei.filester.domain.model.HostServer
import com.roozbehzarei.filester.presentation.components.HostCategorySegmentedRow
import com.roozbehzarei.filester.presentation.components.HostOptionsList
import com.roozbehzarei.filester.presentation.components.openHostWebsite
import com.roozbehzarei.filester.presentation.theme.FilesterAppTheme
import org.koin.compose.viewmodel.koinViewModel

/**
 * First-launch onboarding screen allowing users to choose a hosted service or proceed to
 * configure a self-hosted instance before entering the main app.
 *
 * @param onOnboardingComplete Invoked once onboarding has been persisted after choosing a hosted provider.
 * @param onConfigureSelfHostedInstance Invoked when the user selects a self-hosted server and taps Next.
 * @param modifier Optional [Modifier] applied to the root layout.
 * @param viewModel Screen state holder injected by Koin.
 */
@Composable
fun WelcomeScreen(
    onOnboardingComplete: () -> Unit,
    onConfigureSelfHostedInstance: (Host.SelfHosted) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: WelcomeViewModel = koinViewModel(),
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val latestOnOnboardingComplete by rememberUpdatedState(onOnboardingComplete)

    LaunchedEffect(uiState.isOnboardingCompleted) {
        if (uiState.isOnboardingCompleted) {
            latestOnOnboardingComplete()
        }
    }

    WelcomeContent(
        uiState = uiState,
        onCategoryChange = viewModel::selectCategory,
        onSelectHostedHost = viewModel::selectHostedHost,
        onSelectSelfHostedHost = viewModel::selectSelfHostedHost,
        onHostWebsiteClick = { host -> openHostWebsite(context, host) },
        onConfirmHostedHost = viewModel::confirmHostedHost,
        onConfigureSelfHostedInstance = onConfigureSelfHostedInstance,
        modifier = modifier,
    )
}

@Composable
private fun WelcomeContent(
    uiState: WelcomeUiState,
    onCategoryChange: (Boolean) -> Unit,
    onSelectHostedHost: (Host.Hosted) -> Unit,
    onSelectSelfHostedHost: (Host.SelfHosted) -> Unit,
    onHostWebsiteClick: (Host.Hosted) -> Unit,
    onConfirmHostedHost: () -> Unit,
    onConfigureSelfHostedInstance: (Host.SelfHosted) -> Unit,
    modifier: Modifier = Modifier,
) {
    val hostedHosts = remember(uiState.hosts) { uiState.hosts.filterIsInstance<Host.Hosted>() }
    val selfHostedHosts = remember(uiState.hosts) { uiState.hosts.filterIsInstance<Host.SelfHosted>() }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surface) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    if (uiState.isSelfHostedSelected) {
                        Button(
                            modifier =
                                Modifier
                                    .widthIn(max = 560.dp)
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp),
                            enabled = uiState.selectedSelfHostedHost != null,
                            onClick = {
                                uiState.selectedSelfHostedHost?.let(onConfigureSelfHostedInstance)
                            },
                        ) {
                            Text(text = stringResource(R.string.next))
                        }
                    } else {
                        Button(
                            modifier =
                                Modifier
                                    .widthIn(max = 560.dp)
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp),
                            enabled = uiState.selectedHostedHost != null && !uiState.isSaving,
                            onClick = onConfirmHostedHost,
                        ) {
                            Text(text = stringResource(R.string.welcome_button_continue))
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .consumeWindowInsets(innerPadding)
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier =
                    Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 24.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_filester),
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = stringResource(R.string.welcome_title),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.welcome_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                HostCategorySegmentedRow(
                    isSelfHostedSelected = uiState.isSelfHostedSelected,
                    onCategoryChange = onCategoryChange,
                )

                Spacer(modifier = Modifier.height(16.dp))

                HostOptionsList(
                    hostedHosts = hostedHosts,
                    selfHostedHosts = selfHostedHosts,
                    isSelfHostedSelected = uiState.isSelfHostedSelected,
                    selectedHostedHost = uiState.selectedHostedHost,
                    selectedSelfHostedHost = uiState.selectedSelfHostedHost,
                    onSelectHostedHost = onSelectHostedHost,
                    onSelectSelfHostedHost = onSelectSelfHostedHost,
                    onHostWebsiteClick = onHostWebsiteClick,
                )
            }
        }
    }
}

@Preview(device = Devices.PHONE, showBackground = true)
@Preview(device = Devices.FOLDABLE, showBackground = true)
@Preview(device = Devices.TABLET, showBackground = true)
@Composable
private fun WelcomeContentHostedPreview() {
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
            WelcomeContent(
                uiState = WelcomeUiState(hosts = previewHosts),
                onCategoryChange = {},
                onSelectHostedHost = {},
                onSelectSelfHostedHost = {},
                onHostWebsiteClick = {},
                onConfirmHostedHost = {},
                onConfigureSelfHostedInstance = {},
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun WelcomeContentSelfHostedSelectedPreview() {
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
            WelcomeContent(
                uiState =
                    WelcomeUiState(
                        hosts = Host.Hosted.entries + selfHostedUguu,
                        isSelfHostedSelected = true,
                        selectedSelfHostedHost = selfHostedUguu,
                    ),
                onCategoryChange = {},
                onSelectHostedHost = {},
                onSelectSelfHostedHost = {},
                onHostWebsiteClick = {},
                onConfirmHostedHost = {},
                onConfigureSelfHostedInstance = {},
            )
        }
    }
}
