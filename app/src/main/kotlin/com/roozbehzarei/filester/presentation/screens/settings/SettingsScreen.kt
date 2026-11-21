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

import android.app.LocaleConfig
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.LocaleList
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.BrightnessMedium
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.ModeNight
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.roozbehzarei.filester.BuildConfig
import com.roozbehzarei.filester.R
import com.roozbehzarei.filester.domain.model.Host
import com.roozbehzarei.filester.domain.model.Theme
import com.roozbehzarei.filester.presentation.components.AppBar
import com.roozbehzarei.filester.presentation.components.SingleChoiceDialog
import com.roozbehzarei.filester.presentation.theme.FilesterAppTheme
import org.koin.compose.viewmodel.koinViewModel
import java.util.Locale

@Composable
fun SettingsScreen(
    onNavigateUp: () -> Unit,
    onConfigureHost: (Host.SelfHosted) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val appLocales = remember(context) { getApplicationLocales(context) }
    val currentLocale = LocalConfiguration.current.locales.get(0)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SettingsContent(
        modifier = modifier,
        uiState = uiState,
        appLocales = appLocales,
        currentAppLocale = currentLocale,
        onNavigateUp = onNavigateUp,
        onThemeChange = { viewModel.saveThemeModePref(it) },
        onDynamicColorChange = { viewModel.saveDynamicColorPref(it) },
        onTelemetryChange = { viewModel.saveTelemetryPref(it) },
        onMonitoringChange = { viewModel.saveMonitoringPref(it) },
        onHostProviderChange = { viewModel.saveHostProviderPref(it) },
        onConfigureSelfHostedInstance = onConfigureHost,
        onHostWebsiteClick = { host ->
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, host.websiteUrl.toUri()))
            } catch (_: ActivityNotFoundException) {
                Toast
                    .makeText(
                        context,
                        resources.getString(R.string.toast_app_not_found),
                        Toast.LENGTH_SHORT,
                    ).show()
            }
        },
    )
}

@Composable
private fun SettingsContent(
    uiState: SettingsUiState,
    appLocales: List<Locale>,
    currentAppLocale: Locale,
    onNavigateUp: () -> Unit,
    onThemeChange: (Theme) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onTelemetryChange: (Boolean) -> Unit,
    onMonitoringChange: (Boolean) -> Unit,
    onHostProviderChange: (Host) -> Unit,
    onConfigureSelfHostedInstance: (Host.SelfHosted) -> Unit,
    onHostWebsiteClick: (Host.Hosted) -> Unit,
    modifier: Modifier = Modifier,
) {
    var shouldShowLanguageDialog by remember { mutableStateOf(false) }
    var shouldShowHostBottomSheet by remember { mutableStateOf(false) }

    if (shouldShowLanguageDialog) {
        SingleChoiceDialog(
            title = stringResource(R.string.settings_label_language),
            options = appLocales,
            initialSelection = currentAppLocale,
            optionLabel = { locale -> locale.getDisplayName(locale) },
            onDismissRequest = { shouldShowLanguageDialog = false },
            onConfirm = { selectedLocale ->
                val locateListCompat = LocaleListCompat.create(selectedLocale)
                AppCompatDelegate.setApplicationLocales(locateListCompat)
            },
        )
    }

    if (shouldShowHostBottomSheet) {
        HostSelectionBottomSheet(
            hosts = uiState.hostsList,
            activeHost = uiState.activeHost,
            onDismissRequest = { shouldShowHostBottomSheet = false },
            onApplyHostedHost = { selectedHost ->
                onHostProviderChange(selectedHost)
                shouldShowHostBottomSheet = false
            },
            onConfigureSelfHostedInstance = { selectedHost ->
                onConfigureSelfHostedInstance(selectedHost)
                shouldShowHostBottomSheet = false
            },
            onHostWebsiteClick = onHostWebsiteClick,
        )
    }

    Scaffold(
        modifier = modifier.padding(8.dp),
        topBar = {
            AppBar(
                title = stringResource(R.string.settings),
                onNavigateUp = onNavigateUp,
            )
        },
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .consumeWindowInsets(innerPadding)
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState()),
        )
        {
            SettingsItem(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .defaultMinSize(minHeight = 64.dp),
                title = stringResource(R.string.settings_label_hosting_service),
                description =
                    stringResource(
                        when (uiState.activeHost) {
                            is Host.Hosted -> R.string.settings_host_hosted_label
                            is Host.SelfHosted -> R.string.settings_host_self_hosted_label
                        },
                        uiState.activeHost.label,
                    ),
                icon = Icons.Outlined.Cloud,
                options = null,
                onClick = { shouldShowHostBottomSheet = true },
            )
            SettingsItem(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .defaultMinSize(minHeight = 64.dp),
                title = stringResource(R.string.settings_label_language),
                description = currentAppLocale.displayLanguage,
                icon = Icons.Outlined.Language,
                options = null,
                onClick = { shouldShowLanguageDialog = true },
            )
            SettingsItem(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .defaultMinSize(minHeight = 64.dp),
                title = stringResource(R.string.settings_label_theme),
                description =
                    when (uiState.themeMode) {
                        Theme.Light -> stringResource(R.string.settings_label_light)
                        Theme.Dark -> stringResource(R.string.settings_label_dark)
                        Theme.Default -> stringResource(R.string.settings_label_system_default)
                    },
                maxLines = 1,
                icon = Icons.Outlined.BrightnessMedium,
                options = { modifier ->
                    val options =
                        listOf(
                            Icons.Outlined.LightMode,
                            Icons.Outlined.Contrast,
                            Icons.Outlined.ModeNight,
                        )
                    SingleChoiceSegmentedButtonRow(modifier = modifier) {
                        options.forEachIndexed { index, icon ->
                            SegmentedButton(
                                shape =
                                    SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = options.size,
                                    ),
                                onClick = { onThemeChange(Theme.fromIndexOrDefault(index)) },
                                selected = index == uiState.themeMode.index,
                                label = { Icon(icon, null) },
                            )
                        }
                    }
                },
                onClick = null,
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                SettingsItem(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .defaultMinSize(minHeight = 64.dp),
                    title = stringResource(R.string.settings_label_dynamic_colors),
                    description = stringResource(R.string.settings_description_dynamic_colors),
                    icon = Icons.Outlined.Palette,
                    options = { modifier ->
                        Switch(
                            modifier = modifier,
                            checked = uiState.isDynamicColor,
                            onCheckedChange = { onDynamicColorChange(it) },
                        )
                    },
                    onClick = null,
                )
            }
            if (BuildConfig.FLAVOR == "proprietary") {
                SettingsItem(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .defaultMinSize(minHeight = 64.dp),
                    title = stringResource(R.string.settings_label_crash_report),
                    description = stringResource(R.string.settings_description_crash_report),
                    icon = Icons.Outlined.BugReport,
                    options = { modifier ->
                        Switch(
                            modifier = modifier,
                            checked = uiState.isMonitoringEnabled,
                            onCheckedChange = { onMonitoringChange(it) },
                        )
                    },
                    onClick = null,
                )
                SettingsItem(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .defaultMinSize(minHeight = 64.dp),
                    title = stringResource(R.string.settings_label_telemetry),
                    description = stringResource(R.string.settings_description_telemetry),
                    icon = Icons.Outlined.Analytics,
                    options = { modifier ->
                        Switch(
                            modifier = modifier,
                            checked = uiState.isTelemetryEnabled,
                            onCheckedChange = { onTelemetryChange(it) },
                        )
                    },
                    onClick = null,
                )
            }
        }
    }
}

