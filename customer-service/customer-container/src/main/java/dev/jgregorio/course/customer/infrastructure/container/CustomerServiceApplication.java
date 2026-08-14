package dev.jgregorio.course.customer.infrastructure.container;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@EnableJpaRepositories(basePackages = {
        "dev.jgregorio.course.customer.infrastructure.data.access",
        "dev.jgregorio.course.data.access"})
@EntityScan(basePackages = {
        "dev.jgregorio.course.customer.infrastructure.data.access",
        "dev.jgregorio.course.data.access"})
@SpringBootApplication(scanBasePackages = {"dev.jgregorio.course"})
public class CustomerServiceApplication {

    static void main(String[] args) {
        SpringApplication.run(CustomerServiceApplication.class, args);
    }
}
