// Peças de tema só do Lê Pra Mim: espaçamentos, forma dos botões e cores de controles.
// Cores de destaque, fundos escuros, modo e formas vêm do módulo compartilhado Tema-Padrao (com.wenes.tema).
package com.lepramim.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

/** Espaçamentos em múltiplos de 4 dp. */
object Espaco {
    val p = 4.dp
    val m = 8.dp
    val g = 12.dp
    val gg = 16.dp
    val xg = 24.dp
}

/** Botões principal e secundário: os do módulo do tema. */
@Composable
fun corBotao() = com.wenes.tema.corBotao()

@Composable
fun corBotaoSuave() = com.wenes.tema.corBotaoSuave()

/** Cor do painel de cima e do player da Leitura: branca no claro (como os cartões), o tom de contêiner no escuro. */
@Composable
fun corPainel() = with(MaterialTheme.colorScheme) {
    if (background.luminance() > 0.5f) surfaceContainerHigh else surfaceContainer
}

/** Forma dos botões: retângulo de cantos de 12 dp (nunca pílula). */
val FormaBotao = RoundedCornerShape(12.dp)

/** Botão de remover: tom suave do destaque com texto vermelho. */
@Composable
fun corBotaoRemover() = ButtonDefaults.buttonColors(
    containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.error,
)

/** Controle deslizante: parte feita no tom do botão, parte restante no trilho do módulo. */
@Composable
fun corSlider() = SliderDefaults.colors(
    thumbColor = MaterialTheme.colorScheme.primary,
    activeTrackColor = MaterialTheme.colorScheme.primary,
    inactiveTrackColor = com.wenes.tema.corTrilho(),
    inactiveTickColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
)

/** Trilho das barras de uso: o do módulo do tema. */
@Composable
fun trilhoBarra() = com.wenes.tema.corTrilho()
