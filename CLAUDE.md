# DiagMemo — CLAUDE.md

## Obiettivo del progetto
App Android per un tecnico diagnostico auto multimarca (priorità marche europee).
Allena la memoria su casi diagnostici e componenti motoristici con un sistema di
ripetizione dilazionata (spaced repetition), sullo stile di Anki ma con contenuto
tecnico automotive invece di flashcard generiche.

## Stato attuale del progetto
Nella cartella del progetto sono già presenti questi file, scritti in una sessione
precedente e da considerare punto di partenza, NON da riscrivere da zero:
- `MainActivity.kt` — prototipo UI Compose funzionante con 3 casi HARDCODED e un
  motore SM-2 semplificato (funzione `aggiornaCaso`). Da modificare per usare Room
  al posto della lista hardcoded.
- `db/Componente.kt`, `db/Caso.kt`, `db/ListConverter.kt`, `db/Dao.kt`,
  `db/AppDatabase.kt` — layer di persistenza Room già progettato. Riusa questo
  schema così com'è, non ridisegnarlo.
- `db/ComponentiSeed.kt` — lista `componentiSeed` con 31 `Componente` reali
  (body computer, airbag/SRS, quadro strumenti, climatizzatore, motore),
  pronta per essere inserita nel database. Vedi sezione "Contenuto seed" sotto.

## Stack e vincoli tecnici
- Kotlin + Jetpack Compose (Material3)
- Room per persistenza — usa KSP, non kapt, per il compilatore Room
- Package base: `com.roccoapps.diagmemo`
- Gradle 8.9 / AGP 8.5.2: versioni note funzionanti su altri progetti Kotlin/Compose
  dello stesso sviluppatore (in passato ci sono stati problemi di build con altre
  combinazioni) — usa queste salvo conflitti reali con l'SDK installato
- Coroutines per le query Room (Flow)

## Cosa deve fare questa iterazione
1. Aggiungere Room al progetto (dipendenze in `app/build.gradle.kts`:
   `room-runtime`, `room-ktx`, `ksp` per `room-compiler`, `kotlinx-coroutines-android`)
2. Creare un `ViewModel` che espone la coda "da ripassare oggi" (query
   `daRipassareOggi` su entrambi i DAO, uniti in un'unica lista di elementi
   ripassabili) e i metodi per aggiornare un elemento dopo l'autovalutazione.
   IMPORTANTE: `Caso` e `Componente` hanno campi diversi (uno ha sintomo/
   checklist/parametri/causaProbabile/note, l'altro ha nome/cosaFa/comeFunziona/
   tipoSegnale/valoriPlausibili/guastiTipici/comeDiagnosticare/fonteNote) e non
   vanno mostrati con la stessa struttura a caso. Crea un wrapper — es. una
   sealed class `RipassoItem` con due varianti `DaCaso(caso: Caso)` e
   `DaComponente(componente: Componente)` — che espone un'interfaccia comune per
   la UI: `titolo` (per Caso: marca + sistema; per Componente: nome + sistema),
   `domanda` (per Caso: sintomo; per Componente: nome del componente, la domanda
   è "cosa sai di questo componente?"), `campiRisposta: List<Pair<String,String>>`
   (per Caso: checklist come singolo campo elenco + parametri + causaProbabile +
   note; per Componente: cosaFa + comeFunziona + tipoSegnale + valoriPlausibili
   + guastiTipici + comeDiagnosticare + fonteNote), più i campi di scheduling
   comuni (easeFactor/intervalDays/repetitions/nextReviewEpochDay) per poter
   chiamare l'update sul DAO giusto internamente.
3. Modificare `MainActivity.kt`/i Composable per leggere `RipassoItem` dal
   `ViewModel` invece che dalla lista hardcoded `casiEsempio`, mantenendo lo
   stesso flusso UI già implementato (mostra `titolo`/`domanda` → "Mostra
   risposta" → itera su `campiRisposta` mostrando label e valore → 4 pulsanti
   autovalutazione Di nuovo/Difficile/Buono/Facile → schermata riepilogo con
   prossimo intervallo). La UI non deve avere `if (caso) ... else (componente)`
   sparsi nei Composable: tutta la logica di adattamento vive nel wrapper.
