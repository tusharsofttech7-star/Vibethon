package com.stark.vibeathon.config;

import org.hibernate.cfg.AvailableSettings;
import org.springframework.boot.autoconfigure.orm.jpa.HibernatePropertiesCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableTransactionManagement
public class JpaConfig {

    /**
     * Applies baseline Hibernate settings consistently across environments while
     * leaving datasource and schema properties in application.properties.
     */
    @Bean
    public HibernatePropertiesCustomizer hibernatePropertiesCustomizer() {
        return hibernateProperties -> {
            hibernateProperties.putIfAbsent(AvailableSettings.STATEMENT_BATCH_SIZE, 25);
            hibernateProperties.putIfAbsent(AvailableSettings.ORDER_INSERTS, true);
            hibernateProperties.putIfAbsent(AvailableSettings.ORDER_UPDATES, true);
        };
    }
}
