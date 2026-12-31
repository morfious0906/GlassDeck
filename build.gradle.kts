buildscript {
    ext {
        composeBomVersion = "2024.10.00"
        agpVersion = "8.7.0"
        kotlinVersion = "2.0.21"
        coroutinesVersion = "1.8.1"
        lifecycleVersion = "2.8.4"
        datastoreVersion = "1.1.4"
        material3Version = "1.3.1"
        accompanistVersion = "0.32.0"
        coilVersion = "2.7.0"
    }
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    dependencies {
        classpath("com.android.tools.build:gradle:$agpVersion")
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:$kotlinVersion")
    }
}

allprojects {
    repositories {
        google()
        mavenCentral()
    }
}

tasks.register("clean", Delete::class) {
    delete(rootProject.buildDir)
}