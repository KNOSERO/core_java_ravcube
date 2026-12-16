package com.ravcube.jcube.lib.search.service;

import com.ravcube.jcube.lib.search.document.SearchTestDocument;
import com.ravcube.jcube.lib.search.repository.GenericSearchRepository;
import org.springframework.stereotype.Service;

@Service
public class SearchTestService extends SearchService<SearchTestDocument, String> {
    public SearchTestService(GenericSearchRepository<SearchTestDocument, String> repository) {
        super(repository);
    }
}
