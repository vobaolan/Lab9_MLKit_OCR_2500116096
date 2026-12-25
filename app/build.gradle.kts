plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "vn.edu.vlsc.lab9"
    compileSdk = 37

    defaultConfig {
        applicationId = "vn.edu.vlsc.lab9"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.constraintlayout)
}
