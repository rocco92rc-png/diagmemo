package com.roccoapps.diagmemo.db

// Lotto "EMISSIONI / post-trattamento" (SCR-AdBlue, DPF/FAP, NOx).
// Valori numerici INDICATIVI: verificare sempre la scheda OEM del modello.
val componentiSeedEmissioni = listOf(
    Componente(
        id = "em-sensore-nox",
        sistema = Sistema.EMISSIONI,
        marche = listOf("generico", "Continental", "Bosch"),
        nome = "Sensore NOx (a monte/valle SCR)",
        cosaFa = "Misura la concentrazione di ossidi di azoto per gestire l'iniezione AdBlue e verificare l'efficienza SCR",
        comeFunziona = "Cella allo zirconio con proprio modulo elettronico (spesso su CAN dedicato); necessita di riscaldamento e non legge finché non è a temperatura (protezione anti-shock termico a scarico umido)",
        tipoSegnale = "Modulo intelligente su bus (CAN); non è una tensione leggibile a multimetro",
        valoriPlausibili = "Valore NOx in ppm via scan tool; misura anche l'ossigeno. A freddo non fornisce dato finché non riscalda. Valori model-specific. Verificare spec",
        guastiTipici = "Elemento avvelenato/invecchiato, riscaldatore aperto, comunicazione persa, condensa. Molto costosi e frequenti come guasto. DTC P20xx/P22xx famiglia NOx/SCR",
        comeDiagnosticare = "Scan tool: leggere NOx monte/valle e stato riscaldatore; verificare alimentazione e comunicazione CAN del modulo; confrontare i due sensori. Non condannare la SCR senza validare prima i sensori NOx",
        fonteNote = "Sensori NOx costosi e soggetti a guasto: sono spesso la vera causa dietro codici 'efficienza SCR'. Fonti: Continental, Bosch"
    ),
    Componente(
        id = "em-pressione-diff-dpf",
        sistema = Sistema.EMISSIONI,
        marche = listOf("generico"),
        nome = "Sensore pressione differenziale DPF/FAP",
        cosaFa = "Misura la differenza di pressione tra ingresso e uscita del filtro antiparticolato per stimarne l'intasamento e gestire le rigenerazioni",
        comeFunziona = "Trasduttore con due prese di pressione (tubetti pre e post filtro); segnale analogico verso la ECU",
        tipoSegnale = "Analogico ratiometrico (spesso 3 fili)",
        valoriPlausibili = "Filtro pulito: delta molto basso (indicativo sotto ~200 mbar al minimo); sale con l'intasamento e in accelerazione. Verificare scheda motore specifica",
        guastiTipici = "Tubetti pneumatici ostruiti/staccati/fessurati (falsa lettura!), sensore derivato, fuliggine nelle prese. DTC P2452-P2455/P2458/P244x",
        comeDiagnosticare = "PRIMA di sospettare il sensore verificare integrità e pulizia dei tubetti; scan tool delta pressione al minimo e in accelerata; a filtro noto pulito il delta deve essere basso. Distinguere sensore/tubi guasti da filtro fisicamente saturo",
        fonteNote = "Un codice DPF non è sempre sensore: spesso sono i tubetti pneumatici ostruiti/danneggiati. Vedi anche il caso 'fap-dpf-pressione'. Fonti: aa1car"
    ),
    Componente(
        id = "em-dosatore-adblue",
        sistema = Sistema.EMISSIONI,
        marche = listOf("generico", "Bosch Denoxtronic"),
        nome = "Iniettore/dosatore AdBlue (DEF)",
        cosaFa = "Spruzza l'AdBlue (urea) nello scarico a monte del catalizzatore SCR per abbattere gli NOx",
        comeFunziona = "Iniettore solenoide raffreddato, comandato dal modulo dosaggio in funzione del NOx e della temperatura SCR",
        tipoSegnale = "Comando solenoide (PWM/corrente) dal modulo AdBlue",
        valoriPlausibili = "Resistenza bobina indicativa model-specific; portata verificata con test di dosaggio. Verificare spec",
        guastiTipici = "Cristallizzazione urea sull'ugello (otturazione), bobina, tenuta, riscaldamento. DTC dosaggio/pressione SCR",
        comeDiagnosticare = "Scan tool: test di dosaggio/pressione linea AdBlue e verifica portata; ispezione ugello per cristallizzazione; resistenza bobina; seguire procedura OEM (l'AdBlue cristallizza ed è corrosivo)",
        fonteNote = "La cristallizzazione dell'urea è il guasto tipico dell'ugello. Fonti: Bosch Denoxtronic"
    ),
    Componente(
        id = "em-serbatoio-adblue",
        sistema = Sistema.EMISSIONI,
        marche = listOf("generico"),
        nome = "Sonda serbatoio AdBlue (livello/qualità/temp + riscaldatore)",
        cosaFa = "Misura livello, temperatura e a volte qualità dell'AdBlue; il riscaldatore evita il congelamento (l'urea gela a ~-11°C)",
        comeFunziona = "Sensore livello (galleggiante/ultrasuoni), NTC temperatura, eventuale sensore qualità; riscaldatore a resistenza con valvola/relè",
        tipoSegnale = "Combinazione: livello (analogico/ultrasuoni), NTC, riscaldatore comandato",
        valoriPlausibili = "Livello proporzionale; NTC su curva; il riscaldamento si attiva a bassa temperatura. Valori model-specific. Verificare spec",
        guastiTipici = "Sonda qualità/livello guasta, riscaldatore aperto (no avviamento a freddo estremo), cristallizzazione, connettore. DTC livello/qualità/temperatura AdBlue",
        comeDiagnosticare = "Scan tool live data livello/temperatura/qualità; verificare il riscaldatore (resistenza/assorbimento); attenzione all'urea (corrosiva, cristallizza). Rabbocco con prodotto conforme",
        fonteNote = "AdBlue gela a ~-11°C: il riscaldatore serbatoio è indispensabile ai climi rigidi. Usare solo AdBlue conforme. Fonti: OEM"
    ),
    Componente(
        id = "em-pompa-adblue",
        sistema = Sistema.EMISSIONI,
        marche = listOf("generico", "Bosch Denoxtronic"),
        nome = "Pompa/modulo dosaggio AdBlue",
        cosaFa = "Mette in pressione e dosa l'AdBlue dal serbatoio verso l'iniettore SCR",
        comeFunziona = "Modulo con pompa, sensore di pressione e valvole; costruisce la pressione di linea e a fine ciclo esegue lo spurgo/ritorno per evitare cristallizzazione",
        tipoSegnale = "Comando pompa/valvole dal modulo + sensore pressione interno",
        valoriPlausibili = "Pressione di linea target model-specific; il sistema esegue build-up e spurgo. Verificare spec",
        guastiTipici = "Pompa che non raggiunge pressione, filtro interno intasato, cristallizzazione linee, valvola. DTC pressione dosaggio SCR",
        comeDiagnosticare = "Scan tool: test build-up pressione linea e portata; verificare che a fine ciclo avvenga lo spurgo; controllo filtro/linee; alimentazione modulo. Non far congelare/cristallizzare le linee",
        fonteNote = "Il mancato spurgo di fine ciclo porta a cristallizzazione e guasti a catena. Fonti: Bosch Denoxtronic"
    ),
    Componente(
        id = "em-sensore-temp-scr",
        sistema = Sistema.EMISSIONI,
        marche = listOf("generico"),
        nome = "Sensore temperatura catalizzatore/SCR (gas di scarico)",
        cosaFa = "Misura la temperatura dei gas ai vari stadi del post-trattamento per abilitare dosaggio AdBlue e rigenerazioni",
        comeFunziona = "Sonda per alte temperature (NTC alte T o termocoppia) su più punti (pre/post DPF, pre/post SCR)",
        tipoSegnale = "Resistivo ad alta temperatura o millivolt (termocoppia)",
        valoriPlausibili = "Da ambiente fino a centinaia di °C; a motore freddo tutte le sonde devono concordare. Valori model-specific. Verificare tabella",
        guastiTipici = "Deriva/apertura, giunzione affaticata dal calore, connettore. DTC temperatura scarico P042x/P2080/P246x famiglia",
        comeDiagnosticare = "Live data confronto tra tutte le sonde temperatura a motore freddo (devono coincidere); misura resistenza/mV a T nota; ispezione cablaggio termicamente sollecitato",
        fonteNote = "A freddo tutte le sonde di temperatura scarico leggono uguale: una che sballa è derivata. Fonti: autoditex"
    ),
    Componente(
        id = "em-sensore-particolato",
        sistema = Sistema.EMISSIONI,
        marche = listOf("generico", "Euro 6d"),
        nome = "Sensore particolato (PM sensor, post-DPF)",
        cosaFa = "Verifica a valle del DPF che il filtro trattenga il particolato (diagnosi OBD di rottura/efficienza filtro)",
        comeFunziona = "Elettrodi interdigitati su cui il particolato conduttivo si deposita: la corrente/tempo di accumulo indica la quantità di PM; ciclo di rigenerazione (bruciatura) del sensore stesso",
        tipoSegnale = "Modulo elettronico dedicato (spesso su CAN); con riscaldatore per la rigenerazione",
        valoriPlausibili = "Il dato utile è il tempo/accumulo prima della soglia; valori model-specific via scan tool. Verificare spec",
        guastiTipici = "Elemento contaminato, riscaldatore, comunicazione, condensa. DTC efficienza/PM sensor",
        comeDiagnosticare = "Scan tool: stato sensore e cicli di misura/rigenerazione; verificare alimentazione e comunicazione; correlare con l'effettivo stato del DPF (non condannare il filtro solo per il PM sensor)",
        fonteNote = "Sensore diagnostico OBD introdotto con Euro 6d: conferma l'integrità del DPF a valle. Fonti: OEM"
    )
)
