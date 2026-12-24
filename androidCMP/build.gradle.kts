import java.util.Properties

plugins {
  alias(appkit.plugins.android.application)
  alias(appkit.plugins.compose.multiplatform)
  alias(appkit.plugins.compose.compiler)
  alias(appkit.plugins.kotlin.serialization)
  alias(appkit.plugins.ksp)
  alias(appkit.plugins.baselineprofile)
  alias(libs.plugins.screenshot)
}

// Compose HotSwan hot reload is opt-in (-Photswan=true): it rewrites ~1500 debug methods and its
// interpreter crashes on API 37 and in layoutlib screenshot rendering, so normal builds leave it
// out.
if (providers.gradleProperty("hotswan").orNull == "true") {
  apply(plugin = "com.github.skydoves.compose.hotswan.compiler")
}

kotlin { jvmToolchain(21) }

// Release signing, from the untracked secret.properties at the repo root. Without it the release
// build is left unsigned rather than failing.
val signingProps =
  Properties().apply {
    rootProject.file("secret.properties").takeIf { it.exists() }?.inputStream()?.use(::load)
  }

// One APK per ABI; bundle tasks turn splits off (Play splits the .aab itself).
val enableAbiSplits =
  providers
    .gradleProperty("enableAbiSplits")
    .map { it.toBoolean() }
    .orElse(gradle.startParameter.taskNames.none { it.contains("bundle", ignoreCase = true) })
    .get()

android {
  experimentalProperties["android.experimental.enableScreenshotTest"] = true
  namespace = libs.versions.nameSpace.get()
  compileSdk {
    version =
      release(libs.versions.compileSdk.get().toInt()) {
        minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
      }
  }
  buildToolsVersion = libs.versions.buildTools.get()

  defaultConfig {
    minSdk = libs.versions.minSdk.get().toInt()
    targetSdk = libs.versions.targetSdk.get().toInt()
    versionCode = libs.versions.versionCode.get().toInt()
    versionName = libs.versions.versionName.get()

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

    // No phones run 32-bit x86; x86_64 stays for the emulator.
    // With ABI splits on, splits.abi picks the ABIs; AGP rejects both together.
    if (!enableAbiSplits) {
      ndk { abiFilters += listOf("arm64-v8a", "armeabi-v7a", "x86_64") }
    }
  }
  splits {
    abi {
      isEnable = enableAbiSplits
      reset()
      if (enableAbiSplits) {
        include("arm64-v8a", "armeabi-v7a", "x86_64")
        isUniversalApk = false
      }
    }
  }

  flavorDimensions += "isPlayStoreVersion"
  productFlavors {
    create("Prod") {
      dimension = "isPlayStoreVersion"
      applicationId = libs.versions.appIdProd.get()
      resValue("string", "app_name", libs.versions.releaseAppName.get())
      // Google Play updates this build: no self-updater, no install permission.
    }
    create("Dev") {
      dimension = "isPlayStoreVersion"
      applicationId = "${libs.versions.appIdProd.get()}.debug"
      resValue("string", "app_name", "${libs.versions.releaseAppName.get()} [D]")
      matchingFallbacks += "Prod"
    }
    // The GitHub Releases APK: same app as Prod, updates itself from the latest GitHub release.
    create("Git") {
      dimension = "isPlayStoreVersion"
      applicationId = libs.versions.appIdProd.get()
      resValue("string", "app_name", libs.versions.releaseAppName.get())
      matchingFallbacks += "Prod"
    }
  }
  buildFeatures {
    resValues = true
    buildConfig = true
  }
  signingConfigs {
    create("release") {
      signingProps.getProperty("storeFile")?.let { storeFile = file(it) }
      storePassword = signingProps.getProperty("storePassword")
      keyAlias = signingProps.getProperty("keyAlias")
      keyPassword = signingProps.getProperty("keyPassword")
    }
  }
  buildTypes {
    getByName("release") {
      isMinifyEnabled = true
      isShrinkResources = true
      vcsInfo { include = false }
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      if (signingProps.getProperty("storeFile") != null) {
        signingConfig = signingConfigs.getByName("release")
      }
    }
    // Minified like release but installable without secret.properties: what :baselineprofile
    // generates against and measures. Same app id as release.
    create("benchmark") {
      initWith(getByName("release"))
      matchingFallbacks += listOf("release")
      signingConfig = signingConfigs.getByName("debug")
      isDebuggable = false
    }
  }
  androidResources { localeFilters += listOf("en") }
  dependenciesInfo {
    includeInApk = false
    includeInBundle = false
  }
  packaging {
    // DebugProbesKt.bin is only read by the coroutines debug agent, which the app never attaches.
    resources {
      excludes +=
        listOf(
          "/META-INF/{AL2.0,LGPL2.1}",
          "DebugProbesKt.bin",
          "kotlin-tooling-metadata.json",
          "META-INF/native-image/**",
          "META-INF/third_party_licenses/**",
        )
    }
  }
  testOptions { unitTests { isIncludeAndroidResources = true } }
}

