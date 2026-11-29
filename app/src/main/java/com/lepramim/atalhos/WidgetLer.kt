package com.lepramim.atalhos

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.lepramim.R

/** Widget de uma linha, tamanho fixo: o botão "Ler" faz o mesmo que o botão da Central de Controle. */
class WidgetLer : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        // A tela invisível decide: texto novo lê; o mesmo que está lendo para.
        val i = Intent(context, LerActivity::class.java)
            .setAction(LerActivity.ACAO_COPIADO)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val toque = PendingIntent.getActivity(context, 0, i, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val visual = RemoteViews(context.packageName, R.layout.widget_ler)
        visual.setOnClickPendingIntent(R.id.botao_ler, toque)
        ids.forEach { manager.updateAppWidget(it, visual) }
    }
}
