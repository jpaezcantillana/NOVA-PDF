package com.novapdf.app

import com.novapdf.app.data.repository.normalizePdfDisplayName
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class DocumentNameTest {
    @Test fun addsPdfExtensionWhenMissing() {
        assertEquals("My document.pdf", normalizePdfDisplayName("My document"))
    }

    @Test fun preservesExistingPdfExtensionCaseInsensitively() {
        assertEquals("Report.PDF", normalizePdfDisplayName("Report.PDF"))
    }

    @Test fun removesUnsafePathCharacters() {
        assertEquals("folder_name.pdf", normalizePdfDisplayName("folder/name"))
    }

    @Test fun rejectsBlankNames() {
        assertThrows(IllegalArgumentException::class.java) { normalizePdfDisplayName("   ") }
    }
}
