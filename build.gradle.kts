plugins {
    java
}

val jbgeVersion = "0.0.5"

// JBGE versions this build is compatible with. The same list is written into
// Version.getCompatibleVersion() and into the compatible_version field of every
// mod manifest.
val jbgeCompatibleVersions: List<String> = emptyList()

val buildJavaVersion = JavaVersion.current().majorVersion
val versionToken = "$" + "{version}"
val compatiblesToken = "$" + "{compatibles}"
val javaToken = "$" + "{java}"
val modIdToken = "$" + "{mod_id}"

fun escapeJsonString(value: String): String = buildString {
    append('"')
    for (ch in value) {
        when (ch) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            else -> append(ch)
        }
    }
    append('"')
}

fun fillJsonManifest(
    source: String,
    version: String,
    modId: String,
    javaVersion: String,
    compatibleVersions: List<String>,
): String {
    val placeholder = "\"" + compatiblesToken + "\""
    val arrayPattern = Regex("\\[[^\\[\\]]*" + Regex.escape(placeholder) + "[^\\[\\]]*\\]")
    val stringLiteral = Regex("\"(?:\\\\.|[^\"\\\\])*\"")
    var text = arrayPattern.replace(source) { match ->
        val existing = stringLiteral.findAll(match.value)
            .map { it.value }
            .filter { it != placeholder }
            .toList()
        val filled = LinkedHashSet<String>()
        filled.addAll(existing)
        for (compatible in compatibleVersions) {
            filled.add(escapeJsonString(compatible))
        }
        filled.joinToString(", ", "[", "]")
    }
    text = text.replace(versionToken, version)
    text = text.replace(javaToken, javaVersion)
    text = text.replace(modIdToken, modId)
    return text
}

fun escapeJavaString(value: String): String = buildString {
    append('"')
    for (ch in value) {
        when (ch) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            else -> append(ch)
        }
    }
    append('"')
}

fun fillJavaSource(
    source: String,
    values: Map<String, String>,
    compatibleVersions: List<String>,
): String {
    val annotation = Regex("""@(?:[A-Za-z_$][\w$]*\.)*BuildTimeFill\s*\(\s*(?:Fields\.)?([A-Z_]+)\s*\)""")
    val result = StringBuilder()
    var cursor = 0
    while (true) {
        val match = annotation.find(source, cursor) ?: break
        val semicolon = source.indexOf(';', match.range.last + 1)
        if (semicolon < 0) break
        result.append(source, cursor, match.range.last + 1)
        val declaration = source.substring(match.range.last + 1, semicolon)
        val equals = declaration.indexOf('=')
        val header = (if (equals >= 0) declaration.substring(0, equals) else declaration).trim()
        val key = match.groupValues[1]
        val isStringArray = Regex("""(?:java\.lang\.)?String\s*\[\s*\]\s+[A-Za-z_$][\w$]*$""")
            .containsMatchIn(header)
        val isString = Regex("""(?:java\.lang\.)?String\s+[A-Za-z_$][\w$]*$""")
            .containsMatchIn(header)
        val replacement = when {
            key == "COMPATIBLES" && isStringArray ->
                "{ " + compatibleVersions.joinToString(", ") { escapeJavaString(it) } + " }"
            key in values && isString -> escapeJavaString(values.getValue(key))
            else -> null
        }
        if (replacement == null) {
            result.append(source, match.range.last + 1, semicolon + 1)
        } else {
            val prefix = if (equals >= 0) {
                declaration.substring(0, equals + 1)
            } else {
                declaration.trimEnd() + " ="
            }
            result.append(prefix).append(' ').append(replacement).append(';')
        }
        cursor = semicolon + 1
    }
    result.append(source, cursor, source.length)
    return result.toString()
}

allprojects {
    group = "cn.jbge"
    version = jbgeVersion
    repositories {
        mavenCentral()
    }
}

