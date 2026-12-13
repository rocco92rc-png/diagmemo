package com.roccoapps.diagmemo.db

// Lotto "COMFORT avanzato" (sedili, aperture elettriche, keyless) — body computer.
// Valori numerici INDICATIVI: verificare sempre la scheda OEM del modello.
val componentiSeedComfort2 = listOf(
    Componente(
        id = "cmf-sedile-elettrico",
        sistema = Sistema.BODY_COMPUTER,
        marche = listOf("generico"),
        nome = "Sedile elettrico (motori + memoria)",
        cosaFa = "Regola elettricamente le posizioni del sedile (scorrimento, schienale, altezza, lombare) con eventuale memoria",
        comeFunziona = "Più motori DC con potenziometri/Hall per la memoria posizione, comandati dal modulo sedile",
        tipoSegnale = "Comando motori DC + feedback posizione (potenziometro/Hall)",
        valoriPlausibili = "~12V ai motori in azionamento; feedback posizione per la memoria. Valori model-specific. Verificare spec",
        guastiTipici = "Motore/ingranaggi, guide grippate, feedback posizione (memoria KO), cablaggio sotto sedile logorato, modulo. DTC sedile/memoria",
        comeDiagnosticare = "Scan tool active test dei motori + feedback; misurare comando al singolo motore; ispezione cablaggio sotto il sedile (movimenti); reinizializzare la memoria dopo interventi",
        fonteNote = "Il cablaggio sotto il sedile si logora coi movimenti: causa comune di guasti sedile e anche di DTC airbag occupazione. Fonti: OEM"
    ),
    Componente(
        id = "cmf-sedile-clima",
        sistema = Sistema.BODY_COMPUTER,
        marche = listOf("generico"),
        nome = "Sedile riscaldato / ventilato",
        cosaFa = "Riscalda (resistenze) o ventila (ventoline) la seduta/schienale per il comfort",
        comeFunziona = "Elementi riscaldanti a resistenza e/o ventoline con termostato/NTC, comandati dal modulo comfort",
        tipoSegnale = "Alimentazione a stadi/PWM + NTC di controllo temperatura",
        valoriPlausibili = "Resistenza elemento riscaldante bassa (assorbimento elevato); NTC su curva. Valori model-specific. Verificare spec",
        guastiTipici = "Elemento riscaldante interrotto (zona fredda), ventolina, NTC, connettore sotto seduta, fusibile. DTC/funzione assente",
        comeDiagnosticare = "Misura continuità/assorbimento dell'elemento riscaldante; verificare NTC e comando; ispezione connettori sotto seduta; scan tool dove gestito da modulo",
        fonteNote = "Elemento riscaldante interrotto = seduta fredda a zone; attenzione al connettore sotto la seduta. Fonti: OEM"
    ),
    Componente(
        id = "cmf-portellone-elettrico",
        sistema = Sistema.BODY_COMPUTER,
        marche = listOf("generico"),
        nome = "Portellone/baule elettrico (power tailgate)",
        cosaFa = "Apre/chiude elettricamente il portellone, con antipizzicamento e a volte apertura a gesto (piede)",
        comeFunziona = "Motore/i con mandrini elettromeccanici e sensori (Hall/corrente) per posizione e antipizzico; sensore calcio sotto il paraurti su alcuni",
        tipoSegnale = "Comando motori + sensori posizione/antipizzico; sensore gesto (capacitivo)",
        valoriPlausibili = "~12V ai motori; monitoraggio corrente per antipizzico. Valori model-specific. Verificare spec",
        guastiTipici = "Mandrini/motore usurati, sensori posizione, molle a gas deboli (fatica il motore), cablaggio nel passaggio portellone, calibrazione. DTC power tailgate",
        comeDiagnosticare = "Scan tool DTC e active test; verificare molle a gas (se deboli il sistema fatica/sbaglia antipizzico); cablaggio nel soffietto; reinizializzazione finecorsa dopo interventi/batteria",
        fonteNote = "Molle a gas stanche fanno 'impazzire' l'antipizzico: verificarle prima dei motori. Fonti: OEM"
    ),
    Componente(
        id = "cmf-tetto-apribile",
        sistema = Sistema.BODY_COMPUTER,
        marche = listOf("generico"),
        nome = "Tetto apribile elettrico (sunroof)",
        cosaFa = "Apre/solleva il tetto in vetro con antipizzicamento; gestisce anche la tendina su alcuni",
        comeFunziona = "Motore DC con encoder/Hall per posizione e antipizzico; guide e cursori meccanici; drenaggi per l'acqua",
        tipoSegnale = "Comando motore + encoder/Hall posizione",
        valoriPlausibili = "~12V al motore; impulsi encoder per posizione/antipizzico. Valori model-specific. Verificare spec",
        guastiTipici = "Guide/cursori rotti (rumori, tetto storto), motore/encoder, DRENAGGI intasati (infiltrazioni d'acqua!), reinizializzazione persa. DTC/movimento errato",
        comeDiagnosticare = "Scan tool/procedura di REINIZIALIZZAZIONE (spesso risolve movimenti errati e antipizzico); pulizia drenaggi (causa n°1 di infiltrazioni); ispezione guide; verifica encoder",
        fonteNote = "Infiltrazioni dal tetto = quasi sempre drenaggi intasati, non guarnizione. Dopo batteria serve la reinizializzazione. Fonti: OEM"
    ),
    Componente(
        id = "cmf-keyless-antenne",
        sistema = Sistema.BODY_COMPUTER,
        marche = listOf("generico"),
        nome = "Accesso keyless (antenne comfort + maniglie)",
        cosaFa = "Permette apertura/avviamento senza estrarre la chiave, rilevando il telecomando vicino/in abitacolo",
        comeFunziona = "Antenne LF nell'abitacolo/maniglie che 'svegliano' il fob; il fob risponde in RF; sensori capacitivi/pulsanti sulle maniglie",
        tipoSegnale = "LF verso il fob + RF di ritorno al ricevitore; sensori maniglia digitali",
        valoriPlausibili = "Alimentazione modulo; il fob keyless ha batteria (CR2032) da controllare. Valori model-specific. Verificare spec",
        guastiTipici = "Batteria fob scarica, antenna LF/zona morta, sensore maniglia, disturbi RF, modulo. Apertura/avviamento intermittente",
        comeDiagnosticare = "Provare fob con batteria nuova e la seconda chiave; scan tool per antenne/rilevamento fob e sensori maniglia; verificare zone morte/disturbi; su avviamento usare la posizione di backup (fob contro il pulsante)",
        fonteNote = "Keyless intermittente: prima la batteria del fob e la seconda chiave; ricordare la posizione di avviamento di backup. Fonti: OEM"
    ),
    Componente(
        id = "cmf-lunotto-parabrezza-termico",
        sistema = Sistema.BODY_COMPUTER,
        marche = listOf("generico"),
        nome = "Lunotto/parabrezza riscaldato (termico)",
        cosaFa = "Sbrina rapidamente lunotto (e su alcuni il parabrezza) tramite filamenti/rete resistiva a vista",
        comeFunziona = "Resistenza a filamenti sul vetro alimentata via relè dal BCM, con timer di spegnimento",
        tipoSegnale = "Alimentazione via relè comandato dal BCM (a tempo)",
        valoriPlausibili = "Assorbimento elevato; funziona a motore acceso, spesso con timer ~10-15 min. Verificare spec",
        guastiTipici = "Filamento interrotto (una banda non sbrina), relè, alimentazione/massa, connettori laterali del lunotto ossidati. Sbrinamento a zone",
        comeDiagnosticare = "Ispezione visiva (una banda che non sbrina = filamento rotto in quel punto); misura tensione ai due lati del vetro e ai connettori; verificare relè/comando BCM. Riparazione filamento con vernice conduttiva",
        fonteNote = "Una singola banda fredda = filamento interrotto (riparabile con vernice conduttiva); bande multiple = alimentazione/relè/massa. Fonti: aa1car"
    )
)
