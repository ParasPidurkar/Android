plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.paras.coordinatorlayout"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.paras.coordinatorlayout"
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
        // XML only, no Compose. activity_main.xml -> ActivityMainBinding
        viewBinding = true
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-ktx:1.9.0")
    // Material Components: CoordinatorLayout, AppBarLayout, CollapsingToolbarLayout,
    // FloatingActionButton, Snackbar, BottomSheetBehavior (also pulls in AppCompat)
    implementation("com.google.android.material:material:1.12.0")
}
