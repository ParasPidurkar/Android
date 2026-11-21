plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.paras.layouts"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.paras.layouts"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        // Generates a Binding class for every XML layout (activity_views.xml -> ActivityViewsBinding)
        viewBinding = true
    }

    composeOptions {
        // Must match the Kotlin version (1.9.24 -> 1.5.14)
        kotlinCompilerExtensionVersion = "1.5.14"
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.06.00"))
    // Column, Row, Box, Modifier, LazyColumn ... all come from compose "foundation" (pulled in by material3)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")

    // @Preview: see a layout in Android Studio's Split/Design view without running the app
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")

    // ConstraintLayout for the XML Views screen
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")

    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.0")
}
