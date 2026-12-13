package com.roccoapps.diagmemo

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.roccoapps.diagmemo.data.DiagMemoRepository
import com.roccoapps.diagmemo.db.AppDatabase
import com.roccoapps.diagmemo.db.componentiSeed
import com.roccoapps.diagmemo.domain.RipassoItem
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Test #2 / #2b / #2c / #4 — seed idempotente, coda unificata e nuovo caso.
 * Usa Robolectric per far girare Room (in-memory) sulla JVM.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RepositoryRoomTest {

    private lateinit var db: AppDatabase
    private lateinit var repo: DiagMemoRepository
    private val oggi = 20_000L

    @Before
    fun setup() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        db = Room.inMemoryDatabaseBuilder(ctx, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = DiagMemoRepository(db.casoDao(), db.componenteDao())
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun test2_seed_casi_avviene_una_sola_volta() = runBlocking {
        repo.seedSeNecessario(oggi)
        assertEquals(3, db.casoDao().conteggio())

        // secondo avvio simulato: non deve duplicare
        repo.seedSeNecessario(oggi)
        assertEquals(3, db.casoDao().conteggio())
    }

    @Test
    fun test2b_seed_componenti_avviene_una_sola_volta() = runBlocking {
        repo.seedSeNecessario(oggi)
        assertEquals(componentiSeed.size, db.componenteDao().conteggio())

        // secondo avvio simulato: resta pari a componentiSeed.size, non il doppio
        repo.seedSeNecessario(oggi)
        assertEquals(componentiSeed.size, db.componenteDao().conteggio())
    }

    @Test
    fun test2c_coda_unificata_contiene_sia_casi_che_componenti() = runBlocking {
        repo.seedSeNecessario(oggi)
        val coda = repo.daRipassareOggi(oggi).first()

        assertTrue("manca almeno un DaCaso", coda.any { it is RipassoItem.DaCaso })
        assertTrue("manca almeno un DaComponente", coda.any { it is RipassoItem.DaComponente })
        assertEquals(3 + componentiSeed.size, coda.size)
    }

    @Test
    fun test_seed_topup_aggiunge_solo_i_nuovi_senza_azzerare() = runBlocking {
        // simula una installazione "vecchia" con solo una parte dei componenti
        db.componenteDao().insertAll(
            componentiSeed.take(5).map { it.copy(nextReviewEpochDay = oggi, repetitions = 9) }
        )
        assertEquals(5, db.componenteDao().conteggio())

        // il top-up porta la libreria alla dimensione corrente...
        repo.seedSeNecessario(oggi)
        assertEquals(componentiSeed.size, db.componenteDao().conteggio())

        // ...senza azzerare il progresso dei componenti già presenti (IGNORE)
        val tutti = repo.tuttiComponenti().first()
        val esistente = tutti.first { it.id == componentiSeed[0].id }
        assertEquals(9, esistente.repetitions)
    }

    @Test
    fun test4_nuovo_caso_disponibile_subito_e_checklist_splittata() = runBlocking {
        val checklistTesto = "Prima voce\nSeconda voce\n\n   Terza voce  \n"
        val caso = repo.salvaNuovoCaso(
            tipo = com.roccoapps.diagmemo.db.TipoCaso.GUASTO_RICORRENTE,
            sistema = com.roccoapps.diagmemo.db.Sistema.MOTORE,
            marca = "Test marca",
            sintomo = "Sintomo di test",
            checklistMultilinea = checklistTesto,
            parametri = "p",
            causaProbabile = "c",
            note = "n",
            oggi = oggi
        )

        // checklist splittata correttamente (una voce per riga, vuote scartate, trim)
        assertEquals(listOf("Prima voce", "Seconda voce", "Terza voce"), caso.checklist)

        // immediatamente disponibile in daRipassareOggi (nextReviewEpochDay = oggi)
        val coda = repo.daRipassareOggi(oggi).first()
        val trovato = coda.filterIsInstance<RipassoItem.DaCaso>().any { it.caso.id == caso.id }
        assertTrue("il nuovo caso non è nella coda di oggi", trovato)
    }

    @Test
    fun splitChecklist_una_voce_per_riga() {
        val res = DiagMemoRepository.splitChecklist("a\nb\n\n c \n")
        assertEquals(listOf("a", "b", "c"), res)
    }
}
