package id.com.faiz.moviechart.data.repository

import id.com.faiz.moviechart.data.remote.toCatalogError
import androidx.paging.Pager
import androidx.paging.PagingConfig
import id.com.faiz.moviechart.data.paging.MoviePagingSource
import id.com.faiz.moviechart.data.paging.ReviewPagingSource
import id.com.faiz.moviechart.data.remote.Api
import id.com.faiz.moviechart.data.remote.toDomain
import id.com.faiz.moviechart.domain.model.Trailer
import id.com.faiz.moviechart.domain.repository.MovieRepository
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

class MovieRepositoryImpl @Inject constructor(private val api: Api) : MovieRepository {
    private val config = PagingConfig(pageSize = 20, initialLoadSize = 20,
        prefetchDistance = 4, enablePlaceholders = false)

    override suspend fun genres() = request { api.genres().genres.map { it.toDomain() } }

    override fun movies(genreId: Int) = Pager(config) { MoviePagingSource(api, genreId) }.flow

    override suspend fun detail(movieId: Int) = request { api.detail(movieId).toDomain() }

    override fun reviews(movieId: Int) = Pager(config) { ReviewPagingSource(api, movieId) }.flow

    override suspend fun trailer(movieId: Int) = request {
        val trailers = api.videos(movieId).results.filter {
            it.site == "YouTube" && it.type == "Trailer" && it.key.isNotBlank()
        }
        (trailers.firstOrNull { it.official } ?: trailers.firstOrNull())?.let {
            Trailer(it.key, it.name)
        }
    }

    private inline fun <T> request(block: () -> T): Result<T> = try {
        Result.success(block())
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (error: Exception) {
        Result.failure(error.toCatalogError())
    }
}
