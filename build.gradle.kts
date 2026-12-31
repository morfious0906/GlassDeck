buildscript {
    val agpVersion = "8.7.0"
    val kotlinVersion = "2.0.21"

    extra["composeBomVersion"] = "2024.10.00"
    extra["agpVersion"] = agpVersion
    extra["kotlinVersion"] = kotlinVersion
    extra["coroutinesVersion"] = "1.8.1"
    extra["lifecycleVersion"] = "2.8.4"
    extra["datastoreVersion"] = "1.1.4"
    extra["material3Version"] = "1.3.1"
    extra["accompanistVersion"] = "0.32.0"
    extra["coilVersion"] = "2.7.0"

    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        classpath("com.android.tools.build:gradle:$agpVersion")
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:$kotlinVersion")
    }
}

tasks.register("clean", Delete::class) {
    delete(rootProject.layout.buildDirectory)
}
 plugins {
    id("com.android.application") version "8.7.0" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
}

tasks.register("clean", Delete::class) {
    delete(rootProject.layout.buildDirectory)
}
 plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
 }
 
