package com.roccoapps.diagmemo.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.roccoapps.diagmemo.data.Aggiornamenti
import com.roccoapps.diagmemo.data.DiagMemoRepository
import com.roccoapps.diagmemo.db.AppDatabase
import com.roccoapps.diagmemo.db.Componente
import com.roccoapps.diagmemo.domain.RipassoItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate

/** Stato della UI per il flusso di autoaggiornamento. */
sealed interface StatoAggiornamento {
    object Inattivo : StatoAggiornamento
    object Controllo : StatoAggiornamento
    object GiaAggiornato : StatoAggiornamento
    data class Disponibile(val versione: String, val note: String, val urlApk: String) : StatoAggiornamento
    data class Scaricamento(val percentuale: Int) : StatoAggiornamento
    data class Errore(val messaggio: String) : StatoAggiornamento
}

class DiagMemoViewModel(app: Application) : AndroidViewModel(app) {

    private val db = AppDatabase.getInstance(app)
    private val repo = DiagMemoRepository(db.casoDao(), db.componenteDao())

    private fun oggi(): Long = LocalDate.now().toEpochDay()

    // Rende la coda reattiva anche al cambio giorno / dopo il seed iniziale.
    private val oggiFlow = MutableStateFlow(oggi())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val coda: StateFlow<List<RipassoItem>> =
        oggiFlow
            .flatMapLatest { repo.daRipassareOggi(it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Catalogo completo dei componenti, per la modalità consultazione. */
    val catalogo: StateFlow<List<Componente>> =
        repo.tuttiComponenti()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            repo.seedSeNecessario(oggi())
            // forza una rilettura della coda dopo il seed
            oggiFlow.value = oggi()
        }
    }

    fun valuta(item: RipassoItem, qualita: Int) {
        viewModelScope.launch { repo.valuta(item, qualita, oggi()) }
    }

    // ---------- Autoaggiornamento ----------

    private val _aggiornamento = MutableStateFlow<StatoAggiornamento>(StatoAggiornamento.Inattivo)
    val aggiornamento: StateFlow<StatoAggiornamento> = _aggiornamento.asStateFlow()

    /**
     * Controlla se c'è una versione più recente su GitHub.
     * @param silenzioso se true non mostra nulla quando sei già aggiornato o in
     *   caso di errore (usato al avvio dell'app); se false dà sempre un riscontro.
     */
    fun controllaAggiornamenti(silenzioso: Boolean) {
        viewModelScope.launch {
            if (!silenzioso) _aggiornamento.value = StatoAggiornamento.Controllo
            when (val e = Aggiornamenti.controlla()) {
                is Aggiornamenti.Esito.Disponibile ->
                    _aggiornamento.value = StatoAggiornamento.Disponibile(e.versione, e.note, e.urlApk)
                Aggiornamenti.Esito.GiaAggiornato ->
                    _aggiornamento.value =
                        if (silenzioso) StatoAggiornamento.Inattivo else StatoAggiornamento.GiaAggiornato
                is Aggiornamenti.Esito.Errore ->
                    _aggiornamento.value =
                        if (silenzioso) StatoAggiornamento.Inattivo else StatoAggiornamento.Errore(e.messaggio)
            }
        }
    }

    /** Scarica l'APK della versione disponibile e apre l'installer di sistema. */
    fun scaricaEInstalla(disp: StatoAggiornamento.Disponibile) {
        viewModelScope.launch {
            try {
                _aggiornamento.value = StatoAggiornamento.Scaricamento(0)
                val apk: File = Aggiornamenti.scaricaApk(
                    getApplication(), disp.urlApk, disp.versione
                ) { perc ->
                    _aggiornamento.value = StatoAggiornamento.Scaricamento(perc.coerceAtLeast(0))
                }
                Aggiornamenti.installa(getApplication(), apk)
                // L'installer prende il controllo: torniamo allo stato neutro.
                _aggiornamento.value = StatoAggiornamento.Inattivo
            } catch (e: Exception) {
                _aggiornamento.value = StatoAggiornamento.Errore(e.message ?: "Download non riuscito.")
            }
        }
    }

    fun chiudiAggiornamento() {
        _aggiornamento.value = StatoAggiornamento.Inattivo
    }

    fun salvaNuovoCaso(
        tipo: String,
        sistema: String,
        marca: String,
        sintomo: String,
        checklistMultilinea: String,
        parametri: String,
        causaProbabile: String,
        note: String
    ) {
        viewModelScope.launch {
            repo.salvaNuovoCaso(
                tipo = tipo,
                sistema = sistema,
                marca = marca,
                sintomo = sintomo,
                checklistMultilinea = checklistMultilinea,
                parametri = parametri,
                causaProbabile = causaProbabile,
                note = note,
                oggi = oggi()
            )
            oggiFlow.value = oggi()
        }
    }
}
