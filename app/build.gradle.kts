import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.MapZ.app"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.MapZ.app"
        minSdk = 26
        targetSdk = 37
        versionCode = 19
        versionName = "1.2.11"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Podpis wersji do Sklepu Play: dane klucza wysyłkowego czytane z pliku keystore.properties (leży obok build.gradle.kts
    // projektu głównego i NIE trafia do repozytorium). Bez tego pliku budowanie release daje paczkę niepodpisaną.
    val keystoreProps = Properties().apply {
        val f = rootProject.file("keystore.properties")
        if (f.exists()) f.inputStream().use { load(it) }
    }
    signingConfigs {
        if (keystoreProps.getProperty("storeFile") != null) {
            create("upload") {
                storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            // Obok wersji ze Sklepu (ta sama nazwa pakietu, inny podpis) da się zainstalować wersję testową bez kasowania danych
            applicationIdSuffix = ".debug"
        }
        release {
            signingConfigs.findByName("upload")?.let { signingConfig = it }
            // Optymalizacja wyłączona: psuła Android Auto i część bibliotek w wersji release
            optimization {
                enable = false
            }
        }
        // „Szybka” wersja do jazdy: to ta sama wersja testowa (podpisana kluczem debug, bez R8),
        // tylko bez trybu debugowania. Telefon kompiluje ją w pełni, więc mapa i animacje są płynniejsze.
        // Instaluje się na miejsce zwykłej wersji (te same dane i ustawienia).
        create("fast") {
            initWith(getByName("debug"))
            isDebuggable = false
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += listOf("debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation("androidx.compose.material:material-icons-core:1.7.8")
    implementation("androidx.car.app:app:1.7.0")
    implementation("androidx.car.app:app-projected:1.7.0")
    implementation("org.maplibre.gl:android-sdk:13.7.1")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
