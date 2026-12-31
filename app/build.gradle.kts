plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
    id("jacoco")
}

android {
    namespace = "cn.hgz.gongshi"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }
    defaultConfig {
        applicationId = "cn.hgz.gongshi"
        minSdk = 24
        targetSdk = 35
        versionCode = 63
        versionName = "7.0"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    // Official signing credentials are read from environment variables or local Gradle properties;
    // never commit the keystore or passwords into this repository.
    val releaseStore = System.getenv("GONGSHI_KEYSTORE") ?: providers.gradleProperty("GONGSHI_KEYSTORE").orNull
    val releaseStorePass = System.getenv("GONGSHI_STORE_PASSWORD") ?: providers.gradleProperty("GONGSHI_STORE_PASSWORD").orNull
    val releaseKeyAlias = System.getenv("GONGSHI_KEY_ALIAS") ?: providers.gradleProperty("GONGSHI_KEY_ALIAS").orNull
    val releaseKeyPass = System.getenv("GONGSHI_KEY_PASSWORD") ?: providers.gradleProperty("GONGSHI_KEY_PASSWORD").orNull
    val hasReleaseSigning = listOf(releaseStore, releaseStorePass, releaseKeyAlias, releaseKeyPass)
        .all { !it.isNullOrBlank() }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(releaseStore!!)
                storePassword = releaseStorePass
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPass
            }
        }
    }
    buildTypes {
        debug {
            applicationIdSuffix = ".dev"
            versionNameSuffix = "-dev"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfigs.findByName("release")?.let { signingConfig = it }
        }
    }
    packaging {
        resources.excludes += setOf("/META-INF/{AL2.0,LGPL2.1}")
    }
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    implementation(project(":engine"))
    implementation(project(":glassnav"))
    implementation("androidx.room:room-runtime:2.8.5")
    implementation("androidx.room:room-ktx:2.8.5")
    ksp("androidx.room:room-compiler:2.8.5")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    implementation("org.jetbrains.compose.runtime:runtime:1.13.0")
    implementation("org.jetbrains.compose.foundation:foundation:1.13.0")
    implementation("org.jetbrains.compose.ui:ui:1.13.0")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("io.github.kyant0:backdrop:2.0.2")
    testImplementation("junit:junit:4.13.2")
    testImplementation(kotlin("test"))
    testImplementation("org.robolectric:robolectric:4.18.1")
    testImplementation("androidx.test:core:1.7.0")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")
}

tasks.withType<Test>().configureEach {
    configure<JacocoTaskExtension> {
        isIncludeNoLocationClasses = true
        excludes = listOf("jdk.internal.*")
    }
}

tasks.register<JacocoReport>("jacocoDebugUnitTestReport") {
    dependsOn("testDebugUnitTest")
    reports {
        xml.required.set(true)
        html.required.set(true)
    }
    classDirectories.setFrom(
        fileTree("${layout.buildDirectory.get()}/intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes") {
            exclude(
                "**/R.class", "**/R$*.class", "**/BuildConfig.*",
                "**/cn/hgz/gongshi/data/GongshiDatabase_Impl*",
                "**/cn/hgz/gongshi/data/GongshiDao_Impl*",
                "**/cn/hgz/gongshi/data/GongshiDatabase_Impl$*",
                "**/cn/hgz/gongshi/data/GongshiDao_Impl$*",
            )
        }
    )
    sourceDirectories.setFrom(files("src/main/kotlin"))
    executionData.setFrom(fileTree(layout.buildDirectory.dir("jacoco")) { include("*.exec") })
}
