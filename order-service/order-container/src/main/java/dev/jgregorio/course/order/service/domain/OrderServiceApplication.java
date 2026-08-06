package dev.jgregorio.course.order.service.domain;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@EnableJpaRepositories(basePackages = {"dev.jgregorio.course.order.data.access"})
@EntityScan(basePackages = {"dev.jgregorio.course.order.data.access"})
@SpringBootApplication(scanBasePackages = {"dev.jgregorio.course"})
public class OrderServiceApplication {

    static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }
}
