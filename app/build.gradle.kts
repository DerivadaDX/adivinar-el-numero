plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "derivadadx.adivinarelnumero"
    compileSdk = 36

    defaultConfig {
        applicationId = "derivadadx.juegodelnumero"
        minSdk = 23
        targetSdk = 36
        versionCode = 5
        versionName = "1.1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }
}

dependencies {
    implementation(libs.androidx.appcompat)

    testImplementation(libs.androidx.test.core)
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
}
