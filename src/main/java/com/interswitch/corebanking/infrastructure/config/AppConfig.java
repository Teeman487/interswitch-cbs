package com.interswitch.corebanking.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * AppConfig as per LLD specification.
 */
@Configuration
@EnableScheduling
public class AppConfig {

    /**
     * ThreadPoolTaskExecutor for async operations.
     * Used by expiry scheduler async operations.
     */
    @Bean(name = "taskExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(10);
        executor.setThreadNamePrefix("cbs-async-");
        executor.initialize();
        return executor;
    }
}
