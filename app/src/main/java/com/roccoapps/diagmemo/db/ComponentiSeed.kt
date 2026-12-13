package com.roccoapps.diagmemo.db

// Seed "Componente" da Ricerca avanzata (body computer, airbag/SRS, quadro strumenti,
// climatizzatore, motore). Non duplica i componenti già presenti nel prototipo iniziale
// (CAN bus, CKP, alzacristalli, FAP/DPF, EGR dCi — quelli restano nei Caso seed di
// MainActivity/CLAUDE.md).
//
// NOTA SICUREZZA SRS: prima di intervenire su airbag/pretensionatori, staccare il
// negativo batteria e attendere lo scarico del condensatore di riserva (segui il tempo
// indicato dal manuale OEM del veicolo; in assenza, default prudenziale 10 minuti).
// MAI misurare uno squib direttamente con il multimetro.

val componentiSeed = listOf(
    Componente(
        id = "bcm-sensore-pioggia-luce",
        sistema = Sistema.BODY_COMPUTER,
        marche = listOf("generico", "BMW", "Nissan/Infiniti", "VAG"),
        nome = "Sensore pioggia/luce",
        cosaFa = "Rileva la pioggia sul parabrezza per i tergicristalli automatici e la luce ambiente per l'accensione automatica dei fari",
        comeFunziona = "LED infrarosso contro il parabrezza a ~45°; a vetro asciutto la riflessione totale interna riporta tutta la luce al fotodiodo, le gocce la disperdono riducendo il segnale. Sezione luce con due fotodiodi (ambiente frontale e dall'alto)",
        tipoSegnale = "Modulo intelligente su bus LIN (comune) o CAN (es. BMW K-CAN) — dato via messaggio bus, non tensione analogica leggibile a multimetro",
        valoriPlausibili = "Alimentazione modulo ~12V, regolata internamente a 3,3V; il dato utile è un telegramma bus, valori/messaggi variano per modello — verificare su manuale specifico",
        guastiTipici = "Gel/pad ottico distaccato dopo sostituzione parabrezza, sporco/aloni sul vetro, mancata inizializzazione dopo sostituzione, sensore usato non codificato, guasto LIN",
        comeDiagnosticare = "Scan tool per nodo LIN/CAN e live data; verificare alimentazione/massa al connettore; su BMW eseguire inizializzazione a vetro pulito e asciutto; controllare integrità pad ottico",
        fonteNote = "Errore comune: sostituire il sensore senza codifica/inizializzazione, o incolparlo quando il problema è il pad ottico o il parabrezza. Fonti: Melexis, BMW tech doc"
    ),
    Componente(
        id = "bcm-chiusura-centralizzata",
        sistema = Sistema.BODY_COMPUTER,
        marche = listOf("generico", "Audi", "BMW", "Honda"),
        nome = "Attuatore chiusura centralizzata + microswitch",
        cosaFa = "Blocca/sblocca elettricamente la porta su comando BCM; i microswitch segnalano lo stato porta",
        comeFunziona = "Motore DC che muove il chiavistello, inversione di polarità per bloccare/sbloccare; microinterruttori riportano lo stato al BCM",
        tipoSegnale = "Alimentazione motore comandata dal BCM (polarità invertita); microswitch = digitale on/off",
        valoriPlausibili = "Tensione ai capi del motore durante l'azionamento ~12V (batteria); assenza tensione = problema a monte. Logica e valori esatti variano per modello",
        guastiTipici = "Motore usurato (ronzio senza movimento), microswitch guasto (falso 'porta aperta', plafoniera sempre accesa, allarme spurio), fili rotti nel passaggio flessibile porta/baule, guscio plastico incrinato",
        comeDiagnosticare = "Una sola porta guasta → sospetto attuatore/microswitch locale; tutte → BCM/fusibile/software. Misurare tensione al connettore azionando il comando; scan tool per DTC; reset fusibile BCM per glitch software",
        fonteNote = "Errore comune: sostituire l'intero attuatore quando è guasto solo il microswitch. Fonti: Go-Parts (Audi/BMW)"
    ),
    Componente(
        id = "bcm-immobilizer",
        sistema = Sistema.BODY_COMPUTER,
        marche = listOf("generico"),
        nome = "Immobilizer (antenna ring + transponder)",
        cosaFa = "Verifica il codice del transponder nella chiave prima di consentire l'avviamento",
        comeFunziona = "Anello antenna attorno al blocchetto genera campo LF che alimenta induttivamente il chip passivo della chiave; la chiave risponde con un codice confrontato dal modulo",
        tipoSegnale = "RFID LF tra chiave e antenna, poi comunicazione digitale sul bus verso ECM/BCM",
        valoriPlausibili = "Valori elettrici dell'anello variano per modello — verificare su manuale; l'esito è digitale (codice valido/non valido)",
        guastiTipici = "Chip transponder danneggiato, anello antenna con avvolgimento interrotto, cablaggio pizzicato/corroso verso il modulo, batteria fob scarica (keyless), fusibile sicurezza",
        comeDiagnosticare = "Spia sicurezza lampeggiante in avviamento = autorizzazione negata; motore gira ma non parte, niente iniezione/scintilla. Provare seconda chiave nota buona; scan tool 'key not detected'; tester dedicato per anello antenna",
        fonteNote = "Se il motore gira senza spia sicurezza, spostarsi su diagnosi carburante/scintilla/compressione. Fonti: Ricks Free Auto Repair Advice"
    ),
    Componente(
        id = "bcm-specchietti-elettrici",
        sistema = Sistema.BODY_COMPUTER,
        marche = listOf("generico"),
        nome = "Motorino/specchietti elettrici",
        cosaFa = "Regola l'orientamento dello specchietto (assi orizzontale/verticale), sbrinamento e ripiegamento su alcuni modelli",
        comeFunziona = "Motori DC comandati in polarità invertita; motore aggiuntivo per ripiegamento; resistenza per sbrinamento; alcuni con potenziometro per memoria",
        tipoSegnale = "Comando in tensione DC dal modulo porta/BCM; alcune funzioni su LIN",
        valoriPlausibili = "~12V ai motori durante l'azionamento; resistenza sbrinatore varia per modello — verificare su schema",
        guastiTipici = "Motore inceppato, ingranaggi rotti, cablaggio nel soffietto porta rotto, sbrinatore interrotto, guasto modulo",
        comeDiagnosticare = "Misurare tensione al motore azionando il joystick; verificare continuità cablaggio nel passaggio porta; scan tool per funzioni bus",
        fonteNote = "Molte funzioni specchietto passano dal modulo porta — verificare schema elettrico specifico"
    ),
    Componente(
        id = "srs-squib-airbag",
        sistema = Sistema.AIRBAG,
        marche = listOf("generico", "Mitsubishi", "Mercedes"),
        nome = "Squib/inneschi airbag (igniter)",
        cosaFa = "Innesco pirotecnico che accende il generatore di gas gonfiando l'airbag su comando della centralina SRS",
        comeFunziona = "Filamento/ponte a bassa resistenza riceve la corrente di sparo e innesca la carica pirotecnica entro ~2ms",
        tipoSegnale = "Circuito di sparo pilotato dalla centralina SRS (loop a due fili), resistenza del loop monitorata internamente",
        valoriPlausibili = "Resistenza squib tipicamente ~1-4 Ω (nominale ~2-2,5 Ω; Mercedes cerca ~2,4 Ω con resistore sostitutivo). Corrente di sparo bassa (~1,2-2,1 A). Verificare sempre su manuale OEM",
        guastiTipici = "Circuito aperto, resistenza troppo alta/bassa, corto verso massa/positivo, connettore corroso. Codici: Mitsubishi B1401/B1411/B1481, Mercedes famiglia 9xxx",
        comeDiagnosticare = "SICUREZZA: staccare negativo batteria, attendere lo scarico del condensatore (tempo da manuale OEM, default prudenziale 10 min se assente) prima di toccare l'SRS. MAI misurare lo squib direttamente col multimetro. Leggere DTC; usare procedura OEM con resistore dummy sostitutivo al connettore; la centralina misura il loop internamente",
        fonteNote = "B1401/B1650 hanno significati DIVERSI tra marche — verificare sempre la tabella OEM specifica. Fonti: mitsubishitechinfo.com, NHTSA PE10017"
    ),
    Componente(
        id = "srs-clockspring",
        sistema = Sistema.AIRBAG,
        marche = listOf("generico"),
        nome = "Clockspring / spirale (rotary coupler)",
        cosaFa = "Mantiene la connessione elettrica tra centralina/piantone e airbag volante, clacson, comandi al volante durante la rotazione dello sterzo",
        comeFunziona = "Cavo a nastro piatto avvolto a spirale che si avvolge/svolge con lo sterzo",
        tipoSegnale = "Continuità del circuito squib volante + segnali clacson/comandi",
        valoriPlausibili = "Resistenza del collegamento molto bassa richiesta per corrente sufficiente allo squib; valori specifici sul manuale — non inventare",
        guastiTipici = "Rottura per fatica del nastro → circuito aperto → spia SRS + airbag guida disabilitato; danno se il piantone viene scollegato e il volante gira liberamente stirando la molla",
        comeDiagnosticare = "SICUREZZA: stesse precauzioni scarica batteria/condensatore. È il sospetto n°1 per DTC 'squib guida aperto'. Verificare continuità ai connettori con resistore sostitutivo OEM ruotando il volante lock-to-lock per intercettare intermittenze. Dopo sostituzione spesso serve ricalibrazione angolo sterzo (SAS)",
        fonteNote = "Richiami rilevanti (es. NHTSA 23V-480 Toyota). Fonti: patent USPTO 8024084, Free ASE Study Guides"
    ),
    Componente(
        id = "srs-sensori-urto-satellite",
        sistema = Sistema.AIRBAG,
        marche = listOf("generico", "Toyota"),
        nome = "Sensori d'urto satellite (front/side crash sensors)",
        cosaFa = "Rilevano l'urto e ne misurano l'intensità, inviando il segnale alla centralina SRS per la decisione di deployment",
        comeFunziona = "Frontali/interni = accelerometri MEMS per la decelerazione brusca; laterali = spesso sensori di pressione (PPS/SAB) per l'aumento rapido di pressione nella cavità porta. La centralina incrocia col sensore 'safing' interno prima di sparare",
        tipoSegnale = "Bus PSI5 (due fili twisted pair, dati modulati in corrente, codifica Manchester 125 kbps, opzionale 189 kbps, standard v2.3) oppure DSI; networking veicolo su CAN/LIN",
        valoriPlausibili = "PSI5 = due fili in corrente; valori e codici model-specific — verificare tabella OEM, non inventare",
        guastiTipici = "Open/short sul loop del sensore, comunicazione persa; codici satellite altamente specifici per modello (es. famiglia Toyota B16xx; U0140 lost communication)",
        comeDiagnosticare = "SICUREZZA: stesse precauzioni scarica batteria/condensatore. Scan tool per DTC specifici; ispezione connettori (corrosione/sfregamento); verifica cablaggio del loop; evitare misura diretta, seguire procedura OEM",
        fonteNote = "Codici DTC molto model-specific — estrarre sempre la tabella OEM. Fonti: Infineon (SAB), PSI5.org/ST/DigiKey, Embien"
    ),
    Componente(
        id = "srs-pretensionatore-cintura",
        sistema = Sistema.AIRBAG,
        marche = listOf("generico", "Mitsubishi", "Ford", "Toyota", "Mercedes"),
        nome = "Pretensionatore cintura (seatbelt pretensioner squib)",
        cosaFa = "Dispositivo pirotecnico che pretende la cintura nell'urto eliminando il gioco",
        comeFunziona = "Squib pirotecnico che aziona il retrattore/tensionatore, stesso principio dello squib airbag",
        tipoSegnale = "Loop squib pilotato dalla centralina SRS",
        valoriPlausibili = "Resistenza molto bassa, comunemente ~0,5-3 Ω (nominale spesso ~2,1 Ω; Toyota SST 2,1 Ω; Mitsubishi 'meno di 2 Ω'). Verificare su manuale",
        guastiTipici = "Open circuit (o pretensionatore già scoccato = resistenza infinita), corto tra terminali, corrosione/sfregamento al connettore 2-pin sotto il sedile. Codici: Mitsubishi B1603/B1604/B1C3A/B1C3B, Ford B1885, Toyota B0130/63, Mercedes 9182/9183",
        comeDiagnosticare = "SICUREZZA: stesse precauzioni scarica batteria/condensatore, MAI misurare direttamente. Usare resistore sostitutivo. Gran parte dei guasti sono corrosione/sfregamento al connettore lungo la guida sedile",
        fonteNote = "Fonti OEM: tsienna.net (Toyota), mitsubishitechinfo.com, autocodes (Ford B1885)"
    ),
    Componente(
        id = "srs-sensore-occupazione-sedile",
        sistema = Sistema.AIRBAG,
        marche = listOf("VAG (PODS)", "BMW (ACSM)", "Mercedes"),
        nome = "Sensore occupazione sedile passeggero (PODS/seat mat)",
        cosaFa = "Determina se il sedile passeggero è occupato per abilitare/disabilitare l'airbag passeggero e gestire il warning cintura",
        comeFunziona = "Tappetino sensibile alla pressione (film resistivo) nel cuscino; la resistenza cambia col peso applicato, letta dal modulo airbag/PODS/ACSM",
        tipoSegnale = "Segnale resistivo verso il modulo, spesso via filo diretto (BMW ACSM); alcuni con modulo PODS dedicato",
        valoriPlausibili = "BMW considera 'non occupato' fino a ~12 kg; resistenza varia col peso, valori specifici sul manuale. Tappetino con resistenza alta genera DTC (es. VAG B12251B)",
        guastiTipici = "Tappetino con resistenza alta o aperto, cablaggio sotto il sedile logorato/staccato (movimenti sedile), guasto modulo. Richiami frequenti — verificare VIN su NHTSA",
        comeDiagnosticare = "SICUREZZA: precauzioni SRS standard. Scan tool per DTC e stato occupato/non occupato; controllo resistenza al connettore (batteria staccata da almeno 15-20s); continuità sedile-centralina. Dopo sostituzione serve calibrazione con tool specifico",
        fonteNote = "MAI bypassare/emulare il tappetino: disabilitarlo fa scattare SEMPRE l'airbag passeggero nell'urto a prescindere dall'occupazione. MAI seggiolini bimbo su sedile anteriore con airbag attivo. Fonti: Go-Parts (VAG), newtis (BMW ACSM)"
    ),
    Componente(
        id = "clu-motorini-passo-passo",
        sistema = Sistema.QUADRO_STRUMENTI,
        marche = listOf("generico", "GM full-size 2003-2006", "BMW", "Audi", "VW", "Honda", "Ford"),
        nome = "Motorini passo-passo lancette (stepper motor)",
        cosaFa = "Muovono le lancette di tachimetro, contagiri, temperatura, livello carburante",
        comeFunziona = "Piccoli motori stepper saldati al circuito stampato del cluster che posizionano l'ago in base ai dati ricevuti (spesso via CAN)",
        tipoSegnale = "Comando digitale interno al cluster; dati in ingresso via CAN da ECM/TCM/BCM",
        valoriPlausibili = "Dipende dal tipo di motore; esempio GM full-size 2003-2006 (Switec/Juken X27.168): ~5V, <20mA. Niente tensioni 'da manuale' utili al banco senza simulazione CAN",
        guastiTipici = "Usura ingranaggi interni → lancetta bloccata o oscillante; su GMT800 tipicamente cede prima il tachimetro, poi carburante e contagiri",
        comeDiagnosticare = "Confrontare il dato scan tool col valore mostrato dalla lancetta (es. scanner 55mph ma tachimetro a 0 → guasto stepper/cluster, non sensore). Più lancette anomale = stepper cluster; una sola (specie carburante) = diagnosticare prima il sensore",
        fonteNote = "Errore comune: settimane su cablaggio quando è lo stepper/circuito del cluster. Fonti: FullSizeChevy, Autotronics, engineerfix"
    ),
    Componente(
        id = "clu-bus-dati",
        sistema = Sistema.QUADRO_STRUMENTI,
        marche = listOf("generico"),
        nome = "Comunicazione bus dati cluster (CAN)",
        cosaFa = "Il cluster riceve via bus i dati da ECM, TCM, BCM per gauge, spie e display",
        comeFunziona = "Il cluster è un nodo CAN; firmware embedded interpreta i messaggi. Molti cluster digitali non funzionano stand-alone",
        tipoSegnale = "CAN (talvolta LIN per funzioni accessorie)",
        valoriPlausibili = "Parametri elettrici CAN standard (terminazione ~60Ω, tensioni 2-4V — vedi componente rete CAN); i messaggi variano per veicolo",
        guastiTipici = "U0155 'lost communication with instrument panel cluster' (può essere cablaggio/gateway/cluster, non necessariamente il cluster), corruzione firmware, errori CAN, display con trattini o spento",
        comeDiagnosticare = "U0155 non conferma da solo il cluster guasto; verificare cablaggio CAN, gateway, alimentazione/massa cluster; banco che simula CAN per test completo gauge/LED/segmenti",
        fonteNote = "Codici cluster ripetuti/multipli suggeriscono cluster difettoso, singoli possono essere alimentazione/cablaggio. Fonti: autotronics, xemodex, modulerepairlab"
    ),
    Componente(
        id = "clu-retroilluminazione",
        sistema = Sistema.QUADRO_STRUMENTI,
        marche = listOf("generico"),
        nome = "Retroilluminazione e spie",
        cosaFa = "Illuminazione strumenti e spie di avviso (LED o lampadine)",
        comeFunziona = "LED/lampadine pilotati dal circuito cluster; spie comandate da messaggi bus o ingressi diretti",
        tipoSegnale = "PWM per dimmerazione retroilluminazione; spie on/off",
        valoriPlausibili = "Variano per modello",
        guastiTipici = "LED/lampadine bruciati (display sembra morto), saldature fredde, dimmer guasto",
        comeDiagnosticare = "Sostituire lampadine prima di sospettare l'intero sistema; ispezione saldature; verificare tensione dimmer",
        fonteNote = "Fonti: upfix, modulerepairlab"
    ),
    Componente(
        id = "clu-sonda-livello-carburante",
        sistema = Sistema.QUADRO_STRUMENTI,
        marche = listOf("generico"),
        nome = "Sonda livello carburante (fuel level sender)",
        cosaFa = "Misura il livello nel serbatoio per il gauge carburante",
        comeFunziona = "Galleggiante collegato a una pista resistiva (potenziometro); la resistenza varia col livello",
        tipoSegnale = "Resistivo (variazione ohm) verso cluster/BCM",
        valoriPlausibili = "Range resistenza pieno/vuoto varia per modello — verificare su manuale",
        guastiTipici = "Pista resistiva usurata/interrotta, galleggiante impregnato/bloccato → gauge fermo su pieno o vuoto",
        comeDiagnosticare = "Se solo il gauge carburante sbaglia → quasi sempre la sonda nel serbatoio, non il cluster; confrontare live data con lancetta; misurare resistenza sonda",
        fonteNote = "Fonti: candsautorepairllc, engineerfix"
    ),
    Componente(
        id = "clima-sensore-pressione-refrigerante",
        sistema = Sistema.CLIMATIZZATORE,
        marche = listOf("generico"),
        nome = "Sensore pressione refrigerante",
        cosaFa = "Monitora la pressione dell'impianto A/C (alta/bassa) per gestire innesto compressore, elettroventole e protezioni",
        comeFunziona = "Trasduttore di pressione che converte la pressione refrigerante in tensione analogica variabile, letto da PCM/BCM/modulo ECC",
        tipoSegnale = "Analogico ratiometrico su 3 fili (riferimento 5V, massa, segnale)",
        valoriPlausibili = "Tipicamente ~0,1V a bassa pressione (~0 psi) fino a ~4,9V ad alta (~430 psi); range operativo normale ~0,3-4,3V, su alcuni sistemi 1,0-1,8V. Verificare sempre tabella pressione/tensione del modello",
        guastiTipici = "Diaframma danneggiato, contaminazione, corrosione connettore (resistenza che abbassa il segnale), carica insufficiente che non genera la tensione minima. Codici P0530-P0533",
        comeDiagnosticare = "Scan tool live data pressione + confronto con manometri a stazione; verificare 5V di riferimento e massa; se il valore resta alto scollegando il sensore → segnale in corto. Diagnosi spesso possibile senza aprire il circuito refrigerante",
        fonteNote = "Attenzione al refrigerante pressurizzato. Fonti: Nissens, freeasestudyguides, fs1inc"
    ),
    Componente(
        id = "clima-compressore-cilindrata-variabile",
        sistema = Sistema.CLIMATIZZATORE,
        marche = listOf("generico", "GM V7"),
        nome = "Compressore A/C a cilindrata variabile + valvola di controllo",
        cosaFa = "Comprime il refrigerante; i compressori a cilindrata variabile adattano la portata cambiando corsa invece di ciclare la frizione",
        comeFunziona = "Valvola di controllo nella testa posteriore rileva la pressione lato bassa e varia la corsa del meccanismo; gira in continuo senza ciclare",
        tipoSegnale = "Valvola di controllo spesso pilotata in PWM su compressori a cilindrata variabile elettronica; frizione a innesto elettromagnetico sui compressori fissi",
        valoriPlausibili = "Dipende dal modello; esempio V7: alta pressione 120-180 psi a compressore innestato, bassa 30-40 psi (dato di esempio, non universale) — verificare su manuale",
        guastiTipici = "Valvola di controllo bloccata (evaporatore che ghiaccia), frizione che non innesta, cuscinetto/frizione usurati",
        comeDiagnosticare = "Verificare prima la carica; poi la valvola di controllo; su cilindrata variabile la diagnosi differisce dai compressori fissi (non ciclano). Manometri + scan tool",
        fonteNote = "Errore comune: trattare un compressore a cilindrata variabile come uno a frizione ciclante. Fonti: freeasestudyguides"
    ),
    Componente(
        id = "clima-attuatore-blend-door",
        sistema = Sistema.CLIMATIZZATORE,
        marche = listOf("generico"),
        nome = "Attuatore serranda miscelazione (blend door actuator)",
        cosaFa = "Posiziona la serranda di miscelazione aria calda/fredda (e distribuzione/ricircolo) per la temperatura impostata",
        comeFunziona = "Piccolo motore DC con feedback di posizione (potenziometro) o motore stepper; su climi automatici comandato dal modulo clima",
        tipoSegnale = "Comando DC/PWM + feedback posizione analogico; alcuni su LIN",
        valoriPlausibili = "Variano per modello — verificare su schema",
        guastiTipici = "Ingranaggi plastici rotti (click ricorrente), potenziometro feedback usurato, serranda inceppata, calibrazione persa",
        comeDiagnosticare = "Scan tool per comando attuatore e feedback; ascoltare click; verificare tensione comando; molti sistemi hanno routine di ricalibrazione",
        fonteNote = "Verificare procedura di calibrazione specifica per modello"
    ),
    Componente(
        id = "clima-modulo-ventola-abitacolo",
        sistema = Sistema.CLIMATIZZATORE,
        marche = listOf("generico"),
        nome = "Resistenza/modulo ventola abitacolo (blower)",
        cosaFa = "Regola la velocità del ventilatore abitacolo",
        comeFunziona = "Resistenza a più prese (velocità fisse) o modulo di potenza a controllo continuo (PWM) sui climi automatici",
        tipoSegnale = "Resistivo (a stadi) o PWM (modulo di potenza)",
        valoriPlausibili = "Variano per modello",
        guastiTipici = "Resistenza bruciata (perdita di alcune velocità, spesso resta solo la massima), connettore fuso per sovracorrente, modulo di potenza guasto",
        comeDiagnosticare = "Se mancano solo alcune velocità → tipico resistenza; verificare continuità resistenza e stato connettore (surriscaldo); su modulo PWM usare scan tool/oscilloscopio",
        fonteNote = "Il connettore fuso è sintomo classico"
    ),
    Componente(
        id = "clima-sonde-ntc",
        sistema = Sistema.CLIMATIZZATORE,
        marche = listOf("generico", "Bosch"),
        nome = "Sonde temperatura abitacolo/evaporatore (NTC)",
        cosaFa = "Misurano temperatura abitacolo, aria immessa ed evaporatore per il controllo automatico e la protezione anti-ghiaccio",
        comeFunziona = "Termistori NTC (resistenza scende al salire della temperatura); alcune con aspiratore per la sonda abitacolo",
        tipoSegnale = "Resistivo/analogico (tensione ratiometrica derivata dalla NTC)",
        valoriPlausibili = "Seguono la curva NTC (es. valori tipo Bosch ~2,0-2,5 kΩ a 25°C su molte sonde), valori esatti variano per modello — verificare tabella",
        guastiTipici = "Deriva della NTC, apertura circuito, sonda evaporatore che sballa (ventola sempre alta o clima che non raffredda)",
        comeDiagnosticare = "Misurare resistenza a temperatura nota e confrontare con tabella; live data scan tool; ispezione aspiratore sonda abitacolo",
        fonteNote = "Curva NTC condivisa multimarca (Bosch); verificare valori specifici del modello"
    ),
    Componente(
        id = "mot-map",
        sistema = Sistema.MOTORE,
        marche = listOf("generico", "Bosch"),
        nome = "Sensore MAP (pressione assoluta collettore)",
        cosaFa = "Misura la pressione assoluta nel collettore d'aspirazione (carico motore) per dosare carburante e anticipo; su turbo misura la sovralimentazione",
        comeFunziona = "Elemento piezoresistivo/capacitivo che converte la pressione in tensione; relazione lineare tra pressione e tensione",
        tipoSegnale = "Analogico ratiometrico (spesso 0,5-4,5V) su alimentazione 5V; alcuni MAP digitali in frequenza",
        valoriPlausibili = "A chiave inserita motore spento legge la pressione barometrica (~101 kPa a livello del mare); al minimo tipicamente ~1,0-2,0V (~20-35 kPa) su molti benzina aspirati, dipende da altitudine e motore. Verificare tabella specifica (es. Bosch TMAP 0261230217: ~4,0V a vuoto)",
        guastiTipici = "Deriva ('biased'), tubo depressione staccato/otturato, contaminazione, cablaggio",
        comeDiagnosticare = "Scan tool live data (kPa/V) a vari regimi; a motore spento deve leggere ~barometrica; snap del gas → salita rapida verso ~4,5V e ritorno; se resta alto = sensore biased. Confrontare con altitudine",
        fonteNote = "Errore comune: ignorare l'effetto altitudine sul valore al minimo. Fonti: underhoodservice, Bosch datasheet TMAP"
    ),
    Componente(
        id = "mot-maf-debimetro",
        sistema = Sistema.MOTORE,
        marche = listOf("generico", "Bosch", "GM", "Ford"),
        nome = "Debimetro / MAF (portata aria)",
        cosaFa = "Misura la massa d'aria aspirata per il calcolo del carburante",
        comeFunziona = "Filo/film caldo mantenuto a temperatura costante sopra l'aria in ingresso; la corrente per mantenerlo caldo è proporzionale alla massa d'aria, insensibile alla densità",
        tipoSegnale = "Analogico in tensione (hot wire) oppure onda quadra in frequenza (hot film digitale)",
        valoriPlausibili = "Hot wire ~0,5-1,0V al minimo salendo con i giri (esempio Honda ~1,0-1,3V); Bosch a snap del gas sale brevemente ~4V; digitale ~30Hz al minimo, ~150Hz a pieno gas, differenza min/max ~4,5V. Verificare spec del modello",
        guastiTipici = "Filo/film contaminato (letture basse/false lean), crepe nel condotto d'aspirazione (falso magro), filtro sporco",
        comeDiagnosticare = "Scan tool g/s a vari regimi; multimetro V o Hz back-probando segnale e massa; oscilloscopio per la forma d'onda; verificare che il segnale salga con i giri. Attenzione: letture MAF errate a bassa tensione batteria",
        fonteNote = "Pulire il MAF può risolvere, ma verificare sempre spec e tipo (analogico vs digitale). Fonti: Delphi, carparts, autoditex"
    ),
    Componente(
        id = "mot-lambda-narrowband",
        sistema = Sistema.MOTORE,
        marche = listOf("generico", "Bosch"),
        nome = "Sonda lambda a banda stretta (narrowband, zirconia)",
        cosaFa = "Rileva l'ossigeno nei gas di scarico per la regolazione stechiometrica ad anello chiuso",
        comeFunziona = "Cella allo zirconio che genera una tensione in funzione della differenza di ossigeno tra scarico e aria; commuta attorno a lambda 1. Necessita ~350°C (riscaldatore integrato)",
        tipoSegnale = "Tensione commutante ~0,1V (magro) - 0,9V (ricco), media ~0,45V; 1-4 fili",
        valoriPlausibili = "Oscillazione 0,1-0,9V, 1-3 volte/secondo in anello chiuso; transizione magro-ricco <100-150ms; resistenza riscaldatore da verificare per modello",
        guastiTipici = "Sonda lenta/pigra (transizioni graduali), contaminazione, riscaldatore aperto. Codici P0030/P0135/P0141/P0161 (riscaldatore), P0133 (risposta lenta)",
        comeDiagnosticare = "Oscilloscopio per commutazione e tempi di risposta; forzare rich/lean con accelerazione; verificare resistenza riscaldatore e alimentazione. La sonda downstream commuta poco (giudica il catalizzatore)",
        fonteNote = "Rapida commutazione post-cat indica efficienza catalizzatore, non guasto sonda. Fonti: Bosch Global, lambdapower, wrenchlane"
    ),
    Componente(
        id = "mot-lambda-wideband",
        sistema = Sistema.MOTORE,
        marche = listOf("generico", "Bosch LSU 4.9"),
        nome = "Sonda lambda a banda larga (wideband/UEGO/LSU)",
        cosaFa = "Misura con precisione il rapporto aria/carburante su un ampio range",
        comeFunziona = "Cella di pompaggio che mantiene la cella di Nernst a ~450mV regolando una corrente di pompaggio (mA) proporzionale al lambda; richiede controller/ECU dedicato",
        tipoSegnale = "Corrente di pompaggio (tipicamente -2...+2 mA) interpretata dalla centralina; uscita spesso convertita 0-5V; 5 fili con resistore di trimming nel connettore (LSU 4.9)",
        valoriPlausibili = "LSU 4.9: segnale monotòno da lambda 0,65 fino all'aria (lambda infinito). Corrente di pompaggio non misurabile praticamente col multimetro; leggere lambda/AFR via scan tool. Verificare spec",
        guastiTipici = "Invecchiamento, riscaldatore, contaminazione; guasti quasi sempre con DTC",
        comeDiagnosticare = "Scan tool per AFR/lambda e risposta ai cambi di miscela; verificare riscaldatore e alimentazione; procedure diverse dalla narrowband",
        fonteNote = "Non testare come una narrowband, la corrente va letta dal controller. Fonti: Bosch Motorsport LSU 4.9 datasheet"
    ),
    Componente(
        id = "mot-iniettore-benzina",
        sistema = Sistema.MOTORE,
        marche = listOf("generico"),
        nome = "Iniettore benzina (port/PFI)",
        cosaFa = "Inietta carburante nel condotto/porta d'aspirazione dosato dalla centralina",
        comeFunziona = "Solenoide che apre l'ago; la centralina controlla il tempo di apertura (ms)",
        tipoSegnale = "Comando in tensione (batteria) con massa pilotata dalla centralina; forma d'onda con picco e 'hump' di chiusura",
        valoriPlausibili = "Iniettori PFI ad alta impedenza (saturi) ~12-16 Ω; a bassa impedenza (peak-and-hold) ~1-5 Ω. Confrontare tutti i cilindri: uno fuori del 10-20% è sospetto. Verificare spec",
        guastiTipici = "Bobina in corto (resistenza bassa) o aperta (infinita), otturazione/depositi, portata errata",
        comeDiagnosticare = "Multimetro Ω (confronto tra cilindri); noid light per verificare il comando PCM; oscilloscopio con pinza amperometrica (current ramp) per la forma d'onda; test di portata/tenuta",
        fonteNote = "La resistenza non rivela intasamenti/portata, serve scope/banco. Fonti: autodtcs, redlineinjectors"
    ),
    Componente(
        id = "mot-iniettore-common-rail",
        sistema = Sistema.MOTORE,
        marche = listOf("generico", "Bosch"),
        nome = "Iniettore diesel common rail (elettromagnetico)",
        cosaFa = "Inietta gasolio ad altissima pressione con più iniezioni per ciclo (pilota, principale, ecc.)",
        comeFunziona = "Solenoide (o piezo) che apre l'ago; corrente di apertura elevata poi corrente di mantenimento inferiore. Tolleranze meccaniche micrometriche",
        tipoSegnale = "Comando bifase (picco alta tensione/corrente poi hold); tempi in ms",
        valoriPlausibili = "Iniettore CR elettromagnetico tipicamente ~0,4-0,8 Ω (esempio, variabile); caduta lato massa 'known good' ~1,8-2V (dipende dal setup). Piezo variano molto. Verificare spec e codifica IMA/serial",
        guastiTipici = "Cristallo/solenoide in corto o aperto, deriva della resistenza, perdita di ritorno; codici correlati alla codifica iniettore",
        comeDiagnosticare = "Multimetro Ω; oscilloscopio con pinza per la forma di corrente (fondamentale su CR e piezo); test di ritorno; verificare la codifica iniettore col diagnostico",
        fonteNote = "Molti CR richiedono codifica dopo sostituzione; la sola resistenza è insufficiente. Fonti: autoditex, diag.net"
    ),
    Componente(
        id = "mot-bobina-cop",
        sistema = Sistema.MOTORE,
        marche = listOf("generico", "Chrysler/FCA", "Ford", "Honda", "VW/Audi"),
        nome = "Bobina di accensione (coil-on-plug, COP)",
        cosaFa = "Eleva i ~12V del primario a decine di migliaia di volt per la scintilla",
        comeFunziona = "Trasformatore step-up; la centralina completa il primario (campo magnetico) e poi lo interrompe, inducendo l'alta tensione nel secondario",
        tipoSegnale = "Primario comandato dalla centralina (2 fili: +12V e massa pilotata; 3 fili con driver interno + trigger; 4 fili VW/Audi). Trigger tipico 5V (alcuni 12V)",
        valoriPlausibili = "Resistenza primario ~0,3-3 Ω (Chrysler ~0,4-0,6 Ω), secondario ~5.000-20.000 Ω; secondario può arrivare a 40.000-70.000V. Su molte COP i valori non sono forniti dal costruttore. Verificare spec",
        guastiTipici = "Avvolgimenti degradati (scintilla debole), corrosione connettore (frequente su Ford COP con umidità), secondario aperto → può danneggiare il driver PCM",
        comeDiagnosticare = "DTC misfire (P030x) e codici controllo bobina (P035x); ohmmetro primario/secondario dove disponibile; oscilloscopio (current ramp/pattern secondario) è il metodo migliore; FCA monitora il burn time. Applicare grasso dielettrico",
        fonteNote = "I codici 'insufficient ionization' FCA non puntano facilmente alla COP corretta. Sostituire candele con COP ad alto chilometraggio. Fonti: aa1car, vehicleservicepros"
    ),
    Componente(
        id = "mot-sensore-detonazione",
        sistema = Sistema.MOTORE,
        marche = listOf("generico"),
        nome = "Sensore di detonazione (knock sensor)",
        cosaFa = "Rileva la detonazione (battito in testa) per permettere alla centralina di ritardare l'anticipo e proteggere il motore",
        comeFunziona = "Accelerometro piezoelettrico sul blocco motore; le vibrazioni generano una tensione AC proporzionale all'intensità",
        tipoSegnale = "Tensione AC generata (nessuna alimentazione esterna per i piezo); frequenza dell'evento tipicamente ~5-15 kHz, dipendente dal diametro cilindro (F ≈ 0,9 × c/B). Esistono sensori risonanti (tarati su una frequenza singola ~7kHz) e a risposta piatta/broadband",
        valoriPlausibili = "Resistenza cablaggio dovrebbe essere ~0,1 Ω (deviazioni ampie = guasto cablaggio); su tipi con resistore integrato la resistenza è diversa. Forma d'onda da osservare a oscilloscopio. Verificare spec",
        guastiTipici = "Cristallo incrinato (serraggio errato), circuito aperto/alta resistenza per corrosione, rumore da falso knock. Codici P0325 famiglia",
        comeDiagnosticare = "Oscilloscopio col motore al minimo + battito leggero sul blocco vicino al sensore per verificare la risposta; controllo coppia di serraggio (fondamentale); DMM per resistenza cablaggio",
        fonteNote = "La coppia di serraggio corretta è critica; il sensore usa i giri motore (CKP) per identificare il cilindro. Fonti: Delphi, PicoScope, tomorrowstechnician"
    ),
    Componente(
        id = "mot-ect",
        sistema = Sistema.MOTORE,
        marche = listOf("generico", "curva NTC condivisa Bosch"),
        nome = "Sensore temperatura liquido raffreddamento (ECT, NTC)",
        cosaFa = "Misura la temperatura del refrigerante per l'arricchimento a freddo, ventole, gauge",
        comeFunziona = "Termistore NTC (resistenza scende al salire della temperatura); la centralina invia una tensione di riferimento e legge la caduta",
        tipoSegnale = "Resistivo/analogico (tensione ratiometrica), tipicamente 2 fili",
        valoriPlausibili = "Curva NTC — esempio orientativo: ~2,4-2,6 kΩ a 20°C, ~1,1-1,3 kΩ a 40°C, ~500Ω a 60°C, ~300Ω a 80°C, ~100Ω a 100°C (indicativi, variano per sensore/marca). Verificare tabella specifica",
        guastiTipici = "Quasi sempre apertura o deriva verso l'alto (NTC difficilmente va in corto) → la centralina crede sia freddo e arricchisce; avviamento a caldo difficile",
        comeDiagnosticare = "Misurare resistenza a temperatura nota (termometro IR sul termostato) e confrontare con tabella; live data scan tool; controllare connettore/cablaggio",
        fonteNote = "Stessa curva NTC vale su Volvo/Audi/Mercedes/VW/BMW; verificare i valori del modello. Fonti: focusensing, memsfcr, VEMS wiki"
    ),
    Componente(
        id = "mot-cmp",
        sistema = Sistema.MOTORE,
        marche = listOf("generico"),
        nome = "Sensore di posizione albero a camme (CMP)",
        cosaFa = "Segnala la posizione dell'albero a camme per sincronizzazione iniezione sequenziale, identificazione cilindro e fasatura variabile",
        comeFunziona = "Hall (con ruota fonica a denti/tacche) o induttivo/riluttanza variabile; l'albero a camme gira una volta per ciclo motore → posizione assoluta",
        tipoSegnale = "Hall = onda quadra digitale (commuta 0-5V); induttivo = onda sinusoidale AC",
        valoriPlausibili = "Hall commuta tipicamente 0-5V (a volte tirato a massa); induttivo RMS in AC ≥0,4V in cranking, ≥0,75V al minimo (indicativo). Verificare spec",
        guastiTipici = "Sensore impregnato d'olio, traferro errato, segnale disturbato da secondario accensione, perdita sincronizzazione CMP/CKP. Codici P0340/P0341",
        comeDiagnosticare = "Oscilloscopio a doppia traccia per verificare integrità segnale e sincronizzazione CMP/CKP (metodo preferito); DMM in frequenza in cranking; ispezione olio/traferro",
        fonteNote = "Non confondere sine (induttivo) e onda quadra (Hall); il CMP determina l'iniezione sequenziale. Fonti: PicoScope, aa1car, autoditex"
    ),
    Componente(
        id = "mot-tps",
        sistema = Sistema.MOTORE,
        marche = listOf("generico", "Bosch"),
        nome = "Sensore di posizione farfalla (TPS) / corpo farfallato elettronico",
        cosaFa = "Comunica alla centralina l'angolo effettivo della valvola a farfalla (feedback dell'ETC), distinto dal pedale (APP)",
        comeFunziona = "Potenziometro doppio (contatto strisciante) o Hall (senza contatto); doppia ridondanza con segnali 'mirror'",
        tipoSegnale = "Analogico 0-5V (potenziometro) o Hall; due tracce, spesso una proporzionale e una inversa",
        valoriPlausibili = "Alimentazione 5V; segnale da ~0,5-0,9V (chiusa) a ~4,5V (aperta); su ETC la somma delle due tracce deve restare ~costante. Fuori correlazione → limp mode. Verificare spec",
        guastiTipici = "Piste usurate con 'dead spot' (potenziometro), fuori correlazione tra le due tracce, cablaggio/massa",
        comeDiagnosticare = "Oscilloscopio aprendo lentamente la farfalla (salita liscia, senza salti); scan tool per % farfalla e le due tracce; MAI forzare a mano la farfalla su ETC. Dopo pulizia/sostituzione serve 'throttle relearn'",
        fonteNote = "Ridondanza a due canali di sicurezza; non forzare la farfalla. Fonti: tiepie-automotive, digi-electronics"
    ),
    Componente(
        id = "mot-pressione-olio",
        sistema = Sistema.MOTORE,
        marche = listOf("generico"),
        nome = "Sensore pressione olio motore",
        cosaFa = "Misura la pressione dell'olio per spia/gauge e strategie centralina",
        comeFunziona = "Trasduttore a 3 fili (5V rif, massa, segnale) con elemento piezoresistivo/diaframma nelle versioni moderne; sender resistivo nelle vecchie",
        tipoSegnale = "Analogico ratiometrico (3 fili) o resistivo (vecchi sender); alcuni digitali/PWM",
        valoriPlausibili = "Circuito 5V; segnale key-on tipicamente ~0,5-1,0V, sale con i giri (esempio Dodge: soglia guasto sotto 0,29V o sopra 4,78V). Range varia per modello — verificare",
        guastiTipici = "Sensore bloccato/derivato, connettore corroso (alta resistenza abbassa il segnale), acqua nel connettore. Codici P0520-P0524",
        comeDiagnosticare = "DVOM per riferimento 5V, massa (caduta <~100mV) e segnale; wiggle test cablaggio; confrontare con manometro meccanico se si sospetta bassa pressione reale prima di condannare il sensore",
        fonteNote = "Verificare prima livello/viscosità olio: un olio sbagliato può mimare i sintomi. Fonti: carparts, ersaelectronics"
    ),
    Componente(
        id = "mot-boost-vnt",
        sistema = Sistema.MOTORE,
        marche = listOf("Renault dCi", "PSA HDI", "VW TDI"),
        nome = "Sensore pressione turbo (boost) + attuatore VNT",
        cosaFa = "Il sensore misura la pressione di sovralimentazione; l'attuatore VNT (geometria variabile) regola le palette per controllare il boost",
        comeFunziona = "Sensore = trasduttore di pressione; VNT = attuatore a depressione (o elettrico) che muove le palette; su molti diesel EU controllato da elettrovalvola N75/solenoide via depressione",
        tipoSegnale = "Sensore analogico (spesso ratiometrico); solenoide N75 comandato in PWM; attuatori elettrici con feedback posizione",
        valoriPlausibili = "Dipendono dal modello; su alcuni sistemi il boost target è ~2,0 bar assoluti prima che la centralina regoli. Verificare spec, nessun valore universale",
        guastiTipici = "Palette VNT bloccate da fuliggine (stuck), attuatore/membrana che perde, solenoide N75 con perdita d'aria, sensore boost derivato/aperto, asta attuatore mal regolata. Codici P0234/P0235/P0238, DF153 (Renault)",
        comeDiagnosticare = "Scan tool confronto boost setpoint vs misurato e posizione turbo; applicare depressione all'attuatore per verificare movimento libero; test integrità circuito solenoide (vacuum gauge + oscilloscopio/WPS500X); 'active test' del solenoide. La lunghezza dell'asta VNT non va regolata a occhio",
        fonteNote = "Difficile diagnosi senza sensore di posizione turbo su alcuni sistemi; confrontare sempre setpoint/misurato. Fonti: HDI Tuning, pmmonline, KermaTDI"
    )
) +
    componentiSeedMotoreAlimentazione +
    componentiSeedMotoreAccensione +
    componentiSeedAbs +
    componentiSeedComfort +
    componentiSeedEmissioni +
    componentiSeedRaffreddamento +
    componentiSeedRicarica +
    componentiSeedSterzo +
    componentiSeedTrasmissione +
    componentiSeedTelaio +
    componentiSeedAirbag2 +
    componentiSeedIlluminazione +
    componentiSeedAdas +
    componentiSeedIbridoEv +
    componentiSeedComfort2 +
    componentiSeedRete
