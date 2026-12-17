package com.ravcube.jcube.lib.search.repository

import com.ravcube.jcube.lib.search.query.SearchPage
import com.ravcube.jcube.lib.search.query.SearchPageRequest
import com.ravcube.jcube.lib.search.query.SearchPredicate
import java.util.Optional

interface SearchQueryExecutor<T> {
    fun findOne(predicate: SearchPredicate): Optional<T>

    fun findAll(predicate: SearchPredicate): List<T>

    fun findPage(predicate: SearchPredicate, request: SearchPageRequest): SearchPage<T>

    fun count(predicate: SearchPredicate): Long

    fun exists(predicate: SearchPredicate): Boolean
}
