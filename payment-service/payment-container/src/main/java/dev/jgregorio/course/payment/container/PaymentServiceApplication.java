package dev.jgregorio.course.payment.container;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.kafka.annotation.EnableKafka;

@EnableKafka
@EnableJpaRepositories(basePackages = "dev.jgregorio.course.payment.data.access")
@EntityScan(basePackages = "dev.jgregorio.course.payment.data.access")
@SpringBootApplication(scanBasePackages = "dev.jgregorio.course")
public class PaymentServiceApplication {

    static void main(String[] args) {
        SpringApplication.run(PaymentServiceApplication.class, args);
    }
}
