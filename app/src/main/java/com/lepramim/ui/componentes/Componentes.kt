package com.lepramim.ui.componentes

import com.wenes.tema.relevoBotao
import com.wenes.tema.relevoCartao
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.outlined.UnfoldMore
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.clickable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.lepramim.ui.theme.Espaco

/** Avisos na parte de baixo: caixa própria, do tamanho exato do texto, centralizada. */
@Composable
fun HostAvisos(avisos: SnackbarHostState) {
    SnackbarHost(avisos) { dados ->
        val acao = dados.visuals.actionLabel
        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
            androidx.compose.material3.Surface(
                shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shadowElevation = 6.dp,
            ) {
                Row(
                    Modifier.padding(start = 20.dp, end = if (acao == null) 20.dp else 8.dp, top = if (acao == null) 12.dp else 4.dp, bottom = if (acao == null) 12.dp else 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(dados.visuals.message, style = MaterialTheme.typography.bodyMedium)
                    if (acao != null) androidx.compose.material3.TextButton(onClick = { dados.performAction() }) {
                        Text(acao, color = MaterialTheme.colorScheme.onPrimary, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/** Moldura das páginas de Ajustes: barra com seta de voltar e conteúdo rolável. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Pagina(
    titulo: String,
    aoVoltar: () -> Unit,
    avisos: SnackbarHostState,
    conteudo: @Composable ColumnScope.() -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(titulo) },
                navigationIcon = {
                    IconButton(onClick = aoVoltar) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Voltar") }
                },
            )
        },
        snackbarHost = { HostAvisos(avisos) },
    ) { margens ->
        Column(
            // imePadding: com o teclado aberto a rolagem encolhe e o campo em uso sobe.
            Modifier.fillMaxSize().padding(margens).consumeWindowInsets(margens).imePadding()
                .verticalScroll(rememberScrollState()).padding(Espaco.gg),
            verticalArrangement = Arrangement.spacedBy(Espaco.xg),
            content = conteudo,
        )
    }
}

/** Sombra dos cartões (vale para todos): o suave da cor sozinho quase não se destaca do fundo, principalmente no tema claro. */
fun Modifier.sombraCartao(forma: androidx.compose.ui.graphics.Shape) = this.relevoCartao(forma)

/**
 * Sombra de uma faixa fixa (painel de cima ou de baixo) sobre o texto: a sombra padrão do Android cai para o lado
 * errado e some, então esta é desenhada na divisão, do tamanho da faixa e centrada.
 */
@Composable
fun Modifier.sombraFaixa(paraCima: Boolean, fator: Float = 1f, alturaDp: Float = 18f, suave: Boolean = false): Modifier {
    val escuro = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val intensidade = (if (escuro) 0.22f else 0.08f) * fator
    return this.drawBehind {
        val altura = alturaDp.dp.toPx()
        val cor = androidx.compose.ui.graphics.Color.Black.copy(alpha = intensidade)
        val transparente = androidx.compose.ui.graphics.Color.Transparent
        // Suave: mais paradas no degradê, para a sombra esmaecer devagar em vez de cair de uma vez.
        val cores = if (suave) listOf(cor, cor.copy(alpha = intensidade * 0.55f), cor.copy(alpha = intensidade * 0.2f), transparente) else listOf(cor, transparente)
        if (paraCima) drawRect(
            brush = androidx.compose.ui.graphics.Brush.verticalGradient(cores.reversed(), startY = -altura, endY = 0f),
            topLeft = androidx.compose.ui.geometry.Offset(0f, -altura),
            size = androidx.compose.ui.geometry.Size(size.width, altura),
        ) else drawRect(
            brush = androidx.compose.ui.graphics.Brush.verticalGradient(cores, startY = size.height, endY = size.height + altura),
            topLeft = androidx.compose.ui.geometry.Offset(0f, size.height),
            size = androidx.compose.ui.geometry.Size(size.width, altura),
        )
    }
}

/** Linha fina que separa itens de um mesmo cartão. */
@Composable
fun Divisor() = androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

/** Seletor de uma opção, estilo faixa: faixa neutra e a escolhida preenchida com o tom do botão. */
@Composable
fun <T> Segmentado(opcoes: List<Pair<T, String>>, selecionado: T, modifier: Modifier = Modifier, fundo: androidx.compose.ui.graphics.Color? = null, aoEscolher: (T) -> Unit) {
    val cs = MaterialTheme.colorScheme
    androidx.compose.foundation.layout.Row(
        modifier.fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(fundo ?: com.wenes.tema.corBaseSeletor())
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        opcoes.forEach { (valor, nome) ->
            val sel = valor == selecionado
            val fundo by androidx.compose.animation.animateColorAsState(if (sel) cs.primary else androidx.compose.ui.graphics.Color.Transparent, label = "segmento")
            Box(
                Modifier.weight(1f)
                    .relevoBotao(androidx.compose.foundation.shape.RoundedCornerShape(8.dp), sel)
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                    .background(fundo)
                    .clickable { aoEscolher(valor) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    nome, maxLines = 1, softWrap = false,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (sel) cs.onPrimary else cs.onSurfaceVariant,
                )
            }
        }
    }
}

/** Grupo de ajustes: título e, por padrão, o conteúdo dentro de um cartão com sombra. */
@Composable
fun Secao(titulo: String, neutro: Boolean = false, cartao: Boolean = true, margemVertical: androidx.compose.ui.unit.Dp = Espaco.gg, conteudo: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Espaco.g)) {
        Text(
            titulo, style = MaterialTheme.typography.titleSmall,
            color = if (neutro) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
        )
        if (cartao) {
            val forma = com.wenes.tema.FormaDoCartao
            Column(
                Modifier.fillMaxWidth().sombraCartao(forma).clip(forma)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .padding(horizontal = Espaco.gg, vertical = margemVertical),
                verticalArrangement = Arrangement.spacedBy(Espaco.g),
            ) { conteudo() }
        } else conteudo()
    }
}

@Composable
fun LinhaSwitch(titulo: String, marcado: Boolean, aoMudar: (Boolean) -> Unit, resumo: String? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(titulo, style = MaterialTheme.typography.bodyLarge)
            if (resumo != null) Text(resumo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = marcado, onCheckedChange = aoMudar, colors = androidx.compose.material3.SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary, checkedThumbColor = MaterialTheme.colorScheme.onPrimary, checkedBorderColor = MaterialTheme.colorScheme.primary))
    }
}

/** Caixa de escolha: rótulo em cima e, embaixo, o valor numa caixa com borda e setas, que se vê que é de tocar. */
@Composable
fun CaixaEscolha(
    rotulo: String, valor: String, modifier: Modifier = Modifier,
    fonte: androidx.compose.ui.text.font.FontFamily? = null, aoTocar: () -> Unit,
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(rotulo, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        androidx.compose.material3.Surface(
            onClick = aoTocar,
            shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            androidx.compose.foundation.layout.Row(
                Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(valor, Modifier.weight(1f), fontFamily = fonte, style = MaterialTheme.typography.titleMedium)
                Icon(Icons.Outlined.UnfoldMore, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** Campo de texto no mesmo desenho da CaixaEscolha: rótulo em cima, caixa com borda, apoio ou erro embaixo. */
@Composable
fun CampoTexto(
    rotulo: String, valor: String, modifier: Modifier = Modifier, aoMudar: (String) -> Unit = {},
    somenteLeitura: Boolean = false, dica: String = "", erro: Boolean = false, apoio: String? = null, mono: Boolean = false,
    unica: Boolean = true, teclado: androidx.compose.foundation.text.KeyboardOptions = androidx.compose.foundation.text.KeyboardOptions.Default,
) {
    val cs = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (rotulo.isNotEmpty()) Text(rotulo, style = MaterialTheme.typography.labelLarge, color = cs.onSurfaceVariant)
        androidx.compose.material3.Surface(
            shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
            color = cs.surfaceContainerLowest,
            border = androidx.compose.foundation.BorderStroke(1.dp, if (erro) cs.error else cs.outline.copy(alpha = 0.5f)),
            modifier = if (unica) Modifier.fillMaxWidth() else Modifier.fillMaxWidth().weight(1f),
        ) {
            val estilo = MaterialTheme.typography.titleMedium.copy(
                color = cs.onSurface,
                fontFamily = if (mono) androidx.compose.ui.text.font.FontFamily.Monospace else null,
            )
            Box(Modifier.padding(horizontal = 16.dp, vertical = 14.dp).then(if (unica) Modifier else Modifier.fillMaxSize())) {
                if (valor.isEmpty() && dica.isNotEmpty()) Text(dica, style = estilo, color = cs.onSurfaceVariant.copy(alpha = 0.7f), maxLines = 1)
                androidx.compose.foundation.text.BasicTextField(
                    value = valor, onValueChange = aoMudar, readOnly = somenteLeitura, singleLine = unica, keyboardOptions = teclado,
                    textStyle = estilo, cursorBrush = androidx.compose.ui.graphics.SolidColor(cs.primary),
                    modifier = if (unica) Modifier.fillMaxWidth() else Modifier.fillMaxSize(),
                )
            }
        }
        if (apoio != null) Text(apoio, style = MaterialTheme.typography.bodySmall, color = if (erro) cs.error else cs.onSurfaceVariant)
    }
}

/** Lista suspensa de escolha única. `opcoes` são pares (id, nome); a escolhida fica em destaque. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Seletor(
    rotulo: String, valor: String, opcoes: List<Pair<String, String>>, escolher: (String) -> Unit,
    favoritas: List<String>? = null, alternarFavorita: ((String) -> Unit)? = null,
) {
    var aberto by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = aberto, onExpandedChange = { aberto = it }) {
        CaixaEscolha(rotulo, valor, Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)) { aberto = true }
        ExposedDropdownMenu(
            expanded = aberto, onDismissRequest = { aberto = false },
            // Com estrelas, a lista fica estreita: nome e estrela perto um do outro.
            modifier = if (favoritas != null) Modifier.width(200.dp) else Modifier,
        ) {
            opcoes.forEach { (id, nome) ->
                val atual = nome == valor
                DropdownMenuItem(
                    text = {
                        Text(
                            nome,
                            color = if (atual) com.wenes.tema.textoDestaque() else Color.Unspecified,
                            fontWeight = if (atual) FontWeight.Bold else null,
                        )
                    },
                    trailingIcon = if (favoritas != null && alternarFavorita != null) {
                        {
                            val fav = id in favoritas
                            IconButton(onClick = { alternarFavorita(id) }) {
                                Icon(
                                    if (fav) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                    contentDescription = "Favorita",
                                    tint = if (fav) com.wenes.tema.textoDestaque() else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    } else null,
                    onClick = { escolher(id); aberto = false },
                )
            }
        }
    }
}
