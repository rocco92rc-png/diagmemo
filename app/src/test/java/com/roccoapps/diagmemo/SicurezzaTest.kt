package com.roccoapps.diagmemo

import com.roccoapps.diagmemo.db.Componente
import com.roccoapps.diagmemo.db.Sistema
import com.roccoapps.diagmemo.db.componentiSeed
import com.roccoapps.diagmemo.domain.RipassoItem
import com.roccoapps.diagmemo.domain.Sicurezza
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Avviso di sicurezza per Airbag/HV (logica pura). */
class SicurezzaTest {

    @Test
    fun airbag_e_hv_hanno_avviso_gli_altri_no() {
        assertNotNull(Sicurezza.avvisoPerSistema(Sistema.AIRBAG))
        assertNotNull(Sicurezza.avvisoPerSistema(Sistema.IBRIDO_EV))
        assertNull(Sicurezza.avvisoPerSistema(Sistema.MOTORE))
        assertNull(Sicurezza.avvisoPerSistema(Sistema.CLIMATIZZATORE))
    }

    @Test
    fun ripassoitem_componente_airbag_espone_avviso() {
        val airbag = componentiSeed.first { it.sistema == Sistema.AIRBAG }
        val item = RipassoItem.DaComponente(airbag)
        assertNotNull(item.avvisoSicurezza)
        assertTrue(item.avvisoSicurezza!!.contains("SRS"))
    }

    @Test
    fun ripassoitem_componente_motore_non_ha_avviso() {
        val motore = componentiSeed.first { it.sistema == Sistema.MOTORE }
        assertNull(RipassoItem.DaComponente(motore).avvisoSicurezza)
    }

    @Test
    fun tutti_i_componenti_hv_hanno_avviso_alta_tensione() {
        val hv = componentiSeed.filter { it.sistema == Sistema.IBRIDO_EV }
        assertTrue(hv.isNotEmpty())
        assertTrue(hv.all {
            RipassoItem.DaComponente(it).avvisoSicurezza
                ?.contains("ALTA TENSIONE") == true
        })
    }
}
