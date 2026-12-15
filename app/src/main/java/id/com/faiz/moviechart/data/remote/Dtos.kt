package id.com.faiz.moviechart.data.remote

import com.google.gson.annotations.SerializedName

data class GenreResponse(val genres: List<GenreDto>)
data class GenreDto(val id: Int, val name: String)
data class PageResponse<T>(val page: Int, val results: List<T>, @SerializedName("total_pages") val totalPages: Int)
data class MovieDto(val id: Int, val title: String, val overview: String, @SerializedName("poster_path") val posterPath: String?, @SerializedName("backdrop_path") val backdropPath: String?, @SerializedName("release_date") val releaseDate: String?, @SerializedName("vote_average") val voteAverage: Double?)
data class MovieDetailDto(val id: Int, val title: String, val overview: String, @SerializedName("poster_path") val posterPath: String?, @SerializedName("backdrop_path") val backdropPath: String?, @SerializedName("release_date") val releaseDate: String?, @SerializedName("vote_average") val voteAverage: Double?, val runtime: Int?, val genres: List<GenreDto>)
data class AuthorDetailsDto(val rating: Double?)
data class ReviewDto(val id: String, val author: String, val content: String, @SerializedName("author_details") val authorDetails: AuthorDetailsDto?, @SerializedName("created_at") val createdAt: String?)
data class VideoResponse(val results: List<VideoDto>)
data class VideoDto(val key: String, val name: String, val site: String, val type: String, val official: Boolean)
