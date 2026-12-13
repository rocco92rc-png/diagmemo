package com.roccoapps.diagmemo.db

// Lotto "MOTORE — accensione / sovralimentazione / gestione aria".
// Valori numerici INDICATIVI: verificare sempre la scheda OEM del modello.
val componentiSeedMotoreAccensione = listOf(
    Componente(
        id = "mot-candela-accensione",
        sistema = Sistema.MOTORE,
        marche = listOf("generico", "NGK", "Bosch", "Denso"),
        nome = "Candela di accensione (benzina)",
        cosaFa = "Fa scoccare la scintilla in camera per accendere la miscela",
        comeFunziona = "Elettrodo centrale isolato e massa a distanza fissa (gap); l'alta tensione dal secondario bobina ionizza il gap generando l'arco",
        tipoSegnale = "Passiva (nessun segnale elettrico proprio): riceve l'alta tensione dalla bobina",
        valoriPlausibili = "Gap tipico ~0,7-1,1 mm (verificare valore del motore); alcune con resistore ~5 kΩ integrato. Tensione di scocco ~8-20 kV secondo compressione/gap/miscela. Verificare spec",
        guastiTipici = "Elettrodi consumati/gap aperto (scintilla debole, misfire in accelerazione), isolatore incrinato (dispersioni), depositi/fouling (nero=ricco, bianco=magro/caldo), grado termico sbagliato",
        comeDiagnosticare = "Ispezione visiva (colore/usura elettrodi = spia della combustione), misura gap con spessimetro, DTC misfire P030x; sostituire a coppie/kit e con grado termico corretto. Lettura candela = diagnosi indiretta di miscela/olio",
        fonteNote = "Errore comune: montare grado termico o gap errati. Il colore della candela racconta la combustione del cilindro. Fonti: NGK, aa1car"
    ),
    Componente(
        id = "mot-modulo-accensione",
        sistema = Sistema.MOTORE,
        marche = listOf("generico"),
        nome = "Modulo di accensione / igniter (esterno)",
        cosaFa = "Pilota la corrente nel primario delle bobine su comando ECU, dove il driver non è integrato nella bobina",
        comeFunziona = "Transistor di potenza (IGBT) che chiude/apre il primario; riceve il segnale di trigger dalla ECU e gestisce il dwell",
        tipoSegnale = "Ingresso trigger digitale ~5V (a volte 12V) dalla ECU; uscita comando primario bobina",
        valoriPlausibili = "Alimentazione 12V, massa buona indispensabile; segnale trigger commuta a fondo scala. Valori esatti model-specific. Verificare spec",
        guastiTipici = "Stadio di potenza in avaria per calore (spegnimenti a caldo, no-start intermittente), massa modulo, connettore. Codici accensione/misfire",
        comeDiagnosticare = "Oscilloscopio sul trigger in ingresso e sul comando primario in uscita; verificare 12V/massa del modulo; prova a caldo (i guasti termici spariscono a freddo). Non condannare le bobine prima del modulo/driver",
        fonteNote = "Guasti termici tipici: spegne a caldo e riparte da freddo. Verificare la massa del modulo. Fonti: aa1car"
    ),
    Componente(
        id = "mot-vvt-ocv",
        sistema = Sistema.MOTORE,
        marche = listOf("generico", "Toyota VVT-i", "BMW VANOS", "VAG"),
        nome = "Elettrovalvola fasatura variabile (VVT / OCV)",
        cosaFa = "Regola l'anticipo/ritardo dell'albero a camme dirigendo l'olio in pressione al variatore di fase",
        comeFunziona = "Valvola a cassetto (spool) comandata in PWM dalla ECU che indirizza l'olio motore al variatore; la posizione è verificata via CMP/CKP",
        tipoSegnale = "Comando PWM in corrente dalla ECU",
        valoriPlausibili = "Resistenza bobina indicativa ~6-12 Ω (verificare modello); duty variabile con il target di fase. Verificare spec",
        guastiTipici = "Cassetto bloccato da morchia/olio sporco (fase che non varia), filtro OCV intasato, bobina in corto/aperta, olio di grado/livello errato. DTC P0010-P0014 / P0020-P0024",
        comeDiagnosticare = "Scan tool: fase camma richiesta vs effettiva + duty OCV; resistenza bobina; active test della valvola; verificare pressione/qualità olio (causa n°1). Pulire/controllare il filtrino OCV",
        fonteNote = "Errore comune: sostituire la valvola quando il problema è olio sporco/filtro OCV o livello olio. Fonti: Toyota TIS, aa1car"
    ),
    Componente(
        id = "mot-turbocompressore",
        sistema = Sistema.MOTORE,
        marche = listOf("generico", "Garrett", "BorgWarner"),
        nome = "Turbocompressore (gruppo)",
        cosaFa = "Comprime l'aria di aspirazione sfruttando l'energia dei gas di scarico per aumentare la potenza",
        comeFunziona = "Turbina lato scarico solidale alla girante lato aspirazione su un albero comune lubrificato/raffreddato; controllo boost via wastegate o geometria variabile (VNT)",
        tipoSegnale = "Meccanico; gli attuatori (wastegate/VNT) sono elettro-pneumatici o elettrici con feedback",
        valoriPlausibili = "Gioco assiale/radiale albero minimo (verificare limiti OEM); boost target model-specific (vedi sensore boost). Verificare spec",
        guastiTipici = "Gioco eccessivo/contatto giranti (fischio, fumo azzurro=olio), trafilamenti olio per ritorno intasato, cuscinetti rovinati da olio scarso/degradato, palette VNT incrostate",
        comeDiagnosticare = "Ispezione gioco albero e stato giranti; controllo tubo ritorno olio e sfiati; scan tool boost setpoint vs misurato; NON dimenticare la causa a monte (olio/ritorno) o si distrugge anche il turbo nuovo",
        fonteNote = "Un turbo che 'brucia olio' spesso ha a monte ritorno olio intasato o sfiati saturi: risolvere la causa. Fonti: Garrett, BorgWarner"
    ),
    Componente(
        id = "mot-wastegate-elettrico",
        sistema = Sistema.MOTORE,
        marche = listOf("generico", "benzina turbo moderni"),
        nome = "Attuatore wastegate elettronico",
        cosaFa = "Apre/chiude la valvola wastegate per regolare il boost con precisione (sostituisce l'attuatore pneumatico)",
        comeFunziona = "Motore DC con riduttore e sensore di posizione integrato; la ECU comanda la posizione in anello chiuso",
        tipoSegnale = "Comando motore (PWM/H-bridge) + feedback posizione analogico/digitale",
        valoriPlausibili = "Alimentazione 12V; feedback posizione varia con la corsa; valori esatti model-specific. Verificare spec",
        guastiTipici = "Riduttore/ingranaggi usurati, feedback posizione fuori taratura, attuatore inceppato dal calore, connettore. DTC boost/attuatore",
        comeDiagnosticare = "Scan tool: posizione richiesta vs effettiva e active test (deve muoversi in tutta la corsa); verificare alimentazione/comando con oscilloscopio; dopo sostituzione spesso serve calibrazione/adattamento",
        fonteNote = "Dopo la sostituzione molti richiedono un adattamento/calibrazione della corsa. Fonti: OEM tech doc"
    ),
    Componente(
        id = "mot-valvola-blowoff",
        sistema = Sistema.MOTORE,
        marche = listOf("generico", "benzina turbo"),
        nome = "Valvola di ricircolo / diverter (blow-off)",
        cosaFa = "Scarica la sovrapressione al rilascio del gas per evitare il pompaggio (surge) del turbo",
        comeFunziona = "Valvola a pistone/membrana azionata dalla depressione o elettrica (solenoide) comandata dalla ECU",
        tipoSegnale = "Elettrica = solenoide on/off o PWM; pneumatica = a depressione",
        valoriPlausibili = "Resistenza bobina (tipo elettrico) indicativa ~20-40 Ω (verificare modello). Verificare spec",
        guastiTipici = "Membrana lacerata (perdita di boost, calo prestazioni), valvola che non tiene, solenoide guasto, connettore. Possibili codici pressione/boost",
        comeDiagnosticare = "Prova tenuta della valvola (deve chiudere sotto boost); verificare comando solenoide con oscilloscopio; controllo membrana; correlare con perdita di pressione turbo. Escludere perdite nei manicotti prima di condannarla",
        fonteNote = "Membrana rotta = perdita di boost graduale; verificare comunque i manicotti di sovralimentazione. Fonti: aa1car"
    ),
    Componente(
        id = "mot-sensore-temp-aria-cac",
        sistema = Sistema.MOTORE,
        marche = listOf("generico"),
        nome = "Sensore temperatura aria post-intercooler (IAT2/CAC)",
        cosaFa = "Misura la temperatura dell'aria dopo l'intercooler (a valle del turbo) per la correzione densità sui motori sovralimentati",
        comeFunziona = "Termistore NTC, spesso combinato al sensore pressione boost (TMAP di mandata)",
        tipoSegnale = "Resistivo/analogico (tensione ratiometrica)",
        valoriPlausibili = "Curva NTC; a chiave inserita deve concordare con IAT/ambiente a motore freddo; sale sotto boost. Verificare tabella",
        guastiTipici = "Deriva/apertura, contaminazione olio (sfiati), incoerenza con IAT1. DTC famiglia IAT2 (P0096-P0099)",
        comeDiagnosticare = "Confronto live data IAT1 vs IAT2 a freddo (devono coincidere); resistenza a T nota vs tabella; ispezione condotto per olio",
        fonteNote = "A motore freddo IAT1 e IAT2 devono coincidere: divergenza = uno dei due deriva. Fonti: autoditex"
    ),
    Componente(
        id = "mot-valvola-egr",
        sistema = Sistema.MOTORE,
        marche = listOf("generico"),
        nome = "Valvola EGR (elettrica) + sensore posizione",
        cosaFa = "Ricircola parte dei gas di scarico nell'aspirazione per abbassare NOx e temperature",
        comeFunziona = "Valvola a motore DC o stepper con sensore posizione (potenziometro/Hall); su alcune ancora pneumatica con elettrovalvola. Diversa dal caso specifico Renault dCi (vedi casi)",
        tipoSegnale = "Comando motore (DC/PWM) + feedback posizione analogico; stepper su alcune",
        valoriPlausibili = "Feedback posizione ~0,5-4,5V dalla chiusa all'aperta; posizione base autoadattativa su molte centraline. Verificare spec",
        guastiTipici = "Otturatore incrostato di fuliggine (bloccato aperto=minimo instabile/fumo, bloccato chiuso=NOx/EGR flow), potenziometro usurato, motore guasto. DTC P0400-P0409, P042x",
        comeDiagnosticare = "Scan tool: comando vs feedback posizione + active test (deve aprire/chiudere liscio); pulizia/ispezione otturatore; dopo sostituzione spesso serve apprendimento. Distinguere valvola sporca da flusso ostruito a valle",
        fonteNote = "Per lo scenario Renault dCi specifico vedi il caso 'egr-dci-bloccata'. Errore comune: colpevolizzare il debimetro. Fonti: aa1car"
    ),
    Componente(
        id = "mot-sensore-temp-egr",
        sistema = Sistema.MOTORE,
        marche = listOf("generico", "diesel EU"),
        nome = "Sensore temperatura gas EGR / scarico (alta temperatura)",
        cosaFa = "Misura la temperatura dei gas (EGR o pre/post-catalizzatore/DPF) per protezione e strategie di rigenerazione",
        comeFunziona = "Termocoppia o NTC per alte temperature; segnale interpretato dalla ECU",
        tipoSegnale = "Resistivo/analogico ad alta temperatura (NTC alte T) o millivolt (termocoppia)",
        valoriPlausibili = "Legge da ambiente fino a diverse centinaia di °C; a motore freddo deve concordare con le altre temperature. Valori esatti model-specific. Verificare tabella",
        guastiTipici = "Deriva/apertura, giunzione affaticata dal calore, connettore vicino a fonti di calore. DTC famiglia temperature scarico/EGR (P040x, P242x, P046x)",
        comeDiagnosticare = "Live data confronto tra le sonde temperatura a motore freddo (devono coincidere); misura resistenza/mV a T nota; ispezione connettore/cablaggio termicamente sollecitato",
        fonteNote = "A freddo tutte le sonde temperatura devono leggere uguale: una che sballa è derivata. Fonti: autoditex"
    ),
    Componente(
        id = "mot-corpo-farfallato",
        sistema = Sistema.MOTORE,
        marche = listOf("generico"),
        nome = "Corpo farfallato elettronico (attuatore)",
        cosaFa = "Regola la portata d'aria muovendo la farfalla via motore elettrico (drive-by-wire), su comando ECU in base al pedale (APP)",
        comeFunziona = "Motore DC che posiziona la farfalla contro una molla di ritorno; doppio TPS di feedback (vedi componente TPS) in ridondanza",
        tipoSegnale = "Comando motore (H-bridge/PWM) dalla ECU + feedback dai due TPS",
        valoriPlausibili = "Alimentazione 12V al motore; feedback TPS ~0,5-4,5V; a riposo la molla porta a una posizione di limp definita. Verificare spec",
        guastiTipici = "Depositi di sporco (minimo irregolare), motore/spazzole usurati, molla di ritorno, TPS fuori correlazione. DTC P2100-P2119",
        comeDiagnosticare = "Scan tool: farfalla richiesta vs effettiva e le due tracce TPS; pulizia corpo farfallato poi 'throttle relearn'; MAI muovere la farfalla a mano con quadro acceso. Active test dell'attuatore",
        fonteNote = "Dopo pulizia/sostituzione serve l'apprendimento farfalla; non forzarla a mano. Fonti: tiepie-automotive"
    ),
    Componente(
        id = "mot-collettore-variabile",
        sistema = Sistema.MOTORE,
        marche = listOf("generico", "benzina geometria variabile"),
        nome = "Attuatore collettore aspirazione variabile (IMRC)",
        cosaFa = "Cambia la geometria/lunghezza dei condotti d'aspirazione per ottimizzare coppia ai bassi e potenza agli alti",
        comeFunziona = "Farfalle nel collettore mosse da attuatore a depressione (con elettrovalvola) o motore elettrico con feedback",
        tipoSegnale = "Elettrovalvola on/off (pneumatico) o motore + feedback posizione (elettrico)",
        valoriPlausibili = "Valori model-specific; feedback posizione ~0,5-4,5V dove presente. Verificare spec",
        guastiTipici = "Farfalle grippate/rotte (le plastiche cedono), attuatore/membrana, elettrovalvola, feedback. DTC P2004-P2017 famiglia (runner control)",
        comeDiagnosticare = "Scan tool active test dell'attuatore + feedback; ispezione meccanica delle farfalle e dei leveraggi; verifica tenuta vuoto o comando elettrico secondo tipo",
        fonteNote = "Le farfalle in plastica del collettore si rompono: ispezione meccanica oltre all'elettrico. Fonti: aa1car"
    )
)
