package community.flock.eco.workday.application.common.domain

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File

/**
 * A slice's `domain` package holds its business logic and stays free of Spring, JPA and the rest
 * of the application: it may only use the JDK, Kotlin and the `domain` package of a slice.
 */
class DomainIsolationTest {
    private val sources = File("src/main/kotlin/community/flock/eco/workday/application")

    private val allowed =
        listOf(
            Regex("""^java\..*"""),
            Regex("""^kotlin\..*"""),
            Regex("""^community\.flock\.eco\.workday\.application\.[a-z]+\.domain\..*"""),
        )

    @Test
    fun `domain packages only depend on the JDK, Kotlin and other domain packages`() {
        val domainFiles =
            sources
                .walkTopDown()
                .filter { it.isFile && it.extension == "kt" && it.parentFile.name == "domain" }
                .toList()
        assertTrue(domainFiles.isNotEmpty(), "No domain sources found under ${sources.absolutePath}")

        val violations =
            domainFiles.flatMap { file ->
                file
                    .readLines()
                    .filter { it.startsWith("import ") }
                    .map { it.removePrefix("import ").substringBefore(" as ").trim() }
                    .filterNot { import -> allowed.any { it.matches(import) } }
                    .map { "${file.relativeTo(sources)}: $it" }
            }

        assertEquals(emptyList<String>(), violations)
    }
}
