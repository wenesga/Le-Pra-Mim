package com.lepramim.ui.ajustes

import com.wenes.tema.relevoBotao
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import com.lepramim.ui.componentes.sombraCartao
import com.lepramim.ui.theme.FormaBotao
import com.lepramim.ui.theme.corBotaoRemover
import com.lepramim.ui.theme.corBotaoSuave
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.AccessibilityNew
import com.wenes.tema.IconeAutomatica
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Close
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.IconButton
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lepramim.atalhos.MarcarTela
import com.lepramim.data.CorDestaque
import com.lepramim.data.FundoEscuro
import com.lepramim.data.Preferencias
import com.lepramim.data.TemaApp
import com.lepramim.ui.LeitorViewModel
import com.lepramim.ui.Rota
import com.lepramim.ui.componentes.LinhaSwitch
import com.lepramim.ui.componentes.Pagina
import com.lepramim.ui.componentes.Secao
import com.lepramim.ui.theme.Espaco
import com.lepramim.ui.theme.familia
import com.wenes.tema.amostraDe
import java.util.Locale

private val PT = Locale("pt", "BR")

private fun acessibilidadeLigada(c: Context): Boolean {
    val lista = Settings.Secure.getString(c.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES).orEmpty()
    return lista.split(':').any { ComponentName.unflattenFromString(it) == ComponentName(c, MarcarTela::class.java) }
}

