plugins { id("com.android.application") }
android {
    namespace = "id.alfatih.kantor"
    compileSdk = 35
    defaultConfig {
        applicationId = "id.alfatih.kantor"
        minSdk = 29
        targetSdk = 35
        versionCode = 3
        versionName = "0.3.0-preview"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
