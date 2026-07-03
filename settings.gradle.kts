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

include(":shared-ui")
include(":androidApp")
include(":domain")
include(":data")
include(":logic")
include(":core-test")
