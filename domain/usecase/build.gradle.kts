plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.serialization")
}

group = "ir.avamusic.domain"
version = "1.0.0"

android {
    namespace = "ir.avamusic.domain.usecase"
    compileSdk = 37
    buildToolsVersion = "36.0.0"

    defaultConfig {
        minSdk = 24
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
        freeCompilerArgs += listOf(
            "-Xopt-in=kotlin.RequiresOptIn",
            "-Xopt-in=kotlinx.coroutines.ExperimentalCoroutinesApi"
        )
    }
}

group = "ir.avamusic.domain"
version = "1.0.0"

dependencies {
    implementation(project(":core:common"))
    implementation(project(":domain:model"))
    implementation(project(":domain:repository"))
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.0")
}

group = "ir.avamusic.domain"
version = "1.0.0"
