package com.lepramim.leitura

import com.google.mlkit.vision.text.Text

/**
 * Remonta o texto reconhecido numa foto pela posição das linhas: junta os pedaços da mesma linha (texto justificado
 * o ML Kit parte nos espaços largos) e junta as linhas de um mesmo parágrafo numa frase corrida.
 */
object Paragrafos {
    /** Um pedaço de linha reconhecido, com a caixa em pixels da imagem. */
    data class Peca(val texto: String, val esq: Int, val topo: Int, val dir: Int, val base: Int) {
        val altura get() = (base - topo).coerceAtLeast(1)
        val meio get() = (topo + base) / 2
    }

    fun deTexto(t: Text): String {
        // Palavra por palavra: o ML Kit às vezes entrega numa linha só o fim da coluna da esquerda e o começo da direita.
        // Uma linha de uma letra só é quase sempre sujeira (assinatura, risco), e grudaria na linha ao lado.
        val pecas = t.textBlocks.flatMap { b -> b.lines }.filter { it.text.trim().length > 1 }.flatMap { it.elements }.flatMap { e -> partes(e) }
        return if (pecas.isEmpty()) t.text.trim() else montar(pecas)
    }

    /**
     * A palavra como peça; se o ML Kit grudou duas palavras por cima do vão entre colunas ("muito" + "ouvido."),
     * corta onde o espaço entre duas letras passa da altura da palavra.
     */
    private fun partes(e: Text.Element): List<Peca> {
        val c = e.boundingBox ?: return emptyList()
        val inteira = listOf(Peca(e.text.trim(), c.left, c.top, c.right, c.bottom)).filter { it.texto.isNotEmpty() }
        val letras = e.symbols.mapNotNull { s -> s.boundingBox?.let { s.text to it } }
        if (letras.size < 2 || letras.size != e.symbols.size) return inteira
        val grupos = mutableListOf(mutableListOf(letras.first()))
        for (i in 1 until letras.size) {
            if (letras[i].second.left - letras[i - 1].second.right > c.height()) grupos += mutableListOf(letras[i])
            else grupos.last() += letras[i]
        }
        if (grupos.size == 1) return inteira
        return grupos.map { g ->
            Peca(g.joinToString("") { it.first }, g.minOf { it.second.left }, g.minOf { it.second.top }, g.maxOf { it.second.right }, g.maxOf { it.second.bottom })
        }
    }

    fun montar(pecas: List<Peca>): String {
        if (pecas.isEmpty()) return ""
        val alturaTipica = pecas.map { it.altura }.sorted()[pecas.size / 2]

        // 1 e 2. Linhas: da esquerda para a direita, cada palavra segue a linha cuja última palavra está logo antes dela,
        // na mesma altura (comparada com a vizinha, para acompanhar a foto torta). Um vão maior que três vezes a
        // altura separa as colunas.
        val linhas = mutableListOf<MutableList<Peca>>()
        for (p in pecas.sortedBy { it.esq }) {
            val h = maxOf(alturaTipica, p.altura)
            val alvo = linhas.filter { l ->
                val u = l.last()
                p.esq - u.dir < 3 * h && p.esq > u.esq && kotlin.math.abs(u.meio - p.meio) < minOf(u.altura, p.altura) / 2
            }.minByOrNull { kotlin.math.abs(it.last().meio - p.meio) }
            if (alvo != null) alvo += p else linhas += mutableListOf(p)
        }
        val lista = linhas.map { l ->
            val o = l.sortedBy { it.esq }
            Linha(o.joinToString(" ") { it.texto }, o.minOf { it.esq }, o.minOf { it.topo }, o.maxOf { it.dir }, o.maxOf { it.base })
        }.sortedBy { it.topo }

        // 3. Colunas: a linha segue a coluna cuja última linha está logo acima e ocupa a mesma faixa na largura.
        val colunas = mutableListOf<MutableList<Linha>>()
        for (l in lista) {
            val alvo = colunas.firstOrNull { c ->
                val u = c.last()
                val sobreposto = minOf(u.dir, l.dir) - maxOf(u.esq, l.esq)
                sobreposto > minOf(u.dir - u.esq, l.dir - l.esq) / 2 && l.topo - u.base < 2 * maxOf(u.altura, alturaTipica)
            }
            if (alvo != null) alvo += l else colunas += mutableListOf(l)
        }

        // 4. Ordem de leitura: a coluna mais alta primeiro; entre colunas lado a lado, a da esquerda.
        val restantes = colunas.toMutableList()
        val ordem = mutableListOf<List<Linha>>()
        while (restantes.isNotEmpty()) {
            val alta = restantes.minBy { it.first().topo }
            val lado = restantes.filter { it.first().topo < alta.last().base && it.last().base > alta.first().topo }
            val escolhida = lado.minBy { it.first().esq }
            ordem += escolhida
            restantes.remove(escolhida)
        }
        return ordem.joinToString("\n") { paragrafos(it, alturaTipica) }
    }

    private data class Linha(val texto: String, val esq: Int, val topo: Int, val dir: Int, val base: Int) {
        val altura get() = (base - topo).coerceAtLeast(1)
    }

    /** Junta as linhas de uma coluna; quebra com espaço grande entre linhas ou linha curta terminada em ponto. */
    private fun paragrafos(lista: List<Linha>, alturaTipica: Int): String {
        val margemDir = lista.maxOf { it.dir }
        val saida = StringBuilder(lista.first().texto)
        for (i in 1 until lista.size) {
            val ant = lista[i - 1]
            val atual = lista[i]
            val terminou = ant.texto.last() in ".:!?;"
            val curta = ant.dir < margemDir - 2 * alturaTipica
            val quebra = atual.topo - ant.base > alturaTipica || (terminou && curta)
            when {
                quebra -> saida.append('\n').append(atual.texto)
                // Palavra partida com hífen no fim da linha: junta sem espaço.
                ant.texto.endsWith('-') && atual.texto.first().isLowerCase() -> {
                    saida.setLength(saida.length - 1); saida.append(atual.texto)
                }
                else -> saida.append(' ').append(atual.texto)
            }
        }
        return saida.toString()
    }
}
