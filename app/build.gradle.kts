plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.glitchtodo"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.glitchtodo"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        // Set ACCOUNTABILITY_BASE_URL in local gradle.properties or CI for your HTTPS backend.
        buildConfigField("String", "ACCOUNTABILITY_BASE_URL", "\"${providers.gradleProperty("ACCOUNTABILITY_BASE_URL").orElse("").get()}\"")
    }
    buildFeatures { buildConfig = true }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    implementation(libs.room.runtime)
    annotationProcessor(libs.room.compiler)
    implementation(libs.recyclerview)
    implementation(libs.lifecycle.livedata)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}
