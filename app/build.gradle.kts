plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
    alias(libs.plugins.androidx.navigation.safeargs)
    id("kotlin-parcelize")
    alias(libs.plugins.detekt)
}

// Reads a per-flavor secret from local.properties, falling back to an environment
// variable, then to an empty string with a configuration-time warning. Unlike the
// release signing config below (which fails the build fast), this is soft-fail:
// BASE_API_KEY/PSGC_AUTH are needed by every build variant including debug, so a
// fresh clone without them configured should still build and run unit tests - see
// docs/guide/troubleshooting.md.
fun secretProperty(props: java.util.Properties, key: String): String {
    val value = props.getProperty(key) ?: System.getenv(key)
    if (value.isNullOrBlank()) {
        println(
            "WARNING: '$key' is not set in local.properties or the environment - " +
                    "BuildConfig.$key will be empty for this build. See docs/guide/troubleshooting.md."
        )
        return ""
    }
    return value
}

// Single place to rebrand the app name (APK output file name + launcher label placeholders).
val appDisplayName = "Article App"

android {
    namespace = "com.example.articleapp"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.articleapp"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Read once and reused by both the release signing config and the per-flavor
    // secrets below.
    val localProperties = com.android.build.gradle.internal.cxx.configure.gradleLocalProperties(rootDir, providers)

    signingConfigs {
        getByName("debug")
        create("release") {
            val lp = localProperties

            val ksPath = lp.getProperty("keystoreFile") ?: System.getenv("KEYSTORE_FILE")
            val ksPass = lp.getProperty("storePassword") ?: System.getenv("STORE_PASSWORD")
            val alias  = lp.getProperty("keyAlias") ?: System.getenv("KEY_ALIAS")
            val keyPass= lp.getProperty("keyPassword") ?: System.getenv("KEY_PASSWORD")

            if (ksPath.isNullOrBlank() || ksPass.isNullOrBlank() || alias.isNullOrBlank() || keyPass.isNullOrBlank()) {
                throw GradleException("Missing release signing properties. Define keystoreFile, storePassword, keyAlias, keyPassword in local.properties or env.")
            }

            val f = file(ksPath)
            if (!f.exists()) {
                throw GradleException("Keystore file not found at: $ksPath")
            }

            storeFile = f
            storePassword = ksPass
            keyAlias = alias
            keyPassword = keyPass
        }
    }

    buildTypes {
        release {
            isDebuggable = false
            isMinifyEnabled = true
            isShrinkResources = true
            // Always use the release signing config for all release variants (dev/alpha/prod)
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
        debug {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    // Make Java and Kotlin targets consistent
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    kotlinOptions {
        jvmTarget = "21"
    }

    // Optional: ensure the toolchain is Java 21 on all machines/CI
    kotlin {
        jvmToolchain(21)
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }

    applicationVariants.all {
        val appName = "Article App"
        val flavor = if (flavorName.isNullOrBlank()) "noflavor" else flavorName
        val verName = versionName
        val bt = buildType.name

        outputs.all {
            if (this is com.android.build.gradle.api.ApkVariantOutput) {
                this.outputFileName = "$appName-$verName-$flavor-$bt.apk"
            }
        }
    }


    flavorDimensions += "env"
    productFlavors {
        create("dev") {
            dimension = "env"
            isDefault = true
            applicationIdSuffix = ".dev"
            manifestPlaceholders["appName"] = "Dev - $appDisplayName"

            buildConfigField("String", "BASE_URL", "\"https://androidtest.ziademo.com\"")
            buildConfigField("String", "BASE_TEST_URL", "\"https://androidtest.ziademo.com\"")

            buildConfigField("String", "BASE_API_KEY", "\"${secretProperty(localProperties, "BASE_API_KEY_DEV")}\"")
            buildConfigField("String", "PSGC_URL", "\"https://psgc.ziademo.com/\"")
            buildConfigField("String", "PSGC_AUTH", "\"${secretProperty(localProperties, "PSGC_AUTH_DEV")}\"")
        }
        create("alpha") {
            dimension = "env"
            applicationIdSuffix = ".alpha"
            manifestPlaceholders["appName"] = "Alpha - $appDisplayName"
            buildConfigField("String", "BASE_URL", "\"https://androidtest.ziademo.com\"")
            buildConfigField("String", "BASE_TEST_URL", "\"https://cyn-initial-server-impan.ondigitalocean.app/\"")
            buildConfigField("String", "BASE_API_KEY", "\"${secretProperty(localProperties, "BASE_API_KEY_ALPHA")}\"")
            buildConfigField("String", "PSGC_URL", "\"https://psgc.ziapay.ph/\"")
            buildConfigField("String", "PSGC_AUTH", "\"${secretProperty(localProperties, "PSGC_AUTH_ALPHA")}\"")
        }
        create("prod") {
            dimension = "env"
            manifestPlaceholders["appName"] = "$appDisplayName v${defaultConfig.versionName}"
            buildConfigField("String", "BASE_URL", "\"https://androidtest.ziademo.com\"")
            buildConfigField("String", "BASE_TEST_URL", "\"https://cyn-initial-server-impan.ondigitalocean.app/\"")
            buildConfigField("String", "BASE_API_KEY", "\"${secretProperty(localProperties, "BASE_API_KEY_PROD")}\"")
            buildConfigField("String", "PSGC_URL", "\"https://psgc.ziademo.com/\"")
            buildConfigField("String", "PSGC_AUTH", "\"${secretProperty(localProperties, "PSGC_AUTH_PROD")}\"")
        }
    }
}

configurations.configureEach {
    resolutionStrategy {
        force("junit:junit:4.13.2")
    }
}

detekt {
    buildUponDefaultConfig = true
    config.setFrom(files("$rootDir/detekt.yml"))
    baseline = file("$rootDir/detekt-baseline.xml")
}


dependencies {
    // Optional: reinforce via constraints (helps Gradle pick the right version on all classpaths)
    constraints {
        testImplementation(libs.junit)
    }

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.turbine)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    implementation(libs.facebook.shimmer)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    // Removed: implementation(libs.javapoet)
    // If you really need JavaPoet for compile-time utilities (not runtime), prefer:
    // compileOnly(libs.javapoet)

    // Coil
    implementation(libs.coil)

    // Retrofit + OkHttp
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)

    implementation(libs.androidx.security.crypto)

    implementation(libs.datastore.prefs)      // Option B
    implementation(libs.tink.android)
    implementation(libs.kotlinx.coroutines.android)

    implementation(libs.moshi)
    implementation(libs.moshi.kotlin)

    // Retrofit Moshi converter
    implementation(libs.retrofit.converter.moshi)

    implementation(libs.materialtoast)

    implementation(libs.androidx.fragment.ktx)

    implementation(libs.androidx.swiperefreshlayout)


    // ml kit
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    implementation(libs.androidx.camera.video)
    implementation(libs.androidx.camera.extensions)
    implementation(libs.mlkit.barcode.scanning)
    implementation(libs.mlkit.text.recognition)

    //room
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    implementation(libs.ucrop)
    ksp(libs.room.compiler)

    implementation(libs.signature.pad)
    implementation(libs.mlkit.face.detection)
    implementation(libs.kotlinx.coroutines.play.services)

    // Navigation
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)

    implementation(libs.androidx.core.splashscreen)

}