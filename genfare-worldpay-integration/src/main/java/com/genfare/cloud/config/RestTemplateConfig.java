package com.genfare.cloud.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * Spring configuration class for HTTP client setup in the Genfare Worldpay Integration.
 * 
 * <p>This configuration provides the necessary HTTP client beans for communicating
 * with external services, particularly Worldpay's payment processing endpoints.
 * The RestTemplate is configured with default settings suitable for ISO 8583
 * message transmission over HTTP.</p>
 * 
 * @author Amar Alte
 * @version 1.0
 * @since 1.0
 * @see RestTemplate
 */
@Configuration
public class RestTemplateConfig {

    /**
     * Creates a RestTemplate bean for HTTP communication with external services.
     * 
     * <p>This RestTemplate is used primarily for transmitting ISO 8583 messages
     * to Worldpay's certification environment. It uses default configuration
     * suitable for binary message transmission over HTTP.</p>
     * 
     * @return configured RestTemplate instance for HTTP operations
     */
    @Bean
    RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
