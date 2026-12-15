plugins {
    alias(libs.plugins.android.application)
    // KSP generálja a Room DAO-k implementációját.
    // Az AGP 9 beépített Kotlin-támogatása miatt nem kell külön kotlin-android plugin.
    alias(libs.plugins.ksp)
}

android {
    namespace = "hu.assignment.shopping"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "hu.assignment.shopping"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity)
    implementation(libs.material)
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // Room adatbázis
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
}
