package com.ravcube.jcube.lib.search.repository;

import com.ravcube.jcube.lib.search.query.SearchPredicate;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface GenericSearchRepository<T, ID>
        extends ElasticsearchRepository<T, ID>, SearchQueryExecutor<T> {
}
