package com.roccoapps.diagmemo.db

// Lotto "TELAIO / sospensioni".
// Valori numerici INDICATIVI: verificare sempre la scheda OEM del modello.
val componentiSeedTelaio = listOf(
    Componente(
        id = "tel-sensore-altezza",
        sistema = Sistema.TELAIO,
        marche = listOf("generico", "sospensioni pneumatiche/adaptive"),
        nome = "Sensore altezza assetto (ride height)",
        cosaFa = "Misura l'altezza del corpo vettura rispetto alle ruote per sospensioni pneumatiche/adattive e per il livellamento fari",
        comeFunziona = "Sensore rotativo (Hall/potenziometro) collegato a un braccetto sul triangolo sospensione",
        tipoSegnale = "Analogico (o su bus) proporzionale all'angolo del braccetto",
        valoriPlausibili = "Tensione/valore proporzionale all'altezza; a veicolo in assetto un valore di riferimento. Valori model-specific. Verificare spec",
        guastiTipici = "Braccetto/leva rotti, sensore derivato, corrosione connettore (sotto vettura), calibrazione persa. DTC livellamento/assetto, fari che puntano male",
        comeDiagnosticare = "Scan tool live data altezze 4 angoli; muovere/sollevare l'angolo e vedere il valore variare; dopo interventi/geometria eseguire la CALIBRAZIONE assetto; ispezione braccetti e connettori",
        fonteNote = "Dopo assetto/sostituzioni serve la calibrazione dei sensori altezza (assetto e fari). Fonti: OEM"
    ),
    Componente(
        id = "tel-ammortizzatore-pilotato",
        sistema = Sistema.TELAIO,
        marche = listOf("generico", "CDC", "MagneRide", "DCC"),
        nome = "Ammortizzatore a smorzamento variabile",
        cosaFa = "Varia in tempo reale la durezza dello smorzamento per comfort/tenuta (sospensioni adattive)",
        comeFunziona = "Elettrovalvola nell'ammortizzatore (o fluido magnetoreologico, MagneRide) comandata dalla centralina in base a sensori accelerazione/altezza/sterzo",
        tipoSegnale = "Comando in corrente (PWM) alla valvola/bobina dell'ammortizzatore",
        valoriPlausibili = "Resistenza bobina indicativa model-specific; corrente variabile col profilo di smorzamento. Verificare spec",
        guastiTipici = "Bobina/valvola aperta o in corto, trafilamento, cablaggio all'angolo ruota (flessioni), centralina. DTC per singolo attuatore, assetto in modalità di sicurezza (duro)",
        comeDiagnosticare = "Scan tool DTC per singolo angolo + active test (variazione smorzamento); resistenza bobina; ispezione cablaggio in prossimità ruota. In avaria il sistema va di solito in 'fail-safe' rigido",
        fonteNote = "In avaria le sospensioni adattive restano in modalità rigida di sicurezza: DTC indica l'angolo. Fonti: OEM"
    ),
    Componente(
        id = "tel-compressore-pneumatico",
        sistema = Sistema.TELAIO,
        marche = listOf("generico", "Air suspension"),
        nome = "Compressore sospensioni pneumatiche",
        cosaFa = "Genera l'aria compressa per gonfiare i soffietti e mantenere/regolare l'assetto",
        comeFunziona = "Compressore elettrico con essiccatore, comandato via relè dalla centralina air suspension; valvola di scarico integrata",
        tipoSegnale = "Alimentazione via relè + comando centralina; sensori pressione/altezza in retroazione",
        valoriPlausibili = "Assorbimento elevato; tempo di riempimento monitorato (troppo lungo = perdita). Valori model-specific. Verificare spec",
        guastiTipici = "Compressore usurato per compensare perdite dai soffietti (si brucia), essiccatore saturo (umidità→gelo), relè, perdite. DTC compressore/tempo riempimento",
        comeDiagnosticare = "PRIMA cercare le perdite dai soffietti/raccordi (acqua saponata): un compressore che 'muore' spesso lavora troppo per perdite; scan tool tempi di riempimento e pressioni; assorbimento compressore",
        fonteNote = "Il compressore si brucia inseguendo perdite ai soffietti: risolvere le perdite prima di sostituirlo. Fonti: OEM"
    ),
    Componente(
        id = "tel-valvole-air",
        sistema = Sistema.TELAIO,
        marche = listOf("generico", "Air suspension"),
        nome = "Blocco valvole sospensioni pneumatiche",
        cosaFa = "Distribuisce l'aria ai singoli soffietti per alzare/abbassare ciascun angolo e mantenere l'assetto",
        comeFunziona = "Elettrovalvole comandate dalla centralina in base ai sensori altezza/pressione",
        tipoSegnale = "Comando elettrovalvole (on/off) dalla centralina",
        valoriPlausibili = "Resistenza elettrovalvole model-specific; verificare più con active test. Verificare spec",
        guastiTipici = "Valvola bloccata/perde (angolo che si abbassa da fermo), guarnizioni, umidità/gelo, connettore. DTC assetto/perdita",
        comeDiagnosticare = "Scan tool active test valvole + monitor perdite per angolo; individuare l'angolo che scende; test tenuta; correlare con essiccatore/umidità",
        fonteNote = "Un solo angolo che si abbassa da fermo = valvola o soffietto di quell'angolo. Fonti: OEM"
    ),
    Componente(
        id = "tel-accelerometro-sospensione",
        sistema = Sistema.TELAIO,
        marche = listOf("generico", "adaptive"),
        nome = "Accelerometro sospensione (body/wheel)",
        cosaFa = "Misura le accelerazioni verticali di carrozzeria e ruote per pilotare in tempo reale gli ammortizzatori adattivi",
        comeFunziona = "Accelerometri MEMS su carrozzeria e/o montanti ruota; dati alla centralina sospensioni",
        tipoSegnale = "Analogico o su bus verso la centralina",
        valoriPlausibili = "A veicolo fermo ~valore di riposo; variano in marcia. Valori model-specific. Verificare spec",
        guastiTipici = "Guasto sensore, fissaggio allentato, cablaggio all'angolo ruota, connettore. DTC sospensioni adattive",
        comeDiagnosticare = "Scan tool DTC e live data a fermo (valori di riposo) e in marcia; verificare fissaggio e cablaggio; il sistema va in fail-safe rigido in avaria",
        fonteNote = "Fissaggio/cablaggio all'angolo ruota sono i punti deboli (vibrazioni/sale). Fonti: OEM"
    ),
    Componente(
        id = "tel-supporto-motore-attivo",
        sistema = Sistema.TELAIO,
        marche = listOf("generico", "premium"),
        nome = "Supporto motore idraulico/attivo",
        cosaFa = "Smorza le vibrazioni del motore variando la rigidità del supporto (idraulico a controllo vuoto o elettromagnetico attivo)",
        comeFunziona = "Supporto idraulico con elettrovalvola a vuoto/solenoide, o attuatore attivo controelettromagnetico, comandato dalla ECU secondo giri/carico",
        tipoSegnale = "Comando elettrovalvola/solenoide (on/off o PWM) dalla ECU",
        valoriPlausibili = "Resistenza solenoide/valvola model-specific; commuta a certi regimi (es. al minimo). Verificare spec",
        guastiTipici = "Membrana idraulica lacerata (vibrazioni al minimo), elettrovalvola/vuoto, cablaggio. Vibrazioni percepite in abitacolo",
        comeDiagnosticare = "Scan tool active test del supporto (variazione vibrazione al minimo); verificare vuoto/comando elettrico; ispezione perdite del supporto idraulico",
        fonteNote = "Vibrazioni al minimo che cambiano attivando il supporto = diagnosi confermata. Fonti: OEM"
    ),
    Componente(
        id = "tel-barra-antirollio-attiva",
        sistema = Sistema.TELAIO,
        marche = listOf("generico", "premium SUV"),
        nome = "Barra antirollio attiva (attuatore anti-roll)",
        cosaFa = "Riduce il rollio in curva variando attivamente la rigidezza/torsione della barra stabilizzatrice",
        comeFunziona = "Attuatore idraulico (con valvole) o elettromeccanico (motore + riduttore, spesso 48V) che torce la barra su comando ESP/centralina",
        tipoSegnale = "Comando idraulico/elettrico dalla centralina in base a sterzo/imbardata/velocità",
        valoriPlausibili = "Sistemi idraulici ad alta pressione o elettrici 48V; valori model-specific. ATTENZIONE ad alta pressione/48V. Verificare spec",
        guastiTipici = "Attuatore/valvole, perdite idrauliche, motore/riduttore, sensori correlati, comunicazione. DTC roll control, rollio eccessivo",
        comeDiagnosticare = "Scan tool DTC e active test; verificare pressione idraulica o alimentazione 48V secondo tipo; seguire procedure OEM (alta pressione/48V). Correlare con sensori sterzo/imbardata",
        fonteNote = "Sistemi ad alta pressione o 48V: attenersi alle procedure di sicurezza OEM. Fonti: OEM"
    )
)
