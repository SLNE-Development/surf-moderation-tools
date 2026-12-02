package dev.slne.surf.moderation.tools

import dev.slne.surf.core.i18n.TranslationFiles
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class TranslationFilesTest {
    @Test
    fun `translation files are valid`() {
        assertEquals(emptyList<String>(), TranslationFiles.problems(listOf("moderation-tools"), javaClass.classLoader))
    }
}
