package id.com.faiz.moviechart

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import id.com.faiz.moviechart.domain.model.Genre
import id.com.faiz.moviechart.presentation.common.UiState
import id.com.faiz.moviechart.presentation.genre.GenreScreen
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class GenreScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test fun selectGenre() {
        var selected: Int? = null
        compose.setContent {
            GenreScreen(UiState.Success(listOf(Genre(28, "Action"))), {}) { selected = it.id }
        }
        compose.onNodeWithText("Action").performClick()
        compose.runOnIdle { assertEquals(28, selected) }
    }

    @Test fun retryFailure() {
        var retry = false
        compose.setContent { GenreScreen(UiState.Error("Offline"), { retry = true }) {} }
        compose.onNodeWithText("Offline").assertIsDisplayed()
        compose.onNodeWithText("Coba lagi").performClick()
        compose.runOnIdle { assertTrue(retry) }
    }
}
