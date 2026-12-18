package com.ib.smurf_desk_2.security;

import com.github.benmanes.caffeine.jcache.configuration.CaffeineConfiguration;
import org.springframework.boot.cache.autoconfigure.JCacheManagerCustomizer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.List;
import java.util.OptionalLong;

@Configuration
@EnableCaching
public class RateLimitCacheConfiguration {
    @Bean
    JCacheManagerCustomizer rateLimitCaches() {
        return manager -> {
            for (String name : List.of("login-buckets", "api-buckets", "user-buckets")) {
                if (manager.getCache(name) == null) {
                    var config = new CaffeineConfiguration<>();
                    config.setStoreByValue(false);
                    config.setMaximumSize(OptionalLong.of(100_000));
                    config.setExpireAfterAccess(OptionalLong.of(Duration.ofMinutes(10).toNanos()));
                    manager.createCache(name, config);
                }
            }
        };
    }
}
