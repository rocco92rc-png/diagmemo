package com.roccoapps.diagmemo.db

// Lotto "TRASMISSIONE / cambio automatico (AT, DCT)".
// Valori numerici INDICATIVI: verificare sempre la scheda OEM del modello.
val componentiSeedTrasmissione = listOf(
    Componente(
        id = "tra-sensore-giri-turbina",
        sistema = Sistema.TRASMISSIONE,
        marche = listOf("generico"),
        nome = "Sensore giri turbina / ingresso trasmissione",
        cosaFa = "Misura la velocità dell'albero di ingresso (turbina) per gestire cambiate e slittamento del convertitore",
        comeFunziona = "Hall o induttivo su ruota fonica dell'albero d'ingresso; la TCM confronta ingresso/uscita per calcolare i rapporti e lo slip",
        tipoSegnale = "Hall = onda quadra; induttivo = sinusoide AC",
        valoriPlausibili = "Frequenza proporzionale ai giri turbina; a confronto con giri motore/uscita per calcolare slip e rapporto. Valori model-specific. Verificare spec",
        guastiTipici = "Sensore/ruota fonica, olio ATF contaminato da limatura sul pickup, connettore. DTC P0715/P0716/P0717, cambiate dure/errate",
        comeDiagnosticare = "Scan tool live data giri turbina vs uscita/motore (incoerenza = sensore o slip reale); oscilloscopio sul segnale; verificare stato/livello ATF. Distinguere sensore da slittamento meccanico interno",
        fonteNote = "Il rapporto calcolato ingresso/uscita è la chiave: un DTC 'ratio' può essere sensore o frizioni che slittano. Fonti: aa1car"
    ),
    Componente(
        id = "tra-sensore-giri-uscita",
        sistema = Sistema.TRASMISSIONE,
        marche = listOf("generico"),
        nome = "Sensore giri uscita trasmissione (VSS)",
        cosaFa = "Misura la velocità dell'albero di uscita: base per il calcolo rapporto, velocità veicolo e logica cambiate",
        comeFunziona = "Hall o induttivo su ruota fonica dell'albero d'uscita",
        tipoSegnale = "Hall = onda quadra; induttivo = sinusoide AC",
        valoriPlausibili = "Frequenza proporzionale alla velocità di uscita; incrociata con la turbina per il rapporto. Valori model-specific. Verificare spec",
        guastiTipici = "Sensore/ruota fonica, cablaggio, connettore; tachimetro errato, cambiate incoerenti, limp. DTC P0720/P0721/P0722",
        comeDiagnosticare = "Scan tool live data velocità uscita vs velocità ruote (ABS); oscilloscopio; verificare ruota fonica e cablaggio. Un'uscita a zero in movimento = sensore/ruota fonica",
        fonteNote = "Confrontare con la velocità ruote (ABS): se divergono, sospettare il sensore uscita. Fonti: aa1car"
    ),
    Componente(
        id = "tra-solenoidi-cambio",
        sistema = Sistema.TRASMISSIONE,
        marche = listOf("generico"),
        nome = "Elettrovalvole cambiata (shift solenoids)",
        cosaFa = "Dirigono l'olio in pressione per innestare le marce nel corpo valvole del cambio automatico",
        comeFunziona = "Solenoidi on/off o proporzionali (PWM) comandati dalla TCM nel valve body",
        tipoSegnale = "On/off o PWM in corrente dalla TCM",
        valoriPlausibili = "Resistenza bobina indicativa ~10-30 Ω (verificare modello); duty variabile sui proporzionali. Verificare spec",
        guastiTipici = "Solenoide bloccato da ATF sporco/limatura, bobina, usura corpo valvole. DTC P0750-P0770 (shift), cambiate dure/mancanti",
        comeDiagnosticare = "Scan tool active test dei solenoidi + resistenza bobine; verificare stato/qualità ATF (causa n°1); oscilloscopio sul comando. Manutenzione ATF spesso risolutiva/preventiva",
        fonteNote = "ATF vecchio/limatura blocca i solenoidi: la manutenzione dell'olio cambio è fondamentale. Fonti: aa1car"
    ),
    Componente(
        id = "tra-solenoide-epc",
        sistema = Sistema.TRASMISSIONE,
        marche = listOf("generico"),
        nome = "Elettrovalvola pressione linea (EPC / line pressure)",
        cosaFa = "Regola la pressione idraulica principale del cambio in funzione di coppia e condizioni, dosando la fermezza delle cambiate",
        comeFunziona = "Solenoide proporzionale (PWM) comandato dalla TCM che varia la pressione di linea",
        tipoSegnale = "PWM in corrente dalla TCM",
        valoriPlausibili = "Resistenza bobina indicativa model-specific; la corrente comanda la pressione (spesso relazione inversa). Verificare spec",
        guastiTipici = "Solenoide EPC bloccato/deriva (cambiate durissime o slittanti), ATF sporco, cablaggio. DTC P0745/P0748/P2707 famiglia pressione",
        comeDiagnosticare = "Scan tool: pressione linea richiesta vs corrente EPC + active test; resistenza bobina; verificare ATF; correlare la 'fermezza' cambiate con il comando EPC",
        fonteNote = "Cambiate improvvisamente durissime o slittanti = spesso EPC/pressione linea, non le frizioni. Fonti: aa1car"
    ),
    Componente(
        id = "tra-sensore-temp-atf",
        sistema = Sistema.TRASMISSIONE,
        marche = listOf("generico"),
        nome = "Sensore temperatura olio cambio (ATF)",
        cosaFa = "Misura la temperatura dell'ATF per adattare pressioni/cambiate e proteggere il cambio (limp da sovratemperatura)",
        comeFunziona = "Termistore NTC nel corpo valvole/coppa, spesso integrato nel cablaggio interno",
        tipoSegnale = "Resistivo/analogico (tensione ratiometrica)",
        valoriPlausibili = "Curva NTC; a freddo concorde con l'ambiente/ECT; sale in uso. Valori model-specific. Verificare tabella",
        guastiTipici = "Deriva/apertura (adattamenti cambiata errati), connettore interno, ATF degradato. DTC P0711-P0714",
        comeDiagnosticare = "Scan tool live data temperatura ATF (a freddo coerente con ECT); resistenza a T nota vs tabella; molte procedure di riempimento ATF si basano proprio sulla temperatura letta",
        fonteNote = "Il riempimento ATF 'a temperatura' dipende da questo sensore: se deriva, il livello finisce errato. Fonti: OEM"
    ),
    Componente(
        id = "tra-sensore-pressione-trasmissione",
        sistema = Sistema.TRASMISSIONE,
        marche = listOf("generico"),
        nome = "Sensore pressione idraulica trasmissione",
        cosaFa = "Misura la pressione nel circuito idraulico del cambio per l'anello chiuso su pressione di linea/frizioni",
        comeFunziona = "Trasduttore piezoresistivo nel corpo valvole; segnale analogico alla TCM",
        tipoSegnale = "Analogico ratiometrico",
        valoriPlausibili = "Offset a riposo + salita con la pressione; valori model-specific. Verificare spec",
        guastiTipici = "Deriva, guasto interno, connettore; regolazione pressione incoerente. DTC pressione trasmissione",
        comeDiagnosticare = "Scan tool: pressione richiesta vs misurata e correlazione con EPC; verificare offset a riposo; spesso integrato nel valve body",
        fonteNote = "Correlare sempre pressione misurata e comando EPC per distinguere sensore da regolazione. Fonti: OEM"
    ),
    Componente(
        id = "tra-selettore-prnd",
        sistema = Sistema.TRASMISSIONE,
        marche = listOf("generico"),
        nome = "Sensore posizione selettore marce (range / PRND / TR)",
        cosaFa = "Comunica la posizione della leva (P-R-N-D) per abilitare avviamento (solo P/N), retro e logica cambio",
        comeFunziona = "Interruttore multiplo/contatti (transmission range switch) o sensore su leva/shift-by-wire; codifica a più canali",
        tipoSegnale = "Combinazione di contatti digitali (o codifica) verso TCM/BCM",
        valoriPlausibili = "Pattern di contatti univoco per ogni posizione; posizioni intermedie non valide danno DTC. Verificare tabella",
        guastiTipici = "Contatti usurati/starati (no-crank in P, retro assente, marcia errata, tachimetro/retromarcia ballerini), regolazione persa. DTC P0705/P0706 famiglia range",
        comeDiagnosticare = "Scan tool live data posizione selezionata muovendo la leva (deve seguire P-R-N-D senza salti/posizioni impossibili); regolazione/allineamento dell'interruttore; su shift-by-wire seguire diagnosi OEM",
        fonteNote = "No-crank in P ma crank in N = classico range switch starato/usurato. Fonti: aa1car"
    ),
    Componente(
        id = "tra-tcc-lockup",
        sistema = Sistema.TRASMISSIONE,
        marche = listOf("generico"),
        nome = "Solenoide convertitore / lock-up (TCC)",
        cosaFa = "Comanda la frizione di blocco del convertitore di coppia per eliminare lo slittamento e ridurre i consumi in marcia",
        comeFunziona = "Solenoide (spesso PWM) che applica gradualmente la frizione lock-up del convertitore su comando TCM",
        tipoSegnale = "PWM/on-off in corrente dalla TCM",
        valoriPlausibili = "Resistenza bobina model-specific; applicazione modulata in PWM. Verificare spec",
        guastiTipici = "Solenoide guasto/bloccato, ATF sporco, usura frizione TCC (vibrazioni/shudder o spegnimenti in decelerazione). DTC P0740-P0744, P2769",
        comeDiagnosticare = "Scan tool: comando TCC e slip convertitore (deve azzerarsi al lock-up) + active test; resistenza bobina; verificare ATF. Uno 'shudder' costante indica frizione/ATF, spegnimento in arresto = TCC che non rilascia",
        fonteNote = "Spegnimento all'arresto = TCC che resta applicata; shudder in lock-up = frizione/ATF. Fonti: aa1car"
    )
)
