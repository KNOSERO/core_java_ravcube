package com.ravcube.jcube.lib.search.query

sealed interface SearchPredicate {
    data object MatchAll : SearchPredicate

    data class Term(val field: String, val value: String) : SearchPredicate
    data class Terms(val field: String, val values: List<String>) : SearchPredicate
    data class Match(val field: String, val value: String) : SearchPredicate
    data class MatchPhrase(val field: String, val phrase: String) : SearchPredicate
    data class Prefix(val field: String, val value: String) : SearchPredicate
    data class Wildcard(val field: String, val pattern: String) : SearchPredicate
    data class Exists(val field: String) : SearchPredicate
    data class Range(
        val field: String,
        val operator: RangeOperator,
        val value: Double,
        val upperBound: Double? = null
    ) : SearchPredicate
    data class Fuzzy(val field: String, val value: String) : SearchPredicate
    data class QueryString(val expression: String) : SearchPredicate
    data class Nested(val path: String, val predicate: SearchPredicate) : SearchPredicate
    data class Boolean(
        val must: List<SearchPredicate> = emptyList(),
        val should: List<SearchPredicate> = emptyList(),
        val mustNot: List<SearchPredicate> = emptyList()
    ) : SearchPredicate

    fun must(other: SearchPredicate): SearchPredicate = Boolean(must = listOf(this, other))

    fun should(other: SearchPredicate): SearchPredicate = Boolean(should = listOf(this, other))

    fun mustNot(other: SearchPredicate): SearchPredicate =
        Boolean(must = listOf(this), mustNot = listOf(other))

    fun not(): SearchPredicate = Boolean(mustNot = listOf(this))
}

enum class RangeOperator {
    GT,
    GTE,
    LT,
    LTE,
    BETWEEN
}
