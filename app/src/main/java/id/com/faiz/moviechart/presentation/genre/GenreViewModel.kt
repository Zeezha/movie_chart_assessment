package id.com.faiz.moviechart.presentation.genre

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.com.faiz.moviechart.BuildConfig
import id.com.faiz.moviechart.domain.model.Genre
import id.com.faiz.moviechart.domain.usecase.GetGenres
import id.com.faiz.moviechart.presentation.common.UiState
import id.com.faiz.moviechart.presentation.common.readableMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GenreViewModel @Inject constructor(private val getGenres: GetGenres) : ViewModel() {
    private val _state = MutableStateFlow<UiState<List<Genre>>>(UiState.Loading)
    val state = _state.asStateFlow()
    init { load() }
    fun load() = viewModelScope.launch {
        if (BuildConfig.TMDB_READ_ACCESS_TOKEN.isBlank()) {
            _state.value = UiState.Error(
                "Isi TMDB_READ_ACCESS_TOKEN di local.properties, lalu build ulang aplikasi."
            )
            return@launch
        }
        _state.value = UiState.Loading
        _state.value = getGenres().fold({ UiState.Success(it) }, { UiState.Error(it.readableMessage()) })
    }
}
