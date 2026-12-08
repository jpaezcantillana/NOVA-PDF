package com.novapdf.app.presentation

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.novapdf.app.data.database.AppDatabase
import com.novapdf.app.data.database.BookmarkEntity
import com.novapdf.app.data.database.DocumentEntity
import com.novapdf.app.data.database.ReadingNoteEntity
import com.novapdf.app.data.repository.DocumentRepository
import com.novapdf.app.data.repository.UserPreferencesRepository
import com.novapdf.app.core.pdf.SearchHit
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getInstance(application).appDao()
    private val repository = DocumentRepository(application, dao)
    private val preferences = UserPreferencesRepository(application)

    val documents = repository.observeDocuments().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val favorites = repository.observeFavorites().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val themeMode = preferences.themeMode.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "system")
    val reduceMotion = preferences.reduceMotion.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)
    val language = preferences.language.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "es")

    fun bookmarks(documentId: Long) = repository.observeBookmarks(documentId)
    fun notes(documentId: Long) = repository.observeNotes(documentId)

    suspend fun importDocument(uri: Uri): Long = repository.importDocument(uri)
    suspend fun getDocument(id: Long): DocumentEntity? = repository.getDocument(id)
    suspend fun search(uri: Uri, query: String): List<SearchHit> = repository.search(uri, query)

    fun setFavorite(documentId: Long, favorite: Boolean) = viewModelScope.launch {
        repository.setFavorite(documentId, favorite)
    }

    suspend fun renameDocument(documentId: Long, title: String) = repository.renameDocument(documentId, title)

    fun updateProgress(documentId: Long, pageIndex: Int) = viewModelScope.launch {
        repository.updateProgress(documentId, pageIndex)
    }

    fun deleteRecord(documentId: Long) = viewModelScope.launch {
        repository.deleteRecord(documentId)
    }

    fun addBookmark(documentId: Long, pageIndex: Int, label: String) = viewModelScope.launch {
        repository.addBookmark(documentId, pageIndex, label)
    }

    fun deleteBookmark(bookmarkId: Long) = viewModelScope.launch { repository.deleteBookmark(bookmarkId) }
    fun addNote(documentId: Long, pageIndex: Int, text: String) = viewModelScope.launch {
        if (text.isNotBlank()) repository.addNote(documentId, pageIndex, text)
    }
    fun deleteNote(noteId: Long) = viewModelScope.launch { repository.deleteNote(noteId) }

    suspend fun convertImagesToPdf(images: List<Uri>, output: Uri): Int =
        repository.convertImagesToPdf(images, output)

    fun setThemeMode(value: String) = viewModelScope.launch { preferences.setThemeMode(value) }
    fun setReduceMotion(value: Boolean) = viewModelScope.launch { preferences.setReduceMotion(value) }
    fun setLanguage(value: String) = viewModelScope.launch { preferences.setLanguage(value) }
}
