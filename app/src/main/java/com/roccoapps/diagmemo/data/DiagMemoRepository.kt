package com.roccoapps.diagmemo.data

import com.roccoapps.diagmemo.db.Caso
import com.roccoapps.diagmemo.db.CasoDao
import com.roccoapps.diagmemo.db.Componente
import com.roccoapps.diagmemo.db.ComponenteDao
import com.roccoapps.diagmemo.db.casiSeed
import com.roccoapps.diagmemo.db.componentiSeed
import com.roccoapps.diagmemo.domain.RipassoItem
import com.roccoapps.diagmemo.domain.Scheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.util.UUID

/**
 * Punto di accesso unico ai dati. Unisce i due DAO in un'unica coda di
 * `RipassoItem` e centralizza seed, autovalutazione e inserimento nuovi casi,
 * così che ViewModel e test condividano la stessa logica.
 */
class DiagMemoRepository(
    private val casoDao: CasoDao,
    private val componenteDao: ComponenteDao
) {

    /**
     * Coda unificata "da ripassare oggi": casi + componenti in un'unica lista,
     * ordinata per data di prossimo ripasso.
     */
    fun daRipassareOggi(oggi: Long): Flow<List<RipassoItem>> =
        combine(
            casoDao.daRipassareOggi(oggi),
            componenteDao.daRipassareOggi(oggi)
        ) { casi, componenti ->
            val items = ArrayList<RipassoItem>(casi.size + componenti.size)
            casi.forEach { items.add(RipassoItem.DaCaso(it)) }
            componenti.forEach { items.add(RipassoItem.DaComponente(it)) }
            items.sortedBy { it.nextReviewEpochDay }
        }

    /**
     * Seed idempotente con "top-up": i casi vengono inseriti solo la prima volta
     * (tabella vuota). Per i componenti, invece, la libreria può crescere tra una
     * versione e l'altra: quando `componentiSeed` contiene più voci di quante ce
     * ne sono a DB, reinseriamo l'intera lista con `insertAll` in modalità IGNORE.
     * Gli id già presenti restano intatti (scheduling/progresso preservati), solo
     * i componenti NUOVI vengono aggiunti — così anche le installazioni esistenti
     * ricevono i nuovi contenuti senza duplicare né azzerare i ripassi.
     */
    suspend fun seedSeNecessario(oggi: Long) {
        if (casoDao.conteggio() == 0) {
            casoDao.insertAll(casiSeed.map { it.copy(nextReviewEpochDay = oggi) })
        }
        if (componenteDao.conteggio() < componentiSeed.size) {
            componenteDao.insertAll(componentiSeed.map { it.copy(nextReviewEpochDay = oggi) })
        }
    }

    /** Catalogo completo dei componenti (per la modalità consultazione). */
    fun tuttiComponenti(): Flow<List<Componente>> = componenteDao.tutti()

    /**
     * Applica l'autovalutazione [qualita] (0-3) all'elemento e persiste il nuovo
     * stato di scheduling sul DAO corretto in base al tipo di [item].
     */
    suspend fun valuta(item: RipassoItem, qualita: Int, oggi: Long) {
        val nuovo = Scheduler.valuta(item.stato, qualita, oggi)
        when (item) {
            is RipassoItem.DaCaso -> casoDao.update(
                item.caso.copy(
                    easeFactor = nuovo.easeFactor,
                    intervalDays = nuovo.intervalDays,
                    repetitions = nuovo.repetitions,
                    nextReviewEpochDay = nuovo.nextReviewEpochDay
                )
            )
            is RipassoItem.DaComponente -> componenteDao.update(
                item.componente.copy(
                    easeFactor = nuovo.easeFactor,
                    intervalDays = nuovo.intervalDays,
                    repetitions = nuovo.repetitions,
                    nextReviewEpochDay = nuovo.nextReviewEpochDay
                )
            )
        }
    }

    /**
     * Crea e inserisce un nuovo [Caso] dal form "Nuovo caso".
     * `nextReviewEpochDay = oggi` così è disponibile al ripasso da subito.
     * La checklist arriva come testo multilinea (una voce per riga).
     */
    suspend fun salvaNuovoCaso(
        tipo: String,
        sistema: String,
        marca: String,
        sintomo: String,
        checklistMultilinea: String,
        parametri: String,
        causaProbabile: String,
        note: String,
        oggi: Long
    ): Caso {
        val caso = Caso(
            id = UUID.randomUUID().toString(),
            tipo = tipo,
            sistema = sistema,
            marca = marca,
            sintomo = sintomo,
            checklist = splitChecklist(checklistMultilinea),
            parametri = parametri,
            causaProbabile = causaProbabile,
            note = note,
            nextReviewEpochDay = oggi
        )
        casoDao.insertAll(listOf(caso))
        return caso
    }

    companion object {
        /** Splitta il testo multilinea della checklist: una voce per riga, righe vuote scartate. */
        fun splitChecklist(testo: String): List<String> =
            testo.split("\n")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
    }
}

/** Logica di filtro del Catalogo, pura e testabile (usata anche dalla UI). */
object Catalogo {
    /**
     * Filtra i componenti per [sistema] (null = tutti) e per testo [query].
     * La ricerca è case-insensitive e copre nome, descrizione, guasti tipici
     * (quindi i codici DTC), metodo di diagnosi, tipo segnale e valori: così si
     * può cercare anche per sintomo o per codice errore (es. "P0087").
     */
    fun filtra(
        componenti: List<com.roccoapps.diagmemo.db.Componente>,
        sistema: String?,
        query: String
    ): List<com.roccoapps.diagmemo.db.Componente> {
        val q = query.trim()
        return componenti.filter { c ->
            (sistema == null || c.sistema == sistema) &&
                (q.isEmpty() || testoRicercabile(c).contains(q, ignoreCase = true))
        }
    }

    private fun testoRicercabile(c: com.roccoapps.diagmemo.db.Componente): String =
        listOf(
            c.nome, c.cosaFa, c.guastiTipici, c.comeDiagnosticare,
            c.tipoSegnale, c.valoriPlausibili, c.marche.joinToString(" ")
        ).joinToString(" ")
}
