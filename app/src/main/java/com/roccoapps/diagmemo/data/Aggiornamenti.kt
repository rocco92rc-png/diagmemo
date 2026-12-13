package com.roccoapps.diagmemo.data

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.roccoapps.diagmemo.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Controllo e installazione degli autoaggiornamenti dalle GitHub Releases.
 *
 * Il repo è pubblico: l'API Releases è leggibile senza token, e l'APK si
 * scarica direttamente. L'APK viene firmato sempre con la stessa chiave
 * (app/diagmemo.keystore), quindi Android accetta di installarlo "sopra" la
 * versione già presente. Nessun dato personale viene inviato a GitHub.
 */
object Aggiornamenti {

    /** Esito del controllo versione. */
    sealed class Esito {
        /** Già all'ultima versione. */
        object GiaAggiornato : Esito()
        /** Disponibile una versione più recente. */
        data class Disponibile(
            val versione: String,
            val note: String,
            val urlApk: String
        ) : Esito()
        /** Controllo fallito (rete assente, nessuna release, ecc.). */
        data class Errore(val messaggio: String) : Esito()
    }

    private const val USER_AGENT = "DiagMemo-Updater"

    /**
     * Confronta due versioni semantiche tipo "1.2.0" / "v1.2.0".
     * @return <0 se [a] è più vecchia di [b], 0 se uguali, >0 se più recente.
     */
    fun confrontaVersioni(a: String, b: String): Int {
        val na = numeri(a)
        val nb = numeri(b)
        val n = maxOf(na.size, nb.size)
        for (i in 0 until n) {
            val va = na.getOrElse(i) { 0 }
            val vb = nb.getOrElse(i) { 0 }
            if (va != vb) return va.compareTo(vb)
        }
        return 0
    }

    private fun numeri(v: String): List<Int> =
        v.trim().removePrefix("v").removePrefix("V")
            .split('.', '-', '+')
            .mapNotNull { it.takeWhile(Char::isDigit).toIntOrNull() }

    /** Controlla l'ultima release pubblicata e la confronta con questa build. */
    suspend fun controlla(
        owner: String = BuildConfig.REPO_OWNER,
        repo: String = BuildConfig.REPO_NAME,
        versioneCorrente: String = BuildConfig.VERSION_NAME
    ): Esito = withContext(Dispatchers.IO) {
        try {
            val json = scaricaTesto(
                "https://api.github.com/repos/$owner/$repo/releases/latest"
            ) ?: return@withContext Esito.Errore("Nessuna release pubblicata.")

            val obj = JSONObject(json)
            val tag = obj.optString("tag_name").ifBlank {
                return@withContext Esito.Errore("Release senza tag di versione.")
            }
            val note = obj.optString("body").ifBlank { "Nessuna nota di rilascio." }

            val assets = obj.optJSONArray("assets")
            var urlApk: String? = null
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val a = assets.getJSONObject(i)
                    if (a.optString("name").endsWith(".apk", ignoreCase = true)) {
                        urlApk = a.optString("browser_download_url")
                        break
                    }
                }
            }
            if (urlApk.isNullOrBlank()) {
                return@withContext Esito.Errore("La release non contiene un APK.")
            }

            if (confrontaVersioni(tag, versioneCorrente) > 0) {
                Esito.Disponibile(tag.removePrefix("v").removePrefix("V"), note, urlApk)
            } else {
                Esito.GiaAggiornato
            }
        } catch (e: Exception) {
            Esito.Errore(e.message ?: "Errore di rete durante il controllo.")
        }
    }

    /**
     * Scarica l'APK nella cache esterna dell'app.
     * @param onProgresso percentuale 0..100 (-1 se la dimensione è sconosciuta).
     */
    suspend fun scaricaApk(
        context: Context,
        url: String,
        versione: String,
        onProgresso: (Int) -> Unit
    ): File = withContext(Dispatchers.IO) {
        val dir = File(context.externalCacheDir ?: context.cacheDir, "aggiornamenti").apply { mkdirs() }
        // pulizia vecchi apk
        dir.listFiles()?.forEach { if (it.name.endsWith(".apk")) it.delete() }
        val out = File(dir, "diagmemo-$versione.apk")

        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            instanceFollowRedirects = true
            connectTimeout = 15_000
            readTimeout = 30_000
            setRequestProperty("User-Agent", USER_AGENT)
        }
        conn.inputStream.use { input ->
            val totale = conn.contentLength.toLong()
            out.outputStream().use { output ->
                val buf = ByteArray(8 * 1024)
                var letti = 0L
                while (true) {
                    val n = input.read(buf)
                    if (n < 0) break
                    output.write(buf, 0, n)
                    letti += n
                    if (totale > 0) onProgresso(((letti * 100) / totale).toInt()) else onProgresso(-1)
                }
            }
        }
        conn.disconnect()
        out
    }

    /** Lancia l'installer di sistema sull'APK scaricato. */
    fun installa(context: Context, apk: File) {
        val uri = FileProvider.getUriForFile(
            context, "${context.packageName}.fileprovider", apk
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    private fun scaricaTesto(url: String): String? {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            instanceFollowRedirects = true
            connectTimeout = 15_000
            readTimeout = 20_000
            setRequestProperty("User-Agent", USER_AGENT)
            setRequestProperty("Accept", "application/vnd.github+json")
        }
        return try {
            if (conn.responseCode in 200..299) conn.inputStream.bufferedReader().use { it.readText() }
            else null
        } finally {
            conn.disconnect()
        }
    }
}
