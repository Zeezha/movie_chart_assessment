package id.com.faiz.moviechart.data.remote

import id.com.faiz.moviechart.domain.model.CatalogException
import id.com.faiz.moviechart.domain.model.CatalogException.Reason
import retrofit2.HttpException

internal fun Exception.toCatalogError(): Exception {
    if (this !is HttpException) return this
    val reason = when (code()) {
        401, 403 -> Reason.ACCESS
        404 -> Reason.MISSING
        429 -> Reason.BUSY
        else -> Reason.SERVER
    }
    return CatalogException(reason, this)
}
