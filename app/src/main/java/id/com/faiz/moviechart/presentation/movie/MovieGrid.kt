package id.com.faiz.moviechart.presentation.movie

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import coil.compose.SubcomposeAsyncImage
import id.com.faiz.moviechart.domain.model.Movie
import id.com.faiz.moviechart.presentation.common.*

@Composable
fun MovieGrid(movies: LazyPagingItems<Movie>, select: (Int) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(144.dp),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(movies.itemCount) { index ->
            val movie = movies[index] ?: return@items
            Column(Modifier.clickable { select(movie.id) }) {
                SubcomposeAsyncImage(
                    model = movie.posterPath?.let { "https://image.tmdb.org/t/p/w500$it" },
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().aspectRatio(2f / 3)
                        .clip(RoundedCornerShape(6.dp)).background(MaterialTheme.colorScheme.surfaceVariant),
                    contentScale = ContentScale.Crop,
                    error = { Text("Poster tidak tersedia", Modifier.padding(12.dp)) }
                )
                Text(movie.title, Modifier.padding(top = 8.dp), maxLines = 2,
                    overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleMedium)
                Text(listOf(score(movie.voteAverage), movie.releaseDate.take(4))
                    .filter(String::isNotBlank).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            PagingFeedback(movies, "Belum ada film dalam genre ini.")
        }
    }
}
