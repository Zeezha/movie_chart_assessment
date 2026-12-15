package id.com.faiz.moviechart.domain.usecase

import id.com.faiz.moviechart.domain.repository.MovieRepository
import javax.inject.Inject

class GetGenres @Inject constructor(private val repository: MovieRepository) {
    suspend operator fun invoke() = repository.genres()
}
class GetMovies @Inject constructor(private val repository: MovieRepository) {
    operator fun invoke(genreId: Int) = repository.movies(genreId)
}
class GetMovieDetail @Inject constructor(private val repository: MovieRepository) {
    suspend operator fun invoke(movieId: Int) = repository.detail(movieId)
}
class GetReviews @Inject constructor(private val repository: MovieRepository) {
    operator fun invoke(movieId: Int) = repository.reviews(movieId)
}
class GetTrailer @Inject constructor(private val repository: MovieRepository) {
    suspend operator fun invoke(movieId: Int) = repository.trailer(movieId)
}
