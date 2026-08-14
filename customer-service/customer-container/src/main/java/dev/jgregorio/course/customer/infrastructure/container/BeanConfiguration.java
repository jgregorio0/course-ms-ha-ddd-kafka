package dev.jgregorio.course.customer.infrastructure.container;

import dev.jgregorio.course.customer.domain.CustomerDomainService;
import dev.jgregorio.course.customer.domain.CustomerDomainServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    public CustomerDomainService customerDomainService() {
        return new CustomerDomainServiceImpl();
    }
}
