plugins {
    id("com.android.application")
}

android {
    namespace = "com.example.projetws"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.projetws"
        minSdk = 26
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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")

    // Volley — requêtes HTTP (GET, POST)
    implementation("com.android.volley:volley:1.2.1")

    // Gson — désérialisation JSON → objets Java
    implementation("com.google.code.gson:gson:2.10.1")

    testImplementation("junit:junit:4.13.2")
}