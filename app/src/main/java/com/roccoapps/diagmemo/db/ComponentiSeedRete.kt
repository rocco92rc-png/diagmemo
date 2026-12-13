package com.roccoapps.diagmemo.db

// Lotto "RETE / DIAGNOSI" (gateway, bus, presa OBD).
// Valori numerici INDICATIVI: verificare sempre la scheda OEM del modello.
val componentiSeedRete = listOf(
    Componente(
        id = "rete-gateway",
        sistema = Sistema.RETE,
        marche = listOf("generico"),
        nome = "Gateway centrale (interconnessione bus)",
        cosaFa = "Instrada i messaggi tra le diverse reti (CAN motore, comfort, infotainment) e fa da ponte verso la presa diagnosi",
        comeFunziona = "Modulo centrale che collega più bus con velocità/protocolli diversi; filtra e traduce i messaggi; spesso gestisce anche la sicurezza accessi diagnosi",
        tipoSegnale = "Più bus (CAN/CAN-FD/Ethernet/LIN) interconnessi",
        valoriPlausibili = "Ogni bus con i propri livelli/terminazioni; il gateway è il nodo comune. Valori model-specific. Verificare spec",
        guastiTipici = "Gateway guasto/alimentazione-massa (nessuna comunicazione con lo scanner o con intere sottoreti), software, connettore. DTC U comunicazione multipli, 'no comm' allo scanner",
        comeDiagnosticare = "Se lo scanner non 'vede' più moduli o intere sottoreti → sospettare gateway/alimentazione; verificare alimentazioni/masse del gateway e i bus a valle; DTC U su più moduli puntano al nodo comune",
        fonteNote = "'Nessuna comunicazione' con più centraline insieme = spesso gateway o la sua alimentazione/massa, non i singoli moduli. Fonti: OEM"
    ),
    Componente(
        id = "rete-lin",
        sistema = Sistema.RETE,
        marche = listOf("generico"),
        nome = "Bus LIN (sottorete)",
        cosaFa = "Collega a basso costo componenti 'lenti' (sensori pioggia/luce, attuatori clima, alternatore smart, specchietti) a un modulo master",
        comeFunziona = "Bus a filo singolo master-slave, più lento del CAN; il master (es. BCM) interroga gli slave in sequenza",
        tipoSegnale = "Singolo filo, segnale a livelli ~0-12V (referenziato a batteria)",
        valoriPlausibili = "Un solo filo dati ~0-12V; velocità ridotta (fino ~20 kbit/s). Verificare spec",
        guastiTipici = "Filo LIN in corto a massa/positivo, slave che blocca il bus, alimentazione/massa slave, connettore. DTC 'lost comm' con il singolo slave LIN",
        comeDiagnosticare = "Oscilloscopio sul filo LIN (deve commutare 0-12V con i frame); scollegare gli slave uno a uno per isolare quello che blocca; verificare alimentazione/massa degli slave. DTC LIN indicano lo slave specifico",
        fonteNote = "Un solo slave LIN guasto può zittire l'intera sottorete: isolarlo scollegando uno a uno. Fonti: OEM"
    ),
    Componente(
        id = "rete-obd",
        sistema = Sistema.RETE,
        marche = listOf("generico"),
        nome = "Presa diagnosi OBD-II (DLC)",
        cosaFa = "Punto di accesso standard per scanner/strumenti: alimentazione, massa e linee bus verso il gateway",
        comeFunziona = "Connettore a 16 pin: pin 16 = +12V batteria, pin 4/5 = masse, pin 6/14 = CAN-H/CAN-L (e altri protocolli); collegato al gateway",
        tipoSegnale = "Alimentazione + linee bus verso il gateway",
        valoriPlausibili = "Pin 16 ~12V, pin 4/5 massa (~0V), CAN sui pin 6/14. Verificare spec del veicolo",
        guastiTipici = "Fusibile presa OBD saltato (scanner morto), pin piegati/corrosi, corto su un accessorio collegato alla presa, massa. Scanner che non si accende/non comunica",
        comeDiagnosticare = "Verificare al connettore: +12V sul pin 16 e massa sui pin 4/5 (se manca alimentazione lo scanner è 'morto' → fusibile DLC); continuità CAN 6/14; ispezione pin. Molti 'no comm' sono il fusibile della presa",
        fonteNote = "Scanner che non si accende affatto = spesso il fusibile della presa OBD o massa, non l'auto. Verificare pin 16/4/5. Fonti: aa1car"
    ),
    Componente(
        id = "rete-canfd-ethernet",
        sistema = Sistema.RETE,
        marche = listOf("generico", "recenti"),
        nome = "Bus veloci (CAN-FD / Automotive Ethernet)",
        cosaFa = "Trasportano grandi quantità di dati per ADAS, telecamere, infotainment e aggiornamenti, dove il CAN classico non basta",
        comeFunziona = "CAN-FD (frame più veloci/grandi, retrocompatibile) e Automotive Ethernet (100/1000BASE-T1, un doppino) per stream video/dati",
        tipoSegnale = "Differenziale ad alta velocità su doppino (Ethernet T1) o CAN-FD",
        valoriPlausibili = "Livelli/velocità elevati; richiedono strumenti adeguati (uno scanner CAN classico non li legge). Verificare spec",
        guastiTipici = "Cablaggio/connettore del doppino (impedenza/accoppiamento critici), nodo guasto, switch Ethernet, software. DTC comunicazione ADAS/infotainment",
        comeDiagnosticare = "Servono strumenti idonei (oscilloscopio/analizzatore adeguato); verificare integrità del doppino e connettori; molti guasti sono meccanici sul cablaggio ad alta velocità. Seguire diagnosi OEM",
        fonteNote = "CAN-FD/Ethernet richiedono strumenti idonei: un tester CAN classico non basta. Il cablaggio del doppino è critico. Fonti: OEM"
    ),
    Componente(
        id = "rete-most-infotainment",
        sistema = Sistema.RETE,
        marche = listOf("generico", "premium"),
        nome = "Rete infotainment (MOST / anello ottico)",
        cosaFa = "Collega i componenti audio/video/navigazione ad alta banda (spesso in anello, anche ottico su MOST)",
        comeFunziona = "Bus MOST ad anello (elettrico o a fibra ottica): ogni nodo riceve e ritrasmette; un nodo 'giù' apre l'anello e blocca tutto",
        tipoSegnale = "Anello MOST (elettrico o ottico); un nodo interrompe l'intero anello se non 'sveglia'",
        valoriPlausibili = "Su MOST ottico attenzione a fibra/connettori (raggi di curvatura); un nodo che non dorme tiene sveglia la rete (batteria scarica). Verificare spec",
        guastiTipici = "Un nodo che non entra in sleep (scarica batteria di notte) o guasto (anello aperto → tutto l'infotainment KO), fibra piegata/sporca, connettore. DTC MOST/ring break",
        comeDiagnosticare = "Scan tool per il 'ring break' e il nodo che rompe l'anello; sui sistemi ottici ispezione fibra/connettori; per lo scaricamento notturno individuare il nodo che non dorme (assorbimento a riposo)",
        fonteNote = "Su reti ad anello un solo nodo guasto blocca tutto l'infotainment; un nodo che non dorme scarica la batteria di notte. Fonti: OEM"
    )
)
