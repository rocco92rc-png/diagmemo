package com.roccoapps.diagmemo.db

// Lotto "AIRBAG / SRS" (aggiuntivo).
// SICUREZZA SRS: prima di intervenire staccare il negativo batteria e attendere
// lo scarico del condensatore di riserva (tempo da manuale OEM; default prudenziale
// 10 min). MAI misurare uno squib direttamente col multimetro.
val componentiSeedAirbag2 = listOf(
    Componente(
        id = "srs-centralina-acm",
        sistema = Sistema.AIRBAG,
        marche = listOf("generico"),
        nome = "Centralina airbag (ACM/SDM)",
        cosaFa = "Decide il deployment di airbag e pretensionatori incrociando i sensori d'urto e il 'safing'; registra i crash data e monitora tutti i loop squib",
        comeFunziona = "Modulo centrale con accelerometro interno + condensatore di riserva; sorveglia continuamente la resistenza dei loop e comunica su bus. Contiene la memoria crash",
        tipoSegnale = "Bus (CAN) + circuiti di sparo/monitoraggio loop; alimentazione con riserva capacitiva",
        valoriPlausibili = "Monitora resistenze loop nei range OEM; dopo un urto può restare in memoria un crash data (crash data 'locked'). Verificare spec OEM",
        guastiTipici = "Crash data memorizzato dopo incidente (modulo bloccato), guasto interno, alimentazione/massa, corrosione (moduli sotto tunnel/sedili allagati). DTC interni SRS, spia airbag fissa",
        comeDiagnosticare = "SICUREZZA SRS prima di tutto. Scan tool per DTC e stato; dopo un urto il modulo va azzerato/sostituito secondo procedura OEM (il crash data non si 'cancella' a piacere); verificare alimentazione/massa e assenza di corrosione/allagamenti",
        fonteNote = "Dopo un incidente il modulo può contenere crash data e non essere semplicemente 'resettabile': seguire la procedura OEM. Componente di sicurezza. Fonti: OEM"
    ),
    Componente(
        id = "srs-airbag-laterale-tendina",
        sistema = Sistema.AIRBAG,
        marche = listOf("generico"),
        nome = "Moduli airbag laterali / tendina (squib)",
        cosaFa = "Proteggono in caso di urto laterale/ribaltamento (airbag sedile/porta e tendine sul montante)",
        comeFunziona = "Generatore di gas con squib pirotecnico comandato dalla centralina SRS in base ai sensori laterali/ribaltamento",
        tipoSegnale = "Loop squib pilotato dalla centralina SRS (resistenza monitorata internamente)",
        valoriPlausibili = "Resistenza loop nei range OEM (spesso ~2-3 Ω a livello squib); NON misurare direttamente. Verificare spec OEM",
        guastiTipici = "Loop aperto/corto, connettore giallo sotto il sedile scollegato o corroso (sfregamento con la guida sedile), cablaggio nel montante. DTC squib laterale/tendina",
        comeDiagnosticare = "SICUREZZA SRS (batteria staccata, attesa scarica, mai misurare lo squib). Leggere DTC; i connettori sotto il sedile sono la causa n°1 (scollegati/corrosi durante lavori); usare resistore sostitutivo OEM se previsto",
        fonteNote = "Causa comune: connettore SRS sotto il sedile scollegato/corroso dopo interventi. Fonti: OEM"
    ),
    Componente(
        id = "srs-riserva-energia",
        sistema = Sistema.AIRBAG,
        marche = listOf("generico"),
        nome = "Riserva di energia SRS (condensatore backup)",
        cosaFa = "Garantisce l'energia per il deployment anche se l'alimentazione si interrompe nell'urto (millisecondi iniziali)",
        comeFunziona = "Condensatore ad alta capacità nella centralina SRS, caricato a quadro acceso; mantiene la carica per un tempo dopo lo stacco batteria",
        tipoSegnale = "Interno alla centralina (nessun segnale esterno)",
        valoriPlausibili = "Mantiene la carica per un tempo definito dal costruttore dopo lo stacco batteria (motivo del tempo d'attesa prima di lavorare). Verificare spec OEM",
        guastiTipici = "Degrado del condensatore (parte della centralina), alimentazione insufficiente. DTC alimentazione/riserva SRS",
        comeDiagnosticare = "SICUREZZA: è proprio questa riserva che impone di ATTENDERE dopo lo stacco batteria prima di toccare l'SRS. Diagnosi via scan tool (interno alla centralina); non è un componente da manutenere a sé",
        fonteNote = "È la ragione del tempo d'attesa dopo lo stacco batteria: il sistema resta 'armato' per alcuni minuti. Fonti: OEM"
    ),
    Componente(
        id = "srs-interruttore-disattivazione",
        sistema = Sistema.AIRBAG,
        marche = listOf("generico"),
        nome = "Interruttore disattivazione airbag passeggero (PAD)",
        cosaFa = "Permette di disattivare manualmente l'airbag passeggero (es. per seggiolino bimbo montato sul sedile anteriore)",
        comeFunziona = "Interruttore a chiave sul cruscotto/vano che segnala alla centralina SRS di inibire l'airbag passeggero, con spia dedicata",
        tipoSegnale = "Digitale verso la centralina SRS + spia di stato",
        valoriPlausibili = "Contatto che commuta ON/OFF; spia 'passenger airbag off' coerente. Verificare spec",
        guastiTipici = "Contatti usurati/starati (spia off che non coincide con la posizione), cablaggio, connettore. DTC interruttore PAD",
        comeDiagnosticare = "SICUREZZA SRS. Scan tool stato interruttore vs spia; verificare coerenza tra posizione chiave e stato airbag; contatti/cablaggio. Ricordare l'uso corretto (seggiolini)",
        fonteNote = "MAI seggiolino contromarcia sul sedile anteriore con airbag ATTIVO. La spia deve coincidere con la posizione. Fonti: OEM"
    ),
    Componente(
        id = "srs-sensore-ribaltamento",
        sistema = Sistema.AIRBAG,
        marche = listOf("generico", "cabrio/SUV"),
        nome = "Sensore ribaltamento (rollover)",
        cosaFa = "Rileva il ribaltamento per attivare tendine, pretensionatori e, sulle cabrio, i roll-bar a scomparsa",
        comeFunziona = "Giroscopio/accelerometro (spesso nel cluster sensori ESP/SRS) che misura l'angolo di rollio e la velocità di ribaltamento",
        tipoSegnale = "Dato su bus verso la centralina SRS (o integrato nel modulo)",
        valoriPlausibili = "A veicolo in piano ~0°; interviene oltre soglie di angolo/velocità di rollio. Valori model-specific. Verificare spec",
        guastiTipici = "Guasto sensore/cluster, montaggio errato, comunicazione. DTC rollover/SRS, spia airbag",
        comeDiagnosticare = "SICUREZZA SRS. Scan tool DTC e live data angolo rollio a fermo (~0°); verificare montaggio/orientamento e comunicazione; spesso condiviso col cluster ESP (yaw/G)",
        fonteNote = "Spesso lo stesso cluster inerziale dell'ESP: un guasto può accendere sia ESP sia airbag. Fonti: OEM"
    )
)
