plugins {
    id("dev.kikugie.loom-back-compat")

    java
    `maven-publish`
    alias(libs.plugins.kotlin.jvm)
}

version = "${sc.properties["mod.version"]}+mc${sc.current.version}"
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


dependencies {
    minecraft("com.mojang:minecraft:${sc.current.version}")

    implementation("net.fabricmc.fabric-api:fabric-api:${sc.properties["deps.fabric_api"]}")

    implementation(libs.fabric.loader)
    implementation(libs.fabric.kotlin)
    runtimeOnly(libs.devauth)

    implementation("com.terraformersmc:modmenu:${sc.properties["deps.mod_menu"]}")

    //TODO: prob broken haven't gotten to it yet tho
    implementation("org.notenoughupdates.moulconfig:modern-${sc.current.version}:${sc.properties["deps.moulconfig"]}")
    include("org.notenoughupdates.moulconfig:modern-${sc.current.version}:${sc.properties["deps.moulconfig"]}")

    //TODO: broken outside dev env
    implementation(libs.commodore)
    include(libs.commodore)

    api(libs.skyblock.api) {
        capabilities { requireCapability("tech.thatgravyboat:skyblock-api-${sc.current.version}") }
    }
    include(libs.skyblock.api) {
        capabilities { requireCapability("tech.thatgravyboat:skyblock-api-${sc.current.version}") }
    }
}

loom {
    fabricModJsonPath = rootProject.file("src/main/resources/fabric.mod.json")

    decompilerOptions.named("vineflower") {
        options.put("mark-corresponding-synthetics", "1")
    }

    runConfigs.all {
        preferGradleTask = true
        generateRunConfig = true
        runDirectory = rootProject.file("run")
        jvmArguments.add("-Dmixin.debug.export=true")
    }
}

java {
    withSourcesJar()
    targetCompatibility = JavaVersion.VERSION_25
    sourceCompatibility = JavaVersion.VERSION_25
}

tasks {
    processResources {
        fun MutableMap<String, String>.register(key: String, value: String) {
            inputs.property(key, value)
            set(key, value)
        }

        val props = buildMap {
            register("id", sc.properties["mod.id"])
            register("name", sc.properties["mod.name"])
            register("version", sc.properties["mod.version"])
            register("minecraft", sc.properties["mod.mc_compat"])
        }

        filesMatching("fabric.mod.json") { expand(props) }
    }

    withType<Jar> {
        val name = sc.properties["mod.id"]
        inputs.property("mod_id", name)
        from("../../LICENSE") { rename { "$it-$name" }}
    }

    register<Copy>("buildAndCollect") {
        group = "build"
        description = "Builds jar and copies to `build/libs/`"

        inputs.property("version", sc.properties["mod.version"])
        from(loomx.modJar.flatMap { it.archiveFile }, loomx.modSourcesJar.flatMap { it.archiveFile })
        into(rootProject.layout.buildDirectory.file("libs/${sc.properties["mod.version"]}"))
    }
}