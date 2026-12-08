package com.novapdf.app.data.repository

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import android.os.Build
import android.provider.OpenableColumns
import androidx.annotation.SuppressLint
import com.novapdf.app.core.pdf.PdfRenderEngine
import com.novapdf.app.core.pdf.SearchHit
import com.novapdf.app.data.database.AppDao
import com.novapdf.app.data.database.BookmarkEntity
import com.novapdf.app.data.database.DocumentEntity
import com.novapdf.app.data.database.ReadingNoteEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.UUID
import kotlin.math.min

class DocumentRepository(
    private val context: Context,
    private val dao: AppDao
) {
    private val resolver: ContentResolver = context.contentResolver
    private val pdfEngine = PdfRenderEngine(resolver)

    fun observeDocuments(): Flow<List<DocumentEntity>> = dao.observeDocuments()
    fun observeFavorites(): Flow<List<DocumentEntity>> = dao.observeFavorites()
    fun observeBookmarks(documentId: Long): Flow<List<BookmarkEntity>> = dao.observeBookmarks(documentId)
    fun observeNotes(documentId: Long): Flow<List<ReadingNoteEntity>> = dao.observeNotes(documentId)

    suspend fun importDocument(uri: Uri): Long = withContext(Dispatchers.IO) {
        val metadata = readMetadata(uri)
        // Keep a durable URI. Some apps/providers grant only temporary read access, so copy
        // those incoming files into app-private storage and expose them through FileProvider.
        val durableUri = tryPersistPermission(uri) ?: copyIntoPrivateStorage(uri, metadata.first)
        val pages = pdfEngine.pageCount(durableUri)
        val now = System.currentTimeMillis()
        val existing = dao.findByUri(durableUri.toString())
        if (existing != null) {
            dao.refreshDocument(existing.id, metadata.second, pages, now)
            existing.id
        } else {
            dao.insertDocument(
                DocumentEntity(
                    uri = durableUri.toString(),
                    title = metadata.first,
                    sizeBytes = metadata.second,
                    pageCount = pages,
                    addedAt = now,
                    lastOpenedAt = now
                )
            )
        }
    }

    private fun tryPersistPermission(uri: Uri): Uri? {
        return try {
            resolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            uri
        } catch (_: SecurityException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    private fun copyIntoPrivateStorage(source: Uri, displayName: String): Uri {
        val folder = File(context.filesDir, "documents").apply { mkdirs() }
        val extension = displayName.substringAfterLast('.', "pdf")
            .lowercase()
            .takeIf { it.matches(Regex("[a-z0-9]{1,8}")) } ?: "pdf"
        val destination = File(folder, "${UUID.randomUUID()}.$extension")
        val input = resolver.openInputStream(source)
            ?: throw IOException("No se pudo leer el PDF seleccionado.")
        try {
            input.use { sourceStream ->
                FileOutputStream(destination).use { targetStream -> sourceStream.copyTo(targetStream) }
            }
            return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", destination)
        } catch (error: Exception) {
            destination.delete()
            throw error
        }
    }

    private fun readMetadata(uri: Uri): Pair<String, Long> {
        var title = uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() } ?: "Documento.pdf"
        var size = 0L
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (nameIndex >= 0) title = cursor.getString(nameIndex) ?: title
                if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) size = cursor.getLong(sizeIndex)
            }
        }
        return title to size
    }

    suspend fun getDocument(id: Long): DocumentEntity? = withContext(Dispatchers.IO) { dao.getDocument(id) }
    suspend fun renderPage(uri: Uri, pageIndex: Int, width: Int): Bitmap = withContext(Dispatchers.IO) {
        pdfEngine.renderPage(uri, pageIndex, width)
    }

    @SuppressLint("NewApi")
    suspend fun search(uri: Uri, query: String): List<SearchHit> = withContext(Dispatchers.IO) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            throw UnsupportedOperationException("La búsqueda dentro del PDF requiere Android 15 o superior.")
        }
        pdfEngine.search(uri, query)
    }

    suspend fun setFavorite(documentId: Long, favorite: Boolean) = withContext(Dispatchers.IO) {
        dao.setFavorite(documentId, favorite)
    }

    /** Updates the library display name only; the source PDF and its storage URI remain unchanged. */
    suspend fun renameDocument(documentId: Long, requestedName: String) = withContext(Dispatchers.IO) {
        val normalizedName = normalizePdfDisplayName(requestedName)
        check(dao.getDocument(documentId) != null) { "El documento ya no existe en la biblioteca." }
        dao.renameDocument(documentId, normalizedName)
    }

    suspend fun updateProgress(documentId: Long, pageIndex: Int) = withContext(Dispatchers.IO) {
        dao.updateProgress(documentId, pageIndex, System.currentTimeMillis())
    }

    suspend fun deleteRecord(documentId: Long) = withContext(Dispatchers.IO) {
        // This removes NOVA PDF's library entry only; it never deletes the user's original file.
        dao.deleteDocumentRecord(documentId)
    }

    suspend fun addBookmark(documentId: Long, pageIndex: Int, label: String) = withContext(Dispatchers.IO) {
        dao.insertBookmark(BookmarkEntity(documentId = documentId, pageIndex = pageIndex, label = label))
    }

    suspend fun deleteBookmark(bookmarkId: Long) = withContext(Dispatchers.IO) { dao.deleteBookmark(bookmarkId) }

    suspend fun addNote(documentId: Long, pageIndex: Int, text: String) = withContext(Dispatchers.IO) {
        dao.insertNote(ReadingNoteEntity(documentId = documentId, pageIndex = pageIndex, text = text.trim()))
    }

    suspend fun deleteNote(noteId: Long) = withContext(Dispatchers.IO) { dao.deleteNote(noteId) }

    /** Creates a new PDF from selected images. The original images are not modified. */
    suspend fun convertImagesToPdf(imageUris: List<Uri>, outputUri: Uri): Int = withContext(Dispatchers.IO) {
        require(imageUris.isNotEmpty()) { "Selecciona al menos una imagen." }
        val output = resolver.openOutputStream(outputUri, "w")
            ?: throw IOException("No se pudo crear el archivo de destino.")
        val pdf = PdfDocument()
        try {
            imageUris.forEachIndexed { index, imageUri ->
                val bitmap = decodeScaled(imageUri, maxDimension = 1800)
                    ?: throw IOException("No se pudo leer la imagen ${index + 1}.")
                try {
                    val pageWidth = 595
                    val pageHeight = 842
                    val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, index + 1).create()
                    val page = pdf.startPage(pageInfo)
                    page.canvas.drawColor(Color.WHITE)
                    val margin = 24f
                    val availableWidth = pageWidth - margin * 2
                    val availableHeight = pageHeight - margin * 2
                    val scale = min(availableWidth / bitmap.width, availableHeight / bitmap.height)
                    val destWidth = bitmap.width * scale
                    val destHeight = bitmap.height * scale
                    val left = (pageWidth - destWidth) / 2f
                    val top = (pageHeight - destHeight) / 2f
                    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
                    page.canvas.drawBitmap(bitmap, null, RectF(left, top, left + destWidth, top + destHeight), paint)
                    pdf.finishPage(page)
                } finally {
                    bitmap.recycle()
                }
            }
            output.use { pdf.writeTo(it) }
            imageUris.size
        } finally {
            pdf.close()
            try { output.close() } catch (_: Exception) { }
        }
    }

    private fun decodeScaled(uri: Uri, maxDimension: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        while (bounds.outWidth / sample > maxDimension || bounds.outHeight / sample > maxDimension) {
            sample *= 2
        }
        val options = BitmapFactory.Options().apply { inSampleSize = sample; inPreferredConfig = Bitmap.Config.ARGB_8888 }
        return resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
    }
}
