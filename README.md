# DiagMemo

App Android per allenare la memoria su **casi diagnostici** e **componenti auto**
con ripetizione dilazionata (spaced repetition, stile Anki) e contenuto tecnico
automotive multimarca.

- **Ripassa** — coda del giorno con autovalutazione (algoritmo SM-2 semplificato).
- **Catalogo** — oltre 150 componenti in 16 categorie, con ricerca per testo
  (anche codici DTC) e filtro per sistema.
- **Nuovo caso** — aggiungi i tuoi casi reali, subito disponibili al ripasso.
- **Ascolto vocale** — leggi *o* ascolta: la modalità "Ascolta in sequenza" legge
  ad alta voce un elemento dopo l'altro, a mani libere, per studiare solo ascoltando.
- **Avvisi di sicurezza** — banner dedicato per sistemi pericolosi (Airbag/SRS, Alta
  Tensione ibrido/EV).
- **Autoaggiornamento** — l'app controlla le GitHub Releases e, se c'è una versione
  nuova, la scarica e la installa dal pulsante *Aggiorna*.

## Stack
Kotlin · Jetpack Compose (Material3) · Room (KSP) · Coroutines/Flow ·
Gradle 8.9 / AGP 8.5.2 · minSdk 26 / targetSdk 34 · JVM 17.

## Build locale
```bash
# JAVA_HOME su un JDK 17 (qui il JBR)
export JAVA_HOME="C:/Users/admin/.jdks/jbr-17.0.14"
./gradlew assembleDebug test
```
> Nota: su questa postazione l'antivirus intercetta il TLS; `gradle.properties`
> contiene `-Djavax.net.ssl.trustStoreType=WINDOWS-ROOT` per farlo funzionare.
> Su Linux/CI quel parametro viene rimosso automaticamente dalla workflow.

## Firma
Gli APK sono firmati con una chiave dedicata (`app/diagmemo.keystore`). La chiave
**non è versionata** (il repo è pubblico): resta solo sul PC e, in forma cifrata,
come **GitHub secret** `DIAGMEMO_KEYSTORE_B64` usato dalla CI. Usando sempre lo
stesso keystore, ogni build — sul PC o su GitHub Actions — ha lo **stesso
certificato**: condizione necessaria perché l'autoaggiornamento possa installarsi
sopra la versione precedente (e perché nessun altro possa firmare un falso
"aggiornamento" con la tua identità).

### Impostare il secret di firma (una volta sola)
```bash
# genera la versione base64 del keystore e caricala come secret del repo
base64 -w0 app/diagmemo.keystore > keystore.b64
gh secret set DIAGMEMO_KEYSTORE_B64 < keystore.b64
rm keystore.b64
```

## Pubblicare una nuova versione (genera l'autoaggiornamento)
1. Alza la versione in `app/build.gradle.kts`:
   `versionCode` (+1) e `versionName` (es. `1.1.0`).
2. Commit e push.
3. Crea e pubblica il tag corrispondente:
   ```bash
   git tag v1.1.0
   git push origin v1.1.0
   ```
4. La workflow **Release APK** builda l'APK firmato e crea la GitHub Release con
   l'APK allegato. Entro poco le app installate vedranno l'aggiornamento.

## Primo utilizzo dell'autoaggiornamento
La prima volta installa l'APK dalla pagina *Releases* di GitHub (o build locale).
Da lì in poi gli aggiornamenti arrivano in-app. Android chiederà una volta di
consentire "installa app sconosciute" per DiagMemo: è normale per le app fuori dal
Play Store.