// Profile source lives in androidCMP/src/<variant>/generated/baselineProfiles and is generated on
// demand (:androidCMP:generateBaselineProfile), never during a normal build.
baselineProfile {
  automaticGenerationDuringBuild = false
  saveInSrc = true
  mergeIntoMain = true
  dexLayoutOptimization = true
}

// Active: DevDebug, ProdRelease (Play Store) and GitRelease (GitHub Releases APK), plus
// ProdBenchmark for :baselineprofile.
androidComponents {
  beforeVariants { variant ->
    if (
      (variant.flavorName == "Dev" && variant.buildType != "debug") ||
        (variant.flavorName == "Prod" && variant.buildType == "debug") ||
        (variant.flavorName == "Git" && variant.buildType != "release")
    ) {
      variant.enable = false
    }
  }
}

dependencies {
  implementation(projects.composeApp)
  implementation(appkit.androidx.activity.compose)
  implementation(appkit.compose.foundation)
  // Keep androidx foundation on the same version as androidx.compose.ui (compose-ui).
  implementation(appkit.androidx.compose.foundation)
  implementation(appkit.androidx.compose.ui.tooling.preview)
  implementation(appkit.koin.android)
  implementation(appkit.ktor.client.okhttp)
  implementation(appkit.multiplatform.settings)
  implementation(appkit.play.services.code.scanner)
  implementation(appkit.compose.components.resources)
  implementation(appkit.room3.runtime.mp)
  implementation(appkit.appkit.encrypted.database)
  implementation(appkit.androidx.appfunctions)
  implementation(appkit.androidx.profileinstaller)
  implementation(appkit.androidx.splashscreen)
  // AppKit LAN helpers (Android 17+ local network permission).
  implementation(appkit.appkit.lan.discovery)
  // AppKit self-updater installer: sideloaded builds only, never Prod (Google Play).
  "DevImplementation"(appkit.appkit.updater.android.installer)
  "GitImplementation"(appkit.appkit.updater.android.installer)
  "baselineProfile"(projects.baselineprofile)
  ksp(appkit.androidx.appfunctions.compiler)

  // Testing
  androidTestImplementation(appkit.junit)
  androidTestImplementation(appkit.androidx.junit)
  androidTestImplementation(appkit.androidx.compose.ui.test.junit4)
  debugImplementation(appkit.bundles.debug)

  screenshotTestImplementation(appkit.screenshot.validation.api)
  screenshotTestImplementation(appkit.androidx.compose.ui.tooling)
  screenshotTestImplementation(appkit.bundles.compose.mp)
  screenshotTestImplementation(appkit.koin.compose.mp)
}

// Align every androidx.compose artifact (incl. those CMP 1.13 pulls transitively) to the Android
// Compose alpha, matching :composeApp's Android-only alignment. This module is Android-only.
val androidComposeVersion = appkit.versions.compose.ui.get()

configurations.configureEach {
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

// Rendering every screenshot preview needs more than the test JVM's 512 MB default.
tasks.withType<Test>().configureEach { maxHeapSize = "2g" }
