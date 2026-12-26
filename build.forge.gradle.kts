import net.minecraftforge.renamer.gradle.RenamerExtension

plugins {
    id("java")
    id("net.minecraftforge.gradle")
}

val modId = property("mod.id") as String
val modName = property("mod.name") as String
val modVersion = property("mod.version") as String

val mcCompat: String = sc.properties["mod.mc_compat"]
val jarSuffix: String = sc.properties["mod.jar_suffix"]
val javaRelease = (sc.properties["mod.java_version"] as String).toInt()
val forgeDep: String = sc.properties["deps.forge"]
val forgeRange: String = sc.properties["deps.forge_range"]
val loaderRange: String = sc.properties["deps.loader_range"]
val clothConfig: String = sc.properties["deps.cloth_config"]
val mcVer = sc.current.version
val unobfuscated = mcVer.substringBefore(".").toInt() >= 26
val isSrg = !unobfuscated && sc.eval(mcVer, "<=1.20.4")
val isLegacyTags = !unobfuscated && sc.eval(mcVer, "<=1.20.4")
val is116 = mcVer == "1.16.5"
val hasCloth = clothConfig.isNotBlank() && !is116
val hasClientFallbackMixin = unobfuscated || sc.eval(mcVer, ">=1.20.1")
val hasForge264ParticleMixin = mcVer == "26.4"

stonecutter {
    constants["fabric"] = false
    constants["forge"] = true
    constants["neoforge"] = false
    constants["cloth_config"] = hasCloth
}

if (isSrg) {
    apply(plugin = "net.minecraftforge.renamer")
}

version = "$modVersion+$jarSuffix"
group = property("mod.group") as String
base.archivesName.set(modId)

java {
    withSourcesJar()
    sourceCompatibility = JavaVersion.toVersion(javaRelease)
    targetCompatibility = JavaVersion.toVersion(javaRelease)
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(javaRelease))
    }
}

minecraft {
    if (!unobfuscated) {
        mappings("official", mcVer)
    }
}

repositories {
    minecraft.mavenizer(this)
    maven(fg.forgeMaven)
    maven(fg.minecraftLibsMaven)
    maven("https://api.modrinth.com/maven") { name = "Modrinth" }
    maven("https://maven.shedaniel.me/") { name = "Shedaniel" }
    mavenCentral()
}

val mcDep = minecraft.dependency("net.minecraftforge:forge:$forgeDep")

dependencies {
    implementation(mcDep)
    compileOnly("org.jspecify:jspecify:1.0.0")
    if (hasCloth) {
        if (clothConfig.contains(":")) {
            compileOnly(clothConfig)
        } else {
            compileOnly("maven.modrinth:cloth-config:$clothConfig")
        }
    }
    if (isSrg && (hasClientFallbackMixin || hasForge264ParticleMixin)) {
        annotationProcessor("org.spongepowered:mixin:0.8.7:processor")
    }
}

val hasAnyMixin = hasClientFallbackMixin || hasForge264ParticleMixin

val distJarTask = if (isSrg) {
    val renamer = extensions.getByType<RenamerExtension>()
    if (hasAnyMixin) {
        renamer.enableMixinRefmaps {
            config("$modId.client.mixins.json")
            refMap.set("$modId.refmap.json")
        }
    }
    renamer.mappings(mcDep.toSrg)
    tasks.named<Jar>("jar") {
        archiveClassifier.set("dev")
    }
    renamer.classes(tasks.named<Jar>("jar")) {
        archiveClassifier.set("")
        if (hasAnyMixin) {
            mappings(renamer.mixin.generatedMappings)
        }
    }
} else {
    tasks.named("jar")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    if (javaRelease >= 9) {
        options.release.set(javaRelease)
    }
    if (is116) {
        setSource(files(rootProject.file("src-forge-116/java")))
    } else {
        exclude("**/BetterMobParticlesModMenu.java")
        if (!hasCloth) {
            exclude("**/ClothConfigScreenFactory.java")
        }
    }
}

tasks.withType<ProcessResources>().configureEach {
    // Upstream SpongePowered Mixin 0.8.7 (shipped by Forge through 26.4.x) maxes out at JAVA_21.
    val compatLevel = when {
        javaRelease >= 21 -> "JAVA_21"
        javaRelease >= 17 -> "JAVA_17"
        else -> "JAVA_8"
    }
    val refmapEntry = if (isSrg && hasAnyMixin) ",\n\t\"refmap\": \"$modId.refmap.json\"" else ""
    val clientMixins = buildList {
        if (hasClientFallbackMixin) add("\"ClientPacketListenerMixin\"")
        if (hasForge264ParticleMixin) add("\"ParticleResourcesForge264Mixin\"")
    }.joinToString(", ")
    val props = mapOf(
        "id" to modId,
        "name" to modName,
        "version" to modVersion,
        "minecraft" to mcCompat,
        "loader_id" to "forge",
        "loader_dep_range" to forgeRange,
        "loader_range" to loaderRange,
        "compat_level" to compatLevel,
        "refmap_entry" to refmapEntry,
        "client_mixins" to clientMixins
    )
    inputs.properties(props)
    exclude("fabric.mod.json", "META-INF/neoforge.mods.toml", "bettermobparticles.mixins.json", "compat_tags/**")
    if (!hasAnyMixin) {
        exclude("bettermobparticles.client.mixins.json")
    }
    filesMatching("META-INF/mods.toml") { expand(props) }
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
    if (hasAnyMixin) {
        manifest {
            attributes["MixinConfigs"] = "$modId.client.mixins.json"
        }
    }
}

tasks.register<Copy>("dist") {
    dependsOn(distJarTask)
    from(distJarTask)
    into(rootProject.file("dist"))
}
