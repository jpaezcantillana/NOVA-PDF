package com.novapdf.app.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.novapdf.app.R
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.compose.foundation.layout.padding
import com.novapdf.app.data.database.DocumentEntity
import com.novapdf.app.presentation.AppViewModel
import com.novapdf.app.ui.theme.NovaPdfTheme
import kotlinx.coroutines.launch

@Composable
fun NovaPdfRoot(initialUri: Uri?, onInitialUriConsumed: () -> Unit) {
    val viewModel: AppViewModel = viewModel()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    NovaPdfTheme(themeMode = themeMode) {
        NovaPdfApplication(viewModel, initialUri, onInitialUriConsumed)
    }
}

@Composable
private fun NovaPdfApplication(
    viewModel: AppViewModel,
    initialUri: Uri?,
    onInitialUriConsumed: () -> Unit
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val documents by viewModel.documents.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val reduceMotion by viewModel.reduceMotion.collectAsStateWithLifecycle()
    val languageCode by viewModel.language.collectAsStateWithLifecycle()

    LaunchedEffect(languageCode) {
        val languageTag = when (languageCode) {
            "zh-CN" -> "zh-CN"
            else -> languageCode
        }
        val locales = if (languageCode == "system") LocaleListCompat.getEmptyLocaleList() else LocaleListCompat.forLanguageTags(languageTag)
        AppCompatDelegate.setApplicationLocales(locales)
    }
    var removeTarget by remember { mutableStateOf<DocumentEntity?>(null) }
    var pendingImages by remember { mutableStateOf<List<Uri>>(emptyList()) }

    val createPdfLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { outputUri ->
        if (outputUri != null && pendingImages.isNotEmpty()) {
            scope.launch {
                runCatching { viewModel.convertImagesToPdf(pendingImages, outputUri) }
                    .onSuccess { count -> snackbarHostState.showSnackbar(context.getString(R.string.pdf_created, count)) }
                    .onFailure { error -> snackbarHostState.showSnackbar(error.message ?: context.getString(R.string.pdf_create_failed)) }
                pendingImages = emptyList()
            }
        }
    }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isNotEmpty()) {
            pendingImages = uris
            createPdfLauncher.launch("NOVA_Imagenes_${System.currentTimeMillis()}.pdf")
        }
    }
    val pdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching { viewModel.importDocument(uri) }
                    .onSuccess { id ->
                        snackbarHostState.showSnackbar(context.getString(R.string.document_imported))
                        navController.navigate("reader/$id")
                    }
                    .onFailure { error -> snackbarHostState.showSnackbar(error.message ?: context.getString(R.string.pdf_open_failed)) }
            }
        }
    }

    LaunchedEffect(initialUri) {
        val uri = initialUri ?: return@LaunchedEffect
        runCatching { viewModel.importDocument(uri) }
            .onSuccess { id -> navController.navigate("reader/$id") }
            .onFailure { snackbarHostState.showSnackbar(it.message ?: context.getString(R.string.shared_pdf_failed)) }
        onInitialUriConsumed()
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isReader = currentRoute?.startsWith("reader") == true

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (!isReader) {
                BottomNavigationBar(currentRoute) { route ->
                    navController.navigate(route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") {
                HomeScreen(
                    documents = documents,
                    onImport = { pdfPicker.launch(arrayOf("application/pdf")) },
                    onOpen = { navController.navigate("reader/${it.id}") },
                    onFavorite = { viewModel.setFavorite(it.id, !it.isFavorite) },
                    onShare = { sharePdf(context, it) },
                    onRemove = { removeTarget = it },
                    onRename = { document, name ->
                        scope.launch {
                            runCatching { viewModel.renameDocument(document.id, name) }
                                .onSuccess { snackbarHostState.showSnackbar(context.getString(R.string.rename_success)) }
                                .onFailure { snackbarHostState.showSnackbar(it.message ?: context.getString(R.string.rename_failed)) }
                        }
                    },
                    onGoLibrary = { navController.navigate("library") },
                    onGoSettings = { navController.navigate("settings") },
                    reduceMotion = reduceMotion
                )
            }
            composable("library") {
                LibraryScreen(
                    documents = documents,
                    onImport = { pdfPicker.launch(arrayOf("application/pdf")) },
                    onOpen = { navController.navigate("reader/${it.id}") },
                    onFavorite = { viewModel.setFavorite(it.id, !it.isFavorite) },
                    onShare = { sharePdf(context, it) },
                    onRemove = { removeTarget = it },
                    onRename = { document, name ->
                        scope.launch {
                            runCatching { viewModel.renameDocument(document.id, name) }
                                .onSuccess { snackbarHostState.showSnackbar(context.getString(R.string.rename_success)) }
                                .onFailure { snackbarHostState.showSnackbar(it.message ?: context.getString(R.string.rename_failed)) }
                        }
                    }
                )
            }
            composable("tools") {
                ToolsScreen(onCreatePdfFromImages = { imagePicker.launch(arrayOf("image/*")) })
            }
            composable("favorites") {
                FavoritesScreen(
                    favorites = favorites,
                    onOpen = { navController.navigate("reader/${it.id}") },
                    onFavorite = { viewModel.setFavorite(it.id, !it.isFavorite) },
                    onShare = { sharePdf(context, it) },
                    onRemove = { removeTarget = it },
                    onRename = { document, name ->
                        scope.launch {
                            runCatching { viewModel.renameDocument(document.id, name) }
                                .onSuccess { snackbarHostState.showSnackbar(context.getString(R.string.rename_success)) }
                                .onFailure { snackbarHostState.showSnackbar(it.message ?: context.getString(R.string.rename_failed)) }
                        }
                    }
                )
            }
            composable("settings") {
                val theme by viewModel.themeMode.collectAsStateWithLifecycle()
                SettingsScreen(
                    themeMode = theme,
                    reduceMotion = reduceMotion,
                    onThemeChange = { value -> viewModel.setThemeMode(value) },
                    onReduceMotionChange = { value -> viewModel.setReduceMotion(value) },
                    languageCode = languageCode,
                    onLanguageChange = { code -> viewModel.setLanguage(code) }
                )
            }
            composable(
                route = "reader/{documentId}",
                arguments = listOf(navArgument("documentId") { type = NavType.LongType })
            ) { entry ->
                val id = entry.arguments?.getLong("documentId") ?: return@composable
                ReaderScreen(
                    documentId = id,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onShare = { sharePdf(context, it) }
                )
            }
        }
    }

    ConfirmRemoveDialog(
        document = removeTarget,
        onDismiss = { removeTarget = null },
        onConfirm = {
            removeTarget?.let { viewModel.deleteRecord(it.id) }
            removeTarget = null
        }
    )
}

private fun sharePdf(context: Context, document: DocumentEntity) {
    val uri = Uri.parse(document.uri)
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    runCatching { context.startActivity(Intent.createChooser(sendIntent, "${context.getString(R.string.share)} ${document.title}")) }
}
