/** Página Filtros das Configurações: Markdown, limite de texto da página e as expressões regulares do usuário. */
package com.lepramim.ui.ajustes

import com.wenes.tema.relevoBotao
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalDensity
import com.lepramim.ui.theme.Espaco
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import com.lepramim.ui.theme.FormaBotao
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lepramim.ui.LeitorViewModel
import com.lepramim.ui.Rota
import com.lepramim.ui.componentes.LinhaSwitch
import com.lepramim.ui.componentes.Pagina
import com.lepramim.ui.componentes.Secao

@Composable
fun PaginaFiltros(vm: LeitorViewModel, avisos: SnackbarHostState, voltar: () -> Unit) {
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    var novo by remember { mutableStateOf("") }
    var erro by remember { mutableStateOf<String?>(null) }
    val adicionar = {
        erro = vm.adicionarFiltro(novo)
        if (erro == null) novo = ""
    }
    var remover by remember { mutableStateOf<String?>(null) }
    remover?.let { filtro ->
        com.lepramim.ui.componentes.CaixaDialogo(
            titulo = "Remover filtro?", aoFechar = { remover = null }, textoAcao = "Remover", destrutivo = true,
            aoConfirmar = { vm.removerFiltro(filtro); remover = null },
        ) {
            Text(
                filtro, fontFamily = FontFamily.Monospace, maxLines = 8, overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    Pagina(Rota.FILTROS.titulo, voltar, avisos) {
        Secao("Padrão") {
            LinhaSwitch("Ignorar Markdown", prefs.markdown, vm::definirMarkdown, resumo = "Não ler marcações de formatação.")
        }
        Secao("Limite de texto da página") {
            com.lepramim.ui.componentes.Segmentado(
                listOf(5_000 to "5 mil", 10_000 to "10 mil", 30_000 to "30 mil", 0 to "Tudo"),
                prefs.limiteLink,
            ) { vm.definirLimiteLink(it) }
        }
        Secao("Seus filtros") {
            Text(
                "Cada filtro é uma expressão regular. O que ela encontrar no texto não é lido.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            prefs.filtros.forEach { f ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(f, fontFamily = FontFamily.Monospace, modifier = Modifier.weight(1f))
                    IconButton(onClick = { remover = f }) { Icon(Icons.Outlined.Close, contentDescription = "Remover") }
                }
            }
            // Com o teclado aberto, o campo, a explicação e o botão sobem juntos.
            val visao = remember { BringIntoViewRequester() }
            var focado by remember { mutableStateOf(false) }
            var tamanho by remember { mutableStateOf(IntSize.Zero) }
            val teclado = WindowInsets.ime.getBottom(LocalDensity.current)
            val folga = with(LocalDensity.current) { Espaco.gg.toPx() }
            LaunchedEffect(focado, teclado, tamanho) {
                // A folga deixa o botão afastado do teclado.
                if (focado) visao.bringIntoView(Rect(0f, 0f, tamanho.width.toFloat(), tamanho.height + folga))
            }
            Column(
                Modifier.bringIntoViewRequester(visao).onSizeChanged { tamanho = it }.onFocusChanged { focado = it.hasFocus },
                verticalArrangement = Arrangement.spacedBy(Espaco.g),
            ) {
                com.lepramim.ui.componentes.CampoTexto(
                    "Expressão regular", novo, aoMudar = { novo = it; erro = null }, mono = true,
                    erro = erro != null, apoio = erro ?: "Só a expressão, sem barras. Exemplo: #+",
                )
                Button(onClick = { adicionar() }, shape = FormaBotao, colors = com.lepramim.ui.theme.corBotao(), modifier = Modifier.fillMaxWidth().height(48.dp).relevoBotao(FormaBotao)) { Text("Adicionar") }
            }
        }
    }
}
