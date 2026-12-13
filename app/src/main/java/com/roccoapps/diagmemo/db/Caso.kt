package com.roccoapps.diagmemo.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters

object TipoCaso {
    const val GUASTO_RICORRENTE = "GUASTO_RICORRENTE"
    const val RICHIAMO_UFFICIALE = "RICHIAMO_UFFICIALE"
}

@Entity(tableName = "casi")
@TypeConverters(ListConverter::class)
data class Caso(
    @PrimaryKey val id: String,
    val tipo: String,                      // vedi TipoCaso.*
    val sistema: String,                   // vedi Sistema.*
    val marca: String,
    val sintomo: String,
    val checklist: List<String>,
    val parametri: String,
    val causaProbabile: String,
    val note: String = "",
    val componentiCollegati: List<String> = emptyList(), // id di Componente, riferimento debole (no FK vera)
    var easeFactor: Double = 2.5,
    var intervalDays: Int = 1,
    var repetitions: Int = 0,
    var nextReviewEpochDay: Long = 0L
)
