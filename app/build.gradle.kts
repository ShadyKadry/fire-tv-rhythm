plugins {
    id("com.android.application")
}

android {
    namespace = "io.github.shadykadry.rhythmtv"
    compileSdk = 35

    defaultConfig {
        applicationId = "io.github.shadykadry.rhythmtv"
        minSdk = 22 // Fire OS 5 (Fire TV Stick 2nd gen) and newer
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
