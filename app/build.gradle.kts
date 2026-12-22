plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.c3.app"
    compileSdk = 35

    defaultConfig {
        // What users and Android see. (The internal code package, `namespace` above, is separate and can be renamed later.)
        applicationId = "dev.likhins.c3"
        minSdk = 28
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0-beta"
    }

    // Release signing comes from environment variables (the release workflow fills them from repository
    // secrets; see docs/RELEASING.md). Without them (local builds, contributors) the release build falls back to the
    // debug key: fine for testing, never for publishing.
    val keystorePath: String? = System.getenv("C3_KEYSTORE_PATH")
    signingConfigs {
        if (keystorePath != null) {
            create("release") {
                storeFile = file(keystorePath)
                storePassword = System.getenv("C3_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("C3_KEY_ALIAS")
                keyPassword = System.getenv("C3_KEY_PASSWORD")
            }
        }
    }
    lint { checkReleaseBuilds = false }

    buildTypes {
        release {
            // R8 makes Compose noticeably smoother. If a release build ever misbehaves, set this to false.
            isMinifyEnabled = true
            signingConfig = signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
    packaging { resources.excludes += "/META-INF/{AL2.0,LGPL2.1}" }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // Room is wired now; entities/DAOs arrive in Phase 3+.
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    testImplementation(libs.junit)
}
