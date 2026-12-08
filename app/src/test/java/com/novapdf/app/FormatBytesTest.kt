package com.novapdf.app

import com.novapdf.app.ui.components.formatBytes
import org.junit.Assert.assertEquals
import org.junit.Test

class FormatBytesTest {
    @Test fun handlesUnavailableSize() {
        assertEquals("Tamaño no disponible", formatBytes(0))
    }

    @Test fun formatsBytes() {
        assertEquals("512 B", formatBytes(512))
    }

    @Test fun formatsKilobytes() {
        assertEquals("1.0 KB", formatBytes(1024))
    }
}
