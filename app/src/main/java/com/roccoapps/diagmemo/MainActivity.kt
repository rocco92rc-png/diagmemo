package com.roccoapps.diagmemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.roccoapps.diagmemo.data.Catalogo
import com.roccoapps.diagmemo.db.Componente
import com.roccoapps.diagmemo.db.Sistema
import com.roccoapps.diagmemo.db.TipoCaso
import com.roccoapps.diagmemo.domain.RipassoItem
import com.roccoapps.diagmemo.domain.Scheduler
import com.roccoapps.diagmemo.ui.DiagMemoViewModel
import com.roccoapps.diagmemo.ui.LettoreVocale
import com.roccoapps.diagmemo.ui.StatoAggiornamento
import kotlinx.coroutines.delay
import java.time.LocalDate

// ============================================================
// UI Compose collegata al ViewModel/Room.
// Tutta la logica di adattamento Caso/Componente vive in RipassoItem:
// i Composable non hanno rami "if (caso) ... else (componente)".
// ============================================================

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    DiagMemoApp()
                }
            }
        }
    }
}

private enum class Schermata { RIPASSA, CATALOGO, NUOVO_CASO }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiagMemoApp(vm: DiagMemoViewModel = viewModel()) {
    val coda by vm.coda.collectAsStateWithLifecycle()
    val catalogo by vm.catalogo.collectAsStateWithLifecycle()
    val statoAgg by vm.aggiornamento.collectAsStateWithLifecycle()
    var schermata by rememberSaveable { mutableStateOf(Schermata.RIPASSA) }

    // Lettore vocale condiviso: creato una volta, chiuso quando l'app esce.
    val context = LocalContext.current
    val lettore = remember { LettoreVocale(context) }
    DisposableEffect(Unit) { onDispose { lettore.chiudi() } }

    // Controllo automatico (silenzioso) degli aggiornamenti all'avvio.
    LaunchedEffect(Unit) { vm.controllaAggiornamenti(silenzioso = true) }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("DiagMemo — allenamento diagnosi") },
                    actions = {
                        TextButton(onClick = { vm.controllaAggiornamenti(silenzioso = false) }) {
                            Text("Aggiorna")
                        }
                    }
                )
                TabRow(selectedTabIndex = schermata.ordinal) {
                    Tab(
                        selected = schermata == Schermata.RIPASSA,
                        onClick = { schermata = Schermata.RIPASSA },
                        text = { Text("Ripassa") }
                    )
                    Tab(
                        selected = schermata == Schermata.CATALOGO,
                        onClick = { schermata = Schermata.CATALOGO },
                        text = { Text("Catalogo") }
                    )
                    Tab(
                        selected = schermata == Schermata.NUOVO_CASO,
                        onClick = { schermata = Schermata.NUOVO_CASO },
                        text = { Text("Nuovo caso") }
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (schermata) {
                Schermata.RIPASSA -> RipassaScreen(
                    items = coda,
                    lettore = lettore,
                    onValuta = { item, qualita -> vm.valuta(item, qualita) }
                )
                Schermata.CATALOGO -> CatalogoScreen(componenti = catalogo, lettore = lettore)
                Schermata.NUOVO_CASO -> NuovoCasoScreen(
                    onSalva = { tipo, sistema, marca, sintomo, checklist, parametri, causa, note ->
                        vm.salvaNuovoCaso(tipo, sistema, marca, sintomo, checklist, parametri, causa, note)
                        schermata = Schermata.RIPASSA
                    }
                )
            }
        }
    }

    AggiornamentoUi(
        stato = statoAgg,
        onScarica = { vm.scaricaEInstalla(it) },
        onChiudi = { vm.chiudiAggiornamento() }
    )
}

// ---------- Dialoghi di autoaggiornamento ----------

