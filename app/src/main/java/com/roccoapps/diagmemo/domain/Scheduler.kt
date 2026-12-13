package com.roccoapps.diagmemo.domain

import kotlin.math.roundToInt

/**
 * Motore di ripetizione dilazionata (SM-2 semplificato, scala qualità 0-3).
 *
 * Logica portata dal prototipo `aggiornaCaso`, resa pura (nessuna mutazione,
 * nessuna dipendenza da Room/Android) così da poter essere condivisa tra
 * `Caso` e `Componente` e testata in isolamento.
 *
 * Scala qualità:
 * - 0 = "Di nuovo"  -> azzera repetitions, intervalDays torna a 1
 * - 1 = "Difficile"
 * - 2 = "Buono"
 * - 3 = "Facile"
 */
object Scheduler {

    /** Stato di scheduling comune a Caso e Componente. */
    data class Stato(
        val easeFactor: Double,
        val intervalDays: Int,
        val repetitions: Int,
        val nextReviewEpochDay: Long
    )

    const val EASE_MINIMO = 1.3

    /**
     * Applica un'autovalutazione allo stato corrente e restituisce il nuovo stato.
     *
     * @param stato stato di scheduling corrente
     * @param qualita valutazione 0-3
     * @param oggiEpochDay giorno corrente in epoch-day; il prossimo ripasso viene
     *   salvato come data reale = oggi + nuovo intervallo.
     */
    fun valuta(stato: Stato, qualita: Int, oggiEpochDay: Long): Stato {
        val q = qualita.coerceIn(0, 3)

        var repetitions = stato.repetitions
        var intervalDays = stato.intervalDays

        if (q == 0) {
            repetitions = 0
            intervalDays = 1
        } else {
            repetitions += 1
            intervalDays = when (repetitions) {
                1 -> 1
                2 -> 3
                // dalla 3a ripetizione in poi si usa l'easeFactor corrente
                // (prima dell'aggiornamento, come nel prototipo)
                else -> (intervalDays * stato.easeFactor).roundToInt().coerceAtLeast(1)
            }
        }

        val easeFactor = (stato.easeFactor + (0.1 - (3 - q) * (0.08 + (3 - q) * 0.02)))
            .coerceAtLeast(EASE_MINIMO)

        return Stato(
            easeFactor = easeFactor,
            intervalDays = intervalDays,
            repetitions = repetitions,
            nextReviewEpochDay = oggiEpochDay + intervalDays
        )
    }
}
