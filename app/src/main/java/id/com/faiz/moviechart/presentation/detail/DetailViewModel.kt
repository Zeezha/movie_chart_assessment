package id.com.faiz.moviechart.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import dagger.hilt.android.lifecycle.HiltViewModel
import id.com.faiz.moviechart.domain.model.MovieDetail
import id.com.faiz.moviechart.domain.model.Trailer
import id.com.faiz.moviechart.domain.usecase.*
import id.com.faiz.moviechart.presentation.common.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val detail: GetMovieDetail,
    private val trailer: GetTrailer,
    reviews: GetReviews,
    savedState: SavedStateHandle
) : ViewModel() {
    private val movieId = checkNotNull(savedState.get<Int>("movieId"))
    private val movieState = MutableStateFlow<UiState<MovieDetail>>(UiState.Loading)
    private val videoState = MutableStateFlow<UiState<Trailer?>>(UiState.Loading)
    val state = movieState.asStateFlow()
    val video = videoState.asStateFlow()
    val reviews = reviews(movieId).cachedIn(viewModelScope)

    init {
        load()
        loadTrailer()
    }

    fun load() = viewModelScope.launch {
        movieState.value = UiState.Loading
        movieState.value = detail(movieId).fold(
            { UiState.Success(it) }, { UiState.Error(it.readableMessage()) }
        )
    }

    fun loadTrailer() = viewModelScope.launch {
        videoState.value = UiState.Loading
        videoState.value = trailer(movieId).fold(
            { UiState.Success(it) }, { UiState.Error(it.readableMessage()) }
        )
    }
}
