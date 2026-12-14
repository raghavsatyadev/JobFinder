import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
  alias(appkit.plugins.kotlin.multiplatform)
  alias(appkit.plugins.kotlin.multiplatform.library)
  alias(appkit.plugins.kotlin.serialization)
}

kotlin {
  android {
    namespace = libs.versions.sharedModuleAndroidId.get()
    compileSdk {
      version =
        release(libs.versions.compileSdk.get().toInt()) {
          minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
        }
    }
    minSdk = libs.versions.minSdk.get().toInt()
    compilerOptions { jvmTarget.set(JvmTarget.JVM_21) }
  }

  // Same bytecode level as :server and :desktopCMP (toolchain 21), which load these classes.
  jvm { compilerOptions { jvmTarget.set(JvmTarget.JVM_21) } }

  // The iOS app (Apple silicon devices and simulators).
  iosArm64()
  iosSimulatorArm64()

  sourceSets {
    commonMain.dependencies {
      api(appkit.kotlinx.serialization.json)
      api(appkit.kotlinx.coroutines.core)
      api(appkit.ktor.client.core)
      implementation(appkit.ktor.client.content.negotiation)
      implementation(libs.ktor.client.auth)
      implementation(appkit.ktor.serialization.kotlinx.json)
      implementation(appkit.cryptography.core)
    }
    jvmMain.dependencies {
      implementation(appkit.ktor.client.okhttp)
      implementation(appkit.cryptography.provider.jdk)
    }
    androidMain.dependencies {
      implementation(appkit.ktor.client.okhttp)
      implementation(appkit.cryptography.provider.jdk)
    }
    iosMain.dependencies {
      implementation(appkit.ktor.client.darwin)
      implementation(appkit.cryptography.provider.optimal)
    }
  }

  compilerOptions { freeCompilerArgs.add("-Xexpect-actual-classes") }
}
