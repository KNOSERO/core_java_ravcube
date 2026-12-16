package com.ravcube.lib.search.service;

import com.ravcube.lib.search.document.SearchTestDocument;
import com.ravcube.lib.search.repository.GenericSearchRepository;
import org.springframework.stereotype.Service;

@Service
public class SearchTestService extends SearchService<SearchTestDocument, String> {
    public SearchTestService(GenericSearchRepository<SearchTestDocument, String> repository) {
        super(repository);
    }
}
