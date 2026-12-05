package dev.clean.stretch.catalog

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SourcesTest {

    @Test
    fun sourceIdsAreUniqueAndCitationsAreCompleteAndDocumented() {
        val duplicateIds = Sources.all.groupingBy { it.id }.eachCount().filterValues { it > 1 }.keys
        assertTrue("Duplicate source IDs: $duplicateIds", duplicateIds.isEmpty())

        val sourceEntry = Regex("""^- (\S+)\s""")
        val documentedIds = File("../docs/EVIDENCE.md").useLines { lines ->
            lines.dropWhile { it.trim() != "## Sources" }
                .drop(1)
                .takeWhile { !it.startsWith("## ") }
                .mapNotNull { sourceEntry.find(it)?.groupValues?.get(1) }
                .toSet()
        }

        Sources.all.forEach { source ->
            assertTrue("${source.id}: short label is blank", source.short.isNotBlank())
            assertTrue("${source.id}: citation is blank", source.citation.isNotBlank())
            assertTrue("${source.id}: URL must start with https://", source.url.startsWith("https://"))
            if (!source.id.startsWith("CREDIT-")) {
                assertTrue("${source.id}: missing from the Sources list in EVIDENCE.md", source.id in documentedIds)
            }
        }
    }
}
