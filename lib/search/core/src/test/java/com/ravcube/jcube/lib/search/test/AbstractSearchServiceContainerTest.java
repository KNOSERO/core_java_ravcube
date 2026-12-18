package com.ravcube.jcube.lib.search.test;

import com.ravcube.jcube.lib.search.document.SearchTestDocument;
import com.ravcube.jcube.lib.search.document.SearchTestRelation;
import com.ravcube.jcube.lib.search.document.SearchTestRelationDetail;
import com.ravcube.jcube.lib.search.query.SearchPredicate;
import com.ravcube.jcube.lib.search.query.SearchQuery;
import com.ravcube.jcube.lib.search.repo.SearchTestRepository;
import com.ravcube.jcube.lib.search.service.SearchTestService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Function;

import static com.ravcube.jcube.test.awaitility.Eventually.until;
import static com.ravcube.jcube.test.elasticsearch.ElasticsearchTestProfiles.TEST_ELASTICSEARCH_PROFILE;

@ActiveProfiles({"elasticsearch", TEST_ELASTICSEARCH_PROFILE})
@SpringBootTest(classes = TestApplication.class)
@ResourceLock("search-test-index")
abstract class AbstractSearchServiceContainerTest {

    @Autowired
    protected SearchTestService service;

    @Autowired
    protected SearchTestRepository repository;

    @BeforeEach
    void clearIndex() {
        repository.deleteAll();
        waitUntil(() -> repository.count() == 0, Duration.ofSeconds(5));
    }

    protected SearchTestDocument document(String code, String name) {
        return document(code, name, 0);
    }

    protected SearchTestDocument document(String code, String name, int priority) {
        return document(code, name, priority, List.of());
    }

    protected SearchTestDocument document(String code, String name, int priority, List<SearchTestRelation> relations) {
        return document(code, name, priority, relations, List.of());
    }

    protected SearchTestDocument document(String code, String name, int priority,
                                          List<SearchTestRelation> relations, List<SearchTestRelation> labels) {
        return new SearchTestDocument(UUID.randomUUID().toString(), code, name, priority, relations, labels);
    }

    protected SearchTestRelation relation(String key, String value) {
        return new SearchTestRelation(key, value);
    }

    protected SearchTestRelation relation(String key, String value, List<SearchTestRelationDetail> details) {
        return new SearchTestRelation(key, value, details);
    }

    protected SearchTestRelationDetail relationDetail(String key, String value) {
        return new SearchTestRelationDetail(key, value);
    }

    protected void waitUntilCount(Function<SearchQuery, SearchPredicate> params, long expectedCount, Duration timeout) {
        waitUntil(() -> service.count(params) == expectedCount, timeout);
    }

    protected void waitUntil(BooleanSupplier condition, Duration timeout) {
        until(timeout, Duration.ofMillis(100), condition);
    }
}
