package com.roccoapps.diagmemo.db

// Lotto "ILLUMINAZIONE / luci".
// Valori numerici INDICATIVI: verificare sempre la scheda OEM del modello.
val componentiSeedIlluminazione = listOf(
    Componente(
        id = "luc-faro-matrix-led",
        sistema = Sistema.ILLUMINAZIONE,
        marche = listOf("generico", "premium"),
        nome = "Faro LED Matrix / adattivo",
        cosaFa = "Illumina in modo adattivo accendendo/spegnendo singoli segmenti LED per non abbagliare gli altri (abbaglianti 'intelligenti')",
        comeFunziona = "Matrice di LED pilotati individualmente da un driver, con dati dalla telecamera/ADAS; attuatori per orientamento su alcuni",
        tipoSegnale = "Controllo dei LED da modulo faro (spesso su LIN/CAN); dati dalla telecamera",
        valoriPlausibili = "Alimentazione LED regolata dal driver; logica/segmenti model-specific. Verificare spec",
        guastiTipici = "Segmento/driver LED guasto (zona buia), modulo faro, comunicazione con la camera, condensa nel faro. DTC faro/segmenti",
        comeDiagnosticare = "Scan tool DTC faro e stato segmenti; verificare alimentazione e comunicazione LIN/CAN; dopo sostituzione camera/faro può servire calibrazione/codifica; ispezione condensa",
        fonteNote = "I fari Matrix dipendono dalla telecamera ADAS: un guasto camera può disabilitare l'adattivo. Fonti: OEM"
    ),
    Componente(
        id = "luc-modulo-led-driver",
        sistema = Sistema.ILLUMINAZIONE,
        marche = listOf("generico"),
        nome = "Modulo/driver LED (centralina faro)",
        cosaFa = "Alimenta e controlla i LED del faro a corrente costante e ne diagnostica lo stato",
        comeFunziona = "Convertitore a corrente costante (buck/boost) per stringhe di LED, con diagnosi di apertura/corto",
        tipoSegnale = "Ingresso comando (bus/PWM) + uscite a corrente costante ai LED",
        valoriPlausibili = "Corrente LED costante regolata; tensione stringa variabile. Valori model-specific. Verificare spec",
        guastiTipici = "Driver in avaria (faro spento/lampeggiante), surriscaldo, stringa LED aperta, connettore. DTC modulo faro",
        comeDiagnosticare = "Scan tool DTC; verificare alimentazione/comando e uscite; il driver è spesso integrato nel faro (sostituzione a gruppo); controllare dissipazione/condensa",
        fonteNote = "Spesso il driver è integrato nel faro: valutare riparazione modulo vs sostituzione gruppo ottico. Fonti: OEM"
    ),
    Componente(
        id = "luc-attuatore-livellamento",
        sistema = Sistema.ILLUMINAZIONE,
        marche = listOf("generico"),
        nome = "Attuatore livellamento fari (LWR)",
        cosaFa = "Regola l'inclinazione del fascio in base al carico/assetto per non abbagliare (obbligatorio su xenon/LED)",
        comeFunziona = "Motorino stepper nel faro comandato dal modulo in base ai sensori altezza assetto",
        tipoSegnale = "Comando stepper dal modulo (spesso LIN); ingresso dai sensori altezza",
        valoriPlausibili = "Alimentazione ~12V; posizione secondo assetto. Valori model-specific. Verificare spec",
        guastiTipici = "Motorino bloccato, sensore altezza (vedi TELAIO), modulo, connettore; fari che puntano troppo alto/basso. DTC livellamento",
        comeDiagnosticare = "Scan tool active test livellamento + live data sensori altezza; verificare comando al motorino; calibrazione base dopo interventi sospensioni/fari",
        fonteNote = "Fari 'storti' spesso = sensore altezza assetto o calibrazione, non solo il motorino. Vedi [tel-sensore-altezza]. Fonti: OEM"
    ),
    Componente(
        id = "luc-xenon-ballast",
        sistema = Sistema.ILLUMINAZIONE,
        marche = listOf("generico"),
        nome = "Faro Xenon (lampada D + ballast/accenditore)",
        cosaFa = "Genera luce a scarica di gas (xenon) ad alta efficienza tramite ballast e accenditore ad alta tensione",
        comeFunziona = "Il ballast eleva la tensione per innescare l'arco (decine di kV all'accensione) e poi lo stabilizza; lampada D1/D2/D3",
        tipoSegnale = "Alimentazione ballast + alta tensione all'accenditore",
        valoriPlausibili = "Impulso di innesco ad altissima tensione; a regime consumo stabilizzato. ATTENZIONE alta tensione ballast. Verificare spec",
        guastiTipici = "Lampada a fine vita (colore rosa/viola, accensione a fatica), ballast/accenditore, connettore alta tensione. DTC/luce che si spegne dopo pochi secondi",
        comeDiagnosticare = "Sostituire prima la lampada (a fine vita cambia colore); verificare ballast/accenditore con procedura sicura (ALTA TENSIONE, non toccare acceso); connettori. Maneggiare lampade D con guanti",
        fonteNote = "Colore rosa/viola o accensione lenta = lampada xenon a fine vita. Il ballast ha alta tensione: attenzione. Fonti: OEM"
    ),
    Componente(
        id = "luc-afs-swivel",
        sistema = Sistema.ILLUMINAZIONE,
        marche = listOf("generico", "AFS"),
        nome = "Fari direzionali in curva (AFS swivel)",
        cosaFa = "Orienta orizzontalmente il fascio dei fari verso l'interno curva in base a sterzo/velocità",
        comeFunziona = "Motorino con sensore posizione nel faro, comandato dal modulo AFS in base ad angolo sterzo e velocità",
        tipoSegnale = "Comando motore + feedback posizione (spesso LIN)",
        valoriPlausibili = "Alimentazione ~12V; posizione secondo sterzo. Valori model-specific. Verificare spec",
        guastiTipici = "Motorino/ingranaggi, feedback, modulo, connettore; faro che non ruota o resta storto. DTC AFS",
        comeDiagnosticare = "Scan tool active test rotazione faro + feedback; verificare ingresso angolo sterzo/velocità (CAN); calibrazione dopo interventi",
        fonteNote = "Un AFS 'fermo' può dipendere da angolo sterzo/velocità mancanti su CAN, non dal motorino. Fonti: OEM"
    ),
    Componente(
        id = "luc-indicatore-led",
        sistema = Sistema.ILLUMINAZIONE,
        marche = listOf("generico"),
        nome = "Indicatori di direzione (frecce LED + logica lampeggio)",
        cosaFa = "Segnalano il cambio di direzione; su LED la logica di lampeggio/diagnosi è gestita da modulo (niente relè termico classico)",
        comeFunziona = "LED pilotati dal BCM/modulo che genera il lampeggio e rileva il guasto lampada (aumento cadenza) via corrente/diagnosi elettronica",
        tipoSegnale = "Comando/diagnosi dal BCM; su LED niente relè termico ma controllo di carico",
        valoriPlausibili = "Cadenza lampeggio normale ~60-120/min; lampada guasta = cadenza doppia (hyper-flash). Verificare spec",
        guastiTipici = "LED/segmento guasto (hyper-flash), modulo/resistenza di carico (su retrofit LED), connettore. DTC lampada indicatore",
        comeDiagnosticare = "Osservare cadenza (doppia = lampada/segmento guasto); scan tool per lato/lampada in avaria; su conversioni LED serve la giusta gestione del carico. Verificare LED e connettori",
        fonteNote = "Hyper-flash (lampeggio veloce) = segnalazione di lampada/LED bruciato. Fonti: OEM"
    ),
    Componente(
        id = "luc-gruppo-posteriore",
        sistema = Sistema.ILLUMINAZIONE,
        marche = listOf("generico"),
        nome = "Gruppo ottico posteriore (LED: stop/posizione/freccia)",
        cosaFa = "Raggruppa posizione, stop, freccia, retromarcia e retronebbia; su LED i moduli sono spesso non sostituibili singolarmente",
        comeFunziona = "Moduli LED alimentati/diagnosticati dal BCM; funzioni combinate (posizione+stop a diversa intensità)",
        tipoSegnale = "Comando/diagnosi dal BCM (a volte LIN per fanali complessi)",
        valoriPlausibili = "Intensità diverse per posizione vs stop; diagnosi carico. Valori model-specific. Verificare spec",
        guastiTipici = "Segmento LED guasto, infiltrazioni/condensa, connettore, scheda LED. DTC lampada posteriore",
        comeDiagnosticare = "Scan tool DTC per funzione/lato; verificare alimentazione e comando dal BCM; ispezione condensa/infiltrazioni; su LED spesso si sostituisce il gruppo",
        fonteNote = "Su fanali LED il singolo segmento spesso non è sostituibile: si cambia il gruppo. Fonti: OEM"
    ),
    Componente(
        id = "luc-fendinebbia-drl",
        sistema = Sistema.ILLUMINAZIONE,
        marche = listOf("generico"),
        nome = "Fendinebbia / luci diurne (DRL)",
        cosaFa = "Fendinebbia per scarsa visibilità e luci diurne (DRL) per la visibilità del veicolo di giorno",
        comeFunziona = "Lampade/LED comandati dal BCM; le DRL si spengono/attenuano all'accensione degli anabbaglianti o con freccia",
        tipoSegnale = "Comando dal BCM (on/off o PWM per attenuazione DRL)",
        valoriPlausibili = "PWM per l'attenuazione DRL; on/off per fendinebbia. Valori model-specific. Verificare spec",
        guastiTipici = "LED/lampada, modulo DRL, connettore esposto (zona bassa, acqua/sale), configurazione. DTC/luce assente",
        comeDiagnosticare = "Scan tool DTC e comando; verificare alimentazione e connettori (esposti a acqua/sale nella zona bassa); su alcune la funzione DRL è configurabile via codifica",
        fonteNote = "Connettori fendinebbia/DRL sono in basso ed esposti: corrosione frequente. Fonti: OEM"
    )
)
