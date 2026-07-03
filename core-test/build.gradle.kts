plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.library)
    alias(libs.plugins.mokkery)
}

kotlin {
    androidTarget()
    jvm()

    sourceSets {
        commonMain.dependencies {
            api(kotlin("test"))
            api(libs.mokkery)
            api(libs.turbine)
            api(libs.kotlinx.coroutines.test)
            api(libs.paging.common.test)
        }
    }
}

android {
    namespace = "com.rim.droid.coretest"
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        minSdk = libs.versions.minSdk.get().toInt()
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
}

mokkery {
    rule.set(dev.mokkery.gradle.ApplicationRule.All)
}
