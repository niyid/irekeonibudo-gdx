// Root build file. Each module (core/desktop/android) applies only the plugins it needs;
// versions are declared once here (and in gradle.properties) so every module stays in sync.
plugins {
    id("org.jetbrains.kotlin.jvm") version "1.9.24" apply false
    id("org.jetbrains.kotlin.android") version "1.9.24" apply false
    id("com.android.application") version "8.3.2" apply false
}

allprojects {
    repositories {
        mavenCentral()
        google()
        maven { url = uri("https://oss.sonatype.org/content/repositories/snapshots/") }
    }
}
