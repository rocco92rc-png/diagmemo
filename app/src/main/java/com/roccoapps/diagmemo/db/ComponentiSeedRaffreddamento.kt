package com.roccoapps.diagmemo.db

// Lotto "RAFFREDDAMENTO / gestione termica".
// Valori numerici INDICATIVI: verificare sempre la scheda OEM del modello.
val componentiSeedRaffreddamento = listOf(
    Componente(
        id = "raff-termostato-mappato",
        sistema = Sistema.RAFFREDDAMENTO,
        marche = listOf("generico"),
        nome = "Termostato mappato (elettronico, riscaldato)",
        cosaFa = "Regola la temperatura motore aprendo il circuito al radiatore; sul termostato mappato la ECU può forzarne l'apertura anticipata scaldandone l'elemento",
        comeFunziona = "Cera termostatica come base, più una resistenza di riscaldamento comandata dalla ECU per abbassare la temperatura di regime nelle fasi ad alto carico",
        tipoSegnale = "Resistenza di riscaldamento comandata (PWM/on-off) dalla ECU",
        valoriPlausibili = "Apertura base attorno alla temperatura nominale (es. ~85-105°C secondo modello); resistenza riscaldatore model-specific. Verificare spec",
        guastiTipici = "Bloccato aperto (motore che non va in temperatura, spia/DTC), bloccato chiuso (surriscaldo), riscaldatore aperto (gestione mappata KO). DTC P0128/P0116-P0119/P2181",
        comeDiagnosticare = "Live data temperatura vs tempo di riscaldamento (P0128 = troppo lento a scaldare → spesso termostato aperto); verificare il comando del riscaldatore; test apertura in acqua calda se smontato",
        fonteNote = "P0128 (temperatura insufficiente) è quasi sempre termostato bloccato aperto. Fonti: aa1car"
    ),
    Componente(
        id = "raff-elettroventola",
        sistema = Sistema.RAFFREDDAMENTO,
        marche = listOf("generico"),
        nome = "Elettroventola radiatore (+ modulo)",
        cosaFa = "Raffredda il radiatore quando il flusso d'aria naturale non basta (fermo/basse velocità, A/C, alto carico)",
        comeFunziona = "Motore DC comandato tramite relè (una/due velocità con resistenze) o modulo di potenza PWM per velocità continua; la ECU decide in base a temperatura/pressione A/C",
        tipoSegnale = "Relè on/off (a stadi) o comando PWM al modulo ventola",
        valoriPlausibili = "~12V al motore in funzione; assorbimento elevato (indicativo ~15-40 A a piena velocità); PWM sui sistemi a controllo continuo. Verificare spec",
        guastiTipici = "Motore/spazzole usurati (non gira o solo a una velocità), modulo PWM guasto, relè, connettore fuso per corrente, cuscinetto. Surriscaldo da fermo",
        comeDiagnosticare = "Scan tool active test ventola; verificare tensione/comando e assorbimento con pinza; alimentare direttamente il motore per isolarlo dal modulo; controllo connettore per surriscaldo",
        fonteNote = "Surriscaldo solo da fermo/in coda (non in marcia) = tipico ventola/modulo. Fonti: aa1car"
    ),
    Componente(
        id = "raff-pompa-acqua-elettrica",
        sistema = Sistema.RAFFREDDAMENTO,
        marche = listOf("generico"),
        nome = "Pompa acqua elettrica / ausiliaria",
        cosaFa = "Fa circolare il refrigerante in modo indipendente dai giri motore (gestione termica, post-raffreddamento turbo, riscaldamento)",
        comeFunziona = "Pompa elettrica comandata dalla ECU (spesso PWM); su alcuni motori è la pompa principale, su altri ausiliaria per turbo/abitacolo",
        tipoSegnale = "Comando PWM/LIN dalla ECU",
        valoriPlausibili = "Alimentazione 12V; assorbimento e duty variabili; alcune riportano diagnosi via LIN. Verificare spec",
        guastiTipici = "Girante bloccata/aria nel circuito, elettronica pompa, connettore; surriscaldi localizzati o turbo/abitacolo non gestiti. DTC pompa/gestione termica",
        comeDiagnosticare = "Scan tool active test e diagnosi pompa; verificare circolazione (temperatura tubi) e assenza di aria; alimentazione/comando; spurgo corretto del circuito dopo interventi",
        fonteNote = "Aria nel circuito dopo rabbocco = pompe elettriche in stallo: spurgare con procedura corretta. Fonti: OEM"
    ),
    Componente(
        id = "raff-sensore-temp-radiatore",
        sistema = Sistema.RAFFREDDAMENTO,
        marche = listOf("generico"),
        nome = "Sensore temperatura uscita radiatore (secondo ECT)",
        cosaFa = "Misura la temperatura del refrigerante all'uscita radiatore per gestire ventole/termostato mappato e calcolare l'efficienza di scambio",
        comeFunziona = "Termistore NTC, secondo sensore oltre all'ECT motore",
        tipoSegnale = "Resistivo/analogico (tensione ratiometrica)",
        valoriPlausibili = "Curva NTC; a motore freddo concorde con l'ECT; a regime più bassa dell'ECT (radiatore raffredda). Verificare tabella",
        guastiTipici = "Deriva/apertura, incoerenza col primo ECT, connettore. DTC correlazione temperature (P0116/P0125/P2181)",
        comeDiagnosticare = "Live data confronto ECT motore vs uscita radiatore (a freddo uguali; a caldo la seconda più bassa); resistenza a T nota vs tabella; verificare la coerenza del delta",
        fonteNote = "La logica confronta i due ECT: un delta impossibile genera DTC di correlazione. Fonti: autoditex"
    ),
    Componente(
        id = "raff-sensore-livello-refrigerante",
        sistema = Sistema.RAFFREDDAMENTO,
        marche = listOf("generico"),
        nome = "Sensore livello refrigerante",
        cosaFa = "Segnala il livello basso del refrigerante nel vaso di espansione (spia + protezione)",
        comeFunziona = "Galleggiante con reed switch o sensore magnetico nel vaso",
        tipoSegnale = "Digitale on/off (a volte resistivo)",
        valoriPlausibili = "Contatto che commuta sotto il minimo; alimentazione model-specific. Verificare spec",
        guastiTipici = "Galleggiante bloccato, connettore, cablaggio; falsa spia livello. Spia/DTC livello",
        comeDiagnosticare = "Verificare livello reale ed eventuali perdite prima di tutto; test stato interruttore agendo sul galleggiante; continuità cablaggio",
        fonteNote = "Spia livello = prima cercare la perdita reale (guarnizioni/manicotti/radiatore), non solo il sensore. Fonti: OEM"
    ),
    Componente(
        id = "raff-riscaldatore-ptc",
        sistema = Sistema.RAFFREDDAMENTO,
        marche = listOf("generico", "diesel/EV"),
        nome = "Riscaldatore abitacolo PTC (elettrico)",
        cosaFa = "Riscalda rapidamente l'aria in abitacolo quando il motore (diesel efficiente) o l'assenza di motore (EV) non danno calore sufficiente",
        comeFunziona = "Elementi resistivi PTC (autolimitanti in temperatura) alimentati ad alta corrente (12V) o ad alta tensione (EV/ibride), a stadi o PWM",
        tipoSegnale = "Comando a stadi (relè) o PWM/HV dal modulo clima",
        valoriPlausibili = "Assorbimento elevato (indicativo centinaia di W su 12V); sistemi HV su elettriche. Verificare spec e sicurezza HV",
        guastiTipici = "Elemento/stadio bruciato (poco caldo), connettore/relè, fusibile di potenza; su HV precauzioni alta tensione. DTC riscaldatore",
        comeDiagnosticare = "Scan tool stadi/comando; assorbimento con pinza; verificare alimentazione di potenza e fusibili; su sistemi HV seguire procedure di sicurezza OEM",
        fonteNote = "Sui diesel moderni il PTC compensa il poco calore motore; su EV/ibride è spesso ad alta tensione: attenzione. Fonti: OEM"
    ),
    Componente(
        id = "raff-veneziane-calandra",
        sistema = Sistema.RAFFREDDAMENTO,
        marche = listOf("generico", "Euro 6"),
        nome = "Attuatore veneziane calandra attiva (grille shutter)",
        cosaFa = "Apre/chiude le alette dietro la griglia frontale per gestire aerodinamica e temperatura (chiuse a freddo/autostrada, aperte se serve raffreddare)",
        comeFunziona = "Motore/attuatore con feedback comandato dalla ECU in base a temperatura e velocità",
        tipoSegnale = "Comando motore + feedback posizione (analogico/LIN)",
        valoriPlausibili = "Alimentazione 12V; feedback posizione secondo corsa. Valori model-specific. Verificare spec",
        guastiTipici = "Alette grippate (ghiaccio/detriti), attuatore/ingranaggi, feedback, connettore. DTC active grille shutter",
        comeDiagnosticare = "Scan tool active test (deve aprire/chiudere completamente) e feedback; ispezione meccanica alette; verifica comando. Alette bloccate chiuse possono causare surriscaldo in salita",
        fonteNote = "Alette bloccate chiuse = surriscaldo sotto sforzo; bloccate aperte = motore lento a scaldare. Fonti: OEM"
    )
)
