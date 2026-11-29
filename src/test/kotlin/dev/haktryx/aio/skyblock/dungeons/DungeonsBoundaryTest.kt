package dev.haktryx.aio.skyblock.dungeons

import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import kotlin.io.path.extension
import kotlin.io.path.invariantSeparatorsPathString
import kotlin.io.path.readText
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Dependency rule of this mod (decision 010): code here uses base AIO, SkyBlock Core and `dev.haktryx.aio.skyblock.dungeons`
 * only, never another skill mod. A reference is an import or a fully qualified name in code (comments are ignored).
 * Scans `src/main/kotlin`, `src/main/java` and `src/test/kotlin`.
 */
class DungeonsBoundaryTest {
    private val ownPackage = "dev.haktryx.aio.skyblock.dungeons"
    private val otherSkills = listOf("farming", "mining", "qol", "foraging", "slayer")
    private val roots: List<Path> = listOf("src/main/kotlin", "src/main/java", "src/test/kotlin").map { Paths.get(it) }

    private val packageLine = Regex("^package\\s+([\\w.]+)", RegexOption.MULTILINE)
    private val qualified = Regex("\\bdev\\.haktryx\\.aio(?:\\.\\w+)*")

    private class Source(
        val root: Path,
        val path: Path,
        val pkg: String,
        val text: String,
    )

    private fun sources(): List<Source> =
        roots.filter { Files.isDirectory(it) }.flatMap { root ->
            Files.walk(root).use { paths ->
                paths
                    .filter { Files.isRegularFile(it) && (it.extension == "kt" || it.extension == "java") }
                    .toList()
                    .map { file ->
                        val text = file.readText()
                        Source(root, file, packageLine.find(text)?.groupValues?.get(1) ?: "", text)
                    }
            }
        }

    /** The text without comments and the package line, so only imports and code are checked. */
    private fun code(text: String): String =
        text
            .replace(Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL), " ")
            .replace(Regex("//[^\\n]*"), " ")
            .replace(packageLine, " ")

    /** True for a reference into another skill mod (`dev.haktryx.aio.skyblock.<skill>`). */
    private fun isOtherSkill(name: String): Boolean {
        val rest = name.removePrefix("dev.haktryx.aio.skyblock.")
        if (rest == name) return false
        return rest.substringBefore('.') in otherSkills
    }

    @Test
    fun `scan finds the sources`() {
        assertTrue(sources().any { it.path.endsWith("DungeonsAddon.kt") }, "boundary scan found no sources; wrong working directory?")
    }

    @Test
    fun `other skill packages are told apart from base, Core and Dungeons`() {
        for (name in otherSkills) assertTrue(isOtherSkill("dev.haktryx.aio.skyblock.$name.Thing"), name)
        for (name in listOf("dev.haktryx.aio.core.feature.Feature", "dev.haktryx.aio.skyblock.TrackerGates", "$ownPackage.StarredMobs")) {
            assertTrue(!isOtherSkill(name), name)
        }
    }

    @Test
    fun `only base, Core and Dungeons are used`() {
        val violations =
            sources().flatMap { source ->
                qualified
                    .findAll(code(source.text))
                    .map { it.value }
                    .filter(::isOtherSkill)
                    .map { "${source.path.invariantSeparatorsPathString} uses $it" }
                    .toList()
            }
        assertTrue(violations.isEmpty(), "References to another skill mod:\n" + violations.distinct().joinToString("\n"))
    }

    @Test
    fun `every file sits in the Dungeons package and its folder`() {
        val misplaced =
            sources()
                .filter { source ->
                    val dir = source.root.relativize(source.path.parent).invariantSeparatorsPathString
                    val inPackage = source.pkg == ownPackage || source.pkg.startsWith("$ownPackage.")
                    !inPackage || dir != source.pkg.replace('.', '/')
                }.map { "${it.path.invariantSeparatorsPathString} declares ${it.pkg}" }
        assertTrue(misplaced.isEmpty(), "Files outside $ownPackage or their package folder:\n" + misplaced.joinToString("\n"))
    }

    @Test
    fun `production code never opts in to the test hooks`() {
        val optIn = Regex("OptIn\\([^)]*AioTestApi")
        val offenders = sources().filter { it.root != roots[2] && optIn.containsMatchIn(it.text) }
        assertTrue(offenders.isEmpty(), "Production code opting in to AioTestApi:\n" + offenders.joinToString("\n") { it.path.toString() })
    }
}
