package com.ravcube.jcube.lib.event.outbox.config;

import com.ravcube.jcube.lib.event.outbox.entity.OutboxEventEntity;
import java.lang.reflect.Method;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.context.annotation.ImportBeanDefinitionRegistrar;
import org.springframework.core.type.AnnotationMetadata;
import org.springframework.util.ClassUtils;
import org.springframework.util.ReflectionUtils;

public final class OutboxEntityScanRegistrar implements ImportBeanDefinitionRegistrar {

    @Override
    public void registerBeanDefinitions(AnnotationMetadata metadata, BeanDefinitionRegistry registry) {
        ClassLoader loader = getClass().getClassLoader();
        String packagesClass = ClassUtils.isPresent(
                "org.springframework.boot.persistence.autoconfigure.EntityScanPackages", loader)
                ? "org.springframework.boot.persistence.autoconfigure.EntityScanPackages"
                : "org.springframework.boot.autoconfigure.domain.EntityScanPackages";
        Class<?> packages = ClassUtils.resolveClassName(packagesClass, loader);
        Method register = ReflectionUtils.findMethod(packages, "register", BeanDefinitionRegistry.class, String[].class);
        if (register == null) {
            throw new IllegalStateException("Spring Boot nie udostępnia rejestracji pakietów encji");
        }
        ReflectionUtils.invokeMethod(register, null, registry,
                new String[]{OutboxEventEntity.class.getPackageName()});
    }
}
