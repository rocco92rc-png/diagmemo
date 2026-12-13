package com.roccoapps.diagmemo

import com.roccoapps.diagmemo.domain.Scheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Test #1 — funzione di scheduling SM-2 (pura, senza Android). */
class SchedulerTest {

    private fun statoIniziale() = Scheduler.Stato(
        easeFactor = 2.5,
        intervalDays = 1,
        repetitions = 0,
        nextReviewEpochDay = 0L
    )

    @Test
    fun qualita0_azzera_repetitions_e_intervallo_a_1() {
        // stato "maturo": tante ripetizioni e intervallo lungo
        val stato = Scheduler.Stato(
            easeFactor = 2.8,
            intervalDays = 40,
            repetitions = 7,
            nextReviewEpochDay = 100L
        )
        val nuovo = Scheduler.valuta(stato, qualita = 0, oggiEpochDay = 1000L)
        assertEquals(0, nuovo.repetitions)
        assertEquals(1, nuovo.intervalDays)
        // prossimo ripasso = oggi + 1
        assertEquals(1001L, nuovo.nextReviewEpochDay)
    }

    @Test
    fun easeFactor_non_scende_mai_sotto_1_3() {
        var stato = statoIniziale()
        // molte valutazioni basse consecutive
        repeat(30) {
            stato = Scheduler.valuta(stato, qualita = 0, oggiEpochDay = it.toLong())
            assertTrue(
                "easeFactor=${stato.easeFactor} sotto il minimo",
                stato.easeFactor >= Scheduler.EASE_MINIMO
            )
        }
        // anche con qualità 1 ripetuta
        repeat(30) {
            stato = Scheduler.valuta(stato, qualita = 1, oggiEpochDay = it.toLong())
            assertTrue(stato.easeFactor >= Scheduler.EASE_MINIMO)
        }
        assertEquals(Scheduler.EASE_MINIMO, stato.easeFactor, 0.0001)
    }

    @Test
    fun sequenza_buono_produce_intervalli_crescenti_1_3_maggiore() {
        var stato = statoIniziale()

        stato = Scheduler.valuta(stato, qualita = 2, oggiEpochDay = 0L)
        assertEquals(1, stato.intervalDays) // 1a ripetizione

        stato = Scheduler.valuta(stato, qualita = 2, oggiEpochDay = 1L)
        assertEquals(3, stato.intervalDays) // 2a ripetizione

        val precedente = stato.intervalDays
        stato = Scheduler.valuta(stato, qualita = 2, oggiEpochDay = 4L)
        assertTrue(
            "atteso > $precedente ma è ${stato.intervalDays}",
            stato.intervalDays > precedente
        ) // dalla 3a in poi cresce
    }
}
