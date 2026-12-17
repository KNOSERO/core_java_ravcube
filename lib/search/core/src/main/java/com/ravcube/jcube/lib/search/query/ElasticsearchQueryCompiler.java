package com.ravcube.jcube.lib.search.query;

import com.ravcube.jcube.lib.search.query.SearchPredicate.Boolean;
import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;

import java.util.List;

public final class ElasticsearchQueryCompiler {

    public Query compile(SearchPredicate predicate) {
        if (predicate instanceof SearchPredicate.MatchAll) {
            return Query.of(query -> query.matchAll(matchAll -> matchAll));
        }
        if (predicate instanceof SearchPredicate.Term term) {
            return Query.of(query -> query.term(termQuery -> termQuery
                    .field(term.getField())
                    .value(FieldValue.of(term.getValue()))));
        }
        if (predicate instanceof SearchPredicate.Terms terms) {
            List<FieldValue> values = terms.getValues().stream().map(FieldValue::of).toList();
            return Query.of(query -> query.terms(termsQuery -> termsQuery
                    .field(terms.getField())
                    .terms(value -> value.value(values))));
        }
        if (predicate instanceof SearchPredicate.Match match) {
            return Query.of(query -> query.match(matchQuery -> matchQuery
                    .field(match.getField())
                    .query(FieldValue.of(match.getValue()))));
        }
        if (predicate instanceof SearchPredicate.MatchPhrase matchPhrase) {
            return Query.of(query -> query.matchPhrase(matchQuery -> matchQuery
                    .field(matchPhrase.getField())
                    .query(matchPhrase.getPhrase())));
        }
        if (predicate instanceof SearchPredicate.Prefix prefix) {
            return Query.of(query -> query.prefix(prefixQuery -> prefixQuery
                    .field(prefix.getField())
                    .value(prefix.getValue())
                    .caseInsensitive(true)));
        }
        if (predicate instanceof SearchPredicate.Wildcard wildcard) {
            return Query.of(query -> query.wildcard(wildcardQuery -> wildcardQuery
                    .field(wildcard.getField())
                    .value(wildcard.getPattern())
                    .caseInsensitive(true)));
        }
        if (predicate instanceof SearchPredicate.Exists exists) {
            return Query.of(query -> query.exists(existsQuery -> existsQuery.field(exists.getField())));
        }
        if (predicate instanceof SearchPredicate.Range range) {
            return compileRange(range);
        }
        if (predicate instanceof SearchPredicate.Fuzzy fuzzy) {
            return Query.of(query -> query.fuzzy(fuzzyQuery -> fuzzyQuery
                    .field(fuzzy.getField())
                    .value(fuzzy.getValue())));
        }
        if (predicate instanceof SearchPredicate.QueryString queryString) {
            return Query.of(query -> query.queryString(queryStringQuery ->
                    queryStringQuery.query(queryString.getExpression())));
        }
        if (predicate instanceof SearchPredicate.Nested nested) {
            Query nestedQuery = compile(nested.getPredicate());
            return Query.of(query -> query.nested(nestedQueryBuilder -> nestedQueryBuilder
                    .path(nested.getPath())
                    .query(nestedQuery)));
        }
        if (predicate instanceof Boolean bool) {
            List<Query> must = compileAll(bool.getMust());
            List<Query> should = compileAll(bool.getShould());
            List<Query> mustNot = compileAll(bool.getMustNot());
            return Query.of(query -> query.bool(boolQuery -> {
                if (!must.isEmpty()) {
                    boolQuery.must(must);
                }
                if (!should.isEmpty()) {
                    boolQuery.should(should);
                }
                if (!mustNot.isEmpty()) {
                    boolQuery.mustNot(mustNot);
                }
                return boolQuery;
            }));
        }
        throw new IllegalArgumentException("Unsupported search predicate: " + predicate.getClass().getName());
    }

    private Query compileRange(SearchPredicate.Range range) {
        String field = range.getField();
        double value = range.getValue();
        return switch (range.getOperator()) {
            case GT -> Query.of(query -> query.range(r -> r.number(n -> n.field(field).gt(value))));
            case GTE -> Query.of(query -> query.range(r -> r.number(n -> n.field(field).gte(value))));
            case LT -> Query.of(query -> query.range(r -> r.number(n -> n.field(field).lt(value))));
            case LTE -> Query.of(query -> query.range(r -> r.number(n -> n.field(field).lte(value))));
            case BETWEEN -> {
                Double upperBound = range.getUpperBound();
                if (upperBound == null) {
                    throw new IllegalArgumentException("between predicate requires an upper bound");
                }
                yield Query.of(query -> query.range(r -> r.number(n -> n
                        .field(field)
                        .gte(value)
                        .lte(upperBound))));
            }
        };
    }

    private List<Query> compileAll(List<SearchPredicate> predicates) {
        return predicates.stream().map(this::compile).toList();
    }
}
