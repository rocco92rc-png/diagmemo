package com.roccoapps.diagmemo

import com.roccoapps.diagmemo.data.Catalogo
import com.roccoapps.diagmemo.db.Sistema
import com.roccoapps.diagmemo.db.componentiSeed
import org.junit.Assert.assertTrue
import org.junit.Test

/** Test del filtro del Catalogo (logica pura, senza Android). */
class CatalogoTest {

    @Test
    fun filtro_per_sistema_restituisce_solo_quel_sistema() {
        val soloMotore = Catalogo.filtra(componentiSeed, Sistema.MOTORE, "")
        assertTrue(soloMotore.isNotEmpty())
        assertTrue(soloMotore.all { it.sistema == Sistema.MOTORE })
    }

    @Test
    fun senza_filtri_restituisce_tutto() {
        val tutti = Catalogo.filtra(componentiSeed, null, "")
        assertTrue(tutti.size == componentiSeed.size)
    }

    @Test
    fun ricerca_testuale_trova_per_nome_case_insensitive() {
        val risultati = Catalogo.filtra(componentiSeed, null, "INIETTORE")
        assertTrue(risultati.isNotEmpty())
        assertTrue(risultati.any { it.nome.contains("iniettore", ignoreCase = true) })
    }

    @Test
    fun ricerca_per_codice_dtc_trova_il_componente() {
        // P0087 è citato nei guasti/diagnosi del sensore pressione rail
        val risultati = Catalogo.filtra(componentiSeed, null, "P0087")
        assertTrue(risultati.isNotEmpty())
        assertTrue(risultati.any { it.id == "mot-sensore-pressione-rail" })
    }

    @Test
    fun ricerca_e_sistema_si_combinano() {
        val risultati = Catalogo.filtra(componentiSeed, Sistema.MOTORE, "pompa")
        assertTrue(risultati.all { it.sistema == Sistema.MOTORE })
    }
}
