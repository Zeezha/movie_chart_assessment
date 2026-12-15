package id.com.faiz.moviechart

import androidx.paging.PagingSource.LoadParams
import androidx.paging.PagingSource.LoadResult
import id.com.faiz.moviechart.data.paging.*
import id.com.faiz.moviechart.data.remote.*
import id.com.faiz.moviechart.data.repository.MovieRepositoryImpl
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import java.io.IOException

class CatalogTest {
    private var offline = false
    private var videos = emptyList<VideoDto>()
    private val api = object : Api {
        override suspend fun genres(): GenreResponse {
            if (offline) throw IOException()
            return GenreResponse(listOf(GenreDto(28, "Action")))
        }

        override suspend fun movies(genreId: Int, page: Int): PageResponse<MovieDto> {
            assertEquals(28, genreId)
            if (offline) throw IOException()
            return PageResponse(page, listOf(MovieDto(page, "Film", "", null, null, null, null)), 2)
        }

        override suspend fun detail(id: Int) =
            MovieDetailDto(id, "Film", "", null, null, null, null, null, emptyList())

        override suspend fun reviews(id: Int, page: Int): PageResponse<ReviewDto> {
            assertEquals(7, id)
            if (offline) throw IOException()
            val rows = if (page == 1) listOf(ReviewDto("a", "Ana", "Bagus", null, null)) else emptyList()
            return PageResponse(page, rows, 3)
        }

        override suspend fun videos(id: Int) = VideoResponse(videos)
    }
    private val repository = MovieRepositoryImpl(api)
    private val first = LoadParams.Refresh<Int>(null, 20, false)
    private val second = LoadParams.Append(2, 20, false)

    @Test fun genreRetryAfterNetworkFailure() = runTest {
        offline = true
        assertTrue(repository.genres().exceptionOrNull() is IOException)
        offline = false
        assertEquals("Action", repository.genres().getOrThrow().single().name)
    }

    @Test fun moviesRetryAndStopAtLastPage() = runTest {
        val source = MoviePagingSource(api, 28)
        assertEquals(2, (source.load(first) as LoadResult.Page).nextKey)
        offline = true
        assertTrue(source.load(second) is LoadResult.Error)
        offline = false
        val last = source.load(second) as LoadResult.Page
        assertEquals(2, last.data.single().id)
        assertNull(last.nextKey)
    }

    @Test fun reviewsStopOnEmptyResultsEvenWithMorePagesReported() = runTest {
        val source = ReviewPagingSource(api, 7)
        val start = source.load(first) as LoadResult.Page
        assertEquals("Ana", start.data.single().author)
        assertEquals(2, start.nextKey)
        offline = true
        assertTrue(source.load(second) is LoadResult.Error)
        offline = false
        assertNull((source.load(second) as LoadResult.Page).nextKey)
    }

    @Test fun missingTrailerDoesNotHideDetails() = runTest {
        assertNull(repository.trailer(7).getOrThrow())
        assertEquals(7, repository.detail(7).getOrThrow().id)
    }

    @Test fun preferOfficialYoutubeTrailer() = runTest {
        val clip = VideoDto("original", "Trailer", "YouTube", "Trailer", true)
        videos = listOf(clip.copy(site = "Vimeo"), clip.copy(type = "Teaser"))
        assertNull(repository.trailer(7).getOrThrow())
        videos = listOf(clip.copy(key = "alternate", official = false), clip)
        assertEquals("original", repository.trailer(7).getOrThrow()?.key)
    }
}
