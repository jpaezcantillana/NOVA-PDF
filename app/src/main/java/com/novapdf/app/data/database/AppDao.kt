package com.novapdf.app.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    @Query("SELECT * FROM documents ORDER BY lastOpenedAt DESC, addedAt DESC")
    fun observeDocuments(): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE isFavorite = 1 ORDER BY lastOpenedAt DESC")
    fun observeFavorites(): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE id = :id LIMIT 1")
    suspend fun getDocument(id: Long): DocumentEntity?

    @Query("SELECT * FROM documents WHERE uri = :uri LIMIT 1")
    suspend fun findByUri(uri: String): DocumentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(document: DocumentEntity): Long

    @Query("UPDATE documents SET sizeBytes = :sizeBytes, pageCount = :pageCount, lastOpenedAt = :openedAt WHERE id = :id")
    suspend fun refreshDocument(id: Long, sizeBytes: Long, pageCount: Int, openedAt: Long)

    @Query("UPDATE documents SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: Long, favorite: Boolean)

    @Query("UPDATE documents SET title = :title WHERE id = :id")
    suspend fun renameDocument(id: Long, title: String)

    @Query("UPDATE documents SET lastPage = :page, lastOpenedAt = :openedAt WHERE id = :id")
    suspend fun updateProgress(id: Long, page: Int, openedAt: Long)

    @Query("DELETE FROM documents WHERE id = :id")
    suspend fun deleteDocumentRecord(id: Long)

    @Insert
    suspend fun insertBookmark(bookmark: BookmarkEntity): Long

    @Query("SELECT * FROM bookmarks WHERE documentId = :documentId ORDER BY pageIndex ASC")
    fun observeBookmarks(documentId: Long): Flow<List<BookmarkEntity>>

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteBookmark(id: Long)

    @Insert
    suspend fun insertNote(note: ReadingNoteEntity): Long

    @Query("SELECT * FROM reading_notes WHERE documentId = :documentId ORDER BY createdAt DESC")
    fun observeNotes(documentId: Long): Flow<List<ReadingNoteEntity>>

    @Query("DELETE FROM reading_notes WHERE id = :id")
    suspend fun deleteNote(id: Long)
}
