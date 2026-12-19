plugins {
  alias(appkit.plugins.kotlin.jvm)
  alias(appkit.plugins.kotlin.serialization)
  alias(appkit.plugins.ksp)
  alias(appkit.plugins.room3)
}

kotlin { jvmToolchain(21) }

room3 { schemaDirectory("$projectDir/schemas") }

dependencies {
  api(projects.shared)

  api(appkit.room3.runtime.mp)
  implementation(appkit.room.sqlite.bundled.mp)
  implementation(appkit.appkit.encrypted.database)
  ksp(appkit.room3.compiler.mp)

  implementation(libs.bundles.ktor.server)
  implementation(appkit.ktor.serialization.kotlinx.json)
  implementation(appkit.ktor.client.core)
  implementation(appkit.ktor.client.okhttp)
  implementation(libs.jsoup)
  implementation(libs.pdfbox)
  implementation(libs.flexmark.html2md)
  implementation(libs.cron.utils)
  implementation(libs.logback.classic)
}
