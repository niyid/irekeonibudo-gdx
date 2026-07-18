plugins {
    kotlin("jvm")
    application
}

val gdxVer = (findProperty("gdxVersion") as String?) ?: "1.12.1"

dependencies {
    implementation(project(":core"))
    implementation("com.badlogicgames.gdx:gdx-backend-lwjgl3:$gdxVer")
    implementation("com.badlogicgames.gdx:gdx-platform:$gdxVer:natives-desktop")
}

application {
    mainClass.set("com.techducat.irekeonibudo.desktop.DesktopLauncherKt")
}

sourceSets {
    main {
        kotlin.srcDirs("src/main/kotlin")
        resources.srcDirs("../assets")
    }
}

tasks.named<JavaExec>("run") {
    // LWJGL3 needs to own the main thread on macOS; other platforms don't understand this flag.
    if (System.getProperty("os.name").lowercase().contains("mac")) {
        jvmArgs("-XstartOnFirstThread")
    }
}

tasks.register<Jar>("fatJar") {
    group = "build"
    description = "Builds a runnable, all-in-one desktop jar."
    archiveBaseName.set("ireke-onibudo")
    manifest {
        attributes["Main-Class"] = "com.techducat.irekeonibudo.desktop.DesktopLauncherKt"
    }
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from(sourceSets.main.get().output)
    dependsOn(configurations.runtimeClasspath)
    from({
        configurations.runtimeClasspath.get().filter { it.exists() }.map { if (it.isDirectory) it else zipTree(it) }
    })
}
