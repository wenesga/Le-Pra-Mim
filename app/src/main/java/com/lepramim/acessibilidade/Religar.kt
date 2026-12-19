// Religa a acessibilidade (Marcar na tela) quando o modo de jogo do Red Magic a derruba.
package com.lepramim.acessibilidade

import android.Manifest
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.SystemClock
import android.provider.Settings
import android.util.Log
import android.view.accessibility.AccessibilityManager
import com.lepramim.atalhos.MarcarTela
import java.io.File
import java.time.LocalDateTime

private const val PAUSA = 800L
private const val INTERVALO_MINIMO = 10_000L
private const val TAMANHO_DO_REGISTRO = 20_000L
private var ultimaVez = 0L
private val trava = Any()

/** Demora quase um segundo quando precisa religar: chamar fora da thread principal. */
fun religarSeCaiu(contexto: Context) = synchronized(trava) {
    val arquivos = contexto.contentResolver
    val nosso = ComponentName(contexto, MarcarTela::class.java)
    val ligados = ligados(contexto)
    val naLista = ligados.any { ComponentName.unflattenFromString(it) == nosso }
    val funcionando = contexto.getSystemService(AccessibilityManager::class.java)
        .getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
        .any { ComponentName.unflattenFromString(it.id) == nosso }
    val chaveGeral = Settings.Secure.getInt(arquivos, Settings.Secure.ACCESSIBILITY_ENABLED, 0) == 1
    val permitido = contexto.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) ==
        PackageManager.PERMISSION_GRANTED

    // Fora da lista quer dizer que a pessoa desligou: aí não religa.
    val agora = SystemClock.elapsedRealtime()
    val recente = ultimaVez != 0L && agora - ultimaVez < INTERVALO_MINIMO
    if (permitido && naLista && !(funcionando && chaveGeral) && !recente) {
        ultimaVez = agora
        runCatching {
            // Sair e voltar para a lista faz o Android iniciar de novo um serviço que foi morto.
            gravarLista(contexto, ligados(contexto).filter { ComponentName.unflattenFromString(it) != nosso })
            // Sem a pausa o Android lê só o resultado final, igual ao de antes, e não faz nada.
            Thread.sleep(PAUSA)
            // Lê de novo: outro app pode ter mudado a lista durante a pausa.
            val outros = ligados(contexto).filter { ComponentName.unflattenFromString(it) != nosso }
            gravarLista(contexto, outros + nosso.flattenToString())
            Settings.Secure.putInt(arquivos, Settings.Secure.ACCESSIBILITY_ENABLED, 1)
            anotar(contexto, "Religou a acessibilidade")
        }.onFailure { anotar(contexto, "Falha ao religar: $it") }
    }
}

private fun ligados(contexto: Context): List<String> =
    Settings.Secure.getString(contexto.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
        .orEmpty().split(':').filter { it.isNotEmpty() }

private fun gravarLista(contexto: Context, servicos: List<String>) {
    Settings.Secure.putString(
        contexto.contentResolver,
        Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
        servicos.joinToString(":"),
    )
}

// Fica em arquivo para conferir depois de um jogo, mesmo que o logcat já tenha sumido.
private fun anotar(contexto: Context, texto: String) {
    Log.i("Religar", texto)
    runCatching {
        val arquivo = File(contexto.getExternalFilesDir(null), "religar.txt")
        if (arquivo.length() > TAMANHO_DO_REGISTRO) arquivo.delete()
        arquivo.appendText("${LocalDateTime.now()} $texto\n")
    }
}
