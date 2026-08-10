package dev.jgregorio.course.payment.container;

import dev.jgregorio.course.payment.domain.PaymentDomainService;
import dev.jgregorio.course.payment.domain.PaymentDomainServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PaymentConfiguration {

    @Bean
    public PaymentDomainService paymentDomainService() {
        return new PaymentDomainServiceImpl();
    }
}
