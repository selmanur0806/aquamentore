plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.aquamentor"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.aquamentor"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {

    // TEMEL ANDROID VE UI GEREKSİNİMLERİ (Yan Menü Desteği)
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)

    // YENİ EK: SQLite (Veritabanı Kalıcılığı) ve Fragment Desteği
    implementation("androidx.sqlite:sqlite:2.4.0")
    implementation("androidx.fragment:fragment:1.6.2")
    implementation("androidx.core:core-ktx:1.9.0")




    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}