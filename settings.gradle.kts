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

rootProject.name = "mihyvibe"
include(":domain")

// WHY: Allow pure JVM domain tests to run even on machines without Android SDK via -PonlyDomain=true.
val onlyDomain = providers.gradleProperty("onlyDomain").orNull == "true"
if (!onlyDomain && file("app/build.gradle.kts").exists()) {
    include(":app")
}
