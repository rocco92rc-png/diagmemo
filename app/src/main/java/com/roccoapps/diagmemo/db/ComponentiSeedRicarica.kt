package com.roccoapps.diagmemo.db

// Lotto "RICARICA / AVVIAMENTO" (alternatore, batteria, avviamento, masse).
// Valori numerici INDICATIVI: verificare sempre la scheda OEM del modello.
val componentiSeedRicarica = listOf(
    Componente(
        id = "rav-alternatore",
        sistema = Sistema.RICARICA_AVVIAMENTO,
        marche = listOf("generico", "Bosch", "Valeo", "Denso"),
        nome = "Alternatore",
        cosaFa = "Genera corrente per alimentare i carichi e ricaricare la batteria con motore in moto",
        comeFunziona = "Rotore eccitato che genera trifase nello statore, raddrizzata da un ponte a diodi; tensione regolata dal regolatore (spesso 'smart charge' via LIN dalla ECU)",
        tipoSegnale = "Uscita DC di potenza; controllo regolatore on/off o via LIN",
        valoriPlausibili = "Tensione di carica tipica ~13,8-14,7V (smart charge la varia volutamente, anche ~12,5-15V); ripple AC basso (un diodo guasto lo fa salire). Verificare spec",
        guastiTipici = "Diodi guasti (ripple alto, ricarica scarsa, disturbi), spazzole/regolatore usurati, cuscinetti, puleggia libera (OAP) bloccata. DTC carica/tensione sistema",
        comeDiagnosticare = "Voltmetro ai morsetti batteria a motore acceso (deve salire nel range di carica); oscilloscopio/funzione ripple per i diodi; test carico; su smart charge leggere il comando via scan tool (non giudicare 'basso' un valore voluto dalla strategia)",
        fonteNote = "Con lo 'smart charge' la tensione varia apposta: verificare la strategia prima di condannare l'alternatore. Ripple alto = diodi. Fonti: Bosch, aa1car"
    ),
    Componente(
        id = "rav-regolatore-tensione",
        sistema = Sistema.RICARICA_AVVIAMENTO,
        marche = listOf("generico"),
        nome = "Regolatore di tensione alternatore",
        cosaFa = "Controlla la corrente di eccitazione per mantenere la tensione di carica corretta",
        comeFunziona = "Regola il campo del rotore; nei sistemi smart charge riceve il target dalla ECU via LIN/comando dedicato",
        tipoSegnale = "Comando eccitazione + comunicazione LIN (smart charge)",
        valoriPlausibili = "Mantiene la tensione nel range di carica secondo strategia; valori model-specific. Verificare spec",
        guastiTipici = "Sovraccarica (>15V, cuoce la batteria) o sotto-carica, perdita comunicazione LIN (default a un valore fisso), spazzole integrate. DTC tensione/comunicazione alternatore",
        comeDiagnosticare = "Voltmetro carica + scan tool comando smart charge (richiesto vs effettivo); una sovraccarica costante indica regolatore; verificare LIN e massa. Spesso sostituibile a sé sull'alternatore",
        fonteNote = "Sovraccarica costante = regolatore; verificare sempre la comunicazione smart charge. Fonti: aa1car"
    ),
    Componente(
        id = "rav-motorino-avviamento",
        sistema = Sistema.RICARICA_AVVIAMENTO,
        marche = listOf("generico"),
        nome = "Motorino d'avviamento",
        cosaFa = "Fa girare il motore termico all'avviamento tramite il pignone che ingrana sulla corona del volano",
        comeFunziona = "Motore DC ad alta corrente + solenoide (relè) che spinge il pignone e chiude il contatto di potenza",
        tipoSegnale = "Alimentazione di potenza via solenoide; segnale di comando dalla chiave/pulsante via relè/BCM",
        valoriPlausibili = "Assorbimento in cranking molto alto (indicativo ~120-300 A); la tensione batteria non deve crollare sotto ~9,6V in cranking. Verificare spec",
        guastiTipici = "Spazzole/collettore usurati (click ma non gira, o gira a caldo no), solenoide/contatti bruciati, pignone/bendix, massa motore scadente. Avviamento lento o assente",
        comeDiagnosticare = "Test di caduta di tensione sui cavi di potenza e massa in cranking (fondamentale!), assorbimento con pinza, verifica arrivo comando al solenoide. Un 'click' singolo spesso = batteria/masse/solenoide, non per forza il motorino",
        fonteNote = "Prima del motorino: batteria carica e cavi/masse con caduta di tensione bassa in cranking. Fonti: aa1car"
    ),
    Componente(
        id = "rav-rele-avviamento",
        sistema = Sistema.RICARICA_AVVIAMENTO,
        marche = listOf("generico"),
        nome = "Relè/teleruttore di avviamento",
        cosaFa = "Porta la corrente di comando al solenoide del motorino su richiesta di avviamento (chiave/pulsante), spesso con abilitazioni di sicurezza",
        comeFunziona = "Relè elettromeccanico pilotato da BCM/immobilizer/interruttore folle-frizione; alcuni sistemi con relè bistabile",
        tipoSegnale = "Bobina comandata (12V/massa) + contatto di potenza verso il solenoide",
        valoriPlausibili = "Resistenza bobina relè indicativa ~60-120 Ω; contatto che porta corrente al solenoide. Verificare spec",
        guastiTipici = "Contatti ossidati/incollati, bobina, mancata abilitazione (folle/frizione/immobilizer), connettore. Avviamento assente o continuo",
        comeDiagnosticare = "Verificare arrivo comando alla bobina e chiusura del contatto; scambiare con relè identico; controllare le condizioni di abilitazione (folle/frizione/immobilizer) via scan tool",
        fonteNote = "No-crank: controllare le abilitazioni (frizione/folle/immobilizer) prima di sospettare il motorino. Fonti: aa1car"
    ),
    Componente(
        id = "rav-batteria",
        sistema = Sistema.RICARICA_AVVIAMENTO,
        marche = listOf("generico", "AGM", "EFB"),
        nome = "Batteria d'avviamento (12V)",
        cosaFa = "Fornisce l'energia per l'avviamento e stabilizza la tensione di bordo; su start&stop è AGM/EFB",
        comeFunziona = "Accumulatore piombo-acido; AGM/EFB per i cicli intensi dello start&stop",
        tipoSegnale = "Sorgente DC; nessun segnale (ma monitorata dall'IBS)",
        valoriPlausibili = "A riposo carica ~12,6-12,8V; ~12,4V ≈ 75%; ~12,0V ≈ scarica. In cranking non sotto ~9,6V. CCA da confrontare col nominale. Verificare spec",
        guastiTipici = "Solfatazione/celle deboli (CCA crollato), morsetti corrosi, autoscarica; su start&stop una batteria non AGM/EFB o non ricodificata dura poco",
        comeDiagnosticare = "Tester di batteria (CCA misurato vs nominale) + test sotto carico e tensione in cranking; pulizia/serraggio morsetti; DOPO sostituzione su start&stop registrare la nuova batteria (BMS reset) o si sottocarica",
        fonteNote = "Su start&stop la batteria nuova va CODIFICATA/registrata al BMS, altrimenti viene sotto-caricata e dura poco. Usare AGM/EFB corretta. Fonti: OEM"
    ),
    Componente(
        id = "rav-sensore-batteria-ibs",
        sistema = Sistema.RICARICA_AVVIAMENTO,
        marche = listOf("generico", "VAG", "BMW", "Mercedes"),
        nome = "Sensore batteria IBS (monitor sul negativo)",
        cosaFa = "Misura tensione, corrente e temperatura della batteria per la gestione energetica e lo smart charge",
        comeFunziona = "Modulo shunt sul morsetto negativo che calcola stato di carica/salute e comunica alla ECU (spesso LIN)",
        tipoSegnale = "Modulo intelligente su LIN (dato calcolato, non tensione a multimetro)",
        valoriPlausibili = "Riporta SOC/SOH, corrente e tensione via scan tool; valori model-specific. Verificare spec",
        guastiTipici = "Massa/serraggio sul negativo scadente (letture errate), guasto modulo, comunicazione LIN, mancata registrazione batteria nuova. DTC energy management/LIN",
        comeDiagnosticare = "Scan tool live data IBS (SOC/SOH/corrente); verificare il serraggio/pulizia del morsetto negativo (causa comune di anomalie); comunicazione LIN; registrare la batteria dopo sostituzione",
        fonteNote = "Non collegare masse aggiuntive a valle dell'IBS (bypassa la misura). Registrare la batteria nuova. Fonti: OEM"
    ),
    Componente(
        id = "rav-dcdc-bsg-48v",
        sistema = Sistema.RICARICA_AVVIAMENTO,
        marche = listOf("generico", "mild hybrid 48V"),
        nome = "Convertitore DC-DC / BSG 48V (mild hybrid)",
        cosaFa = "Collega la rete 48V (mild hybrid) alla rete 12V e, col BSG, gestisce recupero in frenata e assistenza/avviamento",
        comeFunziona = "Convertitore DC-DC bidirezionale 48V↔12V; il BSG (belt starter generator) sostituisce alternatore/motorino con avviamenti dolci",
        tipoSegnale = "Potenza 48V/12V + comunicazione bus; comandato dalla gestione ibrida",
        valoriPlausibili = "Rete 48V; batteria 48V agli ioni di litio; valori model-specific. ATTENZIONE alle tensioni 48V e alle procedure di sicurezza",
        guastiTipici = "Convertitore, batteria 48V, BSG/cinghia, comunicazione; perdita ricarica 12V o funzioni ibride. DTC sistema ibrido/48V",
        comeDiagnosticare = "Scan tool sistema ibrido (stato DC-DC, batteria 48V, BSG); SEGUIRE le procedure OEM di sicurezza (48V non è 'toccabile' come 12V); verificare cinghia/BSG e comunicazione",
        fonteNote = "48V richiede procedure di sicurezza dedicate: non trattarlo come impianto 12V. Fonti: OEM"
    ),
    Componente(
        id = "rav-masse-potenza",
        sistema = Sistema.RICARICA_AVVIAMENTO,
        marche = listOf("generico"),
        nome = "Cavi e masse di potenza (ground straps)",
        cosaFa = "Portano corrente di potenza e chiudono i circuiti a massa (motore-telaio-carrozzeria-batteria)",
        comeFunziona = "Trecce/cavi di sezione elevata tra batteria, telaio, motore e carrozzeria; il ritorno di massa deve avere resistenza bassissima",
        tipoSegnale = "Conduzione di potenza (nessun segnale)",
        valoriPlausibili = "Caduta di tensione su un buon collegamento di massa deve essere minima (indicativo <0,1-0,2V sotto carico); resistenza ~prossima a 0. Verificare con voltage drop test",
        guastiTipici = "Corrosione/allentamento delle masse (avviamento lento, luci ballerine, DTC sparsi e incoerenti, comunicazioni disturbate), treccia motore-telaio spezzata",
        comeDiagnosticare = "VOLTAGE DROP TEST sotto carico su cavi positivi e di massa (metodo migliore): una caduta elevata rivela il collegamento sofferente; ispezione/pulizia/serraggio di tutte le masse. Molti guasti 'strani' multi-centralina sono masse",
        fonteNote = "Regola d'oro: DTC multipli e incoerenti su più centraline = sospettare masse/alimentazioni prima dei singoli componenti. Il voltage drop test è più affidabile della sola resistenza. Fonti: aa1car"
    )
)
