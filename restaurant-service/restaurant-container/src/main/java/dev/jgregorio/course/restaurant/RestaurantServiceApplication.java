package dev.jgregorio.course.restaurant;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;


@EntityScan(basePackages = {
        "dev.jgregorio.course.restaurant.infrastructure.data.access",
        "dev.jgregorio.course.data.access"})
@EnableJpaRepositories(basePackages = "dev.jgregorio.course.restaurant")
@SpringBootApplication(scanBasePackages = "dev.jgregorio.course")
public class RestaurantServiceApplication {

    static void main(String[] args) {
        SpringApplication.run(RestaurantServiceApplication.class, args);
    }
}
