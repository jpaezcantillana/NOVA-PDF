package com.novapdf.app.core.pdf

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresApi
import java.io.IOException

/** Native, offline PDF rendering. A renderer/page is opened only for the requested page. */
class PdfRenderEngine(private val contentResolver: ContentResolver) {

    fun pageCount(uri: Uri): Int {
        val descriptor = contentResolver.openFileDescriptor(uri, "r")
            ?: throw IOException("No se pudo abrir el archivo PDF.")
        PdfRenderer(descriptor).use { renderer ->
            if (renderer.pageCount < 1) throw IOException("El documento PDF no contiene páginas.")
            return renderer.pageCount
        }
    }

    fun renderPage(uri: Uri, pageIndex: Int, requestedWidth: Int): Bitmap {
        val descriptor = contentResolver.openFileDescriptor(uri, "r")
            ?: throw IOException("No se pudo acceder al documento.")
        PdfRenderer(descriptor).use { renderer ->
            require(pageIndex in 0 until renderer.pageCount) { "Número de página fuera de rango." }
            renderer.openPage(pageIndex).use { page ->
                val width = requestedWidth.coerceIn(480, 2400)
                val height = (width.toFloat() * page.height / page.width).toInt().coerceAtLeast(1)
                val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                bitmap.eraseColor(Color.WHITE)
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                return bitmap
            }
        }
    }

    /** Text search is available through the platform PDF renderer on Android 15/API 35+. */
    @RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
    fun search(uri: Uri, query: String): List<SearchHit> {
        val cleanQuery = query.trim()
        if (cleanQuery.isEmpty()) return emptyList()
        val descriptor = contentResolver.openFileDescriptor(uri, "r")
            ?: throw IOException("No se pudo acceder al documento.")
        val hits = mutableListOf<SearchHit>()
        PdfRenderer(descriptor).use { renderer ->
            for (index in 0 until renderer.pageCount) {
                renderer.openPage(index).use { page ->
                    val count = page.searchText(cleanQuery).size
                    if (count > 0) hits += SearchHit(pageIndex = index, occurrences = count)
                }
            }
        }
        return hits
    }
}

data class SearchHit(val pageIndex: Int, val occurrences: Int)
