package com.lepramim.ui.leitor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp

/** Pesquisar no texto da Leitura: estado, barra de busca e a procura (sem diferença de maiúscula nem acento). */
class Busca {
    var aberta by mutableStateOf(false)
    var termo by mutableStateOf("")
    var achados by mutableStateOf<List<IntRange>>(emptyList())
    var atual by mutableIntStateOf(0)

    /** Trecho em foco (o que a tela rola até mostrar), ou null sem resultado. */
    val emFoco: IntRange? get() = achados.getOrNull(atual)

    fun procurar(texto: String) {
        achados = achar(texto, termo)
        atual = atual.coerceIn(0, (achados.size - 1).coerceAtLeast(0))
    }
    fun proximo() { if (achados.isNotEmpty()) atual = (atual + 1) % achados.size }
    fun anterior() { if (achados.isNotEmpty()) atual = (atual - 1 + achados.size) % achados.size }
    fun fechar() { aberta = false; termo = ""; achados = emptyList(); atual = 0 }

    companion object {
        /** Posições do termo no texto. Compara letra a letra sem acento, então as posições valem no texto original. */
        fun achar(texto: String, termo: String): List<IntRange> {
            val t = termo.trim()
            if (t.isEmpty()) return emptyList()
            val base = simples(texto)
            val procura = simples(t)
            val lista = mutableListOf<IntRange>()
            var i = base.indexOf(procura)
            while (i >= 0) {
                lista += i until i + procura.length
                i = base.indexOf(procura, i + procura.length)
            }
            return lista
        }

        /** Mesma quantidade de letras do original: cada letra vira a sua forma minúscula e sem acento. */
        private fun simples(s: String): String = buildString(s.length) {
            for (c in s) {
                val sem = java.text.Normalizer.normalize(c.toString(), java.text.Normalizer.Form.NFD)[0]
                append(sem.lowercaseChar())
            }
        }
    }
}

@Composable
fun rememberBusca(): Busca = remember { Busca() }

/** Barra de busca embaixo do topo: campo, "2 de 5", anterior, próximo e fechar. */
@Composable
fun BarraBusca(busca: Busca, texto: String) {
    LaunchedEffect(busca.termo, texto) { busca.procurar(texto) }
    AnimatedVisibility(visible = busca.aberta, enter = expandVertically(), exit = shrinkVertically()) {
        val cs = MaterialTheme.colorScheme
        val foco = remember { FocusRequester() }
        LaunchedEffect(Unit) { runCatching { foco.requestFocus() } }
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = cs.surfaceContainerLowest,
                border = BorderStroke(1.dp, cs.outline.copy(alpha = 0.5f)),
                modifier = Modifier.weight(1f).height(48.dp),
            ) {
                Row(Modifier.padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    val estilo = MaterialTheme.typography.bodyLarge.copy(color = cs.onSurface)
                    Box(Modifier.weight(1f)) {
                        if (busca.termo.isEmpty()) Text("Pesquisar", style = estilo, color = cs.onSurfaceVariant.copy(alpha = 0.7f), maxLines = 1)
                        BasicTextField(
                            value = busca.termo, onValueChange = { busca.termo = it; busca.atual = 0 },
                            singleLine = true, textStyle = estilo, cursorBrush = SolidColor(cs.primary),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search, autoCorrectEnabled = false),
                            keyboardActions = KeyboardActions(onSearch = { busca.proximo() }),
                            modifier = Modifier.fillMaxWidth().focusRequester(foco),
                        )
                    }
                    if (busca.termo.isNotBlank()) Text(
                        if (busca.achados.isEmpty()) "0" else "${busca.atual + 1} de ${busca.achados.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (busca.achados.isEmpty()) cs.error else cs.onSurfaceVariant,
                        maxLines = 1, softWrap = false,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
            }
            IconButton(onClick = busca::anterior, enabled = busca.achados.size > 1) {
                Icon(Icons.Outlined.KeyboardArrowUp, contentDescription = "Anterior")
            }
            IconButton(onClick = busca::proximo, enabled = busca.achados.size > 1) {
                Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = "Próximo")
            }
            IconButton(onClick = busca::fechar) { Icon(Icons.Outlined.Close, contentDescription = "Fechar") }
        }
    }
}
