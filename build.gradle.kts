plugins {
    alias(libs.plugins.android.library)
}

group = "com.zelgius.dailyworker"

android {
    namespace = "com.zelgius.dailyworker"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        minSdk = 24

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

}

dependencies {
    implementation(libs.kotlinx.datetime)
    api(libs.androidx.work.runtime.ktx)
}