4. Implementare un seed: al primo avvio (DB vuoto, verifica con `conteggio()`),
   inserire i 3 casi reali elencati sotto in "Contenuto seed". Non duplicare il
   seed ai riavvii successivi.
5. La logica SM-2 (funzione `aggiornaCaso` nel prototipo) va portata cosi:
   - qualità 0 ("Di nuovo") → repetitions = 0, intervalDays = 1
   - qualità 1-3 → repetitions += 1; intervalDays: 1a rip.=1, 2a rip.=3, dalla 3a
     in poi = round(intervalDays * easeFactor)
   - easeFactor += 0.1 - (3-qualità) * (0.08 + (3-qualità) * 0.02), con minimo 1.3
   - il "prossimo ripasso" va salvato come data reale (epoch day) sommando
     intervalDays al giorno corrente, non solo come numero relativo come nel
     prototipo
6. IMPORTANTE — schermata "Nuovo caso": la libreria deve poter crescere in
   continuo dal lavoro reale dell'utente, non restare ferma ai 3 casi seed.
   Aggiungi una seconda schermata raggiungibile con una semplice navigazione a
   due stati (bottone/tab "Ripassa" / "Nuovo caso" — non serve Navigation
   Compose per un'app così piccola, basta uno state a livello di `DiagMemoApp`)
   con un form che raccoglie: tipo (radio: guasto ricorrente/richiamo), sistema
   (dropdown sui valori di `Sistema.*`), marca, sintomo, checklist (campo
   multilinea, una voce per riga, split su `\n` per popolare la List<String>),
   parametri, causa probabile, note. Il pulsante "Salva" crea un `Caso` con id
   generato (es. UUID), `nextReviewEpochDay` = oggi (disponibile per il ripasso
   da subito), lo inserisce con il DAO e torna alla schermata di ripasso.

## Contenuto seed (3 casi reali, da inserire nella tabella `casi`)

**Caso 1 — id: fap-dpf-pressione**
- tipo: GUASTO_RICORRENTE, sistema: MOTORE, marca: "Diesel MultiJet / dCi (generico)"
- sintomo: "Spia MIL/FAP accesa, limp mode (risposta lenta all'acceleratore), rigenerazioni molto ravvicinate"
- checklist: ["Leggere i DTC memorizzati (famiglia P2452/P2453/P2455/P2458)", "Verificare la pressione differenziale al minimo e in accelerata", "Controllare l'integrità delle tubazioni pneumatiche del sensore prima di sospettarlo guasto", "Controllare km dall'ultima rigenerazione e % intasamento stimato dalla centralina", "Se la rigenerazione forzata non abbassa la pressione, sospettare filtro fisicamente ostruito"]
- parametri: "Filtro pulito: pressione differenziale sotto ~200 mbar (0,2 bar). Segnale: variazione max ~0,5V al minimo tra stato pulito/sporco (indicativo, verificare scheda motore specifica)"
- causaProbabile: "Distinguere tra: guasto elettrico sensore, tubazioni ostruite/danneggiate, filtro fisicamente saturo"
- note: "Un codice errore non indica sempre sensore guasto — spesso è un problema meccanico ai tubi"

**Caso 2 — id: distribuzione-tendicatena**
- tipo: RICHIAMO_UFFICIALE, sistema: TELAIO, marca: "Fiat/Stellantis (vari modelli, richiamo ufficiale)"
- sintomo: "Rumore anomalo dalla zona distribuzione, rischio rottura catena"
- checklist: ["Verificare se il VIN rientra nella campagna di richiamo specifica", "Controllo visivo/uditivo del pattino tendicatena", "Se rientra in campagna: sostituzione preventiva anche in assenza di rumore"]
- parametri: "N/D — intervento su indicazione bollettino, non su soglia di parametro"
- causaProbabile: "Usura prematura del pattino tendicatena con conseguente danneggiamento catena/motore"
- note: "Richiamo di sicurezza, non guasto ricorrente generico: verificare sempre l'albo ufficiale per VIN"

**Caso 3 — id: egr-dci-bloccata**
- tipo: GUASTO_RICORRENTE, sistema: MOTORE, marca: "Renault dCi (Clio/Megane/Modus e affini)"
- sintomo: "Fumo nero in accelerazione (EGR bloccata aperta) oppure calo prestazioni (EGR bloccata chiusa) — spesso scambiato per guasto debimetro"
- checklist: ["Leggere DTC famiglia P0400-P0409 prima di sostituire il debimetro", "Verificare tensione uscita sensore posizione EGR vs comando centralina", "Controllare condotti/collettore per ostruzioni a valle della valvola", "Verificare anche elettrovalvola turbo/wastegate (P0045/P2263): sintomi simili all'EGR ma codici diversi", "Dopo sostituzione EGR: eseguire apprendimento del nuovo componente con strumento diagnostico"]
- parametri: "Tensione posizione base (valvola chiusa) non fissa — autoadattativa per centralina, verificare in tempo reale"
- causaProbabile: "Da distinguere tra: valvola EGR sporca/guasta, elettrovalvola turbo, sensore pressione collettore"
- note: "Errore comune: dare la colpa al debimetro quando il problema è l'EGR"

## Contenuto seed (31 componenti reali, da inserire nella tabella `componenti`)

I 31 `Componente` sono già pronti come lista Kotlin `componentiSeed` dentro
`db/ComponentiSeed.kt` (body computer, airbag/SRS, quadro strumenti,
climatizzatore, motore — vedi il file per i contenuti completi). Al primo
avvio, se `componenteDao().conteggio()` è 0, inserisci `componentiSeed` con
`componenteDao().insertAll(componentiSeed)`, con la stessa logica "una sola
volta" già descritta per i 3 casi.

## Test richiesti (obbligatori prima di considerare il lavoro finito)
1. Unit test sulla funzione di scheduling SM-2:
   - qualità 0 azzera repetitions e porta intervalDays a 1 indipendentemente
     dallo stato precedente
   - easeFactor non scende mai sotto 1.3 anche con valutazioni basse ripetute
   - una sequenza di valutazioni "Buono" (qualità 2) produce intervalli crescenti
     (1 → 3 → maggiore di 3)
2. Test che il seed dei 3 casi avvenga una sola volta: al secondo avvio simulato
   (DB già popolato) `conteggio()` deve restare 3, non diventare 6
2b. Stesso test per i componenti: al primo avvio `componenteDao().conteggio()`
   deve diventare 31 (dimensione di `componentiSeed`), e restare 31 — non 62 —
   al secondo avvio simulato
2c. Test che la coda unificata del `ViewModel` contenga sia `RipassoItem.DaCaso`
   che `RipassoItem.DaComponente` dopo il seed di entrambe le tabelle (non solo
   uno dei due tipi)
3. Se il tempo/setup lo consente, un test Compose base che verifichi che il
   pulsante "Mostra risposta" riveli checklist/parametri e che i 4 pulsanti di
   valutazione siano presenti dopo la rivelazione
4. Test che salvare un caso dal form "Nuovo caso" lo renda immediatamente
   disponibile in `daRipassareOggi()` (nextReviewEpochDay = oggi) e che la
   checklist multilinea venga splittata correttamente in una List<String> con
   una voce per riga

## Criterio di completamento
Il lavoro è finito quando, in ordine:
1. `./gradlew assembleDebug` completa senza errori
2. `./gradlew test` passa (tutti i test del punto precedente verdi)
3. L'APK di debug si installa su un device/emulatore connesso e il flusso
   sintomo/domanda → mostra risposta → autovalutazione → riepilogo funziona
   end-to-end sia sui 3 casi seed sia sui 31 componenti seed, senza crash

Se qualche test fallisce o la build non passa, correggi e ripeti finché non è
tutto verde — non consegnare codice che non compila o con test rossi.

## Roadmap successiva (fuori scope per questa iterazione, solo per contesto)
- Ampliare ulteriormente `componentiSeed` con altri sistemi/componenti (il
  report di ricerca originale suggerisce di puntare a ≥60 componenti)
- Estendere il form "Nuovo caso" anche alla modifica di casi esistenti e
  all'inserimento di nuovi `Componente`
- Notifiche giornaliere per il ripasso
- Banner di sicurezza dedicato per i componenti di sistema AIRBAG (attualmente
  l'avviso di sicurezza è solo testuale dentro `comeDiagnosticare`/`fonteNote`
  di ogni componente airbag — andrebbe reso visivamente distinto in UI)
