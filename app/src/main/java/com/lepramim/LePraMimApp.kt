// Ao o processo nascer (app, botão, widget ou tarefa), marca as tarefas do Vigia e religa a acessibilidade.
package com.lepramim

import android.app.Application
import com.lepramim.acessibilidade.agendarVigia
import com.lepramim.acessibilidade.religarSeCaiu

class LePraMimApp : Application() {
    override fun onCreate() {
        super.onCreate()
        agendarVigia(this)
        Thread { religarSeCaiu(this) }.start()
    }
}
