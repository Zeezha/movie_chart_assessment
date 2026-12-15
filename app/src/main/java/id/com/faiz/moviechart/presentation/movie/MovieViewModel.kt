package id.com.faiz.moviechart.presentation.movie

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import dagger.hilt.android.lifecycle.HiltViewModel
import id.com.faiz.moviechart.domain.usecase.GetMovies
import javax.inject.Inject

@HiltViewModel
class MovieViewModel @Inject constructor(getMovies: GetMovies, savedState: SavedStateHandle) : ViewModel() {
    val movies = getMovies(savedState.get<Int>("genreId") ?: 0).cachedIn(viewModelScope)
}
