package com.ravcube.jcube.lib.search.query

class SearchQuery {
    fun matchAll(): SearchPredicate = SearchPredicate.MatchAll

    fun term(field: String, value: String): SearchPredicate.Term =
        SearchPredicate.Term(requireText(field, "field"), requireNotNull(value))

    fun terms(field: String, vararg values: String): SearchPredicate.Terms = terms(field, values.asList())

    fun terms(field: String, values: Collection<String>): SearchPredicate.Terms {
        require(values.isNotEmpty()) { "values must not be empty" }
        return SearchPredicate.Terms(
            requireText(field, "field"),
            values.map { requireNotNull(it) }
        )
    }

    fun match(field: String, value: String): SearchPredicate.Match =
        SearchPredicate.Match(requireText(field, "field"), requireNotNull(value))

    fun matchPhrase(field: String, phrase: String): SearchPredicate.MatchPhrase =
        SearchPredicate.MatchPhrase(requireText(field, "field"), requireNotNull(phrase))

    fun prefix(field: String, prefix: String): SearchPredicate.Prefix =
        SearchPredicate.Prefix(requireText(field, "field"), requireNotNull(prefix))

    fun wildcard(field: String, pattern: String): SearchPredicate.Wildcard =
        SearchPredicate.Wildcard(requireText(field, "field"), requireNotNull(pattern))

    fun exists(field: String): SearchPredicate.Exists =
        SearchPredicate.Exists(requireText(field, "field"))

    fun notExists(field: String): SearchPredicate = exists(field).not()

    fun gt(field: String, value: Double): SearchPredicate.Range = range(field, RangeOperator.GT, value)

    fun gte(field: String, value: Double): SearchPredicate.Range = range(field, RangeOperator.GTE, value)

    fun lt(field: String, value: Double): SearchPredicate.Range = range(field, RangeOperator.LT, value)

    fun lte(field: String, value: Double): SearchPredicate.Range = range(field, RangeOperator.LTE, value)

    fun between(field: String, fromInclusive: Double, toInclusive: Double): SearchPredicate.Range {
        require(fromInclusive <= toInclusive) { "fromInclusive must not exceed toInclusive" }
        return SearchPredicate.Range(
            requireText(field, "field"),
            RangeOperator.BETWEEN,
            fromInclusive,
            toInclusive
        )
    }

    fun fuzzy(field: String, value: String): SearchPredicate.Fuzzy =
        SearchPredicate.Fuzzy(requireText(field, "field"), requireNotNull(value))

    fun queryString(expression: String): SearchPredicate.QueryString =
        SearchPredicate.QueryString(requireText(expression, "queryExpression"))

    fun `in`(path: String): ScopedSearchQuery = ScopedSearchQuery(this, requireText(path, "path"))

    fun nestedTerm(path: String, field: String, value: String): SearchPredicate =
        `in`(path).term(field, value)

    fun nestedMatch(path: String, field: String, value: String): SearchPredicate =
        `in`(path).match(field, value)

    private fun range(field: String, operator: RangeOperator, value: Double) =
        SearchPredicate.Range(requireText(field, "field"), operator, value)

    class ScopedSearchQuery internal constructor(
        private val query: SearchQuery,
        private val path: String
    ) {
        fun `in`(nestedPath: String): ScopedSearchQuery =
            ScopedSearchQuery(query, "$path.${requireText(nestedPath, "nestedPath")}")

        fun term(field: String, value: String) = wrap(query.term(qualify(field), value))
        fun terms(field: String, vararg values: String) = wrap(query.terms(qualify(field), *values))
        fun terms(field: String, values: Collection<String>) = wrap(query.terms(qualify(field), values))
        fun match(field: String, value: String) = wrap(query.match(qualify(field), value))
        fun matchPhrase(field: String, phrase: String) = wrap(query.matchPhrase(qualify(field), phrase))
        fun prefix(field: String, prefix: String) = wrap(query.prefix(qualify(field), prefix))
        fun wildcard(field: String, pattern: String) = wrap(query.wildcard(qualify(field), pattern))
        fun exists(field: String) = wrap(query.exists(qualify(field)))
        fun notExists(field: String) = wrap(query.notExists(qualify(field)))
        fun gt(field: String, value: Double) = wrap(query.gt(qualify(field), value))
        fun gte(field: String, value: Double) = wrap(query.gte(qualify(field), value))
        fun lt(field: String, value: Double) = wrap(query.lt(qualify(field), value))
        fun lte(field: String, value: Double) = wrap(query.lte(qualify(field), value))
        fun between(field: String, fromInclusive: Double, toInclusive: Double) =
            wrap(query.between(qualify(field), fromInclusive, toInclusive))
        fun fuzzy(field: String, value: String) = wrap(query.fuzzy(qualify(field), value))

        private fun qualify(field: String) = "$path.${requireText(field, "field")}"
        private fun wrap(predicate: SearchPredicate) = SearchPredicate.Nested(path, predicate)
    }
}

private fun requireText(value: String, name: String): String {
    require(value.isNotBlank()) { "$name must not be blank" }
    return value
}
