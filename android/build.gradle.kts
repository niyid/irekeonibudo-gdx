plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val gdxVer = (findProperty("gdxVersion") as String?) ?: "1.12.1"

android {
    namespace = "com.techducat.irekeonibudo"
    compileSdk = (findProperty("androidCompileSdk") as String?)?.toInt() ?: 34

    defaultConfig {
        applicationId = "com.techducat.irekeonibudo"
        minSdk = (findProperty("androidMinSdk") as String?)?.toInt() ?: 24
        targetSdk = (findProperty("androidTargetSdk") as String?)?.toInt() ?: 34
        versionCode = 1
        versionName = "1.0.0"

        // LibGDX ships native .so libraries per ABI; keep all four so the same APK runs everywhere.
        // For a smaller release build, split by ABI or use Android App Bundles instead.
        ndk {
            //noinspection ChromeOsAbiSupport
            abiFilters += listOf("armeabi-v7a", "arm64-v8a", "x86", "x86_64")
        }
    }

    sourceSets {
        getByName("main") {
            manifest.srcFile("AndroidManifest.xml")
            kotlin.srcDirs("src/main/kotlin")
            res.srcDirs("res")
            assets.srcDirs("../assets")
            jniLibs.srcDirs("libs")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
        debug {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    packaging {
        resources {
            excludes += "META-INF/robovm/ios/robovm.xml"
        }
    }

}

dependencies {
    implementation(project(":core"))
    implementation("com.badlogicgames.gdx:gdx-backend-android:$gdxVer")
    implementation("com.badlogicgames.gdx:gdx-platform:$gdxVer:natives-armeabi-v7a")
    implementation("com.badlogicgames.gdx:gdx-platform:$gdxVer:natives-arm64-v8a")
    implementation("com.badlogicgames.gdx:gdx-platform:$gdxVer:natives-x86")
    implementation("com.badlogicgames.gdx:gdx-platform:$gdxVer:natives-x86_64")
}
