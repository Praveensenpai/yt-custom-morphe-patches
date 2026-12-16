import com.android.tools.r8.CompilationMode
import com.android.tools.r8.D8
import com.android.tools.r8.D8Command
import com.android.tools.r8.OutputMode
import com.android.tools.r8.utils.ArchiveResourceProvider
import ru.vyarus.gradle.plugin.animalsniffer.AnimalSniffer
import java.net.URI
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

plugins {
    // Fails the build if the patches file uses JDK APIs that do not exist on Android.
    alias(libs.plugins.animalsniffer)
}

group = "app.paisen.ytfilter"

patches {
    about {
        name = "Praveensenpai YT Filter Patches"
        description = "Custom feed & channel filter patches for YouTube"
        source = "https://github.com/Praveensenpai/yt-custom-morphe-patches"
        author = "Praveensenpai"
        contact = "na"
        website = "https://github.com/Praveensenpai/yt-custom-morphe-patches"
        license = "GPLv3"
    }
}

// Separate configuration so gson is available at runtime for the
// generatePatchesList task but never bundled into the APK.
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")

dependencies {
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)

    // Android API level 26 is the minimum API the patches are compiled for (see buildAndroid).
    signature(libs.android.api.signature) { artifact { type = "signature" } }
}

animalsniffer {
    // Checking only the compiled sources would miss bundled dependencies,
    // so the whole patches file is checked by checkAndroidApi below.
    sourceSets = emptyList()
}

fun fetchText(url: String): String {
    val conn = URI(url).toURL().openConnection()
    conn.connectTimeout = 15_000
    conn.readTimeout = 30_000
    conn.setRequestProperty("User-Agent", "yt-custom-morphe-patches")
    return conn.getInputStream().bufferedReader(Charsets.UTF_8).use { it.readText() }
}

fun downloadFile(url: String, dest: File) {
    dest.parentFile?.mkdirs()
    val tmp = File(dest.parentFile, "${dest.name}.tmp")
    val conn = URI(url).toURL().openConnection()
    conn.connectTimeout = 15_000
    conn.readTimeout = 120_000
    conn.setRequestProperty("User-Agent", "yt-custom-morphe-patches")
    conn.getInputStream().use { input ->
        tmp.outputStream().use { output -> input.copyTo(output) }
    }
    if (!tmp.renameTo(dest)) {
        tmp.copyTo(dest, overwrite = true)
        tmp.delete()
    }
}

