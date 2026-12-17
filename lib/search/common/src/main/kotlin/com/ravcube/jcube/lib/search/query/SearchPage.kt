package com.ravcube.jcube.lib.search.query

data class SearchPageRequest(val page: Int, val size: Int) {
    init {
        require(page >= 0) { "page must not be negative" }
        require(size > 0) { "size must be greater than zero" }
    }
}

data class SearchPage<T>(
    val content: List<T>,
    val totalElements: Long,
    val request: SearchPageRequest
)
