plugins {
  alias(appkit.plugins.kotlin.multiplatform)
  alias(appkit.plugins.compose.multiplatform)
  alias(appkit.plugins.compose.compiler)
}

// The iOS app's Kotlin half: the iOS implementations of the platform interfaces and the entry
// point. It builds the `JobFinderKit` framework the Xcode project in `iosApp/` links.
kotlin {
  listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
    target.binaries.framework {
      baseName = "JobFinderKit"
      isStatic = true
    }
  }

  sourceSets {
    iosMain.dependencies {
      implementation(projects.composeApp)
      implementation(appkit.bundles.compose.mp)
      implementation(appkit.bundles.koin.mp)
      implementation(appkit.bundles.lifecycle.mp)
      implementation(appkit.ktor.client.darwin)
      implementation(libs.ktor.network)
      implementation(appkit.multiplatform.settings)
      implementation(appkit.bundles.room.mp)
      implementation(appkit.appkit.encrypted.database)
    }
  }
}
