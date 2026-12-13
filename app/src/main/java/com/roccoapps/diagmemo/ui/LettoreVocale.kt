package com.roccoapps.diagmemo.ui

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

/**
 * Lettura vocale (Text-To-Speech) in italiano per la modalità "ascolto".
 *
 * Espone [pronto] (motore inizializzato) e [inLettura] (sta parlando) come stati
 * osservabili da Compose. Quando l'ultima frase di un blocco finisce, invoca la
 * callback passata a [parla]: così la schermata può avanzare da sola al prossimo
 * elemento, realizzando l'ascolto continuo "uno dopo l'altro".
 */
class LettoreVocale(context: Context) {

    private var tts: TextToSpeech? = null
    private var onFineBlocco: (() -> Unit)? = null
    private val main = Handler(Looper.getMainLooper())

    var pronto by mutableStateOf(false)
        private set
    var inLettura by mutableStateOf(false)
        private set
    /** true se il dispositivo non ha una voce italiana utilizzabile. */
    var italianoMancante by mutableStateOf(false)
        private set

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val res = tts?.setLanguage(Locale.ITALIAN)
                italianoMancante = res == TextToSpeech.LANG_MISSING_DATA ||
                    res == TextToSpeech.LANG_NOT_SUPPORTED
                // Ritmo leggermente più calmo e voce italiana migliore disponibile:
                // una lettura più piana, meno "cantilena".
                tts?.setSpeechRate(0.95f)
                tts?.setPitch(1.0f)
                tts?.let { scegliVoceMigliore(it) }
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        main.post { inLettura = true }
                    }
                    override fun onDone(utteranceId: String?) {
                        if (utteranceId == ID_FINE) main.post {
                            inLettura = false
                            val cb = onFineBlocco
                            onFineBlocco = null
                            cb?.invoke()
                        }
                    }
                    @Deprecated("deprecata ma richiesta dall'interfaccia")
                    override fun onError(utteranceId: String?) {
                        main.post { inLettura = false }
                    }
                    override fun onError(utteranceId: String?, errorCode: Int) {
                        main.post { inLettura = false }
                    }
                })
                pronto = true
            }
        }
    }

    /**
     * Legge le [frasi] come un unico flusso continuo; [onFine] viene chiamata a
     * lettura terminata (non se l'utente ferma prima con [ferma]).
     *
     * Le frasi vengono unite in un testo unico con punteggiatura: così il motore
     * legge con un'intonazione di frase naturale invece di ricominciare a ogni
     * frammento (ciò che dava la "cantilena"). Si spezza in più utterance solo se
     * il testo supera il limite del motore, e sempre a fine frase.
     */
    fun parla(frasi: List<String>, onFine: () -> Unit) {
        val motore = tts ?: return
        val testo = unisci(frasi)
        if (testo.isBlank()) { onFine(); return }
        onFineBlocco = onFine
        motore.stop()
        val blocchi = spezzaSeLungo(testo)
        blocchi.forEachIndexed { i, blocco ->
            val ultima = i == blocchi.lastIndex
            val id = if (ultima) ID_FINE else "u$i"
            val modo = if (i == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            motore.speak(blocco, modo, null, id)
        }
    }

    /** Unisce le frasi in un unico testo scorrevole, chiudendo ognuna con un punto. */
    private fun unisci(frasi: List<String>): String =
        frasi.map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString(" ") { if (it.last() in ".!?:;") it else "$it." }

    /** Spezza il testo in blocchi solo se supera il limite del motore, a fine frase. */
    private fun spezzaSeLungo(testo: String): List<String> {
        val max = TextToSpeech.getMaxSpeechInputLength() - 100
        if (testo.length <= max) return listOf(testo)
        val blocchi = mutableListOf<String>()
        val sb = StringBuilder()
        for (frase in testo.split(Regex("(?<=[.!?]) "))) {
            if (sb.isNotEmpty() && sb.length + frase.length + 1 > max) {
                blocchi.add(sb.toString()); sb.clear()
            }
            if (sb.isNotEmpty()) sb.append(' ')
            sb.append(frase)
        }
        if (sb.isNotEmpty()) blocchi.add(sb.toString())
        return blocchi
    }

    /** Sceglie la voce italiana installata di qualità più alta (best effort). */
    private fun scegliVoceMigliore(motore: TextToSpeech) {
        try {
            val miglior = motore.voices
                ?.filter { v ->
                    v.locale?.language == "it" &&
                        v.features?.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED) != true
                }
                ?.sortedWith(
                    compareBy<android.speech.tts.Voice> { it.isNetworkConnectionRequired }
                        .thenByDescending { it.quality }
                )
                ?.firstOrNull()
            if (miglior != null) motore.voice = miglior
        } catch (_: Exception) {
            // su alcuni motori voices() lancia: restiamo sulla voce di default
        }
    }

    /** Interrompe la lettura corrente senza invocare la callback di fine. */
    fun ferma() {
        onFineBlocco = null
        tts?.stop()
        inLettura = false
    }

    /** Da chiamare quando la schermata viene distrutta. */
    fun chiudi() {
        onFineBlocco = null
        tts?.stop()
        tts?.shutdown()
        tts = null
        pronto = false
        inLettura = false
    }

    private companion object {
        const val ID_FINE = "fine"
    }
}
