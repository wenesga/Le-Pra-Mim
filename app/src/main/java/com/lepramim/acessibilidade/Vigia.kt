// Tarefas que acordam o app para religar: quando a acessibilidade muda, e uma volta a cada 15 minutos.
package com.lepramim.acessibilidade

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.provider.Settings

private const val TAREFA_CHAVE_MUDOU = 1
private const val TAREFA_PERIODICA = 2
private const val INTERVALO = 15 * 60 * 1000L
// Espera o modo de jogo terminar de mexer antes de religar.
private const val ESPERA = 2_000L
private const val ESPERA_MAXIMA = 5_000L

class Vigia : JobService() {
    override fun onStartJob(parametros: JobParameters): Boolean {
        Thread {
            religarSeCaiu(this)
            jobFinished(parametros, false)
            // O aviso de mudança vale uma vez só: precisa ser marcado de novo, depois de encerrar o anterior.
            if (parametros.jobId == TAREFA_CHAVE_MUDOU) vigiarChave(this) else agendarVigia(this)
        }.start()
        return true
    }

    override fun onStopJob(parametros: JobParameters) = false
}

fun agendarVigia(contexto: Context) {
    val agenda = contexto.getSystemService(JobScheduler::class.java)
    if (agenda.getPendingJob(TAREFA_CHAVE_MUDOU) == null) vigiarChave(contexto)
    if (agenda.getPendingJob(TAREFA_PERIODICA) == null) {
        agenda.schedule(tarefa(contexto, TAREFA_PERIODICA).setPeriodic(INTERVALO).setPersisted(true).build())
    }
}

private fun vigiarChave(contexto: Context) {
    val chave = Settings.Secure.getUriFor(Settings.Secure.ACCESSIBILITY_ENABLED)
    val pedido = tarefa(contexto, TAREFA_CHAVE_MUDOU)
        .addTriggerContentUri(JobInfo.TriggerContentUri(chave, 0))
        .setTriggerContentUpdateDelay(ESPERA)
        .setTriggerContentMaxDelay(ESPERA_MAXIMA)
    contexto.getSystemService(JobScheduler::class.java).schedule(pedido.build())
}

private fun tarefa(contexto: Context, numero: Int) =
    JobInfo.Builder(numero, ComponentName(contexto, Vigia::class.java))
