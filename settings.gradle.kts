pluginManagement {
    repositories {
        gradlePluginPortal()
        maven { url = uri("https://maven.neoforged.net/releases") }
    }
}

rootProject.name = "HexDebug"

include("hexdebug-core-neoforge")
project(":hexdebug-core-neoforge").projectDir = file("Core/NeoForge")
