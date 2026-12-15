package id.com.faiz.moviechart.presentation.common

import id.com.faiz.moviechart.domain.model.CatalogException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

fun Throwable.readableMessage() = when (this) {
    is UnknownHostException -> "Tidak ada koneksi internet"
    is SocketTimeoutException -> "Koneksi terlalu lambat"
    is IOException -> "Koneksi terputus. Periksa jaringan Anda."
    is CatalogException -> when (reason) {
        CatalogException.Reason.ACCESS -> "Akses ke TMDB ditolak."
        CatalogException.Reason.MISSING -> "Data tidak ditemukan."
        CatalogException.Reason.BUSY -> "Terlalu banyak permintaan. Coba lagi nanti."
        CatalogException.Reason.SERVER -> "TMDB sedang bermasalah."
    }
    else -> "Data gagal dimuat."
}