fun extractJsonStringField(json: String, field: String): String {
    val regex = Regex(""""${Regex.escape(field)}"\s*:\s*"([^"]+)"""")
    return regex.find(json)?.groupValues?.get(1)
        ?: error("Missing field '$field' in upstream Morphe patches-bundle.json")
}

fun readZipEntryBytes(zip: ZipFile, name: String): ByteArray? {
    val entry = zip.getEntry(name) ?: return null
    return zip.getInputStream(entry).use { it.readBytes() }
}

tasks {
    val patchesFile = jar.flatMap { it.archiveFile }

    val desugarPatchesClasses = register("desugarPatchesClasses") {
        val classpath = sourceSets["main"].compileClasspath
        val output = layout.buildDirectory.file("animalsniffer/patches-desugared.jar")

        inputs.file(patchesFile)
        inputs.files(classpath)
        outputs.file(output)

        doLast {
            val patchesPath = patchesFile.get().asFile.toPath()
            val outputPath = output.get().asFile.toPath()

            D8.run(
                D8Command.builder()
                    .addProgramResourceProvider(ArchiveResourceProvider.fromArchive(patchesPath, true))
                    .addClasspathFiles(classpath.files.filter { it.exists() }.map { it.toPath() })
                    .setMode(CompilationMode.DEBUG)
                    .setMinApiLevel(26)
                    .setOutput(outputPath, OutputMode.ClassFile)
                    .build()
            )
        }
    }

    val extractPatchesClasses = register<Sync>("extractPatchesClasses") {
        from(desugarPatchesClasses.map { zipTree(it.outputs.files.singleFile) }) {
            include("**/*.class")
        }
        into(layout.buildDirectory.dir("animalsniffer/patches-classes"))
    }

    val checkAndroidApi = register<AnimalSniffer>("checkAndroidApi") {
        description = "Checks that the patches file only uses APIs available on Android."
        group = "verification"

        source(extractPatchesClasses)
        classpath = sourceSets["main"].compileClasspath
        animalsnifferSignatures = configurations["signature"]
        animalsnifferClasspath = configurations["animalsniffer"]
        // Only used to show source lines in the report.
        sourcesDirs = sourceSets["main"].allSource.sourceDirectories
        reports.text.outputLocation = layout.buildDirectory.file("reports/animalsniffer/patches.text")
        reports.csv.outputLocation = layout.buildDirectory.file("reports/animalsniffer/patches.csv")
    }

    check {
        dependsOn(checkAndroidApi)
    }

    // buildAndroid does not depend on check.
    named("buildAndroid") {
        dependsOn(checkAndroidApi)
    }

    val mergeOfficialPatches = register("mergeOfficialPatches") {
        description = "Merges official Morphe Patches into the release bundle for one-click Morphe Manager installs."
        group = "build"

        dependsOn(build, named("buildAndroid"))

        val upstreamBundleProp = providers.gradleProperty("morpheUpstreamMpp")
        val classpath = sourceSets["main"].compileClasspath
        val upstreamCacheDir = layout.buildDirectory.dir("morphe-upstream")
        val mergeWorkDir = layout.buildDirectory.dir("morphe-merge")

        doLast {
            val outFile = patchesFile.get().asFile
            val workDir = mergeWorkDir.get().asFile
            workDir.deleteRecursively()
            workDir.mkdirs()

            val (upstreamFile, upstreamVersion) = if (upstreamBundleProp.isPresent) {
                val explicit = file(upstreamBundleProp.get())
                require(explicit.isFile) { "Upstream bundle not found: ${explicit.absolutePath}" }
                explicit to explicit.nameWithoutExtension
            } else {
                val manifestJson = fetchText("https://raw.githubusercontent.com/MorpheApp/morphe-patches/main/patches-bundle.json")
                val version = extractJsonStringField(manifestJson, "version").trimStart('v')
                val downloadUrl = extractJsonStringField(manifestJson, "download_url")
                val cached = File(upstreamCacheDir.get().asFile, "patches-$version.mpp")
                if (!cached.isFile || cached.length() == 0L) {
                    logger.lifecycle("Downloading official Morphe Patches v$version from $downloadUrl")
                    downloadFile(downloadUrl, cached)
                }
                cached to version
            }

            ZipFile(outFile).use { zip ->
                val marker = readZipEntryBytes(zip, "META-INF/paisen-merged-official.txt")?.toString(Charsets.UTF_8)
                if (marker == "version=$upstreamVersion") {
                    logger.lifecycle("Bundle already includes official Morphe Patches v$upstreamVersion")
                    return@doLast
                }
            }

            // Prepare upstream classes.dex and filtered custom classes jar for D8 merge.
            val upstreamDex = File(workDir, "upstream-classes.dex")
            val customClassesJar = File(workDir, "custom-classes.jar")
            val dexOutDir = File(workDir, "dex-out").apply { mkdirs() }

            val upstreamPatchClasses: List<String>
            ZipFile(upstreamFile).use { upZip ->
                val dexBytes = readZipEntryBytes(upZip, "classes.dex")
                    ?: error("Official Morphe bundle missing classes.dex: ${upstreamFile.absolutePath}")
                upstreamDex.writeBytes(dexBytes)
                upstreamPatchClasses = (readZipEntryBytes(upZip, "META-INF/morphe/patch-classes")
                    ?.toString(Charsets.UTF_8)
                    ?.lines()
                    ?: emptyList())
            }

            val ourPatchClasses: List<String>
            ZipFile(outFile).use { ourZip ->
                ourPatchClasses = (readZipEntryBytes(ourZip, "META-INF/morphe/patch-classes")
                    ?.toString(Charsets.UTF_8)
                    ?.lines()
                    ?: emptyList())
                ZipOutputStream(customClassesJar.outputStream()).use { zos ->
                    val entries = ourZip.entries()
                    while (entries.hasMoreElements()) {
                        val entry = entries.nextElement()
                        if (!entry.isDirectory && entry.name.startsWith("app/paisen/") && entry.name.endsWith(".class")) {
                            zos.putNextEntry(ZipEntry(entry.name))
                            ourZip.getInputStream(entry).use { it.copyTo(zos) }
                            zos.closeEntry()
                        }
                    }
                }
            }

            D8.run(
                D8Command.builder()
                    .addProgramFiles(upstreamDex.toPath())
                    .addProgramResourceProvider(ArchiveResourceProvider.fromArchive(customClassesJar.toPath(), true))
                    .addClasspathFiles(classpath.files.filter { it.exists() }.map { it.toPath() })
                    .setMode(CompilationMode.RELEASE)
                    .setMinApiLevel(26)
                    .setOutput(dexOutDir.toPath(), OutputMode.DexIndexed)
                    .build()
            )

            val mergedDex = File(dexOutDir, "classes.dex")
            require(mergedDex.isFile) { "D8 did not produce merged classes.dex" }
            val extraDex = File(dexOutDir, "classes2.dex")
            require(!extraDex.exists()) { "Merged classes.dex overflowed into multi-dex (classes2.dex)" }

            // Merge patch-classes preserving our header lines and all distinct patch classes.
            val headers = ourPatchClasses.filter { "=" in it }
            val classNames = linkedSetOf<String>()
            (upstreamPatchClasses + ourPatchClasses).forEach { raw ->
                val trimmed = raw.trim()
                if (trimmed.isNotEmpty() && "=" !in trimmed) {
                    classNames.add(trimmed)
                }
            }
            val mergedPatchClassesBytes = (headers + classNames).joinToString("\n", postfix = "\n").toByteArray(Charsets.UTF_8)

            val mergedTmp = File(outFile.parentFile, "${outFile.name}.merged.tmp")
            val skipUpstream = setOf("META-INF/MANIFEST.MF", "META-INF/morphe/patch-classes", "classes.dex")
            val written = hashSetOf<String>()

            ZipOutputStream(mergedTmp.outputStream()).use { zos ->
                fun writeBytes(name: String, bytes: ByteArray) {
                    if (!written.add(name)) return
                    zos.putNextEntry(ZipEntry(name))
                    zos.write(bytes)
                    zos.closeEntry()
                }

                // Write our manifest first so our bundle identity & version metadata win.
                ZipFile(outFile).use { ourZip ->
                    readZipEntryBytes(ourZip, "META-INF/MANIFEST.MF")?.let {
                        writeBytes("META-INF/MANIFEST.MF", it)
                    }
                }

                ZipFile(upstreamFile).use { upZip ->
                    val entries = upZip.entries()
                    while (entries.hasMoreElements()) {
                        val entry = entries.nextElement()
                        if (entry.isDirectory || entry.name in skipUpstream) continue
                        val bytes = upZip.getInputStream(entry).use { it.readBytes() }
                        writeBytes(entry.name, bytes)
                    }
                }

                ZipFile(outFile).use { ourZip ->
                    val entries = ourZip.entries()
                    while (entries.hasMoreElements()) {
                        val entry = entries.nextElement()
                        if (entry.isDirectory || entry.name == "META-INF/morphe/patch-classes" || entry.name == "classes.dex") continue
                        val bytes = ourZip.getInputStream(entry).use { it.readBytes() }
                        writeBytes(entry.name, bytes)
                    }
                }

                writeBytes("META-INF/morphe/patch-classes", mergedPatchClassesBytes)
                writeBytes("classes.dex", mergedDex.readBytes())
                writeBytes("META-INF/paisen-merged-official.txt", "version=$upstreamVersion".toByteArray(Charsets.UTF_8))
            }

            if (!mergedTmp.renameTo(outFile)) {
                mergedTmp.copyTo(outFile, overwrite = true)
                mergedTmp.delete()
            }

            val signingCls = Class.forName("app.morphe.patches.gradle.BundleSigning")
            val signingInst = signingCls.getField("INSTANCE").get(null)
            val signed = signingCls.getMethod("sign", File::class.java, File::class.java)
                .invoke(signingInst, outFile, rootProject.projectDir) as Boolean
            logger.lifecycle("Merged official Morphe Patches v$upstreamVersion into ${outFile.name} (signed=$signed, patches=${classNames.size})")
        }
    }

    register<JavaExec>("generatePatchesList") {
        description = "Build combined patch bundle with patch list"

        dependsOn(mergeOfficialPatches)

        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("util.PatchListGeneratorKt")
        argumentProviders.add(CommandLineArgumentProvider {
            listOf(patchesFile.get().asFile.absolutePath)
        })
    }

    register("buildCombined") {
        description = "Builds the combined official + custom Morphe bundle for Android."
        group = "build"
        dependsOn(mergeOfficialPatches)
    }

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn(mergeOfficialPatches, "generatePatchesList")
    }
}
