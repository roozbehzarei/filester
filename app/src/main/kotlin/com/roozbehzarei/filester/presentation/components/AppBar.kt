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

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.roozbehzarei.filester.presentation.theme.FilesterAppTheme

/**
 * Shared centered top app bar used across screens.
 *
 * @param title Text displayed as the app bar title.
 * @param modifier Optional [Modifier] applied to the [CenterAlignedTopAppBar].
 * @param onNavigateUp When non-`null`, renders a back button that invokes this callback.
 * @param actions Optional trailing actions rendered at the end of the app bar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBar(
    title: String,
    modifier: Modifier = Modifier,
    onNavigateUp: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    CenterAlignedTopAppBar(
        title = { Text(title) },
        modifier = modifier,
        navigationIcon = {
            if (onNavigateUp != null) {
                IconButton(onClick = onNavigateUp) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                    )
                }
            }
        },
        actions = actions,
    )
}

@Preview
@Composable
private fun AppBarWithNavigationPreview() {
    FilesterAppTheme {
        Surface {
            AppBar(
                title = "Settings",
                onNavigateUp = {},
            )
        }
    }
}

@Preview
@Composable
private fun AppBarWithActionsPreview() {
    FilesterAppTheme {
        Surface {
            AppBar(
                title = "Filester",
                actions = {
                    IconButton(onClick = {}) {
                        Icon(
                            imageVector = Icons.Filled.NetworkCheck,
                            contentDescription = null,
                        )
                    }
                },
            )
        }
    }
}
