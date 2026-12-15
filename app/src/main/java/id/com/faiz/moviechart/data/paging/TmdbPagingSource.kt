package id.com.faiz.moviechart.data.paging

import id.com.faiz.moviechart.data.remote.toCatalogError
import androidx.paging.PagingSource
import androidx.paging.PagingState
import kotlinx.coroutines.CancellationException

abstract class TmdbPagingSource<T : Any>(private val maxPage: Int) : PagingSource<Int, T>() {
    protected abstract suspend fun page(number: Int): Pair<List<T>, Int>

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, T> = try {
        val number = params.key ?: 1
        val (rows, total) = page(number)
        LoadResult.Page(
            data = rows,
            prevKey = if (number > 1) number - 1 else null,
            nextKey = if (rows.isNotEmpty() && number < minOf(total, maxPage)) number + 1 else null
        )
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (error: Exception) {
        LoadResult.Error(error.toCatalogError())
    }

    override fun getRefreshKey(state: PagingState<Int, T>): Int? {
        val anchor = state.anchorPosition ?: return null
        val current = state.closestPageToPosition(anchor) ?: return null
        return current.prevKey?.plus(1) ?: current.nextKey?.minus(1)
    }
}
