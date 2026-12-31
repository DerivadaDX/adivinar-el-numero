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

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        release {
            optimization {
                enable = true
            }
        }
    }

    lint {
        warningsAsErrors = true
        // Avisan que salió una versión nueva: no tienen que hacer fallar CI sin que cambie el código.
        informational +=
            listOf("AndroidGradlePluginVersion", "GradleDependency", "NewerVersionAvailable", "OldTargetApi")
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
