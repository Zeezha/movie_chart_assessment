package id.com.faiz.moviechart.data.paging

import id.com.faiz.moviechart.data.remote.Api
import id.com.faiz.moviechart.data.remote.toDomain
import id.com.faiz.moviechart.domain.model.Review

class ReviewPagingSource(private val api: Api, private val movieId: Int) : TmdbPagingSource<Review>(maxPage = Int.MAX_VALUE) {
    override suspend fun page(number: Int): Pair<List<Review>, Int> {
        val response = api.reviews(movieId, number)
        return response.results.map { it.toDomain() } to response.totalPages
    }
}
