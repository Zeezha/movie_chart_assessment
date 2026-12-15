package id.com.faiz.moviechart.data.paging

import id.com.faiz.moviechart.data.remote.Api
import id.com.faiz.moviechart.data.remote.toDomain
import id.com.faiz.moviechart.domain.model.Movie

class MoviePagingSource(private val api: Api, private val genreId: Int) : TmdbPagingSource<Movie>(maxPage = 500) {
    override suspend fun page(number: Int): Pair<List<Movie>, Int> {
        val response = api.movies(genreId, number)
        return response.results.map { it.toDomain() } to response.totalPages
    }
}
