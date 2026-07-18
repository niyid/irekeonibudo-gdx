plugins {
    kotlin("jvm")
}

val gdxVer = (findProperty("gdxVersion") as String?) ?: "1.12.1"

dependencies {
    api("com.badlogicgames.gdx:gdx:$gdxVer")
    testImplementation(kotlin("test"))
}

sourceSets {
    main {
        kotlin.srcDirs("src/main/kotlin")
        resources.srcDirs("../assets")
    }
}

tasks.test {
    useJUnitPlatform()
}
