package id.com.faiz.moviechart.domain.model

class CatalogException(val reason: Reason, cause: Throwable) : Exception(cause) {
    enum class Reason { ACCESS, MISSING, BUSY, SERVER }
}
