package com.roccoapps.diagmemo.db

// Lotto "IBRIDO / ELETTRICO - alta tensione (HV)".
// SICUREZZA HV: i sistemi ad alta tensione (arancioni) sono PERICOLO DI MORTE.
// Intervenire SOLO con qualifica HV, DPI adeguati e procedura OEM di messa in
// sicurezza (disattivazione HV, rimozione service plug, verifica assenza tensione).
// Valori INDICATIVI: verificare sempre la scheda OEM del modello.
val componentiSeedIbridoEv = listOf(
    Componente(
        id = "ev-batteria-hv",
        sistema = Sistema.IBRIDO_EV,
        marche = listOf("generico", "ibride/EV"),
        nome = "Batteria di trazione alta tensione (pacco HV)",
        cosaFa = "Accumula l'energia per la trazione elettrica; alimenta l'inverter e riceve il recupero in frenata",
        comeFunziona = "Moduli di celle in serie/parallelo con BMS che bilancia e monitora tensioni/temperature; service plug per l'isolamento in sicurezza",
        tipoSegnale = "HV di potenza + BMS su bus; sensori tensione/temperatura cella",
        valoriPlausibili = "Tensioni da ~48V (mild) a ~200-450V+ (full hybrid/EV, fino a 800V su alcune). PERICOLO. Verificare spec OEM",
        guastiTipici = "Cella/modulo debole (squilibrio, autonomia ridotta), BMS, raffreddamento, connessioni, isolamento. DTC HV/BMS, riduzione potenza",
        comeDiagnosticare = "Solo personale QUALIFICATO HV. Scan tool BMS: tensioni/temperature per cella, resistenza isolamento, stato bilanciamento; messa in sicurezza OEM prima di ogni intervento fisico",
        fonteNote = "PERICOLO DI MORTE: interventi solo con qualifica HV e procedura OEM (service plug, DPI, verifica assenza tensione). Fonti: OEM"
    ),
    Componente(
        id = "ev-inverter-pim",
        sistema = Sistema.IBRIDO_EV,
        marche = listOf("generico"),
        nome = "Inverter / PIM (power inverter module)",
        cosaFa = "Converte la corrente continua HV della batteria in corrente alternata trifase per il motore (e viceversa in recupero)",
        comeFunziona = "Ponte a IGBT/SiC pilotati in PWM ad alta frequenza, con raffreddamento a liquido dedicato",
        tipoSegnale = "HV DC in ingresso, AC trifase al motore; controllo da centralina ibrida",
        valoriPlausibili = "Alta tensione/corrente; raffreddamento a liquido indispensabile. PERICOLO. Verificare spec OEM",
        guastiTipici = "Stadio di potenza (IGBT), raffreddamento insufficiente, condensatore DC-link, isolamento, comunicazione. DTC inverter, riduzione potenza/immobilizzo",
        comeDiagnosticare = "Solo QUALIFICATI HV. Scan tool DTC inverter e temperature; verificare circuito di raffreddamento; messa in sicurezza OEM (il DC-link resta carico: attendere/verificare la scarica)",
        fonteNote = "Il condensatore DC-link resta carico dopo lo spegnimento: attendere e verificare la scarica secondo OEM. Fonti: OEM"
    ),
    Componente(
        id = "ev-motore-trazione",
        sistema = Sistema.IBRIDO_EV,
        marche = listOf("generico"),
        nome = "Motore elettrico di trazione",
        cosaFa = "Fornisce la trazione (e genera in recupero/ricarica); su ibride lavora col termico",
        comeFunziona = "Motore sincrono a magneti permanenti (o asincrono) alimentato dall'inverter; raffreddato a liquido/olio",
        tipoSegnale = "AC trifase dall'inverter; resolver per la posizione rotore",
        valoriPlausibili = "Isolamento avvolgimenti elevato richiesto; temperature monitorate. PERICOLO HV. Verificare spec OEM",
        guastiTipici = "Isolamento avvolgimenti degradato, cuscinetti, raffreddamento, resolver. DTC motore/isolamento, riduzione potenza",
        comeDiagnosticare = "Solo QUALIFICATI HV. Prova isolamento (megaohmetro) e resistenza avvolgimenti con procedura OEM a sistema in sicurezza; temperature via scan tool; verificare raffreddamento",
        fonteNote = "La prova di isolamento va fatta solo a HV disattivata e con strumenti/procedura OEM. Fonti: OEM"
    ),
    Componente(
        id = "ev-resolver",
        sistema = Sistema.IBRIDO_EV,
        marche = listOf("generico"),
        nome = "Resolver posizione rotore motore HV",
        cosaFa = "Fornisce all'inverter la posizione esatta del rotore per il controllo del motore",
        comeFunziona = "Trasformatore rotante (eccitazione + seno/coseno) integrato nel motore; richiede talvolta apprendimento offset",
        tipoSegnale = "Segnali resolver (eccitazione, seno, coseno) verso l'inverter/centralina",
        valoriPlausibili = "Segnali seno/coseno; offset di calibrazione model-specific. Verificare spec OEM",
        guastiTipici = "Guasto/segnale disturbato (controllo motore incoerente, coppia irregolare), connettore, offset non appreso. DTC controllo motore",
        comeDiagnosticare = "Solo QUALIFICATI HV. Scan tool DTC controllo motore; verificare i segnali resolver con procedura OEM; dopo interventi motore/inverter eseguire l'apprendimento offset resolver",
        fonteNote = "Dopo sostituzione motore/inverter serve l'apprendimento dell'offset del resolver. Fonti: OEM"
    ),
    Componente(
        id = "ev-obc-caricatore",
        sistema = Sistema.IBRIDO_EV,
        marche = listOf("generico", "PHEV/EV"),
        nome = "Caricatore di bordo (OBC)",
        cosaFa = "Converte la corrente alternata della rete (wallbox/presa) in continua HV per ricaricare la batteria",
        comeFunziona = "Convertitore AC/DC con PFC; dialoga con la colonnina (protocollo di ricarica) e col BMS",
        tipoSegnale = "AC dalla rete in ingresso, HV DC alla batteria; comunicazione ricarica (pilot) + bus",
        valoriPlausibili = "Potenza di ricarica AC secondo modello; comunicazione control pilot. PERICOLO HV. Verificare spec OEM",
        guastiTipici = "Stadio di potenza, comunicazione con colonnina (non carica/carica lenta), raffreddamento, connettore ricarica. DTC OBC/ricarica",
        comeDiagnosticare = "Solo QUALIFICATI HV. Scan tool DTC OBC e stato ricarica; verificare la comunicazione con la stazione (control pilot) e il connettore di ricarica; provare stazione/cavo diversi per isolare",
        fonteNote = "'Non carica' può essere la stazione/cavo o la comunicazione, non per forza l'OBC: provare fonte diversa. Fonti: OEM"
    ),
    Componente(
        id = "ev-contattori-hv",
        sistema = Sistema.IBRIDO_EV,
        marche = listOf("generico"),
        nome = "Contattori alta tensione + precarica",
        cosaFa = "Collegano/scollegano la batteria HV al resto del sistema; il circuito di precarica evita picchi di corrente all'inserzione",
        comeFunziona = "Relè di potenza HV comandati dal BMS; una resistenza di precarica carica dolcemente il DC-link prima della chiusura principale",
        tipoSegnale = "Bobine contattori comandate dal BMS (bassa tensione); potenza HV commutata",
        valoriPlausibili = "Bobine a bassa tensione; sequenza di precarica temporizzata. PERICOLO HV lato potenza. Verificare spec OEM",
        guastiTipici = "Contatto saldato/incollato o non chiude, resistenza di precarica bruciata (errore di precarica → no HV), bobina. DTC contattori/precarica",
        comeDiagnosticare = "Solo QUALIFICATI HV. Scan tool DTC e sequenza contattori/precarica; verificare comando bobine e la resistenza di precarica; messa in sicurezza OEM prima di toccare il lato potenza",
        fonteNote = "Un errore di 'precharge' impedisce la chiusura HV per protezione: spesso è la resistenza di precarica. Fonti: OEM"
    ),
    Componente(
        id = "ev-cavi-hv",
        sistema = Sistema.IBRIDO_EV,
        marche = listOf("generico"),
        nome = "Cavi alta tensione (arancioni) + interlock (HVIL)",
        cosaFa = "Trasportano la potenza HV; il circuito di interlock (HVIL) disattiva l'HV se un connettore/cavo viene aperto",
        comeFunziona = "Cavi schermati arancioni con connettori dotati di loop HVIL: aprendo il connettore si interrompe il loop e il sistema disattiva l'HV",
        tipoSegnale = "Potenza HV + loop HVIL a bassa tensione (continuità monitorata)",
        valoriPlausibili = "Loop HVIL continuo a connettori chiusi; schermatura a massa. PERICOLO HV. Verificare spec OEM",
        guastiTipici = "Loop HVIL aperto (connettore non ben inserito → sistema HV disattivato per sicurezza), cavo/schermo danneggiato, corrosione connettore. DTC HVIL/isolamento",
        comeDiagnosticare = "Solo QUALIFICATI HV. Scan tool DTC HVIL; verificare la continuità del loop e il corretto innesto di TUTTI i connettori HV; ispezione cavi/schermature (mai su HV attiva)",
        fonteNote = "Un DTC HVIL spesso è semplicemente un connettore HV non inserito bene: il sistema si autoprotegge disattivando l'HV. Fonti: OEM"
    ),
    Componente(
        id = "ev-monitor-isolamento",
        sistema = Sistema.IBRIDO_EV,
        marche = listOf("generico"),
        nome = "Monitor di isolamento HV (IMD)",
        cosaFa = "Sorveglia costantemente l'isolamento tra l'HV e la massa/carrozzeria: è la protezione anti-folgorazione",
        comeFunziona = "Dispositivo che misura la resistenza di isolamento HV↔chassis e segnala se scende sotto soglia",
        tipoSegnale = "Misura interna + comunicazione su bus al BMS/centralina",
        valoriPlausibili = "Resistenza di isolamento richiesta molto alta (ordine di centinaia di kΩ/MΩ per volt); sotto soglia = allarme. Verificare spec OEM",
        guastiTipici = "Isolamento degradato (umidità/danno cavo/componente), guasto del monitor, connettore. DTC isolamento HV → immobilizzo per sicurezza",
        comeDiagnosticare = "Solo QUALIFICATI HV. Scan tool: valore resistenza di isolamento e componente sospetto; ricerca guasto isolamento con procedura OEM (spesso umidità in un componente HV). NON ignorare mai un DTC isolamento",
        fonteNote = "Un guasto di isolamento è di sicurezza: mai bypassare. Spesso è umidità in un componente HV. Fonti: OEM"
    ),
    Componente(
        id = "ev-pompa-raffreddamento-hv",
        sistema = Sistema.IBRIDO_EV,
        marche = listOf("generico"),
        nome = "Pompa/circuito raffreddamento HV (batteria/inverter)",
        cosaFa = "Mantiene in temperatura batteria, inverter e motore HV (troppo caldo = riduzione potenza, troppo freddo = ricarica limitata)",
        comeFunziona = "Pompa elettrica dedicata + eventuale chiller/scambiatore col circuito A/C; gestita dalla termoregolazione HV",
        tipoSegnale = "Comando pompa (PWM/LIN) + sensori temperatura del circuito HV",
        valoriPlausibili = "Alimentazione 12V; temperature target del pacco HV secondo strategia. Verificare spec OEM",
        guastiTipici = "Pompa/aria nel circuito, chiller/valvole, sensori temperatura; derating potenza o ricarica limitata. DTC termoregolazione HV",
        comeDiagnosticare = "Scan tool live data temperature HV e stato pompa/chiller + active test; verificare circolazione e spurgo aria; correlare il derating con le temperature. (Il circuito HV di raffreddamento è a bassa tensione, ma sta vicino a componenti HV: prudenza)",
        fonteNote = "Riduzioni di potenza/ricarica lenta spesso = termoregolazione HV (pompa/chiller), non la batteria. Fonti: OEM"
    )
)
