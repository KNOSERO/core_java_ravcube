package example;

import com.querydsl.core.types.EntityPath;
import com.ravcube.jcube.lib.data.config.BlazeConfig;
import com.ravcube.jcube.lib.data.entity.EntityClass;
import com.ravcube.jcube.lib.data.repository.GenericRepository;
import com.ravcube.jcube.lib.data.service.GenericService;

interface DataConsumer<T extends EntityClass<Long>> extends GenericRepository<T, Long> {
    Class<?> CONFIGURATION = BlazeConfig.class;
}

abstract class DataService<T extends EntityClass<Long>, Q extends EntityPath<T>>
        extends GenericService<T, Q, Long> {
}
