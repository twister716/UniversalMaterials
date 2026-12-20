import dev.kikugie.stonecutter.controller.task.StonecutterTaskMutexService

plugins {
    id("net.neoforged.moddev") version "2.0.148"
    id("me.modmuss50.mod-publish-plugin") version "1.1.0"
}

val modId = sc.properties["mod.id"]

version = "${sc.properties["mod.version"]}+${sc.current.version}"
group = sc.properties["mod.group"]
base.archivesName = "$modId-neoforge"

val requiredJava = when {
    sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    sc.current.parsed >= "1.20.5" -> JavaVersion.VERSION_21
    else -> JavaVersion.VERSION_17
}

repositories {
    fun strictMaven(url: String, alias: String, vararg groups: String) = exclusiveContent {
        forRepository { maven(url) { name = alias } }
        filter { groups.forEach(::includeGroup) }
    }
    strictMaven("https://www.cursemaven.com", "CurseForge", "curse.maven")
    strictMaven("https://api.modrinth.com/maven", "Modrinth", "maven.modrinth")
    strictMaven("https://modmaven.dev", "ModMaven", "mekanism")
}

val localRuntime: Configuration by configurations.creating

configurations.runtimeClasspath {
    extendsFrom(localRuntime)
}

dependencies {
    compileOnly(sc.properties["dev.jei"])
    compileOnly(sc.properties["deps.mekanism_api"])
    localRuntime(sc.properties["dev.jei"])
    localRuntime(sc.properties["dev.mezz_config"])
    localRuntime(sc.properties["dev.jade"])
    localRuntime(sc.properties["dev.tags_viewer"])
}

neoForge {
    version = sc.properties["deps.neo_loader"]

    mods {
        register(modId) {
            sourceSet(sourceSets.main.get())
        }
    }

    runs {
        register("client") {
            ideName = "Client (All) ${sc.current.project}"
            gameDirectory = file("../../run/")
            client()
        }

        register("clientCore") {
            ideName = "Client (Core) ${sc.current.project}"
            gameDirectory = file("../../run/")
            client()
        }

        register("clientCustom") {
            ideName = "Client (Custom) ${sc.current.project}"
            gameDirectory = file("../../run/")
            client()
        }

        register("server") {
            ideName = "Server ${sc.current.project}"
            gameDirectory = file("../../run/server/")
            server()
            programArgument("--nogui")
        }
    }
}

val modSets = file("../../run/modsets")
val customModSets = providers.gradleProperty("dev.mods")
    .map { value -> value.split(',').map { it.trim() }.filter { it.isNotEmpty() } }
    .orElse(emptyList())

fun syncModsBeforeRun(run: String, configure: Sync.() -> Unit) {
    val name = run.replaceFirstChar { it.uppercase() }
    val sync = tasks.register<Sync>("sync${name}Mods") {
        group = "mod development"
        description = "Copies the selected mod sets from run/modsets into run/mods"
        into(file("../../run/mods"))
        includeEmptyDirs = false
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        outputs.upToDateWhen { false }
        configure()
    }
    tasks.matching { it.name == "prepare${name}Run" }.configureEach { dependsOn(sync) }
}

syncModsBeforeRun("client") {
    from(modSets) {
        include("*/*.jar")
        eachFile { path = name }
    }
}

syncModsBeforeRun("clientCore") {
    from(modSets.resolve("common")) { include("*.jar") }
}

syncModsBeforeRun("clientCustom") {
    from(modSets.resolve("common")) { include("*.jar") }
    from(customModSets.map { sets -> sets.map { modSets.resolve(it) } }) { include("*.jar") }
}

java {
    withSourcesJar()
    targetCompatibility = requiredJava
    sourceCompatibility = requiredJava

    toolchain {
        vendor = JvmVendorSpec.ADOPTIUM
        languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion)
    }
}

tasks {
    withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
    }

    processResources {
        fun MutableMap<String, String>.register(key: String, value: String) {
            inputs.property(key, value)
            set(key, value)
        }

        val props = buildMap {
            register("id", modId)
            register("name", sc.properties["mod.name"])
            register("version", sc.properties["mod.version"])
            register("authors", sc.properties["mod.authors"])
            register("description", sc.properties["mod.description"])
            register("license", sc.properties["mod.license"])
            register("minecraft", sc.properties["mod.mc_compat"])
            register("loader", sc.properties["mod.loader_compat"])
            register("homepage", sc.properties["mod.homepage"])
            register("issues", sc.properties["mod.issues"])
        }

        filesMatching("META-INF/neoforge.mods.toml") { expand(props) }

        exclude("fabric.mod.json", "META-INF/mods.toml")
    }

    named("createMinecraftArtifacts") {
        dependsOn("stonecutterGenerate")
        usesService(StonecutterTaskMutexService.create(gradle, name))
    }

    withType<Jar> {
        inputs.property("mod_id", modId)
        from("../../LICENSE") { rename("LICENSE", "LICENSE_$modId") }
        from("../../COPYING") { rename("COPYING", "COPYING_$modId") }
    }

    register<Copy>("buildAndCollect") {
        group = "build"
        description = "Builds mod jars and copies results to `build/libs/{mod version}/`"

        inputs.property("version", sc.properties["mod.version"])
        from(jar.flatMap { it.archiveFile }, named<Jar>("sourcesJar").flatMap { it.archiveFile })
        into(rootProject.layout.buildDirectory.file("libs/${sc.properties["mod.version"]}"))
    }
}

publishMods {
    val modVersion = sc.properties["mod.version"]
    val curseforgeToken = providers.environmentVariable("CURSEFORGE_TOKEN").orElse(providers.gradleProperty("curseforge.token"))
    val githubToken = providers.environmentVariable("GITHUB_TOKEN")

    file = tasks.jar.flatMap { it.archiveFile }
    additionalFiles.from(tasks.named<Jar>("sourcesJar").flatMap { it.archiveFile })
    displayName = "${sc.properties["mod.name"]} $modVersion (${sc.current.version})"
    version = project.version.toString()
    changelog = providers.fileContents(rootProject.layout.projectDirectory.file("changelogs/$modVersion.md")).asText.orElse("")
    type = when (sc.properties["publish.type"]) {
        "release" -> STABLE
        "alpha" -> ALPHA
        else -> BETA
    }
    modLoaders.add(sc.current.project.substringAfter('-'))
    dryRun = providers.environmentVariable("CI").orElse(providers.gradleProperty("publish.live")).map { false }.orElse(true)

    curseforge {
        projectId = sc.properties["publish.curseforge"]
        accessToken = curseforgeToken
        minecraftVersions.addAll(sc.properties["publish.mc_versions"].split(',').map { it.trim() })
        javaVersions.add(requiredJava)
        clientRequired = true
        serverRequired = true
        sc.properties["publish.curseforge_optional"].split(',').map { it.trim() }.filter { it.isNotEmpty() }.forEach { optional(it) }
    }

    if (githubToken.isPresent) {
        github {
            repository = sc.properties["publish.github"]
            accessToken = githubToken
            commitish = providers.environmentVariable("GITHUB_SHA").orElse("master")
            tagName = "v$modVersion"
        }
    }
}
