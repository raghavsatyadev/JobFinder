@file:Suppress("UnstableApiUsage")

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
  repositories {
    google()
    mavenCentral()
    gradlePluginPortal()
  }
}

plugins { id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0" }

dependencyResolutionManagement {
  repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
  repositories {
    mavenLocal { content { includeGroup("com.github.raghavsatyadev.AppKit") } }
    maven("https://jitpack.io") {
      content { includeGroup("com.github.raghavsatyadev.AppKit") }
    }
    google()
    mavenCentral()
    gradlePluginPortal()
    maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
  }
  versionCatalogs { create("appkit") { from("com.github.raghavsatyadev.AppKit:catalog:0.2.11") } }
}

rootProject.buildFileName = "project.gradle.kts"

rootProject.name = "jobfinder"

include(
  ":shared",
  ":composeApp",
  ":server",
  ":desktopCMP",
  ":androidCMP",
  ":baselineprofile",
  ":iosCMP",
  ":migrator",
)
