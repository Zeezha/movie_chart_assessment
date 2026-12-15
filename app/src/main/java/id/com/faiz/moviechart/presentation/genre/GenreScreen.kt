package id.com.faiz.moviechart.presentation.genre

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import id.com.faiz.moviechart.domain.model.Genre
import id.com.faiz.moviechart.presentation.common.*

@Composable
fun GenreScreen(state: UiState<List<Genre>>, retry: () -> Unit, select: (Genre) -> Unit) {
    Column {
        Header("Genre film")
        when (state) {
            UiState.Loading -> Feedback()
            is UiState.Error -> Feedback(state.message, retry)
            is UiState.Success -> LazyColumn {
                if (state.data.isEmpty()) item { Feedback("Genre belum tersedia.", retry) }
                items(state.data, key = { it.id }) { genre ->
                    ListItem(
                        headlineContent = { Text(genre.name) },
                        modifier = Modifier.clickable { select(genre) }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

@Preview
@Composable
private fun GenrePreview() {
    CinemaTheme {
        GenreScreen(UiState.Success(listOf(Genre(28, "Action"), Genre(12, "Adventure"))), {}) {}
    }
}
