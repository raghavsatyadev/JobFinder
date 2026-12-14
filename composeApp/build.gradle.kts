import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
  alias(libs.plugins.kotlin.multiplatform)
  alias(libs.plugins.kotlin.multiplatform.library)
  alias(libs.plugins.compose.multiplatform)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.kotlin.serialization)
  alias(libs.plugins.ksp)
  alias(libs.plugins.androidx.room3)
}

// The phone's offline copy (PhoneCacheDatabase); any client platform can keep one.
room3 { schemaDirectory("$projectDir/schemas") }

kotlin {
  android {
    namespace = libs.versions.sharedAndroidId.get()
    compileSdk {
      version =
        release(libs.versions.compileSdk.get().toInt()) {
          minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
        }
    }
    minSdk = libs.versions.minSdk.get().toInt()
    androidResources.enable = true
    compilerOptions { jvmTarget.set(JvmTarget.JVM_21) }
  }

  // Same bytecode level as :server and :desktopCMP (toolchain 21), which load these classes.
  jvm { compilerOptions { jvmTarget.set(JvmTarget.JVM_21) } }

  // The iOS app; :iosCMP builds the framework Xcode links.
  iosArm64()
  iosSimulatorArm64()

  sourceSets {
    androidMain.dependencies {
      implementation(libs.compose.ui.preview)
      implementation(libs.compose.activity)
      // Android runs the AndroidX Navigation 3 alphas and Compose 1.14 (SeekToTarget shared
      // elements); Desktop and iOS stay on the JetBrains ports in commonMain.
      implementation(libs.navigation3.ui)
      implementation(libs.navigation3.runtime)
      implementation(libs.lifecycle.viewmodel.navigation3)
      implementation(libs.compose.animation)
    }

    commonMain.dependencies {
      api(projects.shared)
      // Local, opt-in crash and bug reports; api so the app modules can initialize and host it.
      api(appkit.bundles.appkit.diagnostics)
      implementation(appkit.bundles.appkit.theme)
      // Self-updater API + dialog (Play-clean); the APK installer is androidCMP Dev/Git only.
      api(appkit.bundles.appkit.updater.play.clean)
      // IconTooltip, seekable shared elements, motion; api so desktopCMP's toolbar sees them too.
      api(appkit.bundles.appkit.ui)
      implementation(libs.bundles.compose.mp)
      implementation(libs.bundles.koin.mp)
      implementation(libs.bundles.lifecycle.mp)
      implementation(libs.bundles.navigation.mp)
      implementation(libs.kotlinx.collections.immutable)
      implementation(libs.markdown.renderer.m3)
      implementation(libs.reorderable)
      implementation(libs.atomicfu)
      implementation(libs.coil.compose.mp)
      implementation(libs.coil.network.ktor.mp)
      implementation(libs.qrose)
      implementation(libs.multiplatform.settings.no.arg)
      implementation(libs.androidx.room3.runtime)
      implementation(libs.androidx.sqlite.bundled)
    }
  }

  compilerOptions {
    freeCompilerArgs.add("-Xexpect-actual-classes")
    // AppKit's IconTooltip (TooltipBox) is experimental Material 3 API.
    optIn.add("androidx.compose.material3.ExperimentalMaterial3Api")
  }
}

compose.resources {
  packageOfResClass = "io.github.raghavsatyadev.jobfinder.resources"
  publicResClass = true
}

dependencies {
  androidRuntimeClasspath(libs.compose.ui.tooling)
  add("kspAndroid", libs.androidx.room3.compiler)
  add("kspJvm", libs.androidx.room3.compiler)
  add("kspIosArm64", libs.androidx.room3.compiler)
  add("kspIosSimulatorArm64", libs.androidx.room3.compiler)
}

// Android only: CMP 1.13 pulls androidx.compose 1.13 on Android; lift it to the 1.14 alpha that
// Navigation 3 1.3 and SeekToTarget need. Desktop (jvm*), iOS (ios*), common/metadata and ksp
// configurations are never touched, so they stay strictly on CMP 1.13.
val androidComposeVersion = libs.versions.compose.ui.get()

configurations
  .matching { it.name.startsWith("android", ignoreCase = true) }
  .configureEach {
    resolutionStrategy.eachDependency {
      val group = requested.group
      if (
        group == "androidx.compose.animation" ||
          group == "androidx.compose.foundation" ||
          group == "androidx.compose.runtime" ||
          group == "androidx.compose.ui" ||
          (group == "androidx.compose.material" && requested.name.startsWith("material-ripple"))
      ) {
        useVersion(androidComposeVersion)
        because("Android aligns androidx.compose to $androidComposeVersion")
      }
    }
  }
