package id.com.faiz.moviechart.data.remote

import id.com.faiz.moviechart.domain.model.Genre
import id.com.faiz.moviechart.domain.model.Movie
import id.com.faiz.moviechart.domain.model.MovieDetail
import id.com.faiz.moviechart.domain.model.Review


fun GenreDto.toDomain() = Genre(id, name)
fun MovieDto.toDomain() =
    Movie(id, title, overview, posterPath, backdropPath, releaseDate.orEmpty(), voteAverage ?: 0.0)
fun MovieDetailDto.toDomain() = MovieDetail(
    id,
    title,
    overview,
    posterPath,
    backdropPath,
    releaseDate.orEmpty(),
    voteAverage ?: 0.0,
    runtime,
    genres.map { it.toDomain() })
fun ReviewDto.toDomain() = Review(id, author, content, authorDetails?.rating, createdAt.orEmpty())