@Composable
private fun AggiornamentoUi(
    stato: StatoAggiornamento,
    onScarica: (StatoAggiornamento.Disponibile) -> Unit,
    onChiudi: () -> Unit
) {
    when (stato) {
        StatoAggiornamento.Inattivo -> Unit

        StatoAggiornamento.Controllo -> AlertDialog(
            onDismissRequest = {},
            confirmButton = {},
            title = { Text("Controllo aggiornamenti") },
            text = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(12.dp))
                    Text("Sto controllando su GitHub…")
                }
            }
        )

        is StatoAggiornamento.Disponibile -> AlertDialog(
            onDismissRequest = onChiudi,
            title = { Text("Nuova versione ${stato.versione}") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text("È disponibile un aggiornamento. Vuoi scaricarlo e installarlo ora?")
                    Spacer(Modifier.height(8.dp))
                    Text("Novità:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                    Text(stato.note, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = { TextButton(onClick = { onScarica(stato) }) { Text("Aggiorna ora") } },
            dismissButton = { TextButton(onClick = onChiudi) { Text("Più tardi") } }
        )

        is StatoAggiornamento.Scaricamento -> AlertDialog(
            onDismissRequest = {},
            confirmButton = {},
            title = { Text("Scaricamento in corso") },
            text = {
                Column {
                    if (stato.percentuale > 0) {
                        LinearProgressIndicator(
                            progress = { stato.percentuale / 100f },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("${stato.percentuale}%")
                    } else {
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                        Text("Scaricamento…")
                    }
                }
            }
        )

        StatoAggiornamento.GiaAggiornato -> AlertDialog(
            onDismissRequest = onChiudi,
            title = { Text("Tutto aggiornato") },
            text = { Text("Hai già l'ultima versione dell'app.") },
            confirmButton = { TextButton(onClick = onChiudi) { Text("OK") } }
        )

        is StatoAggiornamento.Errore -> AlertDialog(
            onDismissRequest = onChiudi,
            title = { Text("Controllo non riuscito") },
            text = { Text(stato.messaggio) },
            confirmButton = { TextButton(onClick = onChiudi) { Text("OK") } }
        )
    }
}

// ---------- Schermata di ripasso ----------

@Composable
fun RipassaScreen(
    items: List<RipassoItem>,
    lettore: LettoreVocale,
    onValuta: (RipassoItem, Int) -> Unit
) {
    val oggi = remember { LocalDate.now().toEpochDay() }

    // Snapshot della coda per la sessione corrente: catturato appena non è vuota
    // (il seed iniziale popola la coda in modo asincrono).
    var sessione by remember { mutableStateOf<List<RipassoItem>?>(null) }
    LaunchedEffect(items) {
        if (sessione == null && items.isNotEmpty()) sessione = items
    }

    var indice by remember { mutableStateOf(0) }
    var rivelata by remember { mutableStateOf(false) }
    var ascoltoAttivo by remember { mutableStateOf(false) }
    var segnaleAvanza by remember { mutableStateOf(0) }
    val risultati = remember { mutableStateListOf<Pair<String, Int>>() }

    val corrente = sessione?.getOrNull(indice)

    // Ferma la voce quando si lascia la schermata di ripasso.
    DisposableEffect(Unit) { onDispose { lettore.ferma() } }

    // Ascolto in sequenza: legge l'elemento corrente (con risposta) e, a lettura
    // finita, segnala che si può passare al prossimo.
    LaunchedEffect(indice, ascoltoAttivo, lettore.pronto) {
        if (ascoltoAttivo && corrente != null && lettore.pronto) {
            rivelata = true
            lettore.parla(corrente.frasiVocali(includiRisposta = true)) { segnaleAvanza++ }
        }
    }
    // Pausa breve tra un elemento e il successivo, poi avanza.
    LaunchedEffect(segnaleAvanza) {
        if (segnaleAvanza > 0 && ascoltoAttivo) {
            delay(1500)
            if (ascoltoAttivo) {
                rivelata = false
                indice++ // oltre l'ultimo → schermata di riepilogo, l'ascolto si spegne sotto
            }
        }
    }
    // Se la sessione finisce, spegne l'ascolto.
    LaunchedEffect(corrente == null) {
        if (corrente == null) { ascoltoAttivo = false; lettore.ferma() }
    }

    when {
        sessione == null ->
            MessaggioCentrale("Nessun elemento da ripassare oggi. Ottimo lavoro!")

        corrente == null ->
            RiepilogoScreen(risultati)

        else -> Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                "${indice + 1} / ${sessione!!.size}",
                style = MaterialTheme.typography.labelMedium
            )
            Spacer(Modifier.height(4.dp))

            // Controlli di lettura/ascolto
            BarraAscolto(
                lettore = lettore,
                ascoltoAttivo = ascoltoAttivo,
                onToggleAscolto = {
                    ascoltoAttivo = !ascoltoAttivo
                    if (!ascoltoAttivo) lettore.ferma()
                },
                onLeggiUna = {
                    lettore.parla(corrente.frasiVocali(includiRisposta = rivelata)) {}
                }
            )
            Spacer(Modifier.height(8.dp))

            Text(
                corrente.titolo,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            corrente.avvisoSicurezza?.let { BannerSicurezza(it) }
            Spacer(Modifier.height(12.dp))
            Text(corrente.etichettaDomanda + ":", fontWeight = FontWeight.Bold)
            Text(corrente.domanda)
            Spacer(Modifier.height(16.dp))

            if (!rivelata) {
                Button(onClick = { rivelata = true }) { Text("Mostra risposta") }
            } else {
                corrente.campiRisposta.forEach { (label, valore) ->
                    Text("$label:", fontWeight = FontWeight.Bold)
                    Text(valore)
                    Spacer(Modifier.height(8.dp))
                }
                Spacer(Modifier.height(8.dp))
                Text("Quanto la ricordavi bene?", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PulsanteValutazione("Di nuovo", 0, corrente, oggi, onValuta, risultati) {
                            rivelata = false; indice++
                        }
                        PulsanteValutazione("Difficile", 1, corrente, oggi, onValuta, risultati) {
                            rivelata = false; indice++
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PulsanteValutazione("Buono", 2, corrente, oggi, onValuta, risultati) {
                            rivelata = false; indice++
                        }
                        PulsanteValutazione("Facile", 3, corrente, oggi, onValuta, risultati) {
                            rivelata = false; indice++
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RowScope.PulsanteValutazione(
    label: String,
    qualita: Int,
    item: RipassoItem,
    oggi: Long,
    onValuta: (RipassoItem, Int) -> Unit,
    risultati: MutableList<Pair<String, Int>>,
    avanza: () -> Unit
) {
    Button(
        modifier = Modifier.weight(1f),
        onClick = {
            val prossimoIntervallo = Scheduler.valuta(item.stato, qualita, oggi).intervalDays
            risultati.add(item.titolo to prossimoIntervallo)
            onValuta(item, qualita)
            avanza()
        }
    ) { Text(label) }
}

@Composable
private fun BarraAscolto(
    lettore: LettoreVocale,
    ascoltoAttivo: Boolean,
    onToggleAscolto: () -> Unit,
    onLeggiUna: () -> Unit
) {
    Column {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onToggleAscolto, enabled = lettore.pronto) {
                Text(if (ascoltoAttivo) "⏹ Ferma ascolto" else "▶ Ascolta in sequenza")
            }
            OutlinedButton(onClick = onLeggiUna, enabled = lettore.pronto && !ascoltoAttivo) {
                Text("🔊 Leggi")
            }
        }
        when {
            !lettore.pronto ->
                Text("Inizializzazione voce…", style = MaterialTheme.typography.labelSmall)
            lettore.italianoMancante ->
                Text(
                    "Voce italiana non trovata: installala dalle impostazioni TTS del telefono.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error
                )
        }
    }
}

@Composable
fun RiepilogoScreen(risultati: List<Pair<String, Int>>) {
    Column(
        modifier = Modifier
            .padding(24.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text("Sessione completata", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(16.dp))
        risultati.forEach { (titolo, giorni) ->
            Text("$titolo: prossimo ripasso tra $giorni giorn${if (giorni == 1) "o" else "i"}")
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun MessaggioCentrale(testo: String) {
    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Text(testo, style = MaterialTheme.typography.titleMedium)
    }
}

// ---------- Schermata "Catalogo" (consultazione) ----------

private fun etichettaSistema(s: String): String = when (s) {
    Sistema.MOTORE -> "Motore"
    Sistema.TELAIO -> "Telaio"
    Sistema.BODY_COMPUTER -> "Body computer"
    Sistema.AIRBAG -> "Airbag/SRS"
    Sistema.QUADRO_STRUMENTI -> "Quadro strumenti"
    Sistema.CLIMATIZZATORE -> "Climatizzatore"
    Sistema.ABS_ESP -> "ABS/ESP"
    Sistema.EMISSIONI -> "Emissioni"
    Sistema.RAFFREDDAMENTO -> "Raffreddamento"
    Sistema.RICARICA_AVVIAMENTO -> "Ricarica/Avviamento"
    Sistema.STERZO -> "Sterzo"
    Sistema.TRASMISSIONE -> "Trasmissione"
    Sistema.ILLUMINAZIONE -> "Illuminazione"
    Sistema.ADAS -> "ADAS"
    Sistema.IBRIDO_EV -> "Ibrido/EV (HV)"
    Sistema.RETE -> "Rete/Diagnosi"
    else -> s
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogoScreen(componenti: List<Componente>, lettore: LettoreVocale) {
    var query by rememberSaveable { mutableStateOf("") }
    var sistemaSel by rememberSaveable { mutableStateOf<String?>(null) }
    var espansoId by rememberSaveable { mutableStateOf<String?>(null) }

    val sistemi = listOf(
        Sistema.MOTORE, Sistema.EMISSIONI, Sistema.RAFFREDDAMENTO, Sistema.RICARICA_AVVIAMENTO,
        Sistema.TRASMISSIONE, Sistema.STERZO, Sistema.TELAIO, Sistema.ABS_ESP, Sistema.BODY_COMPUTER,
        Sistema.AIRBAG, Sistema.QUADRO_STRUMENTI, Sistema.CLIMATIZZATORE,
        Sistema.ILLUMINAZIONE, Sistema.ADAS, Sistema.IBRIDO_EV, Sistema.RETE
    )
    val filtrati = Catalogo.filtra(componenti, sistemaSel, query)

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Cerca componente") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = sistemaSel == null,
                    onClick = { sistemaSel = null },
                    label = { Text("Tutti") }
                )
            }
            items(sistemi) { s ->
                FilterChip(
                    selected = sistemaSel == s,
                    onClick = { sistemaSel = if (sistemaSel == s) null else s },
                    label = { Text(etichettaSistema(s)) }
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("${filtrati.size} componenti", style = MaterialTheme.typography.labelMedium)
        Spacer(Modifier.height(4.dp))

        if (filtrati.isEmpty()) {
            MessaggioCentrale("Nessun componente trovato.")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtrati, key = { it.id }) { comp ->
                    CatalogoCard(
                        componente = comp,
                        espanso = espansoId == comp.id,
                        lettore = lettore,
                        onClick = { espansoId = if (espansoId == comp.id) null else comp.id }
                    )
                }
            }
        }
    }
}

@Composable
private fun CatalogoCard(
    componente: Componente,
    espanso: Boolean,
    lettore: LettoreVocale,
    onClick: () -> Unit
) {
    // Riuso RipassoItem.DaComponente per campi di dettaglio e avviso sicurezza:
    // nessuna duplicazione della logica di adattamento.
    val item = remember(componente.id) { RipassoItem.DaComponente(componente) }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(etichettaSistema(componente.sistema), style = MaterialTheme.typography.labelSmall)
            Text(
                componente.nome,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            if (!espanso) {
                if (item.avvisoSicurezza != null) {
                    Text(
                        "⚠️ Componente a rischio — tocca per gli avvisi di sicurezza",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Text(
                    componente.cosaFa,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                item.avvisoSicurezza?.let { BannerSicurezza(it) }
                Spacer(Modifier.height(8.dp))
                item.campiRisposta.forEach { (label, valore) ->
                    Text("$label:", fontWeight = FontWeight.Bold)
                    Text(valore)
                    Spacer(Modifier.height(6.dp))
                }
                OutlinedButton(
                    onClick = { lettore.parla(item.frasiVocali(includiRisposta = true)) {} },
                    enabled = lettore.pronto
                ) { Text("🔊 Leggi") }
            }
        }
    }
}

/** Banner di sicurezza evidenziato (Airbag/HV). */
@Composable
private fun BannerSicurezza(testo: String) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        shape = MaterialTheme.shapes.small,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
            Text("⚠️", modifier = Modifier.padding(end = 8.dp))
            Text(
                testo,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// ---------- Schermata "Nuovo caso" ----------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NuovoCasoScreen(
    onSalva: (
        tipo: String, sistema: String, marca: String, sintomo: String,
        checklist: String, parametri: String, causa: String, note: String
    ) -> Unit
) {
    var tipo by rememberSaveable { mutableStateOf(TipoCaso.GUASTO_RICORRENTE) }
    var sistema by rememberSaveable { mutableStateOf(Sistema.MOTORE) }
    var marca by rememberSaveable { mutableStateOf("") }
    var sintomo by rememberSaveable { mutableStateOf("") }
    var checklist by rememberSaveable { mutableStateOf("") }
    var parametri by rememberSaveable { mutableStateOf("") }
    var causa by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text("Nuovo caso diagnostico", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(16.dp))

        Text("Tipo", fontWeight = FontWeight.Bold)
        Column(Modifier.selectableGroup()) {
            RadioRiga("Guasto ricorrente", tipo == TipoCaso.GUASTO_RICORRENTE) {
                tipo = TipoCaso.GUASTO_RICORRENTE
            }
            RadioRiga("Richiamo ufficiale", tipo == TipoCaso.RICHIAMO_UFFICIALE) {
                tipo = TipoCaso.RICHIAMO_UFFICIALE
            }
        }
        Spacer(Modifier.height(12.dp))

        Text("Sistema", fontWeight = FontWeight.Bold)
        SistemaDropdown(sistema) { sistema = it }
        Spacer(Modifier.height(12.dp))

        CampoTesto("Marca / modello", marca) { marca = it }
        CampoTesto("Sintomo", sintomo, minLines = 2) { sintomo = it }
        CampoTesto("Checklist (una voce per riga)", checklist, minLines = 4) { checklist = it }
        CampoTesto("Parametri / valori plausibili", parametri, minLines = 2) { parametri = it }
        CampoTesto("Causa probabile", causa, minLines = 2) { causa = it }
        CampoTesto("Note", note, minLines = 2) { note = it }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { onSalva(tipo, sistema, marca, sintomo, checklist, parametri, causa, note) },
            enabled = sintomo.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Salva") }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun RadioRiga(testo: String, selezionato: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .selectable(selected = selezionato, onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selezionato, onClick = onClick)
        Spacer(Modifier.width(8.dp))
        Text(testo)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SistemaDropdown(selezionato: String, onSelezione: (String) -> Unit) {
    val opzioni = listOf(
        Sistema.MOTORE, Sistema.EMISSIONI, Sistema.RAFFREDDAMENTO, Sistema.RICARICA_AVVIAMENTO,
        Sistema.TRASMISSIONE, Sistema.STERZO, Sistema.TELAIO, Sistema.ABS_ESP, Sistema.BODY_COMPUTER,
        Sistema.AIRBAG, Sistema.QUADRO_STRUMENTI, Sistema.CLIMATIZZATORE,
        Sistema.ILLUMINAZIONE, Sistema.ADAS, Sistema.IBRIDO_EV, Sistema.RETE
    )
    var espanso by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = espanso, onExpandedChange = { espanso = it }) {
        OutlinedTextField(
            value = selezionato,
            onValueChange = {},
            readOnly = true,
            label = { Text("Sistema") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = espanso) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
        )
        ExposedDropdownMenu(expanded = espanso, onDismissRequest = { espanso = false }) {
            opzioni.forEach { opzione ->
                DropdownMenuItem(
                    text = { Text(opzione) },
                    onClick = { onSelezione(opzione); espanso = false }
                )
            }
        }
    }
}

@Composable
private fun CampoTesto(
    label: String,
    valore: String,
    minLines: Int = 1,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = valore,
        onValueChange = onChange,
        label = { Text(label) },
        minLines = minLines,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    )
}
