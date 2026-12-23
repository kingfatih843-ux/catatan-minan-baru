plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "id.alfatih.kantor"
    compileSdk = 35
    defaultConfig {
        applicationId = "id.alfatih.kantor"
        minSdk = 29
        targetSdk = 35
        versionCode = 4
        versionName = "0.3.1-preview"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
