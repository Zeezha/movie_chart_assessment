package id.com.faiz.moviechart.presentation.detail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems
import coil.compose.AsyncImage
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView
import id.com.faiz.moviechart.domain.model.MovieDetail
import id.com.faiz.moviechart.presentation.common.*

@Composable
fun DetailScreen(vm: DetailViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    val video by vm.video.collectAsStateWithLifecycle()
    when (val result = state) {
        UiState.Loading -> Feedback()
        is UiState.Error -> Feedback(result.message) { vm.load() }
        is UiState.Success -> {
            val reviews = vm.reviews.collectAsLazyPagingItems()
            LazyColumn(
                modifier = Modifier.fillMaxWidth().wrapContentWidth().widthIn(max = 720.dp).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item { MovieInfo(result.data) }
                item {
                    when (val clip = video) {
                        UiState.Loading -> Feedback()
                        is UiState.Error -> Feedback(clip.message) { vm.loadTrailer() }
                        is UiState.Success -> clip.data?.let { TrailerPlayer(it.key) }
                            ?: Text("Trailer belum tersedia.")
                    }
                }
                item { Text("Ulasan", style = MaterialTheme.typography.titleLarge) }
                items(reviews.itemCount) { index ->
                    val review = reviews[index] ?: return@items
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        HorizontalDivider()
                        Text(review.author, style = MaterialTheme.typography.titleMedium)
                        Text(listOfNotNull(review.rating?.let(::score), review.createdAt.take(10))
                            .joinToString("   "), color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelMedium)
                        Text(review.content, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                item { PagingFeedback(reviews, "Belum ada ulasan.") }
            }
        }
    }
}

@Composable
private fun MovieInfo(movie: MovieDetail) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        movie.backdropPath?.let {
            AsyncImage("https://image.tmdb.org/t/p/w780$it", null,
                Modifier.fillMaxWidth().aspectRatio(16f / 9), contentScale = ContentScale.Crop)
        }
        Text(movie.title, style = MaterialTheme.typography.headlineSmall)
        Text(listOfNotNull(score(movie.voteAverage), movie.releaseDate.takeIf(String::isNotBlank),
            movie.runtime?.takeIf { it > 0 }?.let { "$it menit" }).joinToString(" · "),
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (movie.genres.isNotEmpty()) Text(movie.genres.joinToString { it.name })
        Text(movie.overview.ifBlank { "Sinopsis belum tersedia." },
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun TrailerPlayer(videoId: String) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val uri = LocalUriHandler.current
    var failed by remember { mutableStateOf(false) }
    Column {
        AndroidView(
            modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9),
            factory = { context ->
                YouTubePlayerView(context).apply {
                    lifecycle.addObserver(this)
                    addYouTubePlayerListener(object : AbstractYouTubePlayerListener() {
                        override fun onReady(youTubePlayer: YouTubePlayer) {
                            youTubePlayer.cueVideo(videoId, 0f)
                        }
                    })
                }
            },
            onRelease = {
                lifecycle.removeObserver(it)
                it.release()
            }
        )
        TextButton(onClick = {
            try {
                uri.openUri("https://www.youtube.com/watch?v=$videoId")
            } catch (_: IllegalArgumentException) {
                failed = true
            }
        }) { Text("Buka di YouTube") }
        if (failed) Text("Tidak ada aplikasi untuk membuka video.")
    }
}
