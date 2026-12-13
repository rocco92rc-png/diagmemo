package com.roccoapps.diagmemo.db

// Lotto "COMFORT — body computer / climatizzatore / quadro strumenti".
// Valori numerici INDICATIVI: verificare sempre la scheda OEM del modello.
val componentiSeedComfort = listOf(
    Componente(
        id = "bcm-alzacristalli",
        sistema = Sistema.BODY_COMPUTER,
        marche = listOf("generico"),
        nome = "Alzacristallo elettrico + antipizzicamento",
        cosaFa = "Alza/abbassa il vetro e, con la funzione one-touch/antipizzicamento, inverte la corsa se incontra un ostacolo",
        comeFunziona = "Motore DC in polarità invertita; sensore di posizione/velocità (Hall) legge i giri per la funzione anti-pinch; modulo porta o BCM lo comanda",
        tipoSegnale = "Comando motore DC + segnale Hall (impulsi) per conteggio posizione",
        valoriPlausibili = "~12V ai capi del motore in azionamento; treno di impulsi Hall durante il movimento; assorbimento che sale a fondo corsa. Verificare spec",
        guastiTipici = "Guide/regolatore a cavetto rotti (vetro storto/bloccato), motore usurato, Hall che perde conteggio (one-touch e anti-pinch KO), necessità di re-inizializzazione dopo stacco batteria",
        comeDiagnosticare = "Misurare tensione al motore azionando; oscilloscopio sugli impulsi Hall; dopo interventi/batteria eseguire la RE-INIZIALIZZAZIONE dei finecorsa (spesso dimenticata); ispezione meccanica guide",
        fonteNote = "One-touch/anti-pinch che non funziona dopo stacco batteria = manca la re-inizializzazione, non un guasto. Fonti: OEM"
    ),
    Componente(
        id = "bcm-sensore-parcheggio",
        sistema = Sistema.BODY_COMPUTER,
        marche = listOf("generico", "Valeo", "Bosch"),
        nome = "Sensori di parcheggio (PDC, ultrasuoni)",
        cosaFa = "Rilevano la distanza dagli ostacoli in manovra emettendo il beep di prossimità",
        comeFunziona = "Trasduttori piezoelettrici a ultrasuoni che emettono un impulso e misurano il tempo dell'eco; gestiti da una centralina PDC dedicata (spesso su LIN)",
        tipoSegnale = "Impulso ultrasonico + eco; comunicazione sensore-centralina spesso su LIN",
        valoriPlausibili = "Alimentazione dal modulo; il dato utile è il tempo di volo dell'eco (distanza), non una tensione a multimetro. Verificare spec",
        guastiTipici = "Sensore ammaccato/verniciato male dopo carrozzeria (sordo → beep continuo all'accensione), acqua nel connettore, membrana danneggiata, guasto LIN. DTC per singolo sensore",
        comeDiagnosticare = "Scan tool per identificare QUALE sensore è in avaria; a motore acceso appoggiare il dito sul sensore per sentire il 'ticchettio' di funzionamento; ispezione verniciatura/urti; verificare LIN e alimentazione",
        fonteNote = "Dopo un intervento di carrozzeria un sensore verniciato male diventa 'sordo': causa comune di beep fisso. Fonti: Valeo"
    ),
    Componente(
        id = "bcm-motore-tergicristallo",
        sistema = Sistema.BODY_COMPUTER,
        marche = listOf("generico"),
        nome = "Motore tergicristallo + park switch",
        cosaFa = "Muove le spazzole e, tramite il park switch, riporta le spazzole a fine ciclo nella posizione di riposo",
        comeFunziona = "Motore DC con riduttore; un contatto di parcheggio (park switch) alimenta il motore fino a posizione di riposo anche dopo lo spegnimento del comando; velocità gestite da relè/BCM (a volte PWM)",
        tipoSegnale = "Alimentazione DC (2 velocità) + contatto park switch",
        valoriPlausibili = "~12V al motore in funzione; il park switch commuta a fine corsa; intermittenza gestita da BCM/relè. Verificare spec",
        guastiTipici = "Park switch ossidato (spazzole si fermano a metà vetro), motore/riduttore usurato, leverismi grippati, relè/BCM. Assorbimento alto se meccanismo duro",
        comeDiagnosticare = "Verificare tensione alle velocità; testare il park switch (le spazzole devono tornare a riposo); ispezione leverismi (spesso grippati); scan tool per funzioni gestite dal BCM",
        fonteNote = "Spazzole che si fermano a metà vetro = tipico park switch sporco/ossidato. Fonti: aa1car"
    ),
    Componente(
        id = "bcm-can-bus",
        sistema = Sistema.BODY_COMPUTER,
        marche = listOf("generico"),
        nome = "Rete CAN bus (bus dati)",
        cosaFa = "Collega le centraline per lo scambio dati (motore, ABS, BCM, quadro, ecc.)",
        comeFunziona = "Doppino intrecciato CAN-H/CAN-L con due resistenze di terminazione da 120Ω in parallelo (60Ω totali); i nodi comunicano a livelli differenziali",
        tipoSegnale = "Differenziale: a riposo CAN-H e CAN-L ~2,5V; nel dominante CAN-H sale ~3,5V e CAN-L scende ~1,5V",
        valoriPlausibili = "Resistenza totale rete a quadro spento ~60Ω (due terminazioni da 120Ω); livelli ~2,5V idle. Verificare topologia del modello",
        guastiTipici = "Corto CAN-H/CAN-L a massa/+/tra loro, terminazione mancante (120Ω anziché 60Ω), nodo che 'inonda' il bus, connettore. DTC U-family (comunicazione persa) multipli",
        comeDiagnosticare = "Ohmmetro tra CAN-H e CAN-L a quadro spento (deve dare ~60Ω; 120Ω = una terminazione persa; molto basso = corto); oscilloscopio a due tracce sui livelli; staccare nodi uno a uno per isolare quello guasto. DTC U multipli = sospetto rete/gateway",
        fonteNote = "~60Ω tra CAN-H e CAN-L è il primo test rapido della rete; codici U su più moduli puntano al bus/gateway, non a un singolo modulo. Fonti: Bosch, aa1car"
    ),
    Componente(
        id = "bcm-sensore-porta",
        sistema = Sistema.BODY_COMPUTER,
        marche = listOf("generico"),
        nome = "Interruttore porta (door ajar)",
        cosaFa = "Segnala porta aperta per plafoniera, spia porta aperta, allarme e logiche di cortesia",
        comeFunziona = "Micro-interruttore (spesso integrato nella serratura) che chiude a massa quando la porta è aperta",
        tipoSegnale = "Digitale on/off (di solito verso massa)",
        valoriPlausibili = "Contatto chiuso/aperto secondo lo stato porta; alimentazione model-specific. Verificare spec",
        guastiTipici = "Micro ossidato/bloccato (plafoniera sempre accesa o spia porta fissa, allarme spurio), cablaggio nel passaggio porta rotto",
        comeDiagnosticare = "Scan tool live data stato porte (individua quale è 'sempre aperta'); azionare a mano il micro nella serratura; continuità cablaggio nel soffietto porta",
        fonteNote = "Plafoniera sempre accesa o allarme spurio di notte = spesso un micro porta ossidato. Fonti: OEM"
    ),
    Componente(
        id = "clima-sensore-irraggiamento",
        sistema = Sistema.CLIMATIZZATORE,
        marche = listOf("generico"),
        nome = "Sensore irraggiamento solare (sun load)",
        cosaFa = "Misura l'intensità del sole per correggere automaticamente la temperatura/portata del clima automatico",
        comeFunziona = "Fotodiodo sul cruscotto; su clima bi-zona può avere due elementi (lato guida/passeggero)",
        tipoSegnale = "Analogico (corrente/tensione proporzionale alla luce) verso il modulo clima; alcuni su LIN",
        valoriPlausibili = "Segnale che cresce con l'irraggiamento; al buio ~minimo. Valori model-specific. Verificare spec",
        guastiTipici = "Sensore coperto/sporco, guasto elemento, connettore; clima che raffredda troppo/poco al sole. DTC clima",
        comeDiagnosticare = "Scan tool live data sun load: coprire e illuminare il sensore (torcia) e vedere il valore variare; verificare alimentazione/segnale; su bi-zona controllare entrambi gli elementi",
        fonteNote = "Test rapido: torcia sul sensore e osservare il live data cambiare. Fonti: OEM"
    ),
    Componente(
        id = "clima-sensore-qualita-aria",
        sistema = Sistema.CLIMATIZZATORE,
        marche = listOf("generico"),
        nome = "Sensore qualità aria (AQS)",
        cosaFa = "Rileva gas inquinanti esterni per chiudere automaticamente il ricircolo in galleria/traffico",
        comeFunziona = "Sensore a semiconduttore (ossidi metallici) sensibile a CO/NOx; segnala al modulo clima di attivare il ricircolo",
        tipoSegnale = "Analogico/frequenza o su bus verso il modulo clima",
        valoriPlausibili = "Il segnale varia con la concentrazione di gas; valori model-specific. Verificare spec",
        guastiTipici = "Deriva/invecchiamento dell'elemento, contaminazione, connettore; ricircolo che si attiva a sproposito o mai. DTC clima",
        comeDiagnosticare = "Scan tool live data AQS e stato ricircolo; prova con fonte di gas (gas di scarico vicino) per vedere la reazione; verificare alimentazione. Elemento che invecchia va sostituito",
        fonteNote = "L'elemento a semiconduttore invecchia e deriva: se il ricircolo impazzisce, valutare il sensore. Fonti: OEM"
    ),
    Componente(
        id = "clima-attuatore-ricircolo",
        sistema = Sistema.CLIMATIZZATORE,
        marche = listOf("generico"),
        nome = "Attuatore serranda ricircolo aria",
        cosaFa = "Commuta tra aria esterna e ricircolo interno muovendo la relativa serranda",
        comeFunziona = "Piccolo motore DC (o stepper) con feedback, comandato dal modulo clima; simile all'attuatore blend door ma per la presa d'aria",
        tipoSegnale = "Comando DC/PWM + eventuale feedback posizione; alcuni su LIN",
        valoriPlausibili = "~12V al motore in azionamento; feedback posizione dove presente. Verificare spec",
        guastiTipici = "Ingranaggi plastici rotti (click ricorrente), serranda inceppata, feedback usurato, calibrazione persa",
        comeDiagnosticare = "Scan tool active test e feedback; ascoltare il click; misurare comando; molti sistemi hanno la ricalibrazione attuatori clima",
        fonteNote = "Click ricorrente dietro il cruscotto = tipici ingranaggi attuatore rotti. Fonti: OEM"
    ),
    Componente(
        id = "clu-sensore-temp-esterna",
        sistema = Sistema.QUADRO_STRUMENTI,
        marche = listOf("generico"),
        nome = "Sensore temperatura esterna",
        cosaFa = "Misura la temperatura dell'aria esterna per display e allarme ghiaccio (e ingresso al clima)",
        comeFunziona = "Termistore NTC montato dietro il paraurti/specchietto; il quadro/clima applica filtri anti-calore da fermo",
        tipoSegnale = "Resistivo/analogico (tensione ratiometrica)",
        valoriPlausibili = "Curva NTC; da fermo il valore mostrato è filtrato (non scende subito col motore caldo). Verificare tabella",
        guastiTipici = "Deriva/apertura, posizione vicino a fonti di calore, connettore; temperatura esterna palesemente errata. DTC/quadro",
        comeDiagnosticare = "Misura resistenza a T nota vs tabella; live data vs termometro; considerare il filtro anti-calore (in marcia il valore si aggiorna). Ispezione posizione/connettore",
        fonteNote = "Da fermo il valore è volutamente filtrato: non è un guasto se non scende subito. Fonti: OEM"
    ),
    Componente(
        id = "clu-comandi-volante",
        sistema = Sistema.QUADRO_STRUMENTI,
        marche = listOf("generico"),
        nome = "Comandi al volante (pulsanti resistivi)",
        cosaFa = "Gestiscono radio, telefono, cruise, menu quadro dai pulsanti sulla razza del volante",
        comeFunziona = "Spesso una 'scala resistiva': ogni pulsante inserisce una resistenza diversa su un unico filo; il modulo legge la tensione e riconosce il tasto. Passano dal clockspring",
        tipoSegnale = "Analogico: tensione a gradini secondo il pulsante premuto (resistive ladder); alcuni su LIN",
        valoriPlausibili = "Ogni tasto = un valore di resistenza/tensione distinto; a riposo valore di riferimento. Valori model-specific. Verificare tabella",
        guastiTipici = "Contatti consumati (tasto che non risponde o ne attiva un altro), cablaggio nel clockspring, connettore. Un tasto 'incollato' blocca tutta la scala",
        comeDiagnosticare = "Misura la tensione/resistenza premendo i vari tasti e confronta con la tabella; scan tool dove leggibile; verificare il passaggio nel clockspring (rottura=perdita comandi). Un valore fisso = tasto in corto",
        fonteNote = "Un solo tasto in corto falsa l'intera scala resistiva: cercare il valore 'bloccato'. Fonti: aa1car"
    )
)
