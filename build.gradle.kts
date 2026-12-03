plugins {
    id("fabric-loom") version "1.14.10"
}

group = "lalahack"
version = "1.0.4"
base { archivesName.set("lalahack") }

repositories {
    mavenCentral()
    maven("https://maven.fabricmc.net/")
}

dependencies {
    minecraft("com.mojang:minecraft:1.21.11")
    mappings("net.fabricmc:yarn:1.21.11+build.6:v2")
    modImplementation("net.fabricmc:fabric-loader:0.18.4")
    modImplementation("net.fabricmc.fabric-api:fabric-api:0.141.6+1.21.11")
    implementation(fileTree("libs") { include("*.jar") })
}

loom {
    accessWidenerPath.set(file("src/main/resources/lalahack.accesswidener"))
    mixin {
        useLegacyMixinAp = true
        defaultRefmapName.set("lalahack.refmap.json")
    }
}

java {
    toolchain { languageVersion.set(JavaLanguageVersion.of(21)) }
    withSourcesJar()
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-nowarn", "-Xlint:none", "-Xmaxerrs", "10000"))
}

tasks.processResources {
    from("libs") { include("*.jar"); into("META-INF/jars") }
}

tasks.withType<AbstractArchiveTask>().configureEach {
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
}
