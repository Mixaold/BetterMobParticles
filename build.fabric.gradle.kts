plugins {
    id("dev.kikugie.loom-back-compat")
}

stonecutter {
    constants["fabric"] = true
    constants["forge"] = false
    constants["neoforge"] = false
    constants["cloth_config"] = true
}

val modId = property("mod.id") as String
val modName = property("mod.name") as String
val modVersion = property("mod.version") as String

val fabricLoader = property("deps.fabric_loader") as String
val fabricApi: String = sc.properties["deps.fabric_api"]
val clothConfig: String = sc.properties["deps.cloth_config"]
val modmenu: String = sc.properties["deps.modmenu"]

val mcCompat: String = sc.properties["mod.mc_compat"]
val jarSuffix: String = sc.properties["mod.jar_suffix"]
val javaRelease = (sc.properties["mod.java_version"] as String).toInt()
val mcVer = sc.current.version
val unobfuscated = mcVer.substringBefore(".").toInt() >= 26
val supportsSplit = !sc.eval(mcVer, "<1.18")
val isLegacyTags = !unobfuscated && sc.eval(mcVer, "<=1.20.4")
val is116 = mcVer == "1.16.5"

version = "$modVersion+$jarSuffix"
group = property("mod.group") as String
base.archivesName.set(modId)

repositories {
    mavenCentral()
    maven("https://api.modrinth.com/maven") { name = "Modrinth" }
    maven("https://maven.terraformersmc.com/releases/") { name = "Mod Menu" }
}

dependencies {
    minecraft("com.mojang:minecraft:$mcVer")
    if (!unobfuscated) {
        mappings(loom.officialMojangMappings())
    }
    modImplementation("net.fabricmc:fabric-loader:$fabricLoader")
    modImplementation("net.fabricmc.fabric-api:fabric-api:$fabricApi")
    compileOnly("org.jspecify:jspecify:1.0.0")

    // Cloth Config & Mod Menu are BOTH optional at runtime!
    modCompileOnly("maven.modrinth:cloth-config:$clothConfig") {
        exclude(group = "net.fabricmc.fabric-api")
    }
    modCompileOnly("com.terraformersmc:modmenu:$modmenu") {
        isTransitive = false
    }
}

loom {
    mods {
        register(modId) {
            sourceSet(sourceSets["main"])
        }
    }
}

java {
    withSourcesJar()
    sourceCompatibility = JavaVersion.toVersion(javaRelease)
    targetCompatibility = JavaVersion.toVersion(javaRelease)
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(javaRelease))
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    if (javaRelease >= 9) {
        options.release.set(javaRelease)
    }
}

val hasCommonMixins = !unobfuscated && sc.eval(mcVer, "<=1.21.1")
val hasClientFallbackMixin = unobfuscated || sc.eval(mcVer, ">=1.20.1")

tasks.withType<ProcessResources>().configureEach {
    val compatLevel = when {
        javaRelease >= 25 -> "JAVA_25"
        javaRelease >= 21 -> "JAVA_21"
        javaRelease >= 17 -> "JAVA_17"
        else -> "JAVA_8"
    }
    val fabricApiId = if (is116) "fabric" else "fabric-api"
    val fabricApiMin = if (is116) "*" else ">=${fabricApi.substringBefore("+")}"
    val clientMixinsList = if (hasClientFallbackMixin) "\"ClientPacketListenerMixin\"" else ""
    val props = mapOf(
        "id" to modId,
        "name" to modName,
        "version" to modVersion,
        "minecraft" to mcCompat,
        "java" to ">=$javaRelease",
        "loader" to fabricLoader,
        "fabric_api_id" to fabricApiId,
        "fabric_api_min" to fabricApiMin,
        "compat_level" to compatLevel,
        "refmap_entry" to "",
        "client_mixins" to clientMixinsList
    )
    inputs.properties(props)
    inputs.property("has_common_mixins", hasCommonMixins)
    inputs.property("has_client_fallback", hasClientFallbackMixin)
    inputs.property("is_legacy_tags", isLegacyTags)
    inputs.property("is_116", is116)

    exclude("META-INF/mods.toml", "META-INF/neoforge.mods.toml", "compat_tags/**")
    if (!hasCommonMixins) {
        exclude("bettermobparticles.mixins.json")
    }
    if (!hasClientFallbackMixin) {
        exclude("bettermobparticles.client.mixins.json")
    }

    filesMatching("fabric.mod.json") {
        expand(props)
        filter { line ->
            var out = line
            if (out.trim() == "\"mixins\": [") {
                val entries = mutableListOf<String>()
                if (hasCommonMixins) entries.add("\t\t\"bettermobparticles.mixins.json\"")
                if (hasClientFallbackMixin) entries.add("\t\t{\"config\": \"bettermobparticles.client.mixins.json\", \"environment\": \"client\"}")
                out = "$line\n" + entries.joinToString(",\n")
            }
            out
        }
    }
    filesMatching("*.mixins.json") { expand(props) }

    if (isLegacyTags) {
        exclude("data/bettermobparticles/tags/item/draws_blood.json")
        if (is116) {
            exclude("data/bettermobparticles/tags/entity_type/bleeds_bone.json")
        }
        eachFile {
            if (path.startsWith("data/bettermobparticles/tags/entity_type/")) {
                path = path.replace("tags/entity_type/", "tags/entity_types/")
            } else if (path.startsWith("data/bettermobparticles/tags/item/")) {
                path = path.replace("tags/item/", "tags/items/")
            }
        }
        from(rootProject.file("src/main/resources/compat_tags/draws_blood_legacy.json")) {
            into("data/bettermobparticles/tags/items")
            rename { "draws_blood.json" }
        }
        if (is116) {
            from(rootProject.file("src/main/resources/compat_tags/bleeds_bone_116.json")) {
                into("data/bettermobparticles/tags/entity_types")
                rename { "bleeds_bone.json" }
            }
        }
    }
}

tasks.named<Jar>("jar") {
    from(rootProject.file("LICENSE")) {
        rename { "${it}_$modId" }
    }
}

val finalJar = tasks.named(if (unobfuscated) "jar" else "remapJar")
tasks.register<Copy>("dist") {
    dependsOn(finalJar)
    from(finalJar)
    into(rootProject.file("dist"))
}
