plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.serialization)
    alias(libs.plugins.mokkery)
}

kotlin {
    androidTarget()
    iosX64()
    iosArm64()
    iosSimulatorArm64()
    jvm("desktop")

    // Full framework for the CMP-on-iOS entry point: bundles the shared Compose
    // UI (+ its :domain/:data deps) and the `MainViewController` bridge. Distinct
    // from the logic-only `RimLogic` framework produced by `:core:umbrella` (ADR 0008).
    listOf(iosX64(), iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "RimShared"
            isStatic = true
            binaryOption("bundleId", "com.rim.cmp.RimShared")
            export(project(":core:domain"))
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":core:domain"))
            implementation(project(":core:data"))

            // Compose Multiplatform
            implementation(compose.components.resources)
            implementation(libs.compose.multiplatform.foundation)
            implementation(libs.compose.multiplatform.material3)
            implementation(libs.compose.multiplatform.material.icons.extended)
            implementation(libs.compose.multiplatform.ui)

            // Navigation
            implementation(libs.navigation.compose)

            // Lifecycle (multiplatform)
            implementation(libs.lifecycle.viewmodel.multiplatform)
            implementation(libs.lifecycle.viewmodel.compose.multiplatform)
            implementation(libs.lifecycle.runtime.compose.multiplatform)

            // Paging
            implementation(libs.paging.common)
            implementation(libs.paging.compose)

            // Coil
            implementation(libs.coil.compose)
            implementation(libs.coil.network.ktor)

            // DI
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)

            // Coroutines
            implementation(libs.kotlinx.coroutines.core)

            // Serialization (for type-safe navigation routes)
            implementation(libs.kotlinx.serialization.json)
        }

        androidMain.dependencies {
            implementation(libs.koin.android)
        }

        commonTest.dependencies {
            implementation(project(":core:test"))
            implementation(kotlin("test"))
            implementation(libs.koin.test)
            implementation(libs.ktor.client.core)
        }

        val desktopTest by getting {
            dependencies {
                implementation("org.jetbrains.compose.ui:ui-test-junit4-desktop:1.7.0")
                if (System.getProperty("os.name") == "Mac OS X" && System.getProperty("os.arch") == "aarch64") {
                    implementation("org.jetbrains.skiko:skiko-awt-runtime-macos-arm64:0.8.15")
                }
            }
        }
    }
}

android {
    namespace = "com.rim.kmp.presentation"
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        minSdk = libs.versions.minSdk.get().toInt()
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    buildFeatures {
        compose = true
    }
}

compose.resources {
    packageOfResClass = "com.rim.kmp.presentation"
}

// Release unit tests are not used in this project and conflict with Kover's test instrumentation.
tasks.configureEach {
    if (name == "testReleaseUnitTest") {
        enabled = false
    }
}
