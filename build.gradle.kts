// build.gradle.kts (Article App)
// Top-level build file where you can add configuration options common to all subprojects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt.android) apply false
    alias(libs.plugins.androidx.navigation.safeargs) apply false
    alias(libs.plugins.detekt) apply false
    //id("com.android.application") version "9.1.1" apply false
    //id("com.google.devtools.ksp") version "2.2.10" apply false
    //id("androidx.navigation.safeargs.kotlin") version "2.10.2" apply false
}


