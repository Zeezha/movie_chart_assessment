package id.com.faiz.moviechart.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface Api {

    @GET("genre/movie/list") suspend fun genres(): GenreResponse
    @GET("discover/movie") suspend fun movies(@Query("with_genres") genreId: Int, @Query("page") page: Int): PageResponse<MovieDto>
    @GET("movie/{id}") suspend fun detail(@Path("id") id: Int): MovieDetailDto
    @GET("movie/{id}/reviews") suspend fun reviews(@Path("id") id: Int, @Query("page") page: Int): PageResponse<ReviewDto>
    @GET("movie/{id}/videos") suspend fun videos(@Path("id") id: Int): VideoResponse
}