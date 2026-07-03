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

    sourceSets {
        commonMain.dependencies {
            api(project(":domain"))
            implementation(project(":data"))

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

        androidUnitTest.dependencies {
            implementation(libs.koin.test)
            implementation(libs.ktor.client.core)
        }

        commonTest.dependencies {
            implementation(project(":core-test"))
            implementation(kotlin("test"))
            implementation(libs.koin.test)
            implementation(libs.ktor.client.core)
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
