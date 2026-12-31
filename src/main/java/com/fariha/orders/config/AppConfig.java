package com.fariha.orders.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * CONFIGURATION — beans that Spring cannot create by component scanning.
 *
 * <p>Classes from our own code get {@code @Service} / {@code @Repository} and
 * are found automatically. But a class like {@link Clock} comes from the JDK:
 * we cannot annotate it. So we declare it here with {@code @Bean}: this
 * method IS the recipe, and Spring calls it once and manages the result as a
 * bean that any service can then receive by constructor injection.
 *
 * <p>Rule of thumb to say in interviews: "If I own the class, I annotate it.
 * If I don't own the class, I declare a @Bean for it in a @Configuration
 * class."
 */
@Configuration
public class AppConfig {

    /** The system clock as a bean — services inject Clock instead of calling
     *  LocalDateTime.now() directly, which makes time-based code testable
     *  (a test can inject a fixed clock). */
    @Bean
    public Clock systemClock() {
        return Clock.systemDefaultZone();
    }
}
