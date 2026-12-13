package com.roccoapps.diagmemo

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.roccoapps.diagmemo.db.Caso
import com.roccoapps.diagmemo.db.Sistema
import com.roccoapps.diagmemo.db.TipoCaso
import com.roccoapps.diagmemo.domain.RipassoItem
import com.roccoapps.diagmemo.ui.LettoreVocale
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Test #3 — Compose base: "Mostra risposta" rivela i campi e appaiono i 4
 * pulsanti di valutazione. Girato sotto Robolectric.
 *
 * Si usa `assertExists()` (presenza nell'albero semantico) invece di
 * `assertIsDisplayed()`: sotto Robolectric la finestra non ha dimensioni reali
 * di rendering, ma la struttura/semantica dei Composable è comunque verificabile.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ComposeRipassaTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val casoTest = Caso(
        id = "test-1",
        tipo = TipoCaso.GUASTO_RICORRENTE,
        sistema = Sistema.MOTORE,
        marca = "Marca test",
        sintomo = "Sintomo test",
        checklist = listOf("Controllo A", "Controllo B"),
        parametri = "Parametri test",
        causaProbabile = "Causa test",
        note = "Note test",
        nextReviewEpochDay = 0L
    )

    @Test
    fun mostra_risposta_rivela_campi_e_pulsanti_valutazione() {
        val lettore = LettoreVocale(ApplicationProvider.getApplicationContext())
        composeRule.setContent {
            RipassaScreen(
                items = listOf(RipassoItem.DaCaso(casoTest)),
                lettore = lettore,
                onValuta = { _, _ -> }
            )
        }

        // Prima della rivelazione: bottone presente, checklist nascosta
        composeRule.onNodeWithText("Mostra risposta").assertExists()
        composeRule.onNodeWithText("Checklist diagnostica:").assertDoesNotExist()

        // Rivela
        composeRule.onNodeWithText("Mostra risposta").performClick()

        // Dopo la rivelazione: campi rivelati e 4 pulsanti presenti
        composeRule.onNodeWithText("Checklist diagnostica:").assertExists()
        composeRule.onNodeWithText("Parametri / valori plausibili:").assertExists()
        composeRule.onNodeWithText("Di nuovo").assertExists()
        composeRule.onNodeWithText("Difficile").assertExists()
        composeRule.onNodeWithText("Buono").assertExists()
        composeRule.onNodeWithText("Facile").assertExists()
    }
}