/** Estado da acessibilidade, atualizado ao voltar das configurações do Android. */
@Composable
private fun rememberAcessibilidade(): Boolean {
    val contexto = LocalContext.current
    var ligada by remember { mutableStateOf(acessibilidadeLigada(contexto)) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { ligada = acessibilidadeLigada(contexto) }
    return ligada
}

// ---------------------------------------------------------------- Lista

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaAjustes(vm: LeitorViewModel, avisos: SnackbarHostState, navegar: (Rota) -> Unit, voltar: () -> Unit) {
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val acessibilidade = rememberAcessibilidade()
    val itens: List<Triple<Rota, ImageVector, String>> = listOf(
        Triple(Rota.VOZ, Icons.AutoMirrored.Outlined.VolumeUp,
            (if (prefs.azure) "Azure" else "Aparelho") + " · " + formatarVelocidade(prefs.velocidade)),
        Triple(Rota.AZURE, Icons.Outlined.Cloud, if (prefs.chave.isEmpty()) "Sem chave" else "Chave configurada"),
        Triple(Rota.FILTROS, Icons.Outlined.FilterAlt,
            (if (prefs.markdown) "Markdown" else "Sem Markdown") + " · " + prefs.filtros.size + " próprios"),
        Triple(Rota.APARENCIA, Icons.Outlined.Palette,
            prefs.tema.rotulo + " · " + prefs.cor.rotulo),
        Triple(Rota.BACKUP, Icons.Outlined.Backup, if (prefs.pastaBackup.isEmpty()) "Manual" else "Automático ligado"),
        Triple(Rota.ATALHOS, Icons.Outlined.TouchApp, "Marcar na tela: " + if (acessibilidade) "ligado" else "desligado"),
    )
    Pagina(Rota.AJUSTES.titulo, voltar, avisos) {
        // Itens quase colados num bloco só: cantos grandes só em cima do primeiro e embaixo do último.
        Column(
            Modifier.sombraCartao(com.wenes.tema.FormaDoCartao)
                .background(MaterialTheme.colorScheme.background, androidx.compose.foundation.shape.RoundedCornerShape(16.dp)),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(3.dp),
        ) {
            itens.forEachIndexed { i, (rota, icone, resumo) ->
                val grande = 16.dp
                val pequeno = 4.dp
                androidx.compose.material3.Surface(
                    onClick = { navegar(rota) },
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(
                        topStart = if (i == 0) grande else pequeno, topEnd = if (i == 0) grande else pequeno,
                        bottomStart = if (i == itens.lastIndex) grande else pequeno, bottomEnd = if (i == itens.lastIndex) grande else pequeno,
                    ),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    ListItem(
                        leadingContent = { Icon(icone, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                        headlineContent = { Text(rota.titulo) },
                        supportingContent = { Text(resumo) },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Voz

@Composable
fun PaginaVoz(vm: LeitorViewModel, avisos: SnackbarHostState, navegar: (Rota) -> Unit, voltar: () -> Unit) {
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    Pagina(Rota.VOZ.titulo, voltar, avisos) {
        Secao("Motor") { SeletorMotor(vm) }
        Secao("Voz") {
            if (prefs.azure) {
                if (prefs.chave.isEmpty()) {
                    Text("Falta a chave da Azure.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                    Button(onClick = { navegar(Rota.AZURE) }, modifier = Modifier.height(48.dp).relevoBotao(FormaBotao), shape = FormaBotao, colors = corBotaoSuave()) { Text("Configurar") }
                }
                SeletorVozAzure(vm)
            } else SeletorVozAparelho(vm)
            com.lepramim.ui.componentes.Divisor()
            ControleVelocidade(vm)
        }
        Secao("Leitura") {
            LinhaSwitch("Destacar", prefs.destacar, vm::definirDestacar, resumo = "Marca a palavra que está sendo lida. Na Azure ela é estimada; no aparelho, só quando o motor informa.")
        }
    }
}

// ---------------------------------------------------------------- Azure

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaginaAzure(vm: LeitorViewModel, avisos: SnackbarHostState, voltar: () -> Unit) {
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val mensagem by vm.mensagem.collectAsStateWithLifecycle()
    val contexto = LocalContext.current
    var regiao by remember(prefs.regiao) { mutableStateOf(prefs.regiao) }
    var remover by remember { mutableStateOf<String?>(null) }

    remover?.let { qual ->
        com.lepramim.ui.componentes.CaixaDialogo(
            titulo = "Remover?", aoFechar = { remover = null }, textoAcao = "Remover", destrutivo = true,
            aoConfirmar = { if (qual == "chave") vm.removerChave() else vm.removerMonitor(); remover = null },
        ) { com.lepramim.ui.componentes.TextoDaCaixa(if (qual == "chave") "Remover a chave da Azure?" else "Remover o valor do portal?") }
    }
    Pagina(Rota.AZURE.titulo, voltar, avisos) {
        Secao("Conexão") {
            com.lepramim.ui.componentes.CampoTexto("Região", regiao, aoMudar = { regiao = it; vm.definirRegiao(it) })
            com.lepramim.ui.componentes.CampoTexto(
                "Chave", if (prefs.chave.isEmpty()) "" else "••••••••••••", somenteLeitura = true, dica = "Cole a chave",
                erro = prefs.chaveVelha,
                apoio = when {
                    prefs.chaveVelha -> "Mais de 10 meses: troque no portal."
                    mensagem.isNotEmpty() -> mensagem
                    else -> null
                },
            )
            if (prefs.chave.isEmpty()) {
                Button(modifier = Modifier.fillMaxWidth().height(48.dp).relevoBotao(FormaBotao), shape = FormaBotao, colors = com.lepramim.ui.theme.corBotao(), onClick = {
                    val cm = contexto.getSystemService(ClipboardManager::class.java)
                    val t = cm.primaryClip?.getItemAt(0)?.text?.toString().orEmpty().trim()
                    if (t.isNotEmpty()) { vm.colarChave(t); cm.clearPrimaryClip() }
                }) { Text("Colar") }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(Espaco.g)) {
                    Button(modifier = Modifier.weight(1f).height(48.dp).relevoBotao(FormaBotao), shape = FormaBotao, colors = com.lepramim.ui.theme.corBotao(), onClick = vm::testar) { Text("Testar") }
                    Button(modifier = Modifier.weight(1f).height(48.dp).relevoBotao(FormaBotao), shape = FormaBotao, colors = corBotaoRemover(), onClick = { remover = "chave" }) { Text("Remover") }
                }
            }
        }
        Secao("Uso do mês") {
            val usados = prefs.portalNoMes ?: prefs.usadosNoMes
            val cota = Preferencias.COTA_AZURE
            val perto = usados > cota * 0.9
            LinearProgressIndicator(
                progress = { (usados.toFloat() / cota).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth(),
                color = if (perto) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                trackColor = com.lepramim.ui.theme.trilhoBarra(),
            )
            Text(
                "%,d de %,d caracteres".format(PT, usados, cota),
                style = MaterialTheme.typography.bodySmall,
                color = if (perto) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        var avancado by remember { mutableStateOf(false) }
        androidx.compose.material3.Surface(
            onClick = { avancado = !avancado },
            shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shadowElevation = 3.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(Modifier.padding(Espaco.gg), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Avançado", style = MaterialTheme.typography.titleSmall, color = com.wenes.tema.textoDestaque())
                    Text(
                        "Consumo lido do portal da Azure",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Icon(
                    Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                    contentDescription = null, tint = com.wenes.tema.textoDestaque(),
                )
            }
        }
        if (avancado) ModalBottomSheet(onDismissRequest = { avancado = false }) {
          Column(
            Modifier.navigationBarsPadding().imePadding().verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
          ) {
          Secao("Consumo no portal", cartao = false) {
            val mensagemMonitor by vm.mensagemMonitor.collectAsStateWithLifecycle()
            val travado = prefs.monSegredo.isNotEmpty()
            var app by remember(prefs.monApp) { mutableStateOf(prefs.monApp) }
            var tenant by remember(prefs.monTenant) { mutableStateOf(prefs.monTenant) }
            var assinatura by remember(prefs.monAssinatura) { mutableStateOf(prefs.monAssinatura) }
            var recurso by remember(prefs.monRecurso) { mutableStateOf(prefs.monRecurso) }
            com.lepramim.ui.componentes.CampoTexto("ID do aplicativo", app, aoMudar = { app = it; vm.definirMonApp(it) }, somenteLeitura = travado)
            com.lepramim.ui.componentes.CampoTexto("ID do diretório", tenant, aoMudar = { tenant = it; vm.definirMonTenant(it) }, somenteLeitura = travado)
            com.lepramim.ui.componentes.CampoTexto("Recurso", recurso, aoMudar = { recurso = it; vm.definirMonRecurso(it) }, somenteLeitura = travado)
            com.lepramim.ui.componentes.CampoTexto("ID da assinatura", assinatura, aoMudar = { assinatura = it; vm.definirMonAssinatura(it) }, somenteLeitura = travado)
            com.lepramim.ui.componentes.CampoTexto(
                "Valor", if (prefs.monSegredo.isEmpty()) "" else "••••••••••••", somenteLeitura = true, dica = "Cole o valor",
                apoio = mensagemMonitor.ifEmpty { null },
            )
            if (prefs.monSegredo.isEmpty()) {
                Button(modifier = Modifier.fillMaxWidth().height(48.dp).relevoBotao(FormaBotao), shape = FormaBotao, colors = com.lepramim.ui.theme.corBotao(), onClick = {
                    val cm = contexto.getSystemService(ClipboardManager::class.java)
                    val t = cm.primaryClip?.getItemAt(0)?.text?.toString().orEmpty().trim()
                    if (t.isNotEmpty()) { vm.colarSegredo(t); cm.clearPrimaryClip() }
                }) { Text("Colar") }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(Espaco.g)) {
                    Button(modifier = Modifier.weight(1f).height(48.dp).relevoBotao(FormaBotao), shape = FormaBotao, colors = com.lepramim.ui.theme.corBotao(), onClick = { vm.atualizarPortal() }) { Text("Atualizar") }
                    Button(modifier = Modifier.weight(1f).height(48.dp).relevoBotao(FormaBotao), shape = FormaBotao, colors = corBotaoRemover(), onClick = { remover = "monitor" }) { Text("Remover") }
                }
            }
          }
          }
        }
    }
}

// ---------------------------------------------------------------- Filtros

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
            com.lepramim.ui.componentes.CampoTexto(
                "Expressão regular", novo, aoMudar = { novo = it; erro = null }, mono = true,
                erro = erro != null, apoio = erro ?: "Só a expressão, sem barras. Exemplo: #+",
            )
            Button(onClick = { adicionar() }, shape = FormaBotao, colors = com.lepramim.ui.theme.corBotao(), modifier = Modifier.fillMaxWidth().height(48.dp).relevoBotao(FormaBotao)) { Text("Adicionar") }
        }
    }
}

// ---------------------------------------------------------------- Aparência

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaginaAparencia(vm: LeitorViewModel, avisos: SnackbarHostState, voltar: () -> Unit) {
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    Pagina(Rota.APARENCIA.titulo, voltar, avisos) {
        Secao("Tema") {
            val temas = listOf(TemaApp.SISTEMA to "Sistema", TemaApp.CLARO to "Claro", TemaApp.ESCURO to "Escuro")
            com.lepramim.ui.componentes.Segmentado(temas, prefs.tema) { vm.definirTema(it) }
            com.lepramim.ui.componentes.Divisor()
            val escuroAgora = prefs.tema == TemaApp.ESCURO || (prefs.tema == TemaApp.SISTEMA && androidx.compose.foundation.isSystemInDarkTheme())
            if (escuroAgora) {
                Text("Escuro · " + prefs.fundo.rotulo, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
                val lado = tamanhoBolinha(maxWidth, FundoEscuro.entries.size)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    FundoEscuro.entries.forEach { opcao ->
                        val escolhida = opcao == prefs.fundo
                        Box(
                            Modifier.size(lado).background(com.wenes.tema.amostraDoFundo(opcao), CircleShape)
                                .border(
                                    if (escolhida) 3.dp else 1.dp,
                                    if (escolhida) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
                                    CircleShape,
                                )
                                .clickable { vm.definirFundo(opcao) },
                        ) {}
                    }
                }
                }
            }
            if (escuroAgora) com.lepramim.ui.componentes.Divisor()
            Text("Destaque · " + prefs.cor.rotulo, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            val cores = CorDestaque.disponiveis()
            val contexto = androidx.compose.ui.platform.LocalContext.current
            androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
            val lado = tamanhoBolinha(maxWidth, cores.size)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                cores.forEach { opcao ->
                    val escolhida = opcao == prefs.cor
                    Box(
                        Modifier.size(lado).background(amostraDe(opcao, escuroAgora, contexto, prefs.corCheia), CircleShape)
                            .then(if (escolhida) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier)
                            .clickable { vm.definirCor(opcao) },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (opcao == CorDestaque.AUTOMATICA) IconeAutomatica(escuroAgora, descricao = "Automática")
                    }
                }
            }
            }
            com.lepramim.ui.componentes.Segmentado(com.wenes.tema.EstilosDeCor, prefs.corCheia) { vm.definirCorCheia(it) }
        }
        Secao("Texto") {
            val tamanhos = com.lepramim.data.TamanhoTexto.entries
            com.lepramim.ui.componentes.Segmentado(tamanhos.map { it to it.nome }, prefs.tamanho) { vm.definirTamanho(it) }
            com.lepramim.ui.componentes.Divisor()
            SeletorFonte(prefs.fonte, prefs.tamanho.sp) { vm.definirFonte(it) }
        }
    }
}

// ---------------------------------------------------------------- Atalhos

@Composable
fun PaginaAtalhos(avisos: SnackbarHostState, voltar: () -> Unit) {
    val contexto = LocalContext.current
    val ligada = rememberAcessibilidade()
    val semFundo = ListItemDefaults.colors(containerColor = Color.Transparent)
    Pagina(Rota.ATALHOS.titulo, voltar, avisos) {
        val cartao: @Composable (@Composable () -> Unit) -> Unit = { conteudo ->
            androidx.compose.material3.Surface(
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth(),
                content = conteudo,
            )
        }
        Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(Espaco.m)) {
            cartao {
            ListItem(
                colors = semFundo,
                leadingContent = { Icon(Icons.Outlined.AccessibilityNew, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                headlineContent = { Text("Marcar na tela") },
                trailingContent = {
                    androidx.compose.material3.Switch(
                        checked = ligada,
                        onCheckedChange = {
                            contexto.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        },
                        colors = androidx.compose.material3.SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary, checkedThumbColor = MaterialTheme.colorScheme.onPrimary, checkedBorderColor = MaterialTheme.colorScheme.primary),
                    )
                },
            )
            }
            cartao {
            ListItem(
                colors = semFundo,
                leadingContent = { Icon(Icons.Outlined.TouchApp, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                headlineContent = { Text("Botão Ler") },
                supportingContent = { Text("Para ler o texto copiado: puxe a Central de Controle, toque em Editar e arraste o botão Ler.") },
            )
            }
        }
    }
}

/** Bolinha de 40 dp; com muitas cores, encolhe para caber na linha com folga mínima de 6 dp. */
private fun tamanhoBolinha(largura: androidx.compose.ui.unit.Dp, quantidade: Int) =
    minOf(40.dp, (largura - 6.dp * (quantidade - 1)) / quantidade)
