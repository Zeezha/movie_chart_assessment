package id.com.faiz.moviechart

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import androidx.paging.compose.collectAsLazyPagingItems
import dagger.hilt.android.AndroidEntryPoint
import id.com.faiz.moviechart.presentation.common.*
import id.com.faiz.moviechart.presentation.detail.*
import id.com.faiz.moviechart.presentation.genre.*
import id.com.faiz.moviechart.presentation.movie.*

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CinemaTheme {
                val nav = rememberNavController()
                NavHost(nav, "genres", Modifier.fillMaxSize().safeDrawingPadding()) {
                    composable("genres") {
                        val vm = hiltViewModel<GenreViewModel>()
                        val state by vm.state.collectAsStateWithLifecycle()
                        GenreScreen(state, { vm.load() }) {
                            nav.navigate("movies/${it.id}/${Uri.encode(it.name)}")
                        }
                    }
                    composable("movies/{genreId}/{name}", listOf(
                        navArgument("genreId") { type = NavType.IntType }
                    )) { entry ->
                        val vm = hiltViewModel<MovieViewModel>()
                        Column {
                            Header(entry.arguments?.getString("name").orEmpty()) { nav.navigateUp() }
                            MovieGrid(vm.movies.collectAsLazyPagingItems()) { nav.navigate("detail/$it") }
                        }
                    }
                    composable("detail/{movieId}", listOf(
                        navArgument("movieId") { type = NavType.IntType }
                    )) {
                        val vm = hiltViewModel<DetailViewModel>()
                        Column {
                            Header("Detail film") { nav.navigateUp() }
                            DetailScreen(vm)
                        }
                    }
                }
            }
        }
    }
}
