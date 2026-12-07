/*
 * Copyright 2026 Roozbeh Zarei
 *
 * Licensed under the GNU General Public License, Version 3.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.gnu.org/licenses/gpl-3.0.en.html
 */

package com.roozbehzarei.filester.di

import android.annotation.SuppressLint
import com.roozbehzarei.filester.BuildConfig
import com.roozbehzarei.filester.data.network.litterbox.LitterboxApi
import com.roozbehzarei.filester.data.network.transfersh.TransferShApi
import com.roozbehzarei.filester.data.network.uguu.UguuApi
import com.roozbehzarei.filester.data.network.x0.X0Api
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.HttpTimeoutConfig
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.ANDROID
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.dsl.module
import org.koin.plugin.module.dsl.create
import org.koin.plugin.module.dsl.single
import java.security.cert.X509Certificate
import javax.net.ssl.X509TrustManager

private fun createHttpClient(): HttpClient =
    HttpClient(CIO) {
        if (BuildConfig.DEBUG) {
            engine {
                https {
                    trustManager =
                        @SuppressLint("CustomX509TrustManager")
                        object : X509TrustManager {
                            override fun checkClientTrusted(
                                chain: Array<out X509Certificate>?,
                                authType: String?,
                            ) = Unit

                            override fun checkServerTrusted(
                                chain: Array<out X509Certificate>?,
                                authType: String?,
                            ) = Unit

                            override fun getAcceptedIssuers(): Array<out X509Certificate?> = emptyArray()
                        }
                }
            }
        }
        if (BuildConfig.DEBUG) {
            install(Logging) {
                logger = Logger.ANDROID
                level = LogLevel.HEADERS
            }
        }
        install(HttpTimeout) {
            connectTimeoutMillis = 15000L
            socketTimeoutMillis = 30000L
            requestTimeoutMillis = HttpTimeoutConfig.INFINITE_TIMEOUT_MS
        }
        install(ContentNegotiation) {
            json(
                Json {
                    isLenient = true
                    ignoreUnknownKeys = true
                    prettyPrint = true
                },
            )
        }
    }

val networkModule =
    module {
        single { create(::createHttpClient) }
        single<LitterboxApi>()
        single<UguuApi>()
        single<X0Api>()
        single<TransferShApi>()
    }
