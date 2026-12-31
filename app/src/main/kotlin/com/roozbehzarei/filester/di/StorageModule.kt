/*
 * Copyright 2027 Roozbeh Zarei
 *
 * Licensed under the GNU General Public License, Version 3.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.gnu.org/licenses/gpl-3.0.en.html
 */

package com.roozbehzarei.filester.di

import android.content.Context
import eu.anifantakis.lib.ksafe.KSafe
import eu.anifantakis.lib.ksafe.KSafeEncrypted
import eu.anifantakis.lib.ksafe.KSafePlain
import org.koin.dsl.module
import org.koin.plugin.module.dsl.create
import java.io.File

private fun createPreferencesStore(context: Context): KSafePlain =
    KSafePlain(KSafe(context = context.applicationContext, fileName = "preferences"))

private fun createHostsStore(context: Context): KSafeEncrypted {
    val appContext = context.applicationContext
    return KSafeEncrypted(
        KSafe(
            context = appContext,
            fileName = "hosts",
            baseDir = File(appContext.noBackupFilesDir, "ksafe"),
        ),
    )
}

val storageModule =
    module {
        single { create(::createPreferencesStore) }
        single { create(::createHostsStore) }
    }
