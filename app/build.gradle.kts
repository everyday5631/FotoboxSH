plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Version aus der CI: Build-Nummer (GitHub-Lauf) und Commit; lokal ohne CI = 1 / «lokal».
val runNumber = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 1
// Release-Workflow: Versionsname (aus dem Tag) und Versionscode koennen von aussen vorgegeben werden.
val appVersion = System.getenv("APP_VERSION")?.takeIf { it.isNotBlank() } ?: "0.1.$runNumber"
val appVersionCode = System.getenv("APP_VERSION_CODE")?.toIntOrNull() ?: runNumber
val gitSha = (System.getenv("APP_SHA") ?: System.getenv("GITHUB_SHA"))?.take(7) ?: "lokal"

android {
    namespace = "ch.sonnhalde.fotobox"
    compileSdk = 34

    defaultConfig {
        applicationId = "ch.sonnhalde.fotobox"
        // API 29+: Dateien koennen ohne Speicher-Berechtigung per MediaStore in "Downloads" gespeichert werden.
        minSdk = 29
        targetSdk = 34
        versionCode = appVersionCode
        versionName = appVersion
        buildConfigField("String", "GIT_SHA", "\"$gitSha\"")
    }

    // Fester Debug-Schluessel (nicht geheim): jeder CI-Build ist gleich signiert, daher laesst sich ein
    // neuer Build direkt ueber die installierte App installieren, ohne vorher zu deinstallieren.
    signingConfigs {
        getByName("debug") {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    // Release-Schluessel kommt nur aus der Umgebung (Workflow release-signed.yml), nie aus dem Repository.
    // Ohne diese Variablen bleibt die Variante release unsigniert (lokal/CI-Pruefung baut weiter Debug).
    val releaseStoreFile = System.getenv("RELEASE_STORE_FILE")?.takeIf { it.isNotBlank() }
    if (releaseStoreFile != null) {
        signingConfigs {
            create("release") {
                storeFile = file(releaseStoreFile)
                storePassword = System.getenv("RELEASE_STORE_PASSWORD")
                keyAlias = System.getenv("RELEASE_KEY_ALIAS") ?: "sonnhalde-fotobox"
                keyPassword = System.getenv("RELEASE_STORE_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            isDebuggable = false
            if (releaseStoreFile != null) signingConfig = signingConfigs.getByName("release")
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
        buildConfig = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.06.00")
    implementation(composeBom)
    implementation("androidx.activity:activity-compose:1.9.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.4")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")

    val camerax = "1.3.4"
    implementation("androidx.camera:camera-core:$camerax")
    implementation("androidx.camera:camera-camera2:$camerax")
    implementation("androidx.camera:camera-lifecycle:$camerax")
    implementation("androidx.camera:camera-view:$camerax")
    implementation("androidx.print:print:1.0.0")

    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.google.zxing:core:3.5.3")
    // Hintergrund hinter Personen ersetzen: Modell steckt in der App, laeuft ohne Internet auf dem Tablet.
    implementation("com.google.mlkit:segmentation-selfie:16.0.0-beta6")
    // Haar-Erkennung (Modell hair_segmenter.tflite in assets/models/), direkt mit TensorFlow Lite.
    implementation("org.tensorflow:tensorflow-lite:2.17.0")
}
