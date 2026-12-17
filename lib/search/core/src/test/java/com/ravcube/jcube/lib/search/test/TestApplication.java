package com.ravcube.jcube.lib.search.test;

import com.ravcube.jcube.lib.search.config.SearchApiConfiguration;
import com.ravcube.jcube.lib.search.service.SearchTestService;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Import;

@SpringBootConfiguration
@EnableAutoConfiguration
@Import({SearchApiConfiguration.class, SearchTestService.class})
class TestApplication {
}