subprojects {
    val manifests = fileTree(layout.projectDirectory.dir("src/main/resources")) {
        include("**/mod.json")
    }.files
    val moduleModId = manifests.mapNotNull { manifest ->
        Regex("\\\"id\\\"\\s*:\\s*\\\"([^\\\"]+)\\\"")
            .find(manifest.readText(Charsets.UTF_8))
            ?.groupValues
            ?.get(1)
    }.firstOrNull() ?: project.name
    val projectVersion = rootProject.version.toString()

    tasks.withType<ProcessResources>().configureEach {
        inputs.property("jbgeVersion", projectVersion)
        inputs.property("jbgeCompatibleVersions", jbgeCompatibleVersions)
        inputs.property("jbgeJavaVersion", buildJavaVersion)
        inputs.property("jbgeModId", moduleModId)
        filesMatching("**/mod.json") {
            filter { line ->
                fillJsonManifest(line, projectVersion, moduleModId, buildJavaVersion, jbgeCompatibleVersions)
            }
        }
        filesMatching("**/mod_loader.json") {
            filter { line ->
                fillJsonManifest(line, projectVersion, moduleModId, buildJavaVersion, jbgeCompatibleVersions)
            }
        }
        doLast {
            val destination = destinationDir
            destination.walkTopDown()
                .filter { it.isFile && (it.name == "mod.json" || it.name == "mod_loader.json") }
                .forEach { file ->
                    val original = file.readText(Charsets.UTF_8)
                    val filled = fillJsonManifest(
                        original,
                        projectVersion,
                        moduleModId,
                        buildJavaVersion,
                        jbgeCompatibleVersions,
                    )
                    if (filled != original) {
                        file.writeText(filled, Charsets.UTF_8)
                    }
                }
        }
    }

    plugins.withId("java") {
        val sourceDirectory = layout.projectDirectory.dir("src/main/java").asFile
        val annotatedJavaFiles = if (sourceDirectory.exists()) {
            sourceDirectory.walkTopDown()
                .filter { it.isFile && it.extension == "java" }
                .filter { it.readText(Charsets.UTF_8).contains("@BuildTimeFill") }
                .map { it.relativeTo(sourceDirectory).invariantSeparatorsPath }
                .toList()
        } else {
            emptyList()
        }
        val generatedSourcesDirectory = layout.buildDirectory
            .dir("tmp/build-time-fill/java")
            .get()
            .asFile
        val fillBuildTimeSources = tasks.register("fillBuildTimeSources") {
            description = "Fills fields annotated with @BuildTimeFill in Java sources."
            inputs.dir(sourceDirectory).optional()
            inputs.property("jbgeVersion", projectVersion)
            inputs.property("jbgeCompatibleVersions", jbgeCompatibleVersions)
            inputs.property("jbgeJavaVersion", buildJavaVersion)
            inputs.property("jbgeModId", moduleModId)
            outputs.dir(generatedSourcesDirectory)
            doLast {
                if (generatedSourcesDirectory.exists()) {
                    generatedSourcesDirectory.deleteRecursively()
                }
                generatedSourcesDirectory.mkdirs()
                if (!sourceDirectory.exists()) return@doLast
                val values = mapOf(
                    "VERSION" to projectVersion,
                    "JAVA" to buildJavaVersion,
                    "MOD_ID" to moduleModId,
                )
                sourceDirectory.walkTopDown()
                    .filter { it.isFile && it.extension == "java" }
                    .forEach { source ->
                        val original = source.readText(Charsets.UTF_8)
                        if (!original.contains("@BuildTimeFill")) return@forEach
                        val relative = source.relativeTo(sourceDirectory).path
                        val target = File(generatedSourcesDirectory, relative)
                        target.parentFile.mkdirs()
                        val filled = fillJavaSource(
                            original,
                            values,
                            jbgeCompatibleVersions,
                        )
                        target.writeText(filled, Charsets.UTF_8)
                    }
            }
        }
        afterEvaluate {
            tasks.named<JavaCompile>("compileJava") {
                dependsOn(fillBuildTimeSources)
                source = files(
                    fileTree(sourceDirectory) {
                        include("**/*.java")
                        exclude(annotatedJavaFiles)
                    },
                    fileTree(generatedSourcesDirectory) {
                        include("**/*.java")
                    },
                ).asFileTree
            }
        }
    }
}

tasks.test {
    useJUnitPlatform()
}
