package com.fariha.orders;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the service.
 *
 * <p>{@code @SpringBootApplication} does three things:
 * <ul>
 *   <li>@Configuration — this class can define beans</li>
 *   <li>@EnableAutoConfiguration — Spring Boot configures web, Jackson, etc.
 *       from the starters on the classpath (see pom.xml)</li>
 *   <li>@ComponentScan — Spring finds @RestController, @Service and
 *       @Repository classes under com.fariha.orders and creates them as beans</li>
 * </ul>
 */
@SpringBootApplication
public class OrdersApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrdersApplication.class, args);
    }
}
