import me.modmuss50.mpp.ReleaseType
import xyz.jpenilla.resourcefactory.bukkit.Permission
import xyz.jpenilla.resourcefactory.paper.PaperPluginYaml

plugins {
    `java-library`
    alias(libs.plugins.shadow)
    alias(libs.plugins.resourceFactoryBukkit)
    alias(libs.plugins.resourceFactoryPaper)
    alias(libs.plugins.indra)
    alias(libs.plugins.indraGit)
    alias(libs.plugins.runPaper)
    alias(libs.plugins.modPublishPlugin)
}

version = (version as String).decorateVersion()

repositories {
    mavenCentral {
        mavenContent { releasesOnly() }
    }
    maven("https://central.sonatype.com/repository/maven-snapshots/") {
        mavenContent { snapshotsOnly() }
    }
    maven("https://repo.papermc.io/repository/maven-public/") {
        mavenContent {
            includeGroup("io.papermc")
            includeGroup("io.papermc.paper")
            includeModule("com.mojang", "brigadier")
            includeModule("net.md-5", "bungeecord-chat")
        }
    }
    maven("https://maven.enginehub.org/repo/") {
        mavenContent {
            includeGroup("com.sk89q.worldguard")
            includeGroup("com.sk89q.worldguard.worldguard-libs")
            includeGroup("com.sk89q.worldedit")
            includeGroup("com.sk89q.worldedit.worldedit-libs")
        }
    }
    maven("https://jitpack.io") {
        content { includeGroup("com.github.MilkBowl") }
    }
}

dependencies {
    compileOnly(libs.paper.api)

    implementation(libs.paper.trail)
    implementation(libs.bstats.bukkit)

    implementation(platform(libs.cloud.bom))
    implementation(platform(libs.cloud.minecraft.bom))
    implementation(libs.cloud.paper)
    implementation(libs.cloud.minecraft.extras)
    implementation(platform(libs.cloud.translations.bom))
    implementation(libs.cloud.translations.bukkit)
    implementation(libs.cloud.translations.minecraft.extras)

    compileOnly(libs.vaultApi)
    compileOnly(libs.jspecify)

    // Don't import their leaky constraints
    compileOnly(libs.worldguard.bukkit) { isTransitive = false }
    compileOnly(libs.worldguard.core) { isTransitive = false }
    compileOnly(libs.worldedit.bukkit) { isTransitive = false }
    compileOnly(libs.worldedit.core) { isTransitive = false }
}

// Lists the bundled lang files, so the plugin can read the list instead of scanning its jar
val writeLocaleList = tasks.register("writeLocaleList") {
    val langDir = layout.projectDirectory.dir("src/main/resources/lang")
    val outputDir = layout.buildDirectory.dir("generated/resources/localeList")
    inputs.dir(langDir).withPathSensitivity(PathSensitivity.RELATIVE)
    outputs.dir(outputDir)
    doLast {
        val locales = langDir.asFile.listFiles { file -> file.extension == "yml" }.orEmpty()
            .map { it.nameWithoutExtension }
            .sorted()
        val list = outputDir.get().file("lang/locales.list").asFile
        list.parentFile.mkdirs()
        list.writeText(locales.joinToString("\n", postfix = "\n"))
    }
}

sourceSets.main {
    resources.srcDir(writeLocaleList)
}

indra {
    javaVersions{
        target(25)
    }
}

paperPluginYaml {
    main = "xyz.jpenilla.wanderingtrades.WanderingTrades"
    apiVersion = "26.1"
    website = "https://github.com/jpenilla/WanderingTrades"
    authors = listOf("jmp")
    foliaSupported = true

    permissions {
        register("wanderingtrades.trader-spawn-notifications") {
            default = Permission.Default.TRUE
        }
    }

    dependencies.server.register("WorldEdit") {
        required = false
        load = PaperPluginYaml.Load.BEFORE
    }
    dependencies.server.register("WorldGuard") {
        required = false
        load = PaperPluginYaml.Load.BEFORE
    }
    dependencies.server.register("Vault") {
        required = false
        load = PaperPluginYaml.Load.BEFORE
    }
}

bukkitPluginYaml {
    main = "wanderingtrades.io.papermc.papertrail.RequiresPaperPlugins"
    apiVersion = "26.1"
    authors = listOf("jmp")
}

publishMods.modrinth {
    projectId = "ZfddU72x"
    type = ReleaseType.STABLE
    file = tasks.shadowJar.flatMap { it.archiveFile }
    changelog = providers.environmentVariable("RELEASE_NOTES")
    accessToken = providers.environmentVariable("MODRINTH_TOKEN")
    minecraftVersions.addAll(
        "26.1",
        "26.1.1",
        "26.1.2",
        "26.2",
        "26.3",
    )
    modLoaders.add("paper")
}

tasks {
    runServer {
        minecraftVersion("26.3")
        downloadPlugins {
            // A fork of Vault that also supports Folia
            modrinth("vaultunlocked", "2.20.3")
            modrinth("luckperms", "v5.5.71-bukkit")
        }
    }
    runPaper.folia.registerTask {
        downloadPlugins.from(runServer.get().downloadPlugins)
    }
    assemble {
        dependsOn(shadowJar)
    }
    jar {
        archiveClassifier.set("noshade")
        manifest {
            attributes(
                "WanderingTrades-Version" to project.version,
                "WanderingTrades-Commit" to lastCommitHash(),
                "WanderingTrades-Branch" to currentBranch(),
            )
        }
    }
    shadowJar {
        archiveFileName.set("${project.name}-${project.version}.jar")
        sequenceOf(
            "org.bstats",
            "org.incendo",
            "io.leangen.geantyref",
            "io.papermc.papertrail"
        ).forEach {
            relocate(it, "wanderingtrades.$it")
        }

        mergeServiceFiles()
        // Needed for mergeServiceFiles to work properly in Shadow 9+
        filesMatching("META-INF/services/**") {
            duplicatesStrategy = DuplicatesStrategy.INCLUDE
        }
    }
    processResources {
        val tokens = mapOf(
            "project.version" to project.version
        )
        inputs.properties(tokens)
        filesMatching("**/*.yml") {
            // Some of our files are too large to use Groovy templating
            filter { string ->
                var result = string
                for ((key, value) in tokens) {
                    result = result.replace("\${$key}", value.toString())
                }
                result
            }
        }
    }
    compileJava {
        options.compilerArgs.add("-Xlint:-classfile,-processing")
    }
}

fun lastCommitHash(): String = indraGit.commit().orNull?.name?.substring(0, 7)
    ?: error("Could not determine commit hash")

fun currentBranch(): String {
    System.getenv("GITHUB_HEAD_REF")?.takeIf { it.isNotEmpty() }
        ?.let { return it }
    System.getenv("GITHUB_REF")?.takeIf { it.isNotEmpty() }
        ?.let { return it.replaceFirst("refs/heads/", "") }

    return indraGit.takeIf { it.isPresent }?.branchName()?.orNull ?: "detached-head"
}

fun String.decorateVersion(): String = if (endsWith("-SNAPSHOT")) "$this+${lastCommitHash()}" else this
