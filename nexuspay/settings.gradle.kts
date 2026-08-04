pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "NexusPay"
include(":app")
include(":core-network")
include(":core-security")
include(":core-database")
include(":feature-onboarding")
include(":feature-wallet")
include(":feature-transfer")
include(":feature-profile")

// Integrate Nexus SDK as an independent module reference
include(":nexus-sdk")
project(":nexus-sdk").projectDir = file("../android/sdk")
