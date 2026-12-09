package com.novapdf.app.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FindInPage
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.novapdf.app.R
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.novapdf.app.core.pdf.PdfRenderEngine
import com.novapdf.app.core.pdf.SearchHit
import com.novapdf.app.data.database.BookmarkEntity
import com.novapdf.app.data.database.DocumentEntity
import com.novapdf.app.data.database.ReadingNoteEntity
import com.novapdf.app.presentation.AppViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ReaderScreen(
    documentId: Long,
    viewModel: AppViewModel,
    onBack: () -> Unit,
    onShare: (DocumentEntity) -> Unit
) {
    var document by remember(documentId) { mutableStateOf<DocumentEntity?>(null) }
    var loadError by remember(documentId) { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    LaunchedEffect(documentId) {
        runCatching { viewModel.getDocument(documentId) }
            .onSuccess { document = it; if (it == null) loadError = context.getString(R.string.document_missing) }
            .onFailure { loadError = it.message ?: context.getString(R.string.document_load_failed) }
    }

    val currentDocument = document
    if (currentDocument == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (loadError == null) CircularProgressIndicator() else Text(loadError.orEmpty(), color = MaterialTheme.colorScheme.error)
        }
        return
    }

    val listState = rememberLazyListState(initialFirstVisibleItemIndex = currentDocument.lastPage.coerceIn(0, (currentDocument.pageCount - 1).coerceAtLeast(0)))
    val pageIndex by remember { derivedStateOf { listState.firstVisibleItemIndex.coerceIn(0, (currentDocument.pageCount - 1).coerceAtLeast(0)) } }
    val bookmarksFlow = remember(currentDocument.id) { viewModel.bookmarks(currentDocument.id) }
    val notesFlow = remember(currentDocument.id) { viewModel.notes(currentDocument.id) }
    val bookmarks by bookmarksFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val notes by notesFlow.collectAsStateWithLifecycle(initialValue = emptyList())

    var searchVisible by remember { mutableStateOf(false) }
    var bookmarkVisible by remember { mutableStateOf(false) }
    var noteVisible by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }
    var searchHits by remember { mutableStateOf<List<SearchHit>>(emptyList()) }
    var searchError by remember { mutableStateOf<String?>(null) }
    var searching by remember { mutableStateOf(false) }
    var noteText by remember { mutableStateOf("") }
    var zoom by remember { mutableStateOf(1f) }

    LaunchedEffect(currentDocument.id) {
        snapshotFlow { listState.firstVisibleItemIndex }
            .distinctUntilChanged()
            .debounce(700)
            .collect { index -> viewModel.updateProgress(currentDocument.id, index.coerceIn(0, currentDocument.pageCount - 1)) }
    }

    Column(Modifier.fillMaxSize()) {
        Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.reader_back)) }
                    Column(Modifier.weight(1f)) {
                        Text(currentDocument.title, maxLines = 1, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text("${pageIndex + 1} / ${currentDocument.pageCount}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { searchVisible = true; searchError = null }) { Icon(Icons.Default.FindInPage, contentDescription = stringResource(R.string.find_pdf)) }
                    IconButton(onClick = { viewModel.addBookmark(currentDocument.id, pageIndex, "Página ${pageIndex + 1}") }) { Icon(Icons.Default.Bookmark, contentDescription = stringResource(R.string.bookmark_page)) }
                    IconButton(onClick = { bookmarkVisible = true }) { Icon(Icons.Default.Bookmarks, contentDescription = stringResource(R.string.show_bookmarks)) }
                    IconButton(onClick = { noteVisible = true }) { Icon(Icons.Default.NoteAdd, contentDescription = stringResource(R.string.add_note)) }
                    IconButton(onClick = { onShare(currentDocument) }) { Icon(Icons.Default.Share, contentDescription = stringResource(R.string.share_pdf)) }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth().background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(currentDocument.pageCount, key = { "${currentDocument.id}-$it" }) { index ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(R.string.page_caps, index + 1), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(7.dp))
                    PdfPagePreview(
                        uri = currentDocument.uri,
                        pageIndex = index,
                        zoom = zoom,
                        onZoomChange = { zoom = it }
                    )
                }
            }
        }

        Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 4.dp) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.page_label, pageIndex + 1), style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                TextButton(onClick = { scope.launch { listState.animateScrollToItem((pageIndex - 1).coerceAtLeast(0)) } }, enabled = pageIndex > 0) { Text(stringResource(R.string.previous)) }
                TextButton(onClick = { scope.launch { listState.animateScrollToItem((pageIndex + 1).coerceAtMost(currentDocument.pageCount - 1)) } }, enabled = pageIndex < currentDocument.pageCount - 1) { Text(stringResource(R.string.next)) }
            }
        }
    }

    if (searchVisible) {
        AlertDialog(
            onDismissRequest = { searchVisible = false },
            title = { Text(stringResource(R.string.search_document)) },
            text = {
                Column {
                    OutlinedTextField(value = searchText, onValueChange = { searchText = it }, label = { Text(stringResource(R.string.word_phrase)) }, singleLine = true)
                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) {
                        Spacer(Modifier.height(8.dp))
                        Text(stringResource(R.string.search_requires_android), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    searchError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                    if (searching) CircularProgressIndicator(Modifier.size(26.dp))
                    searchHits.forEach { hit ->
                        TextButton(onClick = {
                            scope.launch { listState.animateScrollToItem(hit.pageIndex); searchVisible = false }
                        }) {
                            Text(stringResource(R.string.page_matches, hit.pageIndex + 1, hit.occurrences))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(enabled = searchText.isNotBlank() && !searching && Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM, onClick = {
                    scope.launch {
                        searching = true
                        searchError = null
                        searchHits = emptyList()
                        runCatching { viewModel.search(Uri.parse(currentDocument.uri), searchText) }
                            .onSuccess { searchHits = it; if (it.isEmpty()) searchError = context.getString(R.string.no_matches) }
                            .onFailure { searchError = it.message ?: context.getString(R.string.search_failed) }
                        searching = false
                    }
                }) { Text(stringResource(R.string.find_pdf)) }
            },
            dismissButton = { TextButton(onClick = { searchVisible = false }) { Text(stringResource(R.string.close)) } }
        )
    }

    if (bookmarkVisible) {
        BookmarkDialog(
            bookmarks = bookmarks,
            onDismiss = { bookmarkVisible = false },
            onGoTo = { index -> scope.launch { listState.animateScrollToItem(index.coerceIn(0, currentDocument.pageCount - 1)); bookmarkVisible = false } },
            onDelete = { bookmarkId -> viewModel.deleteBookmark(bookmarkId) }
        )
    }

    if (noteVisible) {
        NoteDialog(
            notes = notes,
            noteText = noteText,
            onTextChange = { noteText = it },
            onDismiss = { noteVisible = false },
            onSave = {
                viewModel.addNote(currentDocument.id, pageIndex, noteText)
                noteText = ""
            },
            onDelete = { noteId -> viewModel.deleteNote(noteId) }
        )
    }
}

@Composable
private fun PdfPagePreview(uri: String, pageIndex: Int, zoom: Float, onZoomChange: (Float) -> Unit) {
    val context = LocalContext.current
    val config = LocalConfiguration.current
    val density = LocalDensity.current
    val requestedWidth = with(density) { (config.screenWidthDp.dp - 26.dp).roundToPx().coerceAtLeast(480) }
    val pageResult: Result<Bitmap>? by produceState<Result<Bitmap>?>(initialValue = null, uri, pageIndex, requestedWidth) {
        value = withContext(Dispatchers.IO) {
            runCatching { PdfRenderEngine(context.contentResolver).renderPage(Uri.parse(uri), pageIndex, requestedWidth) }
        }
    }
    DisposableEffect(pageResult) {
        onDispose { pageResult?.getOrNull()?.recycle() }
    }
    Surface(shape = RoundedCornerShape(8.dp), shadowElevation = 5.dp, color = androidx.compose.ui.graphics.Color.White, modifier = Modifier.fillMaxWidth()) {
        when {
            pageResult == null -> Box(Modifier.fillMaxWidth().height(420.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            pageResult!!.isFailure -> Box(Modifier.fillMaxWidth().height(180.dp).padding(18.dp), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.render_error), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            else -> Image(
                pageResult!!.getOrThrow().asImageBitmap(),
                contentDescription = stringResource(R.string.page_label, pageIndex + 1),
                modifier = Modifier.fillMaxWidth().graphicsLayer { scaleX = zoom; scaleY = zoom }.pointerInput(pageIndex, zoom) {
                    detectTransformGestures { _, _, zoomChange, _ -> onZoomChange((zoom * zoomChange).coerceIn(1f, 4f)) }
                },
                contentScale = ContentScale.FillWidth
            )
        }
    }
}

@Composable
private fun BookmarkDialog(
    bookmarks: List<BookmarkEntity>,
    onDismiss: () -> Unit,
    onGoTo: (Int) -> Unit,
    onDelete: (Long) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.bookmarks)) },
        text = {
            if (bookmarks.isEmpty()) Text(stringResource(R.string.no_bookmarks))
            else Column {
                bookmarks.forEach { item ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { onGoTo(item.pageIndex) }, modifier = Modifier.weight(1f)) {
                            Text("${item.label} · " + stringResource(R.string.page_label, item.pageIndex + 1))
                        }
                        IconButton(onClick = { onDelete(item.id) }) { Icon(Icons.Default.Close, contentDescription = stringResource(R.string.delete_bookmark)) }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) } }
    )
}

@Composable
private fun NoteDialog(
    notes: List<ReadingNoteEntity>,
    noteText: String,
    onTextChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    onDelete: (Long) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.reading_notes)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.notes_private), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(value = noteText, onValueChange = onTextChange, label = { Text(stringResource(R.string.new_note_page)) }, minLines = 2)
                if (notes.isNotEmpty()) {
                    HorizontalDivider()
                    notes.take(8).forEach { note ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(stringResource(R.string.page_label, note.pageIndex + 1), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                Text(note.text, style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = { onDelete(note.id) }) { Icon(Icons.Default.Close, contentDescription = stringResource(R.string.delete_bookmark)) }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onSave, enabled = noteText.isNotBlank()) { Text(stringResource(R.string.save_note)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) } }
    )
}
