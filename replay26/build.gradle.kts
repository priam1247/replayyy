// Trosic Replay 26 library module. Plugin versions come from your root project.
plugins {
    id("com.android.library")                  // AGP 9+ (built-in Kotlin)
    id("org.jetbrains.kotlin.plugin.compose")  // same version as your Kotlin (2.5)
}

android {
    namespace = "app.trosic.ui.replay26"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }
    defaultConfig { minSdk = 26 }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("androidx.compose.foundation:foundation:1.13.1")
    implementation("androidx.compose.ui:ui:1.13.1")
    implementation("androidx.activity:activity-compose:1.13.1")
    implementation("androidx.core:core:1.19.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")
}
