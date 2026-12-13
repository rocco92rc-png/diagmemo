package com.roccoapps.diagmemo.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters

// Costanti di sistema — stringhe semplici invece di enum per poter
// aggiungere nuove categorie senza dover ricompilare/migrare lo schema.
object Sistema {
    const val MOTORE = "MOTORE"
    const val TELAIO = "TELAIO"
    const val BODY_COMPUTER = "BODY_COMPUTER"
    const val AIRBAG = "AIRBAG"
    const val QUADRO_STRUMENTI = "QUADRO_STRUMENTI"
    const val CLIMATIZZATORE = "CLIMATIZZATORE"
    const val ABS_ESP = "ABS_ESP"
    const val EMISSIONI = "EMISSIONI"
    const val RAFFREDDAMENTO = "RAFFREDDAMENTO"
    const val RICARICA_AVVIAMENTO = "RICARICA_AVVIAMENTO"
    const val STERZO = "STERZO"
    const val TRASMISSIONE = "TRASMISSIONE"
    const val ILLUMINAZIONE = "ILLUMINAZIONE"
    const val ADAS = "ADAS"
    const val IBRIDO_EV = "IBRIDO_EV"
    const val RETE = "RETE"
}

@Entity(tableName = "componenti")
@TypeConverters(ListConverter::class)
data class Componente(
    @PrimaryKey val id: String,          // slug univoco, es. "ckp-sensore-giri"
    val sistema: String,                  // vedi Sistema.*
    val marche: List<String>,             // es. ["Fiat", "Renault"] o ["generico"]
    val nome: String,
    val cosaFa: String,
    val comeFunziona: String,
    val tipoSegnale: String,
    val valoriPlausibili: String,
    val guastiTipici: String,
    val comeDiagnosticare: String,
    val fonteNote: String = "",
    var easeFactor: Double = 2.5,
    var intervalDays: Int = 1,
    var repetitions: Int = 0,
    var nextReviewEpochDay: Long = 0L      // 0 = da ripassare subito
)
