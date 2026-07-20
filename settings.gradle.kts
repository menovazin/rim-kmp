pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "rim_kmp"

include(":core:ui")
include(":androidApp")
project(":androidApp").projectDir = file("apps/androidApp")
include(":core:domain")
include(":core:data")
include(":core:umbrella")
include(":core:test")
