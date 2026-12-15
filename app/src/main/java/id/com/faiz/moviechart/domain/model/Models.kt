package id.com.faiz.moviechart.domain.model

    data class Genre(val id: Int,
                 val name: String)
    data class Movie(val id: Int,
                 val title: String,
                 val overview: String,
                 val posterPath: String?,
                 val backdropPath: String?,
                 val releaseDate: String,
                 val voteAverage: Double)
    data class MovieDetail(val id: Int,
                       val title: String,
                       val overview: String,
                       val posterPath: String?,
                       val backdropPath: String?,
                       val releaseDate: String,
                       val voteAverage: Double,
                       val runtime: Int?,
                       val genres: List<Genre>)
    data class Review(val id: String,
                  val author: String,
                  val content: String,
                  val rating: Double?,
                  val createdAt: String)
    data class Trailer(val key: String,
                   val name: String)
