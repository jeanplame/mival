plugins {
    alias(libs.plugins.androidApp)
    alias(libs.plugins.kotlinSerialization)
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
    }
}

android {
    namespace = "com.example.mival"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.mival"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        
        // MultiDex requis pour les anciennes versions d'Android avec beaucoup de librairies
        multiDexEnabled = true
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
    
    // On garde les flavors pour l'instant pour ne pas casser la structure,
    // mais on va rendre Google Sign-In disponible partout.
    flavorDimensions.add("apiLevel")
    productFlavors {
        create("legacy") {
            dimension = "apiLevel"
            minSdk = 23
        }
        create("modern") {
            dimension = "apiLevel"
            minSdk = 23 // On harmonise le minSdk pour permettre le test sur tous devices
        }
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    
    buildFeatures {
        viewBinding = true
    }
    compileSdkMinor = 1
}

dependencies {
    implementation(libs.navigation.fragment.ktx)
    implementation(libs.navigation.ui.ktx)
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.4")

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.swiperefreshlayout)

    // ══════ Material Design ══════
    implementation(libs.material)

    // ══════ Androidx ══════
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.lifecycle.livedata.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
    implementation("androidx.viewpager2:viewpager2:1.0.0")
    implementation(libs.androidx.work.runtime.ktx)

    // ══════ Coroutines ══════
    implementation(libs.kotlinx.coroutines.android)

    // ══════ Supabase ══════
    implementation(platform(libs.supabase.bom))
    implementation(libs.supabase.auth.kt)
    implementation(libs.supabase.postgrest.kt)
    implementation(libs.supabase.storage.kt)
    implementation(libs.supabase.realtime.kt)
    implementation(libs.ktor.client.okhttp)
    implementation(platform(libs.okhttp.bom))
    implementation(libs.okhttp)

    // ══════ Google Sign-In via Credential Manager ══════
    // ✅ Déplacé en 'implementation' pour être disponible partout
    implementation("androidx.credentials:credentials:1.5.0-rc01")
    implementation("androidx.credentials:credentials-play-services-auth:1.5.0-rc01")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")

    // ══════ Image loading ══════
    implementation("io.coil-kt:coil:2.7.0")

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
