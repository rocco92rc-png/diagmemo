package com.roccoapps.diagmemo.db

// Lotto "MOTORE — alimentazione / iniezione".
// Valori numerici INDICATIVI: verificare sempre la scheda OEM del modello.
// Il focus è sul metodo di prova (multimetro/oscilloscopio) e su cosa deve fare
// il segnale, dove i numeri esatti sono model-specific.
val componentiSeedMotoreAlimentazione = listOf(
    Componente(
        id = "mot-ckp",
        sistema = Sistema.MOTORE,
        marche = listOf("generico", "Bosch"),
        nome = "Sensore posizione/giri albero motore (CKP)",
        cosaFa = "Segnala posizione e regime dell'albero motore: è il segnale primario per fasatura di iniezione e accensione. Senza CKP il motore non parte",
        comeFunziona = "Induttivo (bobina + magnete su ruota fonica, tipicamente 60-2 denti) che genera una tensione AC, oppure Hall con ruota target che dà un'onda quadra. Il 'dente mancante' fornisce il riferimento di PMS",
        tipoSegnale = "Induttivo = sinusoide AC con ampiezza crescente coi giri; Hall = onda quadra digitale (0-5V, a volte 0-12V)",
        valoriPlausibili = "Induttivo: resistenza avvolgimento tipica ~200-1500 Ω, ampiezza in cranking indicativamente ≥0,5-1V AC crescente coi giri, traferro ~0,5-1,5 mm. Hall: alimentato 5/12V, uscita commuta a fondo scala. Verificare spec del modello",
        guastiTipici = "Sensore impregnato d'olio, traferro errato, denti ruota fonica sporchi/danneggiati, schermatura/cablaggio interrotto, connettore. DTC P0335/P0336/P0337/P0338/P0339",
        comeDiagnosticare = "Oscilloscopio in cranking (metodo migliore: verifica ampiezza, il dente mancante e la sincronizzazione con il CMP). DMM in AC/Hz sull'induttivo in cranking; resistenza avvolgimento a ohmmetro. Per l'Hall: verificare alimentazione e commutazione. Nessun segnale CKP in cranking = nessun avviamento",
        fonteNote = "Errore comune: confondere induttivo (sinusoide) e Hall (onda quadra) e testarli allo stesso modo. Il CKP identifica il PMS via dente mancante. Fonti: PicoScope, aa1car"
    ),
    Componente(
        id = "mot-pompa-carburante",
        sistema = Sistema.MOTORE,
        marche = listOf("generico"),
        nome = "Pompa carburante elettrica (in serbatoio)",
        cosaFa = "Manda il carburante dal serbatoio all'impianto alla portata/pressione richiesta",
        comeFunziona = "Motore DC con girante; comandata da relè o, sui più recenti, da un modulo pompa (FPDM) in PWM. A portata fissa la pressione la determina il regolatore",
        tipoSegnale = "Alimentazione DC comandata da relè o da modulo di controllo in PWM",
        valoriPlausibili = "Benzina port-injection tipico ~3-4 bar (43-58 psi); bassa pressione GDI ~4-6 bar; assorbimento indicativo ~4-8 A (una pompa che assorbe troppo è in sofferenza). Verificare valori del modello",
        guastiTipici = "Usura spazzole/girante (cala la portata specie a caldo/sotto carico), pre-filtro o filtro intasato, assorbimento elevato, relè/modulo, cablaggio e massa deboli",
        comeDiagnosticare = "Manometro sulla presa di pressione (statica e sotto carico), test di portata (l/min in un tempo dato), pinza amperometrica sul + pompa (corrente e ripple indicano lo stato spazzole), misurare la tensione EFFETTIVA ai capi della pompa (le cadute su relè/massa la penalizzano)",
        fonteNote = "Cali di pressione a caldo o sotto carico = classica pompa stanca; ma verificare sempre la tensione reale alla pompa prima di condannarla. Fonti: aa1car"
    ),
    Componente(
        id = "mot-regolatore-pressione",
        sistema = Sistema.MOTORE,
        marche = listOf("generico"),
        nome = "Regolatore di pressione carburante (FPR)",
        cosaFa = "Mantiene costante la pressione (o il delta rispetto al collettore) scaricando l'eccesso al ritorno",
        comeFunziona = "Valvola a membrana con molla; nei sistemi con ritorno è riferita alla depressione del collettore; nei returnless la pressione è gestita lato pompa/modulo",
        tipoSegnale = "Meccanico (i FPR classici a depressione non hanno segnale elettrico)",
        valoriPlausibili = "Return-type: staccando il tubo del vuoto la pressione deve salire di ~0,5-0,7 bar (~8-10 psi); pressione base come da pompa (~3-4 bar). Verificare modello",
        guastiTipici = "Membrana forata (benzina nel tubo del vuoto → miscela ricca/fumo), molla debole (pressione bassa), sede che non tiene (la pressione cala a motore spento)",
        comeDiagnosticare = "Manometro; prova staccando il tubo di depressione (la pressione deve salire); ispezionare il tubo del vuoto per tracce di carburante; test di tenuta a motore spento (un calo lento può essere regolatore, iniettori o valvola di non ritorno pompa)",
        fonteNote = "Benzina nel tubo di depressione = membrana FPR forata, diagnosi immediata. Fonti: aa1car"
    ),
    Componente(
        id = "mot-sensore-pressione-rail",
        sistema = Sistema.MOTORE,
        marche = listOf("generico", "Bosch"),
        nome = "Sensore pressione rail (alta pressione)",
        cosaFa = "Misura la pressione nel rail per l'anello chiuso dell'alta pressione (diesel common rail e benzina GDI)",
        comeFunziona = "Trasduttore piezoresistivo su membrana metallica esposta all'alta pressione; segnale analogico verso la ECU",
        tipoSegnale = "Analogico ratiometrico a 3 fili (5V riferimento, massa, segnale ~0,5-4,5V)",
        valoriPlausibili = "Diesel CR: key-on ~0,5V (≈0 bar), a regime da ~250 bar al minimo fino a ~1600-2000+ bar; GDI fino a ~200 bar. Corrispondenza pressione/tensione dalla tabella del modello. Verificare spec",
        guastiTipici = "Deriva del segnale, membrana affaticata, connettore corroso. DTC P0087 (pressione bassa)/P0088 (alta)/P0191-P0194",
        comeDiagnosticare = "Scan tool: confronto pressione RICHIESTA vs MISURATA (setpoint/attuale) insieme al regolatore di portata; verificare 5V e massa; a motore spento key-on deve leggere ~0 bar (~0,5V). Attenzione: P0087 spesso NON è il sensore ma pompa/regolatore o perdite di ritorno iniettori",
        fonteNote = "Distinguere il sensore 'che sballa' dalla bassa pressione reale (pompa/SCV/ritorni iniettori). MAI aprire il circuito alta pressione a motore acceso. Fonti: Bosch, diag.net"
    ),
    Componente(
        id = "mot-pompa-alta-pressione",
        sistema = Sistema.MOTORE,
        marche = listOf("generico", "Bosch"),
        nome = "Pompa alta pressione (HPFP / CP)",
        cosaFa = "Genera l'alta pressione nel rail (diesel common rail: CP1/CP3/CP4; benzina GDI)",
        comeFunziona = "Pompa a pistoni azionata dalla distribuzione; la portata è regolata da una valvola dosatrice in aspirazione (SCV/MPROP) o da un regolatore in mandata (DRV)",
        tipoSegnale = "Meccanica; la regolazione è elettrica tramite SCV/MPROP o DRV",
        valoriPlausibili = "Deve costruire in cranking una pressione sufficiente all'avviamento (indicativamente ~250+ bar sul diesel) e raggiungere le pressioni rail di regime. Verificare spec",
        guastiTipici = "Usura interna (le CP4 sono sensibili a lubrificazione/gasolio contaminato → limatura nel circuito), perdite, valvola dosatrice. La contaminazione può rovinare anche rail e iniettori",
        comeDiagnosticare = "Scan tool: pressione richiesta/attuale in cranking e ai transitori; test di tenuta dei ritorni; se si sospetta contaminazione CP4 ispezionare la presenza di limatura (rischio di contaminare tutto l'impianto). Non sostituire la pompa senza escludere prima SCV e ritorni iniettori",
        fonteNote = "Un guasto CP4 può contaminare l'intero impianto (rail + iniettori): valutare sempre pulizia/sostituzione a monte e valle. Fonti: diag.net, Bosch"
    ),
    Componente(
        id = "mot-scv-mprop",
        sistema = Sistema.MOTORE,
        marche = listOf("generico", "Bosch", "Denso"),
        nome = "Valvola dosatrice/regolazione portata (SCV/MPROP/DRV)",
        cosaFa = "Regola la portata di carburante alla pompa alta pressione (o lo scarico dal rail) per controllare la pressione",
        comeFunziona = "Elettrovalvola proporzionale comandata in PWM dalla ECU; a riposo normalmente aperta o chiusa secondo il tipo (logica fail-safe)",
        tipoSegnale = "Comando PWM in corrente",
        valoriPlausibili = "Resistenza bobina indicativa ~2-6 Ω (verificare modello); duty/corrente variano col setpoint di pressione. Verificare spec",
        guastiTipici = "Valvola inceppata da contaminazione (pressione instabile o non regolata), bobina in corto/aperta, connettore. DTC di regolazione pressione (P0001-P0004) e come effetto P0087/P0088",
        comeDiagnosticare = "Scan tool: pressione richiesta/attuale + duty del regolatore (se non tiene il setpoint con duty al massimo, sospettare SCV o perdite); resistenza bobina a ohmmetro; oscilloscopio sul comando PWM; active test se disponibile",
        fonteNote = "P0087 con regolatore 'al massimo' che non raggiunge la pressione = spesso SCV o pompa/ritorni, non il sensore rail. Fonti: diag.net"
    ),
    Componente(
        id = "mot-iat",
        sistema = Sistema.MOTORE,
        marche = listOf("generico", "Bosch"),
        nome = "Sensore temperatura aria aspirata (IAT, NTC)",
        cosaFa = "Misura la temperatura dell'aria aspirata per la correzione di densità/dosatura e le strategie motore",
        comeFunziona = "Termistore NTC (la resistenza scende al salire della temperatura); spesso integrato nel debimetro (MAF) o nel MAP (TMAP)",
        tipoSegnale = "Resistivo/analogico (tensione ratiometrica derivata dalla NTC)",
        valoriPlausibili = "Segue la curva NTC — indicativo ~2,5 kΩ a 20°C, scende a caldo. A chiave inserita deve leggere circa la temperatura ambiente/sottocofano. Verificare tabella del modello",
        guastiTipici = "Deriva, apertura del circuito, contaminazione se integrato nel MAF; letture incoerenti con l'ECT a motore freddo. DTC P0110-P0114",
        comeDiagnosticare = "Confronto live data IAT vs ECT a motore freddo (devono coincidere); misura resistenza a temperatura nota vs tabella; ispezione se integrato nel debimetro",
        fonteNote = "A motore freddo IAT ed ECT devono coincidere: se divergono, uno dei due sta derivando. Fonti: autoditex"
    ),
    Componente(
        id = "mot-iniettore-gdi",
        sistema = Sistema.MOTORE,
        marche = listOf("generico", "Bosch"),
        nome = "Iniettore benzina a iniezione diretta (GDI)",
        cosaFa = "Inietta benzina ad alta pressione direttamente in camera di combustione",
        comeFunziona = "Solenoide (o piezo) ad apertura molto rapida con corrente di picco elevata seguita da mantenimento; alimentato da un driver GDI dedicato con tensione di boost",
        tipoSegnale = "Comando bifase (picco alta tensione/corrente poi hold), pilotato da driver dedicato",
        valoriPlausibili = "Resistenza bobina (solenoide) indicativa ~1-3 Ω (il piezo è diverso); tensione di boost del driver ~50-90V — da NON confondere con i 12V dei port-injection. Verificare spec e codifica",
        guastiTipici = "Depositi sul polverizzatore (comuni sui GDI, manca il lavaggio del condotto), bobina in corto/aperta, tenuta. DTC misfire e famiglia iniettore",
        comeDiagnosticare = "Oscilloscopio con pinza amperometrica (forma di corrente: metodo migliore sui GDI); resistenza bobina in confronto tra cilindri; test di contributo cilindro; eventuale pulizia/decarbonizzazione. ATTENZIONE alle alte tensioni del driver GDI",
        fonteNote = "Sui GDI i depositi sulle valvole di aspirazione sono un problema separato (niente lavaggio da benzina). Attenzione al boost ad alta tensione. Fonti: aa1car"
    ),
    Componente(
        id = "mot-candela-preriscaldo",
        sistema = Sistema.MOTORE,
        marche = listOf("generico", "Bosch", "NGK"),
        nome = "Candeletta di preriscaldo (diesel)",
        cosaFa = "Riscalda la camera/precamera per l'avviamento a freddo e il post-riscaldo (emissioni/comfort)",
        comeFunziona = "Elemento resistivo (o ceramico) alimentato tramite relè/centralina candelette; molte moderne sono a tensione ridotta pilotate in PWM",
        tipoSegnale = "Alimentazione comandata dalla centralina candelette (relè o modulo di potenza)",
        valoriPlausibili = "Resistenza candeletta molto bassa ~0,5-2 Ω a freddo; corrente iniziale alta (indicativamente ~15-30 A per candeletta) che poi cala; candelette moderne a tensione ridotta (es. ~5-11V pilotati). Verificare spec",
        guastiTipici = "Candeletta aperta (resistenza infinita), modulo candelette, cablaggio; avviamento a freddo difficile e fumo bianco. DTC P0380 / P0670-P067x",
        comeDiagnosticare = "Misura resistenza a freddo (aperta = da sostituire); pinza amperometrica sull'assorbimento del banco candelette per individuare quella morta; scan tool per il modulo. In smontaggio attenzione alle candelette grippate (rischio rottura in testa)",
        fonteNote = "Una candeletta aperta si individua a ohmmetro/pinza; lo smontaggio è delicato per il grippaggio. Fonti: autoditex"
    ),
    Componente(
        id = "mot-app-pedale",
        sistema = Sistema.MOTORE,
        marche = listOf("generico"),
        nome = "Sensore posizione pedale acceleratore (APP)",
        cosaFa = "Comunica alla ECU la richiesta di coppia del guidatore (drive-by-wire); è distinto dal TPS del corpo farfallato",
        comeFunziona = "Doppio potenziometro o doppio sensore Hall ridondante nel gruppo pedale",
        tipoSegnale = "Due segnali analogici 0-5V ridondanti (spesso uno è circa la metà dell'altro, oppure uno proporzionale e uno inverso)",
        valoriPlausibili = "Le due tracce mantengono un rapporto fisso; a pedale rilasciato ~0,5-0,8V, a fondo ~4-4,5V. La correlazione tra i due canali deve restare coerente, altrimenti limp mode. Verificare spec",
        guastiTipici = "Pista/Hall usurato, perdita di correlazione tra i due canali, connettore/massa. DTC famiglia P2122-P2138",
        comeDiagnosticare = "Scan tool APP1/APP2 (%/V) premendo lentamente (salita liscia, rapporto costante); oscilloscopio sulle due tracce; verificare i 5V e le masse. Fuori correlazione = quasi sempre pedale o cablaggio, non la ECU",
        fonteNote = "Ridondanza a due canali di sicurezza: la ECU va in limp se i segnali perdono coerenza. Fonti: tiepie-automotive"
    ),
    Componente(
        id = "mot-evap-purge",
        sistema = Sistema.MOTORE,
        marche = listOf("generico"),
        nome = "Elettrovalvola canister EVAP (purge)",
        cosaFa = "Fa aspirare al motore i vapori di benzina stoccati nel canister a carboni attivi",
        comeFunziona = "Elettrovalvola on/off o PWM comandata dalla ECU che apre il passaggio canister → collettore nelle condizioni idonee",
        tipoSegnale = "Comando PWM (o on/off) pilotato lato massa dalla ECU",
        valoriPlausibili = "Resistenza bobina indicativa ~20-30 Ω (verificare modello); a riposo normalmente chiusa. Verificare spec",
        guastiTipici = "Valvola bloccata aperta (vuoto parassita → minimo instabile/spegnimento, codici di miscela), bloccata chiusa (flusso EVAP assente), otturatore/membrana, connettore. DTC P0443-P0449, P0496",
        comeDiagnosticare = "Resistenza bobina; verifica tenuta a riposo (chiusa: non deve passare vuoto); active test da scan tool (click e variazione del minimo); oscilloscopio sul comando. Una purge bloccata aperta mima molte altre cause di minimo instabile",
        fonteNote = "Purge incollata aperta = causa spesso trascurata di minimo instabile/spegnimenti. Fonti: aa1car"
    ),
    Componente(
        id = "mot-sensore-temp-carburante",
        sistema = Sistema.MOTORE,
        marche = listOf("generico"),
        nome = "Sensore temperatura carburante (diesel, NTC)",
        cosaFa = "Misura la temperatura del gasolio per correggere portata/pressione (densità) e le strategie",
        comeFunziona = "Termistore NTC, spesso nel filtro/ritorno o integrato nel sensore di bassa pressione",
        tipoSegnale = "Resistivo/analogico (tensione ratiometrica)",
        valoriPlausibili = "Segue la curva NTC (indicativo ~2-2,5 kΩ a 25°C); a motore freddo coerente con la temperatura ambiente. Verificare tabella",
        guastiTipici = "Deriva/apertura; effetti su fumosità e resa a freddo/caldo. DTC P0180-P0184",
        comeDiagnosticare = "Misura resistenza a temperatura nota vs tabella; live data confrontando con le altre temperature a motore freddo; ispezione connettore",
        fonteNote = "Come le altre sonde NTC: a motore freddo deve concordare con le altre temperature. Fonti: autoditex"
    )
)
