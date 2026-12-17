package com.ravcube.jcube.lib.search.service;

import com.ravcube.jcube.lib.search.query.SearchPredicate;
import com.ravcube.jcube.lib.search.query.SearchPage;
import com.ravcube.jcube.lib.search.query.SearchPageRequest;
import com.ravcube.jcube.lib.search.query.SearchQuery;
import com.ravcube.jcube.lib.search.repository.GenericSearchRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

public abstract class SearchService<T, ID> {

    private static final SearchQuery SEARCH_QUERY = new SearchQuery();
    protected final GenericSearchRepository<T, ID> repository;

    protected SearchService(GenericSearchRepository<T, ID> repository) {
        this.repository = Objects.requireNonNull(repository, "repository must not be null");
    }

    public Optional<T> findById(ID id) {
        return repository.findById(id);
    }

    public Optional<T> findOne(Function<SearchQuery, SearchPredicate> params) {
        return repository.findOne(toPredicate(params));
    }

    public List<T> findAll(Function<SearchQuery, SearchPredicate> params) {
        return repository.findAll(toPredicate(params));
    }

    public Page<T> findPage(Function<SearchQuery, SearchPredicate> params, Pageable pageable) {
        Pageable request = Objects.requireNonNull(pageable, "pageable must not be null");
        SearchPage<T> result = repository.findPage(
                toPredicate(params),
                new SearchPageRequest(request.getPageNumber(), request.getPageSize())
        );
        return new PageImpl<>(result.getContent(), request, result.getTotalElements());
    }

    public long count(Function<SearchQuery, SearchPredicate> params) {
        return repository.count(toPredicate(params));
    }

    public boolean exists(Function<SearchQuery, SearchPredicate> params) {
        return repository.exists(toPredicate(params));
    }

    public T create(T document) {
        return repository.save(document);
    }

    public Iterable<T> createAll(Iterable<T> documents) {
        return repository.saveAll(documents);
    }

    public void deleteById(ID id) {
        repository.deleteById(id);
    }

    public void delete(T document) {
        repository.delete(document);
    }

    private SearchPredicate toPredicate(Function<SearchQuery, SearchPredicate> params) {
        Function<SearchQuery, SearchPredicate> queryParams = Objects.requireNonNull(params, "params must not be null");
        SearchPredicate predicate = queryParams.apply(SEARCH_QUERY);
        return Objects.requireNonNull(predicate, "params must return predicate");
    }
}
