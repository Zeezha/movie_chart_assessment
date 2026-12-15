package id.com.faiz.moviechart.domain.repository

import androidx.paging.PagingData
import id.com.faiz.moviechart.domain.model.Genre
import id.com.faiz.moviechart.domain.model.Movie
import id.com.faiz.moviechart.domain.model.MovieDetail
import id.com.faiz.moviechart.domain.model.Review
import id.com.faiz.moviechart.domain.model.Trailer
import kotlinx.coroutines.flow.Flow


interface MovieRepository {
    suspend fun genres(): Result<List<Genre>>
    fun movies(genreId: Int): Flow<PagingData<Movie>>
    suspend fun detail(movieId: Int): Result<MovieDetail>
    fun reviews(movieId: Int): Flow<PagingData<Review>>
    suspend fun trailer(movieId: Int): Result<Trailer?>
}
