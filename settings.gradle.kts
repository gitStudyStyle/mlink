pluginManagement {

    includeBuild("build-logic")

    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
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

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "MetahubMlink"
include(":app")

include(":core:common")
include(":core:data")
include(":core:database")
include(":core:datastore")
include(":core:designsystem")
include(":core:model")
include(":core:network")
include(":core:notifications")
include(":core:playercontroller")
include(":core:ui")

include(":feature:call-history")
include(":feature:consultations")
include(":feature:customer-management")
include(":feature:customers")
include(":feature:home")
include(":feature:login")
include(":feature:main")
include(":feature:messages")
include(":feature:permission")
include(":feature:recorder")
include(":feature:recordings")
include(":feature:resend-files")
include(":feature:settings")
include(":feature:splash")