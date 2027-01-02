import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
  alias(appkit.plugins.kotlin.multiplatform)
  alias(appkit.plugins.kotlin.multiplatform.library)
  alias(appkit.plugins.compose.multiplatform)
  alias(appkit.plugins.compose.compiler)
  alias(appkit.plugins.kotlin.serialization)
  alias(appkit.plugins.ksp)
  alias(appkit.plugins.room3)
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

  @OptIn(ExperimentalKotlinGradlePluginApi::class)
  applyDefaultHierarchyTemplate {
    common {
      group("nonAndroid") {
        withJvm()
        withIos()
      }
    }
  }

  sourceSets {
    androidMain.dependencies {
      implementation(appkit.androidx.compose.ui.tooling.preview)
      implementation(appkit.androidx.activity.compose)
      // Pure Android Jetpack Navigation Compose 2.10.2 (SeekableTransitionState predictive back).
      implementation(appkit.bundles.navigation)
      implementation(appkit.androidx.compose.animation)
    }

    val nonAndroidMain by getting {
      dependencies {
        // Multiplatform Navigation Compose 2.10.0 strictly for Desktop (JVM) and iOS.
        implementation(appkit.navigation.compose.mp)
      }
    }

    commonMain.dependencies {
      api(projects.shared)
      // Local, opt-in crash and bug reports; api so the app modules can initialize and host it.
      api(appkit.bundles.appkit.diagnostics)
      implementation(appkit.bundles.appkit.theme)
      // Self-updater API + dialog (Play-clean); the APK installer is androidCMP Dev/Git only.
      api(appkit.bundles.appkit.updater.play.clean)
      // IconTooltip, zero-hack shared elements (:ui-nav), motion; api so desktopCMP sees them too.
      api(appkit.bundles.appkit.ui)
      api(appkit.bundles.appkit.energy)
      implementation(appkit.appkit.onboarding)
      implementation(appkit.bundles.compose.mp)
      implementation(appkit.bundles.koin.mp)
      implementation(appkit.bundles.lifecycle.mp)
      implementation(appkit.compose.adaptive.mp)
      implementation(appkit.compose.material3.adaptive.navigation.suite.mp)
      implementation(appkit.kotlinx.collections.immutable)
      implementation(libs.markdown.renderer.m3)
      implementation(appkit.reorderable)
      implementation(libs.atomicfu)
      implementation(appkit.bundles.coil.mp)
      implementation(libs.qrose)
      implementation(appkit.multiplatform.settings.no.arg)
      implementation(appkit.room3.runtime.mp)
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
  androidRuntimeClasspath(appkit.androidx.compose.ui.tooling)
  add("kspAndroid", appkit.room3.compiler.mp)
  add("kspJvm", appkit.room3.compiler.mp)
  add("kspIosArm64", appkit.room3.compiler.mp)
  add("kspIosSimulatorArm64", appkit.room3.compiler.mp)
}

// Android only: CMP 1.13 pulls androidx.compose 1.13 on Android; lift it to the 1.14 alpha that
// Navigation 3 1.3 and SeekToTarget need. Desktop (jvm*), iOS (ios*), common/metadata and ksp
// configurations are never touched, so they stay strictly on CMP 1.13.
val androidComposeVersion = appkit.versions.compose.ui.get()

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
