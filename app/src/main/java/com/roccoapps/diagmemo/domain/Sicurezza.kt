package com.roccoapps.diagmemo.domain

import com.roccoapps.diagmemo.db.Sistema

/**
 * Avvisi di sicurezza per i sistemi ad alto rischio. Centralizzati qui così che
 * UI e wrapper li usino in un solo punto (niente testi duplicati nei Composable).
 */
object Sicurezza {

    /** Restituisce l'avviso di sicurezza per il [sistema], o null se non serve. */
    fun avvisoPerSistema(sistema: String): String? = when (sistema) {
        Sistema.AIRBAG ->
            "SICUREZZA SRS — Prima di intervenire: staccare il negativo batteria e " +
                "attendere lo scarico del condensatore di riserva (tempo da manuale OEM; " +
                "in assenza, default prudenziale ≥10 min). MAI misurare lo squib " +
                "direttamente col multimetro."
        Sistema.IBRIDO_EV ->
            "ALTA TENSIONE — PERICOLO DI MORTE. Interventi solo con qualifica HV, DPI " +
                "adeguati e procedura OEM di messa in sicurezza (disattivazione HV, " +
                "rimozione service plug, verifica assenza tensione). I cavi arancioni sono HV."
        else -> null
    }
}
