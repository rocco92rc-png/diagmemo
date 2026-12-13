package com.roccoapps.diagmemo

import com.roccoapps.diagmemo.data.Aggiornamenti
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Test della logica di confronto versioni usata dall'autoaggiornamento.
 * È logica pura (nessuna dipendenza Android eseguita), gira su JVM semplice.
 */
class AggiornamentiTest {

    @Test
    fun versione_piu_recente_e_riconosciuta() {
        assertTrue(Aggiornamenti.confrontaVersioni("1.1.0", "1.0.0") > 0)
        assertTrue(Aggiornamenti.confrontaVersioni("2.0.0", "1.9.9") > 0)
        assertTrue(Aggiornamenti.confrontaVersioni("1.0.1", "1.0.0") > 0)
    }

    @Test
    fun prefisso_v_e_ignorato() {
        assertTrue(Aggiornamenti.confrontaVersioni("v1.2.0", "1.1.0") > 0)
        assertTrue(Aggiornamenti.confrontaVersioni("v1.0.0", "v1.0.0") == 0)
    }

    @Test
    fun versioni_uguali_o_piu_vecchie() {
        assertTrue(Aggiornamenti.confrontaVersioni("1.0.0", "1.0.0") == 0)
        assertTrue(Aggiornamenti.confrontaVersioni("1.0.0", "1.1.0") < 0)
        assertTrue(Aggiornamenti.confrontaVersioni("1.0", "1.0.0") == 0)
    }
}
