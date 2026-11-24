plugins {
    id("net.fabricmc.fabric-loom")
    java
    `maven-publish`
    alias(libs.plugins.shadow)
    alias(libs.plugins.kotlin.jvm)
}

version = "${property("mod.version")}+mc${property("mod.mc_targets")}"
base.archivesName = sc.properties["mod.id"]

repositories {
    mavenLocal()
    maven("https://maven.notenoughupdates.org/releases/")
    maven("https://pkgs.dev.azure.com/djtheredstoner/DevAuth/_packaging/public/maven/v1")
    maven("https://maven.terraformersmc.com/")
    maven("https://jitpack.io/")
    maven("https://maven.teamresourceful.com/repository/maven-public/")
    mavenCentral()
}

val shadowImpl: Configuration = configurations.create("shadowImpl") {
    configurations.implementation.get().extendsFrom(this)
}

dependencies {
    minecraft("com.mojang:minecraft:${property("mcVersion")}")
    implementation("net.fabricmc.fabric-api:fabric-api:${property("deps.fabric_api")}")
    implementation(libs.fabric.loader)
    implementation(libs.fabric.kotlin)
    runtimeOnly(libs.devauth)

    implementation("com.terraformersmc:modmenu:${property("deps.mod_menu")}")

    shadowImpl("org.notenoughupdates.moulconfig:modern-${property("deps.moulconfig")}")

    implementation(libs.commodore)

    api(libs.skyblock.api) {
        capabilities { requireCapability("tech.thatgravyboat:skyblock-api-${property("mcVersion")}") }
    }
    include(libs.skyblock.api) {
        capabilities { requireCapability("tech.thatgravyboat:skyblock-api-${property("mcVersion")}") }
    }
}

tasks.named<ProcessResources>("processResources") {
    inputs.property("version", project.version)
    inputs.property("minecraft", project.property("mod.mc_dep"))
    inputs.property("id", project.property("mod.id"))

    val properties = mapOf(
        "version" to project.version,
        "minecraft" to project.property("mod.mc_dep"),
        "id" to project.property("mod.id")
    )

    filesMatching("fabric.mod.json") { expand(properties) }
}

java {
    sourceCompatibility = JavaVersion.VERSION_25
    targetCompatibility = JavaVersion.VERSION_25
}


kotlin {
    jvmToolchain(25)

    compilerOptions {
        freeCompilerArgs.add("-Xlambdas=class")
    }
}

loom {
    // From stonecutter
    runConfigs.all {
        preferGradleTask = true
        generateRunConfig = true
        runDirectory = rootProject.file("run") // Shares the run directory between versions
        jvmArguments.add("-Dmixin.debug.export=true") // Exports transformed classes for debugging
    }
}

tasks.shadowJar {
    archiveClassifier.set("")

    from(rootProject.file("LICENSE")) {
        rename { "${it}_${project.extra["archives_base_name"]}" }
    }

    configurations = listOf(shadowImpl)
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    exclude("META-INF/versions/**")
    filesMatching("META-INF/services/**") {
        duplicatesStrategy = DuplicatesStrategy.INCLUDE
    }
    filesMatching("META-INF/*.kotlin_module") {
        duplicatesStrategy = DuplicatesStrategy.INCLUDE
    }
    mergeServiceFiles()

    relocate("io.github.notenoughupdates.moulconfig", "io.github.frostzie.skyfall.deps.moulconfig")

    doLast {
        copy {
            from(outputs.files)
            into(rootProject.file("build/libs"))
        }
    }
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            artifactId = project.findProperty("archives_base_name") as String
            from(components["java"])
        }
    }
    repositories {
        // Add repositories to publish to here.
        // Notice: This block does NOT have the same function as the block in the top level.
        // The repositories here will be used for publishing your artifact, not for
        // retrieving dependencies.
    }
}