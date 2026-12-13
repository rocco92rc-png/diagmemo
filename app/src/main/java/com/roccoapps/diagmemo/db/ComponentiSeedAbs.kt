package com.roccoapps.diagmemo.db

// Lotto "ABS / ESP e freni".
// Valori numerici INDICATIVI: verificare sempre la scheda OEM del modello.
val componentiSeedAbs = listOf(
    Componente(
        id = "abs-sensore-ruota",
        sistema = Sistema.ABS_ESP,
        marche = listOf("generico", "Bosch", "Continental"),
        nome = "Sensore giri ruota (ABS)",
        cosaFa = "Misura la velocità di ogni ruota per ABS, ESP e controllo trazione",
        comeFunziona = "Attivo (Hall/magnetoresistivo alimentato, con ruota fonica magnetica o dentata) che dà un'onda quadra in corrente; oppure passivo induttivo (sinusoide AC)",
        tipoSegnale = "Attivo = segnale in corrente a due livelli (~7 mA / ~14 mA) su 2 fili alimentati; passivo = sinusoide AC che cresce con la velocità",
        valoriPlausibili = "Attivo: alimentazione ~12V, commutazione in corrente; passivo: resistenza bobina ~1-2 kΩ e ampiezza AC crescente con i giri, traferro ~0,5-1,5 mm. Verificare spec",
        guastiTipici = "Traferro/ruota fonica sporca o danneggiata, sensore attivo che perde segnale a bassa velocità, cablaggio nel passaruota (flessioni), corrosione connettore. DTC C0035-C0050 famiglia / U wheel speed",
        comeDiagnosticare = "Scan tool live data 4 ruote in movimento (una a zero/erratica = sensore/ruota fonica di quella ruota); oscilloscopio (attivo: onda quadra pulita; passivo: sinusoide); ispezione traferro e ruota fonica; wiggle test cablaggio",
        fonteNote = "Non testare un sensore attivo come uno passivo (è alimentato e dà corrente, non AC). Controllare sempre la ruota fonica. Fonti: Bosch, PicoScope"
    ),
    Componente(
        id = "abs-sensore-angolo-sterzo",
        sistema = Sistema.ABS_ESP,
        marche = listOf("generico"),
        nome = "Sensore angolo sterzo (SAS)",
        cosaFa = "Comunica all'ESP l'angolo e la velocità di rotazione del volante (intenzione del guidatore)",
        comeFunziona = "Ottico o magnetico nel gruppo piantone/clockspring; spesso su bus CAN, richiede calibrazione dello zero",
        tipoSegnale = "Dato digitale su bus CAN (talvolta segnali analogici verso il modulo)",
        valoriPlausibili = "Angolo a volante dritto = 0° dopo calibrazione; valori model-specific. Verificare spec",
        guastiTipici = "Calibrazione persa (dopo assetto/sterzo/batteria), guasto interno, disallineamento dopo intervento clockspring. DTC C0710/U0126 famiglia, spia ESP",
        comeDiagnosticare = "Scan tool: lettura angolo a volante dritto e in sterzata; eseguire la CALIBRAZIONE dello zero dopo assetto/sostituzioni (passo spesso dimenticato); verificare comunicazione CAN del modulo",
        fonteNote = "Dopo convergenza/assetto o stacco batteria serve la calibrazione SAS: è la causa n°1 di spia ESP 'a sensore buono'. Fonti: OEM"
    ),
    Componente(
        id = "abs-sensore-imbardata",
        sistema = Sistema.ABS_ESP,
        marche = listOf("generico"),
        nome = "Sensore imbardata + accelerazione (yaw/G)",
        cosaFa = "Misura la rotazione del veicolo sull'asse verticale (imbardata) e le accelerazioni per l'ESP",
        comeFunziona = "MEMS giroscopio + accelerometri, spesso in un unico cluster montato al centro vettura; comunica su CAN",
        tipoSegnale = "Dato digitale su bus CAN",
        valoriPlausibili = "A veicolo fermo yaw ≈ 0°/s e accelerazioni ≈ 0 g (dopo calibrazione); valori model-specific. Verificare spec",
        guastiTipici = "Montaggio allentato/errato (letture false), calibrazione persa, guasto interno. DTC C-family ESP, spia ESP",
        comeDiagnosticare = "Scan tool live data a fermo (deve leggere ~0) e in manovra; verificare serraggio/orientamento corretto (fondamentale); calibrazione dopo sostituzione; comunicazione CAN",
        fonteNote = "Un sensore mal fissato o orientato male dà letture false: verificare montaggio prima di sostituire. Fonti: OEM"
    ),
    Componente(
        id = "abs-sensore-pressione-freno",
        sistema = Sistema.ABS_ESP,
        marche = listOf("generico"),
        nome = "Sensore pressione impianto frenante",
        cosaFa = "Misura la pressione idraulica dei freni per ESP/assistenza alla frenata (spesso integrato nel gruppo idraulico)",
        comeFunziona = "Trasduttore piezoresistivo; segnale analogico verso il modulo ABS/ESP",
        tipoSegnale = "Analogico ratiometrico (o integrato nell'HCU)",
        valoriPlausibili = "A pedale rilasciato ~0 bar (offset ~0,5V); sale premendo il freno; valori model-specific. Verificare spec",
        guastiTipici = "Deriva offset, guasto interno; spesso non sostituibile singolarmente (parte dell'HCU). DTC pressione freno",
        comeDiagnosticare = "Scan tool live data pressione a pedale rilasciato (deve essere ~0) e premendo; se offset sballato → sensore; molti richiedono di intervenire sull'intero gruppo idraulico",
        fonteNote = "A pedale libero deve leggere ~0 bar: un offset diverso indica deriva. Spesso integrato nell'HCU. Fonti: OEM"
    ),
    Componente(
        id = "abs-gruppo-idraulico",
        sistema = Sistema.ABS_ESP,
        marche = listOf("generico", "Bosch", "Continental TEVES"),
        nome = "Gruppo idraulico ABS/ESP (HCU + pompa + elettrovalvole)",
        cosaFa = "Modula la pressione ai singoli freni per ABS/ESP tramite pompa e elettrovalvole comandate dal modulo",
        comeFunziona = "Blocco idraulico con elettrovalvole di aspirazione/scarico per ruota + motopompa di ripristino, pilotati dalla centralina ABS integrata",
        tipoSegnale = "Elettrovalvole e motopompa comandate dal modulo (PWM/on-off)",
        valoriPlausibili = "Resistenza elettrovalvole/motore model-specific; verificare tramite active test più che a ohmmetro. Verificare spec",
        guastiTipici = "Elettrovalvole bloccate da sporco del liquido vecchio, motopompa in avaria, scheda/centralina (saldature), aria nel circuito. DTC valvole/pompa, spia ABS/ESP",
        comeDiagnosticare = "Scan tool: active test valvole e motopompa + spurgo assistito; verificare alimentazione/massa del modulo; se elettronica interna guasta spesso si ripara/ricodifica la centralina. Cambiare il liquido freni degradato",
        fonteNote = "Liquido freni vecchio/igroscopico rovina le elettrovalvole: la manutenzione del liquido previene guasti HCU. Fonti: Bosch, TEVES"
    ),
    Componente(
        id = "abs-interruttore-stop",
        sistema = Sistema.ABS_ESP,
        marche = listOf("generico"),
        nome = "Interruttore luci stop / pedale freno",
        cosaFa = "Segnala l'azionamento del freno a luci stop, ESP, cambio automatico, cruise e start&stop",
        comeFunziona = "Micro-interruttore sul pedale, spesso a doppio contatto ridondante (uno NA e uno NC) per plausibilità",
        tipoSegnale = "Digitale on/off (spesso due canali complementari)",
        valoriPlausibili = "I due contatti devono cambiare stato coerentemente premendo il pedale; alimentazione 12V. Verificare spec",
        guastiTipici = "Contatto ossidato/starato (luci stop assenti o sempre accese, cruise che non si disinserisce, DTC plausibilità pedale). DTC C/P brake switch",
        comeDiagnosticare = "Scan tool live data stato interruttore premendo/rilasciando (i due canali devono essere coerenti); verificare regolazione meccanica sul pedale; test continuità dei contatti",
        fonteNote = "Molte anomalie cruise/cambio/ESP nascono da questo interruttore starato o a un solo canale guasto. Fonti: OEM"
    ),
    Componente(
        id = "abs-servofreno-elettrico",
        sistema = Sistema.ABS_ESP,
        marche = listOf("generico", "Bosch iBooster", "Continental"),
        nome = "Servofreno elettrico / booster (brake-by-wire assist)",
        cosaFa = "Fornisce l'assistenza alla frenata con attuatore elettrico invece del vuoto (tipico su ibride/elettriche e recuperi frenata)",
        comeFunziona = "Motore elettrico + riduttore che spinge il pistone del maestro; sensore corsa pedale; integrato con la frenata rigenerativa",
        tipoSegnale = "Sensore corsa pedale (analogico/digitale) + comando motore; comunicazione su bus",
        valoriPlausibili = "Alimentazione dedicata; valori model-specific. Verificare spec e procedure di sicurezza OEM (sistema frenante)",
        guastiTipici = "Sensore corsa, motore/riduttore, alimentazione/massa, software; pedale duro o assistenza incoerente. DTC specifici del booster",
        comeDiagnosticare = "Scan tool DTC e live data corsa pedale/assistenza; SEGUIRE le procedure OEM (è parte dell'impianto frenante, sicurezza critica); verificare alimentazione dedicata e comunicazione bus",
        fonteNote = "Componente di sicurezza: intervenire solo con procedura OEM. Fonti: Bosch iBooster"
    ),
    Componente(
        id = "abs-epb-attuatore",
        sistema = Sistema.ABS_ESP,
        marche = listOf("generico"),
        nome = "Attuatore freno di stazionamento elettrico (EPB)",
        cosaFa = "Applica/rilascia elettricamente il freno di stazionamento tramite motorini sulle pinze posteriori (o cavo)",
        comeFunziona = "Motoriduttore su ogni pinza posteriore che avvita il pistone; comandato dal modulo EPB, con lettura corrente/posizione",
        tipoSegnale = "Comando motore (H-bridge) + monitoraggio corrente; a volte sensore posizione",
        valoriPlausibili = "Alimentazione 12V; picco di corrente all'applicazione poi stallo; valori model-specific. Verificare spec",
        guastiTipici = "Motorino/ingranaggi usurati, corrosione pinza, connettore, modulo. DTC EPB, spia freno stazionamento",
        comeDiagnosticare = "Scan tool: PRIMA di lavorare sulle pinze mettere l'EPB in 'modalità service/retract' (obbligatorio per arretrare i pistoni); active test motorini + lettura corrente; verificare alimentazione/comando",
        fonteNote = "MAI arretrare a mano i pistoni EPB senza la modalità service da scan tool: si danneggia il motorino. Fonti: OEM"
    ),
    Componente(
        id = "abs-sensore-livello-freni",
        sistema = Sistema.ABS_ESP,
        marche = listOf("generico"),
        nome = "Sensore livello liquido freni",
        cosaFa = "Segnala il livello basso del liquido freni (spia + strategie ESP)",
        comeFunziona = "Galleggiante con interruttore reed/magnetico nel serbatoio",
        tipoSegnale = "Digitale on/off (a volte resistivo)",
        valoriPlausibili = "Contatto che commuta sotto il minimo; alimentazione model-specific. Verificare spec",
        guastiTipici = "Galleggiante bloccato, connettore ossidato, cablaggio; falsa spia livello. DTC/spia freni",
        comeDiagnosticare = "Verificare livello reale prima di tutto; scan tool/lampada stato interruttore agendo sul galleggiante; continuità cablaggio. Non ignorare: può essere consumo pastiglie o perdita reale",
        fonteNote = "Una spia livello freni può indicare pastiglie consumate o perdita reale: verificare l'impianto, non solo il sensore. Fonti: OEM"
    ),
    Componente(
        id = "abs-sensore-usura-pastiglie",
        sistema = Sistema.ABS_ESP,
        marche = listOf("generico", "VAG", "BMW", "Mercedes"),
        nome = "Sensore usura pastiglie freno",
        cosaFa = "Avvisa quando lo spessore delle pastiglie scende sotto il minimo",
        comeFunziona = "Filo conduttore annegato nella pastiglia che si interrompe (o si mette a massa) quando il disco lo consuma",
        tipoSegnale = "Digitale: circuito che passa da chiuso ad aperto (o a massa) a usura raggiunta",
        valoriPlausibili = "Continuità presente con pastiglia integra, circuito aperto a usura; valori model-specific. Verificare spec",
        guastiTipici = "Filo tranciato/cortocircuito in montaggio, connettore, spia usura falsa. DTC/spia usura",
        comeDiagnosticare = "Verifica visiva spessore pastiglie; continuità del circuito sensore; alla sostituzione pastiglie sostituire anche i sensori consumati e azzerare l'indicatore da scan tool dove previsto",
        fonteNote = "Sostituire i sensori usura insieme alle pastiglie ed eventualmente resettare l'indicatore. Fonti: OEM"
    )
)
