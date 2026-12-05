plugins {
    `java-library`
    `maven-publish`
    id("net.neoforged.moddev")
}

val minecraftVersion: String by project
val neoForgeVersion: String by project
val hexCastingVersion: String by project
val modVersion: String by project
val mavenGroup: String by project
val hexCastingLibs = rootProject.file(providers.gradleProperty("hexCastingLibs").getOrElse("libs"))

group = mavenGroup
version = "$modVersion+$minecraftVersion"

java {
    toolchain.languageVersion = JavaLanguageVersion.of(21)
    withSourcesJar()
}

neoForge.version = neoForgeVersion

sourceSets.main { java.srcDir("../Common/src/main/java") }

repositories { mavenCentral() }

dependencies {
    compileOnly(files(hexCastingLibs.resolve("hexcasting-neoforge-$minecraftVersion-$hexCastingVersion.jar")))
    compileOnly("org.jetbrains:annotations:26.0.2")
}

tasks.processResources {
    val metadata = mapOf(
        "mod_version" to project.version,
        "neoforge_version" to neoForgeVersion,
        "hexcasting_version" to hexCastingVersion,
    )
    inputs.properties(metadata)
    filesMatching("META-INF/neoforge.mods.toml") { expand(metadata) }
}

tasks.jar { from(rootProject.file("LICENSE")) }

publishing {
    publications {
        create<MavenPublication>("mavenJava") { from(components["java"]) }
    }
}
