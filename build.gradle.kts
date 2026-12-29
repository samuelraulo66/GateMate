// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
  alias(libs.plugins.android.application) apply false
  alias(libs.plugins.kotlin.compose) apply false
  alias(libs.plugins.google.devtools.ksp) apply false
  alias(libs.plugins.roborazzi) apply false
  alias(libs.plugins.secrets) apply false
}

tasks.register<Copy>("copyApks") {
  from(file("app/build/outputs/apk/debug/app-debug.apk")) {
    rename { "GateMate-debug.apk" }
  }
  from(file("app/build/outputs/apk/release/app-release.apk")) {
    rename { "GateMate-release.apk" }
  }
  from(file("app/build/outputs/apk/release/app-release.apk")) {
    rename { "GateMate.apk" }
  }
  into(rootDir)
}

tasks.register<Copy>("copyApksToBuildOutputs") {
  from(file("app/build/outputs/apk/debug/app-debug.apk")) {
    rename { "app-debug.apk" }
  }
  from(file("app/build/outputs/apk/release/app-release.apk")) {
    rename { "app-release.apk" }
  }
  into(file(".build-outputs"))
}
