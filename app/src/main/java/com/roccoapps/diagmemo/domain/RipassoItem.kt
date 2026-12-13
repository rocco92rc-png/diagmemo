package com.roccoapps.diagmemo.domain

import com.roccoapps.diagmemo.db.Caso
import com.roccoapps.diagmemo.db.Componente

/**
 * Wrapper unificato sugli elementi ripassabili.
 *
 * `Caso` e `Componente` hanno campi diversi: questo sealed class espone
 * un'interfaccia comune (`titolo`, `domanda`, `campiRisposta` + i campi di
 * scheduling) così che la UI possa iterare su una lista omogenea senza avere
 * `if (caso) ... else (componente)` sparsi nei Composable. Tutta la logica di
 * adattamento vive qui dentro.
 */
sealed class RipassoItem {

    /** Identificativo stabile dell'elemento (l'id dell'entità sottostante). */
    abstract val chiave: String

    /** Titolo mostrato in cima alla card di ripasso. */
    abstract val titolo: String

    /** Etichetta della "domanda" (es. "Sintomo" per un caso). */
    abstract val etichettaDomanda: String

    /** Testo della domanda mostrato prima di rivelare la risposta. */
    abstract val domanda: String

    /** Coppie (label, valore) mostrate dopo "Mostra risposta". */
    abstract val campiRisposta: List<Pair<String, String>>

    /** Avviso di sicurezza da evidenziare in UI (Airbag/HV), o null. */
    abstract val avvisoSicurezza: String?

    // --- campi di scheduling comuni ---
    abstract val easeFactor: Double
    abstract val intervalDays: Int
    abstract val repetitions: Int
    abstract val nextReviewEpochDay: Long

    /** Stato di scheduling corrente, per il [Scheduler]. */
    val stato: Scheduler.Stato
        get() = Scheduler.Stato(easeFactor, intervalDays, repetitions, nextReviewEpochDay)

    /**
     * Frasi da leggere ad alta voce (modalità ascolto). Con [includiRisposta]
     * = false legge solo titolo, eventuale avviso e domanda (utile per fare
     * richiamo prima di scoprire la risposta).
     */
    fun frasiVocali(includiRisposta: Boolean = true): List<String> = buildList {
        add(pulisciVoce(titolo))
        avvisoSicurezza?.let { add("Attenzione sicurezza. " + pulisciVoce(it)) }
        add(pulisciVoce("$etichettaDomanda. $domanda"))
        if (includiRisposta) {
            campiRisposta.forEach { (label, valore) ->
                add(pulisciVoce("$label. $valore"))
            }
        }
    }

    protected fun pulisciVoce(testo: String): String =
        testo.replace("·", ", ")
            .replace("•", " ")
            .replace("\n", ". ")
            .replace(Regex("\\s+"), " ")
            .trim()

    data class DaCaso(val caso: Caso) : RipassoItem() {
        override val chiave: String = caso.id
        override val titolo: String = "${caso.marca} · ${caso.sistema}"
        override val etichettaDomanda: String = "Sintomo"
        override val domanda: String = caso.sintomo
        override val campiRisposta: List<Pair<String, String>> = buildList {
            add("Checklist diagnostica" to caso.checklist.joinToString("\n") { "• $it" })
            add("Parametri / valori plausibili" to caso.parametri)
            add("Causa probabile" to caso.causaProbabile)
            if (caso.note.isNotBlank()) add("Note" to caso.note)
        }
        override val avvisoSicurezza: String? = Sicurezza.avvisoPerSistema(caso.sistema)
        override val easeFactor: Double get() = caso.easeFactor
        override val intervalDays: Int get() = caso.intervalDays
        override val repetitions: Int get() = caso.repetitions
        override val nextReviewEpochDay: Long get() = caso.nextReviewEpochDay
    }

    data class DaComponente(val componente: Componente) : RipassoItem() {
        override val chiave: String = componente.id
        override val titolo: String = "${componente.nome} · ${componente.sistema}"
        override val etichettaDomanda: String = "Cosa sai di questo componente?"
        override val domanda: String = componente.nome
        override val campiRisposta: List<Pair<String, String>> = buildList {
            add("Cosa fa" to componente.cosaFa)
            add("Come funziona" to componente.comeFunziona)
            add("Tipo di segnale" to componente.tipoSegnale)
            add("Valori plausibili" to componente.valoriPlausibili)
            add("Guasti tipici" to componente.guastiTipici)
            add("Come diagnosticare" to componente.comeDiagnosticare)
            if (componente.fonteNote.isNotBlank()) add("Fonte / note" to componente.fonteNote)
        }
        override val avvisoSicurezza: String? = Sicurezza.avvisoPerSistema(componente.sistema)
        override val easeFactor: Double get() = componente.easeFactor
        override val intervalDays: Int get() = componente.intervalDays
        override val repetitions: Int get() = componente.repetitions
        override val nextReviewEpochDay: Long get() = componente.nextReviewEpochDay
    }
}
