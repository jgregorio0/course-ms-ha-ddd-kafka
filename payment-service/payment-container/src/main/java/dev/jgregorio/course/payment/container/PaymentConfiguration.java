package dev.jgregorio.course.payment.container;

import dev.jgregorio.course.payment.PaymentDomainService;
import dev.jgregorio.course.payment.PaymentDomainServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PaymentConfiguration {

    @Bean
    public PaymentDomainService paymentDomainService() {
        return new PaymentDomainServiceImpl();
    }
}
