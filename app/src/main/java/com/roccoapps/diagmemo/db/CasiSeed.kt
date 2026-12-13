package com.roccoapps.diagmemo.db

// Seed dei 3 casi reali (vedi CLAUDE.md, sezione "Contenuto seed").
// Inseriti al primo avvio se la tabella `casi` è vuota.
val casiSeed = listOf(
    Caso(
        id = "fap-dpf-pressione",
        tipo = TipoCaso.GUASTO_RICORRENTE,
        sistema = Sistema.MOTORE,
        marca = "Diesel MultiJet / dCi (generico)",
        sintomo = "Spia MIL/FAP accesa, limp mode (risposta lenta all'acceleratore), rigenerazioni molto ravvicinate",
        checklist = listOf(
            "Leggere i DTC memorizzati (famiglia P2452/P2453/P2455/P2458)",
            "Verificare la pressione differenziale al minimo e in accelerata",
            "Controllare l'integrità delle tubazioni pneumatiche del sensore prima di sospettarlo guasto",
            "Controllare km dall'ultima rigenerazione e % intasamento stimato dalla centralina",
            "Se la rigenerazione forzata non abbassa la pressione, sospettare filtro fisicamente ostruito"
        ),
        parametri = "Filtro pulito: pressione differenziale sotto ~200 mbar (0,2 bar). Segnale: variazione max ~0,5V al minimo tra stato pulito/sporco (indicativo, verificare scheda motore specifica)",
        causaProbabile = "Distinguere tra: guasto elettrico sensore, tubazioni ostruite/danneggiate, filtro fisicamente saturo",
        note = "Un codice errore non indica sempre sensore guasto — spesso è un problema meccanico ai tubi"
    ),
    Caso(
        id = "distribuzione-tendicatena",
        tipo = TipoCaso.RICHIAMO_UFFICIALE,
        sistema = Sistema.TELAIO,
        marca = "Fiat/Stellantis (vari modelli, richiamo ufficiale)",
        sintomo = "Rumore anomalo dalla zona distribuzione, rischio rottura catena",
        checklist = listOf(
            "Verificare se il VIN rientra nella campagna di richiamo specifica",
            "Controllo visivo/uditivo del pattino tendicatena",
            "Se rientra in campagna: sostituzione preventiva anche in assenza di rumore"
        ),
        parametri = "N/D — intervento su indicazione bollettino, non su soglia di parametro",
        causaProbabile = "Usura prematura del pattino tendicatena con conseguente danneggiamento catena/motore",
        note = "Richiamo di sicurezza, non guasto ricorrente generico: verificare sempre l'albo ufficiale per VIN"
    ),
    Caso(
        id = "egr-dci-bloccata",
        tipo = TipoCaso.GUASTO_RICORRENTE,
        sistema = Sistema.MOTORE,
        marca = "Renault dCi (Clio/Megane/Modus e affini)",
        sintomo = "Fumo nero in accelerazione (EGR bloccata aperta) oppure calo prestazioni (EGR bloccata chiusa) — spesso scambiato per guasto debimetro",
        checklist = listOf(
            "Leggere DTC famiglia P0400-P0409 prima di sostituire il debimetro",
            "Verificare tensione uscita sensore posizione EGR vs comando centralina",
            "Controllare condotti/collettore per ostruzioni a valle della valvola",
            "Verificare anche elettrovalvola turbo/wastegate (P0045/P2263): sintomi simili all'EGR ma codici diversi",
            "Dopo sostituzione EGR: eseguire apprendimento del nuovo componente con strumento diagnostico"
        ),
        parametri = "Tensione posizione base (valvola chiusa) non fissa — autoadattativa per centralina, verificare in tempo reale",
        causaProbabile = "Da distinguere tra: valvola EGR sporca/guasta, elettrovalvola turbo, sensore pressione collettore",
        note = "Errore comune: dare la colpa al debimetro quando il problema è l'EGR"
    )
)
