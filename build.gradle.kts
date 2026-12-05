import at.petrak.pkpcpbp.filters.FlatteningJson5Transmogrifier
import at.petrak.pkpcpbp.filters.Json5Transmogrifier

buildscript {
    repositories {
        mavenCentral()
        maven("https://maven.blamejared.com/") { content { includeGroup("at.petra-k.pkpcpbp") } }
    }
    dependencies {
        classpath("at.petra-k.pkpcpbp:PKPCPBP:0.1.0-pre-87") { isTransitive = false }
        classpath("blue.endless:jankson:1.2.2")
    }
}

plugins {
    `java-library`
    `maven-publish`
    id("net.neoforged.moddev") version "2.0.141"
    kotlin("jvm") version "2.2.21"
}

val minecraftVersion: String by project
val neoForgeVersion: String by project
val hexCastingVersion: String by project
val paucalVersion: String by project
val kotlinForForgeVersion: String by project
val modVersion: String by project
val mavenGroup: String by project
val hexCastingLibs = file(providers.gradleProperty("hexCastingLibs").getOrElse("libs"))

group = mavenGroup
version = "$modVersion+$minecraftVersion"
base.archivesName = "hexdebug-neoforge"

java {
    toolchain.languageVersion = JavaLanguageVersion.of(21)
    withSourcesJar()
}

kotlin {
    jvmToolchain(21)
    sourceSets.main { kotlin.srcDirs("Common/src/main/kotlin", "NeoForge/src/main/kotlin") }
}

val core = project(":hexdebug-core-neoforge")
evaluationDependsOn(core.path)

sourceSets.main {
    java.srcDir("Common/src/main/java")
    resources.srcDirs("Common/src/main/resources", "Common/src/generated/resources", "NeoForge/src/main/resources")
}

neoForge {
    version = neoForgeVersion

    runs {
        register("client") {
            client()
            gameDirectory.set(file("run/client"))
        }
        register("server") {
            server()
            gameDirectory.set(file("run/server"))
            programArgument("--nogui")
        }
        register("data") {
            data()
            gameDirectory.set(file("run/data"))
            programArguments.addAll(
                "--mod", "hexdebug", "--all",
                "--output", file("Common/src/generated/resources").absolutePath,
                "--existing", file("Common/src/main/resources").absolutePath,
                "--existing-mod", "hexcasting",
            )
        }
    }

    mods {
        register("hexdebug") { sourceSet(sourceSets.main.get()) }
        register("hexdebug_core") { sourceSet(core.sourceSets.main.get()) }
    }
}

repositories {
    mavenCentral()
    maven("https://maven.architectury.dev/") { content { includeGroup("dev.architectury") } }
    maven("https://thedarkcolour.github.io/KotlinForForge/") { content { includeGroup("thedarkcolour") } }
    maven("https://maven.shedaniel.me/") { content { includeGroup("me.shedaniel.cloth") } }
    maven("https://maven.blamejared.com/") { content { includeGroup("vazkii.patchouli") } }
    maven("https://api.modrinth.com/maven") { content { includeGroup("maven.modrinth") } }
}

dependencies {
    implementation(project(core.path))
    jarJar(project(core.path))

    implementation(files(hexCastingLibs.resolve("hexcasting-neoforge-$minecraftVersion-$hexCastingVersion.jar")))
    implementation(files(hexCastingLibs.resolve("paucal-$paucalVersion+$minecraftVersion-neoforge.jar")))
    implementation("thedarkcolour:kotlinforforge-neoforge:$kotlinForForgeVersion")
    implementation("dev.architectury:architectury-neoforge:13.0.2")
    implementation("me.shedaniel.cloth:cloth-config-neoforge:15.0.140")
    implementation("vazkii.patchouli:Patchouli:1.21.1-93-NEOFORGE")
    implementation("maven.modrinth:inline:1.21.1-1.2.2-neoforge")
    runtimeOnly("maven.modrinth:caelus:KsfI4QsR") // 7.0.1+1.21.1 for NeoForge, not the Forge upload
    compileOnly("maven.modrinth:emi:1.1.24+1.21.1+neoforge")

    val debuggerLibraries = listOf(
        "org.eclipse.lsp4j:org.eclipse.lsp4j.debug:0.23.0",
        "org.eclipse.lsp4j:org.eclipse.lsp4j.jsonrpc:0.23.0",
        "org.eclipse.lsp4j:org.eclipse.lsp4j.jsonrpc.debug:0.23.0",
    )
    for (library in debuggerLibraries) {
        // Minecraft supplies Gson; only bundle the DAP libraries themselves.
        implementation(library) { isTransitive = false }
        jarJar(library) { isTransitive = false }
        "additionalRuntimeClasspath"(library) { isTransitive = false }
    }
}

tasks.processResources {
    val metadata = mapOf(
        "mod_version" to project.version,
        "neoforge_version" to neoForgeVersion,
        "hexcasting_version" to hexCastingVersion,
    )
    inputs.properties(metadata)
    filesMatching("META-INF/neoforge.mods.toml") { expand(metadata) }
    filesMatching(listOf("assets/**/*.json5", "data/**/*.json5")) {
        if (path.endsWith(".flatten.json5")) {
            path = path.removeSuffix(".flatten.json5") + ".json"
            filter<FlatteningJson5Transmogrifier>()
        } else {
            path = path.removeSuffix(".json5") + ".json"
            filter<Json5Transmogrifier>()
        }
    }
}

tasks.jar { from("LICENSE") }

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            artifactId = base.archivesName.get()
            from(components["java"])
        }
    }
}
