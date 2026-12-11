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

rootProject.name = "orbit"

include(":app")
include(":core:common")
include(":core:model")
include(":core:data")
include(":core:designsystem")
include(":core:ui")
include(":feature:home")
include(":feature:drawer")
