/*
 * Copyright 2026 Roozbeh Zarei
 *
 * Licensed under the GNU General Public License, Version 3.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.gnu.org/licenses/gpl-3.0.en.html
 */

val appVersionName = "3.4.0"
val isProprietaryDistribution =
    providers.gradleProperty("isProprietaryDistribution")
        .map { it.toBoolean() }
        .orElse(false)
        .get()

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.koin.compiler)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.dokka)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
    alias(libs.plugins.spotless)
}

if (isProprietaryDistribution) {
    apply(plugin = libs.plugins.kotzilla.get().pluginId)
    configure<io.kotzilla.gradle.ext.KotzillaExtension> { consentRequired.set(true) }
}

android {
    namespace = "com.roozbehzarei.filester"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "com.roozbehzarei.filester"
        minSdk = 26
        targetSdk = 37
        versionCode = 25
        versionName = appVersionName

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    dependenciesInfo {
        // Disables dependency metadata when building APKs.
        includeInApk = false
        // Disables dependency metadata when building Android App Bundles.
        includeInBundle = false
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    flavorDimensions += listOf("distribution")

    productFlavors {
        create("proprietary") {
            dimension = "distribution"
        }
        create("foss") {
            dimension = "distribution"
            versionNameSuffix = "-foss"
        }
    }

    buildTypes {
        getByName("debug") {
            isMinifyEnabled = false
        }
        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    androidResources {
        generateLocaleConfig = true
    }
}

room {
    schemaDirectory("$projectDir/schemas")
}

ksp {
    arg("KOIN_CONFIG_CHECK", "true")
    arg("KOIN_USE_COMPOSE_VIEWMODEL", "true")
}

// Dokka configuration for generating project documentation
dokka {
    moduleName.set("Filester")
    moduleVersion.set(appVersionName)
    dokkaPublications.html {
        // Suppress inherited members (e.g., functions from Any, Object, etc.)
        suppressInheritedMembers.set(true)
        // Fail the build on Dokka warnings
        failOnWarning.set(true)
        // Set output directory
        outputDirectory.set(layout.projectDirectory.dir("../docs/"))
    }
    dokkaSourceSets.configureEach {
        suppress.set(name != "proprietaryRelease")

        if (name == "proprietaryRelease") {
            sourceLink {
                localDirectory.set(file("src/main/java"))
                remoteUrl("https://github.com/roozbehzarei/filester/tree/main/app/src/main/java")
                remoteLineSuffix.set("#L")
            }
        }

        // Suppress generated files
        suppressGeneratedFiles.set(true)
        // Define options for specific packages, overriding proprietary settings
        perPackageOption {
            // Regex matching Koin’s KSP-generated code packages
            matchingRegex.set("org\\.koin\\.ksp\\.generated(\\..*)?")
            // Hide any code in packages that match the regex
            suppress.set(true)
        }
    }
}

spotless {
    val licenseNotice = rootProject.file("gradle/license-notice.txt").readText().trimEnd()
    val kotlinHeader = "/*\n" + licenseNotice.lineSequence().joinToString("\n") { " * $it".trimEnd() } + "\n */\n\n"
    // Recognize our headers by author name without consuming other leading comments.
    val kotlinHeaderDelimiter = "(?!/\\*\\n \\* .*Roozbeh Zarei|[ \\t]*\\*).*\\S"

    kotlin {
        target("src/**/*.kt")
        licenseHeader(kotlinHeader, kotlinHeaderDelimiter)
        ktlint("1.8.0")
            .setEditorConfigPath(file(".editorconfig"))
            .customRuleSets(
                listOf(
                    "io.nlopez.compose.rules:ktlint:0.6.10",
                ),
            )
    }

    format("xml") {
        target("src/**/*.xml")
        licenseHeader(
            "<!--\n$licenseNotice\n-->\n\n",
            "<(?!!--\\n.*Roozbeh Zarei)",
        )
            .skipLinesMatching("^<\\?xml.*\\?>$")
    }

    format("gradle") {
        // Root Gradle scripts keep manual headers; Spotless targets must stay within this module.
        target("*.gradle.kts")
        licenseHeader(kotlinHeader, kotlinHeaderDelimiter)
    }
}

dependencies {
    // Core
    implementation(libs.androidx.core.ktx)
    // Compose
    implementation(libs.compose.animation)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.compose.runtime)
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.tooling)
    implementation(libs.androidx.material.icons.extended)
    // Activity
    implementation(libs.androidx.activity.compose)
    // AppCompat
    implementation(libs.androidx.appcompat)
    // Navigation
    implementation(libs.jetbrains.navigation3.ui)
    implementation(libs.jetbrains.lifecycle.viewmodel.navigation3)
    // Lifecycle
    implementation(libs.jetbrains.lifecycle.viewmodel.compose)
    // WorkManager
    implementation(libs.androidx.work.runtime.ktx)
    // Room
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)
    // KSafe
    implementation(libs.ksafe)
    // SplashScreen
    implementation(libs.androidx.core.splashscreen)
    // Browser
    implementation(libs.androidx.browser)
    // FileKit
    implementation(libs.filekit.core)
    implementation(libs.filekit.dialogs.compose)
    // kotlinx.serialization
    implementation(libs.kotlinx.serialization.json)
    // Koin
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.core)
    implementation(libs.koin.android)
    implementation(libs.koin.compose)
    implementation(libs.koin.compose.navigation3)
    implementation(libs.koin.compose.viewmodel)
    implementation(libs.koin.androidx.workmanager)
    // Ktor
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.cio)
    implementation(libs.ktor.client.logging)
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.ktor.serialization.kotlinx.json)
    // Media3
    implementation(libs.androidx.media3.common.ktx)
    // Firebase
    "proprietaryImplementation"(platform(libs.firebase.bom))
    "proprietaryImplementation"(libs.firebase.analytics)
    // dokka
    dokkaPlugin(libs.android.documentation.plugin)
}
