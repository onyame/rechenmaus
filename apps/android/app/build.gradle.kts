import java.util.Properties

// Release-Schlüssel aus keystore.properties (nicht versioniert, siehe Dokumentation Schritt 36).
// Fehlt die Datei, bleibt der Release-Build unsigniert.
val keystoreEigenschaften = Properties().apply {
    val datei = rootProject.file("keystore.properties")
    if (datei.exists()) datei.inputStream().use { load(it) }
}

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "net.andreas_schreiber.rechenmaus"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "net.andreas_schreiber.rechenmaus"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "0.1.0"
    }

    signingConfigs {
        if (keystoreEigenschaften.isNotEmpty()) {
            create("veroeffentlichung") {
                storeFile = rootProject.file(keystoreEigenschaften.getProperty("storeFile"))
                storePassword = keystoreEigenschaften.getProperty("storePassword")
                keyAlias = keystoreEigenschaften.getProperty("keyAlias")
                keyPassword = keystoreEigenschaften.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            if (keystoreEigenschaften.isNotEmpty()) {
                signingConfig = signingConfigs.getByName("veroeffentlichung")
            }
        }
    }

    buildFeatures {
        compose = true
    }

    // Sprache der App für Android 13+ (App-Sprache in den Einstellungen); Grundlage: res/resources.properties
    androidResources {
        generateLocaleConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.serialization.json)
}

// Gemeinsame Testfälle aller Plattformen: Änderungen daran sollen die Tests neu starten.
tasks.withType<Test>().configureEach {
    inputs.dir("../../../shared/inhalte/testfaelle")
}
