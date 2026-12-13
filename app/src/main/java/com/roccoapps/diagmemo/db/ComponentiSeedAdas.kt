package com.roccoapps.diagmemo.db

// Lotto "ADAS / assistenza alla guida" (telecamere, radar).
// NOTA: quasi tutti i componenti ADAS richiedono CALIBRAZIONE (statica a target
// e/o dinamica su strada) dopo sostituzione, urto o interventi su parabrezza,
// assetto, paraurti. Valori numerici INDICATIVI: verificare sempre l'OEM.
val componentiSeedAdas = listOf(
    Componente(
        id = "adas-camera-anteriore",
        sistema = Sistema.ADAS,
        marche = listOf("generico"),
        nome = "Telecamera anteriore (parabrezza)",
        cosaFa = "Riconosce corsie, segnali, veicoli e pedoni per mantenimento corsia, frenata automatica (AEB), abbaglianti automatici",
        comeFunziona = "Camera (mono/stereo) dietro il parabrezza con elaborazione immagine; fornisce dati alla centralina ADAS su bus",
        tipoSegnale = "Dati video elaborati su bus (CAN/Ethernet); alimentazione dal sistema",
        valoriPlausibili = "Necessita parabrezza pulito/corretto e CALIBRAZIONE; nessun valore a multimetro utile. Verificare procedura OEM",
        guastiTipici = "Calibrazione persa (dopo sostituzione parabrezza!), lente sporca/appannata, staffa, guasto interno, comunicazione. DTC ADAS, funzioni disabilitate",
        comeDiagnosticare = "Scan tool DTC e stato funzioni; dopo QUALSIASI intervento su parabrezza/camera eseguire la CALIBRAZIONE (statica a target e/o dinamica); verificare pulizia lente e staffa; parabrezza con vetro/ottica corretti",
        fonteNote = "Sostituire il parabrezza SENZA ricalibrare la camera lascia ADAS non affidabile: la calibrazione è obbligatoria. Fonti: OEM"
    ),
    Componente(
        id = "adas-radar-acc",
        sistema = Sistema.ADAS,
        marche = listOf("generico"),
        nome = "Radar anteriore (ACC / AEB)",
        cosaFa = "Misura distanza e velocità relativa dei veicoli davanti per cruise adattivo e frenata automatica d'emergenza",
        comeFunziona = "Radar a onde millimetriche (~77 GHz) dietro il logo/paraurti; fornisce distanza/velocità alla centralina ADAS",
        tipoSegnale = "Modulo radar su bus (CAN/Ethernet)",
        valoriPlausibili = "Richiede allineamento/CALIBRAZIONE preciso; dato distanza/velocità via scan tool. Verificare procedura OEM",
        guastiTipici = "Disallineamento dopo urto/paraurti, ostruzione (fango/neve/logo danneggiato), guasto interno, comunicazione. DTC ACC 'radar blocked/misaligned'",
        comeDiagnosticare = "Scan tool DTC e stato radar; pulizia/ispezione zona radar; dopo urti/paraurti eseguire ALLINEAMENTO/CALIBRAZIONE con target OEM; verificare montaggio/staffa",
        fonteNote = "'Radar blocked' spesso = sporco/neve o disallineamento dopo intervento paraurti. Calibrazione obbligatoria. Fonti: OEM"
    ),
    Componente(
        id = "adas-radar-blind-spot",
        sistema = Sistema.ADAS,
        marche = listOf("generico"),
        nome = "Radar angolo morto (BSD, posteriori)",
        cosaFa = "Rileva veicoli nell'angolo cieco e in avvicinamento posteriore (blind spot + cross traffic in retromarcia)",
        comeFunziona = "Radar nei paraurti posteriori ai lati; comunicano alla centralina ADAS/BCM",
        tipoSegnale = "Moduli radar su bus (CAN)",
        valoriPlausibili = "Richiedono calibrazione/allineamento; portata secondo modello. Verificare procedura OEM",
        guastiTipici = "Disallineamento dopo urto posteriore, paraurti metallizzato/adesivi che schermano, guasto, comunicazione. DTC BSD",
        comeDiagnosticare = "Scan tool DTC per lato; ispezione zona radar (adesivi/riparazioni paraurti schermano); calibrazione dopo interventi; verificare comunicazione",
        fonteNote = "Vernici metallizzate o adesivi sul paraurti sopra il radar ne degradano il funzionamento. Fonti: OEM"
    ),
    Componente(
        id = "adas-camera-retro",
        sistema = Sistema.ADAS,
        marche = listOf("generico"),
        nome = "Telecamera retromarcia",
        cosaFa = "Mostra la vista posteriore con linee guida per la retromarcia",
        comeFunziona = "Camera nel portellone/maniglia; segnale video al display/centralina, attivata dalla retromarcia",
        tipoSegnale = "Video (analogico o digitale/LVDS/Ethernet) + trigger retromarcia",
        valoriPlausibili = "Alimentazione dal sistema; segnale retromarcia come trigger. Valori model-specific. Verificare spec",
        guastiTipici = "Lente sporca/appannata/rigata, infiltrazioni, cavo video nel passaggio portellone rotto, connettore, mancato trigger retromarcia. Immagine assente/disturbata",
        comeDiagnosticare = "Verificare trigger retromarcia e alimentazione camera; ispezione cavo nel soffietto portellone (flessioni); pulizia lente; scan tool/telecamera diagnostica. Immagine a righe = cavo/segnale",
        fonteNote = "Immagine che sparisce col portellone che si muove = cavo video rotto nel passaggio. Fonti: OEM"
    ),
    Componente(
        id = "adas-camera-360",
        sistema = Sistema.ADAS,
        marche = listOf("generico"),
        nome = "Telecamere surround 360°",
        cosaFa = "Compongono una vista dall'alto (bird's eye) unendo più telecamere (anteriore, posteriore, specchietti)",
        comeFunziona = "4+ camere elaborate da una centralina che 'cuce' le immagini; richiedono calibrazione geometrica",
        tipoSegnale = "Video digitale (LVDS/Ethernet) verso la centralina surround",
        valoriPlausibili = "Richiede CALIBRAZIONE geometrica (target a terra); nessun valore a multimetro utile. Verificare procedura OEM",
        guastiTipici = "Una camera guasta/sporca (settore mancante o immagine disallineata), calibrazione persa, cablaggio, centralina. DTC surround",
        comeDiagnosticare = "Scan tool DTC per singola camera; identificare il settore anomalo; dopo sostituzione specchietti/camere/assetto eseguire la calibrazione con i target a terra OEM",
        fonteNote = "Immagine bird's eye disallineata in un settore = camera di quel lato o calibrazione. Fonti: OEM"
    ),
    Componente(
        id = "adas-modulo-assistenza",
        sistema = Sistema.ADAS,
        marche = listOf("generico"),
        nome = "Centralina assistenza alla guida (sensor fusion)",
        cosaFa = "Fonde i dati di camera e radar per gestire ACC, mantenimento corsia, AEB e i vari assistenti",
        comeFunziona = "Modulo che integra i sensori ADAS e comanda freni/sterzo/motore via bus per le funzioni assistite",
        tipoSegnale = "Bus ad alta velocità (CAN-FD/Ethernet) con i sensori e gli attuatori",
        valoriPlausibili = "Alimentazione/comunicazione model-specific; funzioni dipendono da calibrazione dei sensori. Verificare spec",
        guastiTipici = "Guasto interno, alimentazione/massa, comunicazione persa con un sensore (funzione disabilitata), software non aggiornato. DTC ADAS di sistema",
        comeDiagnosticare = "Scan tool DTC e stato funzioni; verificare comunicazione con camera/radar e alimentazioni; aggiornamenti software; dopo sostituzione codifica/calibrazione dell'intero sistema",
        fonteNote = "Spesso un DTC di 'funzione non disponibile' nasce da un sensore ADAS non calibrato o non comunicante. Fonti: OEM"
    ),
    Componente(
        id = "adas-driver-monitor",
        sistema = Sistema.ADAS,
        marche = listOf("generico", "recenti"),
        nome = "Telecamera monitoraggio guidatore (DMS)",
        cosaFa = "Sorveglia attenzione/sonnolenza del guidatore (sguardo, palpebre) per gli avvisi e i requisiti di guida assistita",
        comeFunziona = "Camera a infrarossi rivolta al guidatore (piantone/quadro) con elaborazione dedicata",
        tipoSegnale = "Video/dati su bus verso la centralina; illuminatore IR",
        valoriPlausibili = "Alimentazione dal sistema; illuminatore IR; nessun valore a multimetro utile. Verificare spec",
        guastiTipici = "Lente ostruita/occhiali particolari, illuminatore IR, guasto, calibrazione/posizione. DTC DMS, avvisi attenzione errati",
        comeDiagnosticare = "Scan tool DTC; verificare campo visivo libero e illuminatore IR; posizione/staffa corretta; alcune richiedono setup dopo sostituzione",
        fonteNote = "Sistema sempre più diffuso per i requisiti di guida assistita: campo visivo libero indispensabile. Fonti: OEM"
    ),
    Componente(
        id = "adas-sensore-parcheggio-adas",
        sistema = Sistema.ADAS,
        marche = listOf("generico"),
        nome = "Park assist / assistente parcheggio automatico",
        cosaFa = "Individua gli spazi e gestisce lo sterzo (e su alcuni acceleratore/freni) per il parcheggio semi/automatico",
        comeFunziona = "Usa i sensori a ultrasuoni PDC e/o le telecamere; una centralina calcola la traiettoria e comanda l'EPS",
        tipoSegnale = "Integra PDC/telecamere + comando EPS via bus",
        valoriPlausibili = "Dipende da PDC/camere calibrati e da EPS funzionante; nessun valore diretto. Verificare procedura OEM",
        guastiTipici = "Sensore PDC/camera in avaria, EPS non disponibile, comunicazione; funzione parcheggio disabilitata. DTC park assist",
        comeDiagnosticare = "Scan tool DTC; verificare che PDC, telecamere ed EPS siano tutti OK e comunicanti (il park assist li usa tutti); calibrazioni dei sensori a monte",
        fonteNote = "Il park assist dipende da PDC + camere + EPS: un guasto a monte lo disabilita. Vedi [bcm-sensore-parcheggio], [ste-motore-eps]. Fonti: OEM"
    )
)
