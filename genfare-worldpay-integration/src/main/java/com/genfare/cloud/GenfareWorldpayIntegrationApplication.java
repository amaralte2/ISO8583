package com.genfare.cloud;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;

/**
 * Main Spring Boot application class for the Genfare Worldpay Integration system.
 * 
 * <p>This application provides ISO 8583 message processing capabilities for payment
 * authorization transactions between Genfare's transit systems and Worldpay's
 * payment processing platform. The integration handles the complete payment
 * authorization flow including message construction, transmission, and response processing.</p>
 * 
 * <p><strong>Key Features:</strong></p>
 * <ul>
 *   <li>RESTful API for payment authorization requests</li>
 *   <li>ISO 8583 message construction and parsing</li>
 *   <li>Worldpay certification environment integration</li>
 *   <li>Comprehensive validation and error handling</li>
 *   <li>Automatic retry mechanism for failed transactions</li>
 * </ul>
 * 
 * <p>The application is configured with retry capabilities for handling transient
 * failures during payment processing operations.</p>
 * 
 * @author Amar Alte
 * @version 1.0
 * @since 1.0
 */
@SpringBootApplication
@EnableRetry
public class GenfareWorldpayIntegrationApplication {

	/**
	 * Main method to start the Spring Boot application.
	 * 
	 * @param args command line arguments
	 */
	public static void main(String[] args) {
		SpringApplication.run(GenfareWorldpayIntegrationApplication.class, args);
	}

}
