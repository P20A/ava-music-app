buildscript {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    dependencies {
        classpath("com.google.dagger:hilt-android-gradle-plugin:2.52")
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:1.9.24")
        classpath("org.jetbrains.kotlin:kotlin-serialization:1.9.24")
        classpath("com.android.tools.build:gradle:8.5.0")
    }
}

plugins {
    id("com.android.application") version "8.5.0" apply false
    id("com.android.library") version "8.5.0" apply false
    id("org.jetbrains.kotlin.android") version "1.9.24" apply false
    id("org.jetbrains.kotlin.multiplatform") version "1.9.24" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "1.9.24" apply false
    id("com.google.dagger.hilt.android") version "2.52" apply false
}

allprojects {
    group = "ir.avamusic"
    version = "1.0.0"
}

// Version constants accessible to subprojects
extra["composeCompilerVersion"] = "1.5.14"
extra["composeBomVersion"] = "2024.09.00"
extra["kotlinVersion"] = "1.9.24"
extra["hiltVersion"] = "2.52"
extra["coroutinesVersion"] = "1.8.0"
extra["lifecycleVersion"] = "2.7.0"
extra["roomVersion"] = "2.6.1"
extra["retrofitVersion"] = "2.11.0"
extra["okhttpVersion"] = "4.12.0"
extra["coilVersion"] = "2.6.0"
extra["navigationVersion"] = "2.7.7"
extra["datastoreVersion"] = "1.0.0"
extra["workManagerVersion"] = "2.9.0"
extra["media3Version"] = "1.5.0"
extra["mockkVersion"] = "1.13.12"
extra["junitVersion"] = "4.13.2"
extra["junitJupiterVersion"] = "5.10.2"
extra["truthVersion"] = "1.1.5"
extra["espressoVersion"] = "3.5.1"
extra["composeUiTestVersion"] = "1.5.14"
extra["activityVersion"] = "1.9.0"
extra["fragmentVersion"] = "1.6.2"
extra["materialVersion"] = "1.12.0"
extra["coreKtxVersion"] = "1.13.0"
extra["constraintLayoutVersion"] = "2.1.4"
extra["jsonVersion"] = "1.6.3"
extra["accompanistVersion"] = "0.32.0"
extra["splashScreenVersion"] = "1.0.1"
extra["pagingVersion"] = "3.2.1"