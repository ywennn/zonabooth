import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.ksp)
}

/**
 * Supabase configuration is read from local.properties, which is gitignored
 * (see .gitignore). Nothing secret is ever committed or hardcoded:
 *
 *   SUPABASE_URL=https://<project>.supabase.co
 *   SUPABASE_ANON_KEY=<anon/publishable key>
 *
 * Only the anon key belongs in the app. A service-role/admin key must never be
 * placed here or anywhere else in the APK (SRS section 5.3, backend-sync skill).
 *
 * When the values are absent the app builds normally and runs fully offline:
 * the remote adapter stays disabled instead of crashing.
 */
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        file.inputStream().use { stream -> load(stream) }
    }
}

fun localOrEmpty(key: String): String = (localProperties.getProperty(key) ?: "").trim()

val supabaseUrl: String = localOrEmpty("SUPABASE_URL")
val supabaseAnonKey: String = localOrEmpty("SUPABASE_ANON_KEY")

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_11
    }
}
dependencies {
    implementation(project(":shared"))

    implementation(libs.androidx.activity.compose)
    // ViewModel + lifecycle-aware state collection for the visitor/operator flow.
    // Same multiplatform artifacts :shared already depends on (libs.versions.toml
    // androidx-lifecycle), declared here too because MainActivity creates the
    // ViewModel and collectAsStateWithLifecycle lives in the runtime artifact.
    implementation(libs.androidx.lifecycle.viewmodelCompose)
    implementation(libs.androidx.lifecycle.runtimeCompose)

    implementation(libs.compose.uiToolingPreview)
    debugImplementation(libs.compose.uiTooling)

    // Data layer — Room + DataStore + WorkManager. These live in :androidApp
    // (not :shared) because Room/KSP on the KMP `androidMain` source set would
    // also compile commonMain and break on `expect/actual`. Domain contracts
    // stay in :shared; only their implementations live here.
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)
    implementation(libs.datastore.preferences)
    implementation(libs.work.runtime)

    // Image processing + built-in camera adapter (ARCHITECTURE_SESSION step 5).
    // exifinterface: honour capture orientation when compositing the final JPG.
    // camerax: controls the tablet's built-in camera only; it never controls a
    // DSLR (AGENTS.md).
    implementation(libs.exifinterface)
    implementation(libs.camerax.core)
    implementation(libs.camerax.camera2)
    implementation(libs.camerax.lifecycle)
}

android {
    namespace = "com.example.androw"
    compileSdk {
        version = release(libs.versions.android.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
        }
    }

    defaultConfig {
        applicationId = "com.example.androw"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"

        // Injected from local.properties (gitignored). Empty when not configured,
        // which keeps the app fully functional offline.
        buildConfigField("String", "SUPABASE_URL", "\"$supabaseUrl\"")
        buildConfigField("String", "SUPABASE_ANON_KEY", "\"$supabaseAnonKey\"")
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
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
    buildFeatures {
        compose = true
        buildConfig = true
    }
}