@Composable
private fun SettingsItem(
    title: String,
    description: String,
    icon: ImageVector,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    maxLines: Int = Int.MAX_VALUE,
    options: (@Composable (modifier: Modifier) -> Unit)?,
) {
    val finalModifier =
        if (onClick != null) {
            modifier.clickable {
                onClick()
            }
        } else {
            modifier
        }
    Row(
        modifier =
            finalModifier
                .fillMaxWidth()
                .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            modifier = Modifier.padding(horizontal = 18.dp),
            imageVector = icon,
            contentDescription = null,
        )
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleMedium,
                autoSize =
                    TextAutoSize.StepBased(
                        maxFontSize = MaterialTheme.typography.titleMedium.fontSize,
                    ),
            )
            Text(
                text = description,
                maxLines = maxLines,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        if (options != null) options(Modifier.padding(horizontal = 18.dp))
    }
}

private fun getApplicationLocales(context: Context): List<Locale> {
    val locales =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            LocaleConfig(context).supportedLocales ?: LocaleList.getEmptyLocaleList()
        } else {
            val englishLocale = Locale.Builder().setLocale(Locale.ENGLISH).build()
            val indonesianLocale = Locale.Builder().setLanguageTag("in").build()
            val turkishLocale = Locale.Builder().setLanguageTag("tr").build()
            val estonianLocale = Locale.Builder().setLanguageTag("et").build()
            val russianLocale = Locale.Builder().setLanguageTag("ru").build()
            val persianLocale = Locale.Builder().setLanguageTag("fa-IR").build()
            LocaleList(englishLocale, indonesianLocale, turkishLocale, estonianLocale, russianLocale, persianLocale)
        }
    return (0 until locales.size())
        .map { locales.get(it) }
        .sortedBy { locale -> locale.getDisplayName((locale)) }
}

@Preview(device = Devices.PHONE)
@Preview(device = Devices.FOLDABLE)
@Preview(device = Devices.TABLET)
@Composable
private fun SettingsContentPreview() {
    FilesterAppTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            SettingsContent(
                modifier = Modifier.fillMaxSize(),
                uiState = (
                    SettingsUiState(
                        themeMode = Theme.Default,
                        isDynamicColor = false,
                        isTelemetryEnabled = false,
                        isMonitoringEnabled = true,
                        activeHost = Host.Hosted.UGUU,
                        hostsList = Host.Hosted.entries,
                    )
                ),
                appLocales = emptyList(),
                currentAppLocale = LocalConfiguration.current.locales.get(0),
                onNavigateUp = {},
                onThemeChange = {},
                onDynamicColorChange = {},
                onTelemetryChange = {},
                onMonitoringChange = {},
                onHostProviderChange = {},
                onConfigureSelfHostedInstance = {},
                onHostWebsiteClick = {},
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsItemPreview() {
    FilesterAppTheme {
        Surface {
            SettingsItem(
                modifier = Modifier.padding(vertical = 18.dp),
                title = stringResource(R.string.settings_label_theme),
                description = stringResource(R.string.settings_label_system_default),
                icon = Icons.Outlined.BrightnessMedium,
                options = {
                    Switch(checked = true, onCheckedChange = { })
                },
                onClick = null,
            )
        }
    }
}
