package com.roccoapps.diagmemo.db

// Lotto "STERZO / servosterzo (EPS/EHPS)".
// Valori numerici INDICATIVI: verificare sempre la scheda OEM del modello.
val componentiSeedSterzo = listOf(
    Componente(
        id = "ste-motore-eps",
        sistema = Sistema.STERZO,
        marche = listOf("generico"),
        nome = "Motore servosterzo elettrico (EPS)",
        cosaFa = "Fornisce l'assistenza alla sterzata con un motore elettrico (sul piantone C-EPS o sulla cremagliera R-EPS) invece della pompa idraulica",
        comeFunziona = "Motore brushless comandato dalla centralina EPS in base a coppia sterzo, velocità veicolo e mappa di assistenza",
        tipoSegnale = "Trifase pilotato dalla centralina EPS (spesso integrata) con sensore posizione rotore",
        valoriPlausibili = "Alimentazione di potenza dedicata (12V ad alta corrente); assorbimento che sale con lo sforzo. Valori model-specific. Verificare spec",
        guastiTipici = "Motore/cuscinetti, sovracorrente per sforzo (sterzo pesante intermittente specie a caldo), connettore di potenza, centralina. DTC EPS, spia sterzo",
        comeDiagnosticare = "Scan tool DTC e live data coppia/assistenza; verificare alimentazione di potenza e massa dedicate (cadute!); a caldo il guasto termico si manifesta; dopo interventi spesso serve calibrazione/adattamento",
        fonteNote = "Sterzo pesante a caldo/intermittente = spesso alimentazione di potenza/motore EPS in sofferenza termica. Fonti: OEM"
    ),
    Componente(
        id = "ste-sensore-coppia",
        sistema = Sistema.STERZO,
        marche = listOf("generico"),
        nome = "Sensore di coppia sterzo (torque sensor)",
        cosaFa = "Misura la coppia applicata dal guidatore al volante: è l'ingresso primario per dosare l'assistenza EPS",
        comeFunziona = "Barra di torsione la cui deformazione è letta da un sensore (magnetico/ottico); spesso a doppio canale ridondante",
        tipoSegnale = "Analogico a due canali ridondanti (o digitale) verso la centralina EPS",
        valoriPlausibili = "A volante fermo valore centrale di riposo; i due canali coerenti in sterzata; valori model-specific. Verificare spec",
        guastiTipici = "Deriva/offset, perdita correlazione tra i canali (assistenza che 'tira' da un lato o si annulla), guasto interno. DTC coppia sterzo, spia EPS",
        comeDiagnosticare = "Scan tool live data coppia (a riposo ~centrale, coerente girando); un offset/asimmetria indica il sensore; spesso integrato con il motore/centralina; dopo sostituzione calibrazione dello zero coppia",
        fonteNote = "Assistenza che tira da un lato con sterzo meccanicamente ok = sospetto offset del sensore di coppia. Fonti: OEM"
    ),
    Componente(
        id = "ste-centralina-eps",
        sistema = Sistema.STERZO,
        marche = listOf("generico"),
        nome = "Centralina EPS (control module)",
        cosaFa = "Elabora coppia/velocità/angolo e comanda il motore di assistenza; gestisce diagnosi e sicurezza (fail-safe verso sterzo manuale)",
        comeFunziona = "Modulo di potenza + logica; riceve velocità e angolo via CAN, coppia dal sensore; in avaria riduce/toglie assistenza mantenendo lo sterzo meccanico",
        tipoSegnale = "CAN per i dati veicolo + comando motore/lettura sensori",
        valoriPlausibili = "Alimentazione logica + potenza; valori model-specific. Verificare spec",
        guastiTipici = "Stadio di potenza, alimentazione/massa, comunicazione CAN persa (velocità mancante → assistenza ridotta), software. DTC EPS/U-comunicazione",
        comeDiagnosticare = "Scan tool DTC e stato assistenza; verificare alimentazioni/masse dedicate e CAN (senza velocità l'assistenza si riduce); dopo sostituzione codifica/adattamento e calibrazione angolo",
        fonteNote = "Assistenza ridotta a velocità 'sconosciuta' = spesso segnale velocità/CAN mancante, non la centralina. Fonti: OEM"
    ),
    Componente(
        id = "ste-pompa-ehps",
        sistema = Sistema.STERZO,
        marche = listOf("generico"),
        nome = "Pompa idroguida elettroidraulica (EHPS)",
        cosaFa = "Genera la pressione dell'idroguida con una pompa azionata da motore elettrico (non dal motore termico)",
        comeFunziona = "Gruppo motore+pompa con centralina che varia la portata secondo velocità/sterzata",
        tipoSegnale = "Comando motore (PWM) dalla centralina EHPS",
        valoriPlausibili = "Alimentazione di potenza; assorbimento che sale in manovra; livello/qualità olio idroguida importante. Valori model-specific. Verificare spec",
        guastiTipici = "Livello/olio degradato (rumore, assistenza intermittente), pompa/motore, centralina, connettore di potenza. DTC EHPS",
        comeDiagnosticare = "Verificare livello/stato olio idroguida (causa comune); scan tool DTC; alimentazione/comando; assorbimento con pinza in manovra. Rabbocco/spurgo corretti",
        fonteNote = "Sui gruppi EHPS l'olio idroguida va comunque controllato: livello basso = rumore e assistenza a scatti. Fonti: OEM"
    ),
    Componente(
        id = "ste-sensore-posizione-eps",
        sistema = Sistema.STERZO,
        marche = listOf("generico"),
        nome = "Sensore posizione motore EPS (rotore)",
        cosaFa = "Rileva la posizione del rotore per il controllo preciso del motore brushless di assistenza",
        comeFunziona = "Resolver o encoder magnetico integrato nel motore EPS",
        tipoSegnale = "Segnali resolver/encoder verso la centralina EPS",
        valoriPlausibili = "Segnali seno/coseno (resolver) o digitali (encoder); valori model-specific. Verificare spec",
        guastiTipici = "Guasto sensore/segnale disturbato (controllo motore incoerente, assistenza a scatti), connettore. DTC controllo motore EPS",
        comeDiagnosticare = "Scan tool DTC controllo motore; generalmente non testabile a sé (integrato): si valida con la diagnosi guidata; dopo sostituzione gruppo, calibrazione. Verificare connettore/cablaggio",
        fonteNote = "Integrato nel motore EPS: raramente sostituibile da solo, si segue la diagnosi guidata OEM. Fonti: OEM"
    ),
    Componente(
        id = "ste-piantone-regolabile",
        sistema = Sistema.STERZO,
        marche = listOf("generico", "premium"),
        nome = "Piantone sterzo regolabile elettrico (tilt/telescopico)",
        cosaFa = "Regola elettricamente altezza e profondità del volante (e su alcuni fa l'easy-entry)",
        comeFunziona = "Due motorini DC con finecorsa/Hall comandati dal modulo; memoria posizione su alcuni",
        tipoSegnale = "Comando motori DC + feedback finecorsa/Hall",
        valoriPlausibili = "~12V ai motori in azionamento; impulsi Hall dove presenti. Valori model-specific. Verificare spec",
        guastiTipici = "Motorini/ingranaggi, finecorsa, cablaggio flessibile, modulo; regolazione bloccata o easy-entry KO",
        comeDiagnosticare = "Scan tool active test movimenti; misurare comando ai motori; verificare finecorsa; dopo batteria/interventi eventuale reinizializzazione posizioni",
        fonteNote = "Dopo stacco batteria alcune funzioni memoria/easy-entry richiedono reinizializzazione. Fonti: OEM"
    )
)
