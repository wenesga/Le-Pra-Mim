package com.lepramim.ui.leitor

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions
import com.google.mlkit.vision.documentscanner.GmsDocumentScanning
import com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult
import kotlinx.coroutines.launch

/**
 * Scanner de documento do Google (câmera com os quatro cantos e correção de perspectiva, ou imagem da galeria).
 * Devolve a função que abre o scanner; as páginas escaneadas vão para [aoEscanear].
 */
@Composable
fun rememberScanner(avisos: SnackbarHostState, aoEscanear: (List<Uri>) -> Unit): () -> Unit {
    val contexto = LocalContext.current
    val escopo = rememberCoroutineScope()
    val escanear = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { r ->
        val paginas = GmsDocumentScanningResult.fromActivityResultIntent(r.data)?.pages?.map { it.imageUri }.orEmpty()
        if (paginas.isNotEmpty()) aoEscanear(paginas)
    }
    return {
        val opcoes = GmsDocumentScannerOptions.Builder()
            .setGalleryImportAllowed(true)
            .setPageLimit(10)
            .setResultFormats(GmsDocumentScannerOptions.RESULT_FORMAT_JPEG)
            .setScannerMode(GmsDocumentScannerOptions.SCANNER_MODE_BASE)
            .build()
        val atividade = contexto as? android.app.Activity
        if (atividade != null) {
            GmsDocumentScanning.getClient(opcoes).getStartScanIntent(atividade)
                .addOnSuccessListener { escanear.launch(IntentSenderRequest.Builder(it).build()) }
                .addOnFailureListener { escopo.launch { avisos.showSnackbar("O scanner não está disponível neste aparelho") } }
        }
    }
}
