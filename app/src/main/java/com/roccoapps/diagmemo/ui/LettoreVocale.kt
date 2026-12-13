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
     * Legge in sequenza le [frasi]; [onFine] viene chiamata quando l'ultima è
     * terminata (non se l'utente ferma prima con [ferma]).
     */
    fun parla(frasi: List<String>, onFine: () -> Unit) {
        val motore = tts ?: return
        val pulite = frasi.map { it.trim() }.filter { it.isNotEmpty() }
        if (pulite.isEmpty()) { onFine(); return }
        onFineBlocco = onFine
        motore.stop()
        pulite.forEachIndexed { i, frase ->
            val ultima = i == pulite.lastIndex
            val id = if (ultima) ID_FINE else "u$i"
            val modo = if (i == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            motore.speak(frase, modo, null, id)
            if (!ultima) motore.playSilentUtterance(350, TextToSpeech.QUEUE_ADD, "s$i")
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
