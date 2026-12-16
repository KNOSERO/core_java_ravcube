package com.ravcube.jcube.lib.search.repository;

import com.ravcube.jcube.lib.search.query.ElasticsearchQueryCompiler;
import com.ravcube.jcube.lib.search.query.SearchPage;
import com.ravcube.jcube.lib.search.query.SearchPageRequest;
import com.ravcube.jcube.lib.search.query.SearchPredicate;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.repository.support.ElasticsearchEntityInformation;
import org.springframework.data.elasticsearch.repository.support.SimpleElasticsearchRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class GenericSearchRepositoryImpl<T, ID> extends SimpleElasticsearchRepository<T, ID>
        implements SearchQueryExecutor<T> {

    private final ElasticsearchOperations operations;
    private final Class<T> entityClass;
    private final ElasticsearchQueryCompiler queryCompiler = new ElasticsearchQueryCompiler();

    public GenericSearchRepositoryImpl(ElasticsearchEntityInformation<T, ID> metadata,
                                       ElasticsearchOperations operations) {
        super(metadata, operations);
        this.operations = Objects.requireNonNull(operations, "operations must not be null");
        this.entityClass = Objects.requireNonNull(metadata, "metadata must not be null").getJavaType();
    }

    @Override
    public Optional<T> findOne(SearchPredicate predicate) {
        final SearchHits<T> searchHits = operations.search(buildQuery(predicate), entityClass);
        if (!searchHits.hasSearchHits()) {
            return Optional.empty();
        }
        return Optional.of(searchHits.getSearchHit(0).getContent());
    }

    @Override
    public List<T> findAll(SearchPredicate predicate) {
        return operations.search(buildQuery(predicate), entityClass)
                .getSearchHits()
                .stream()
                .map(SearchHit::getContent)
                .toList();
    }

    @Override
    public SearchPage<T> findPage(SearchPredicate predicate, SearchPageRequest request) {
        SearchPageRequest pageRequest = Objects.requireNonNull(request, "request must not be null");
        final Pageable page = PageRequest.of(pageRequest.getPage(), pageRequest.getSize());
        final SearchHits<T> searchHits = operations.search(buildQuery(predicate, page), entityClass);
        final List<T> content = searchHits.getSearchHits()
                .stream()
                .map(SearchHit::getContent)
                .toList();

        return new SearchPage<>(content, searchHits.getTotalHits(), pageRequest);
    }

    @Override
    public long count(SearchPredicate predicate) {
        return operations.count(buildQuery(predicate), entityClass);
    }

    @Override
    public boolean exists(SearchPredicate predicate) {
        return count(predicate) > 0;
    }

    private NativeQuery buildQuery(SearchPredicate predicate) {
        return buildQuery(predicate, null);
    }

    private NativeQuery buildQuery(SearchPredicate predicate,
                                   Pageable pageable) {
        SearchPredicate queryPredicate = Objects.requireNonNull(predicate, "predicate must not be null");
        return NativeQuery.builder()
                .withQuery(queryCompiler.compile(queryPredicate))
                .withPageable(pageable)
                .build();
    }
}
