package com.genfare.cloud.config;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


import com.solab.iso8583.IsoMessage;
import com.solab.iso8583.MessageFactory;
import com.solab.iso8583.parse.ConfigParser;

/**
 * Spring configuration class for ISO 8583 message factory setup.
 * 
 * <p>This configuration class provides the necessary beans for ISO 8583 message
 * processing in the Genfare Worldpay Integration application. It configures the
 * J8583 library's MessageFactory with custom field definitions and message
 * templates required for Worldpay payment processing.</p>
 * 
 * <p>The configuration is loaded from an XML file that defines ISO 8583 message
 * structure, field types, lengths, and encoding rules specific to Worldpay's
 * certification environment requirements.</p>
 * 
 * @author Amar Alte
 * @version 1.0
 * @since 1.0
 * @see MessageFactory
 * @see IsoMessage
 */
@Configuration
public class MessageFactoryConfig {
	
	private static final Logger logger = LoggerFactory.getLogger(MessageFactoryConfig.class);
	
	/** Path to the ISO 8583 configuration file in the classpath */
	private static final String DEFAULT_CONFIG = "/j8583.xml";

	/**
	 * Creates and configures an ISO 8583 MessageFactory bean for the application.
	 * 
	 * <p>This method loads the ISO 8583 message configuration from an XML file
	 * located in the classpath and creates a fully configured MessageFactory
	 * instance. The factory is used throughout the application to create, parse,
	 * and manipulate ISO 8583 messages for Worldpay communication.</p>
	 * 
	 * <p><strong>Configuration Process:</strong></p>
	 * <ol>
	 *   <li>Loads XML configuration file from classpath</li>
	 *   <li>Parses configuration using J8583 ConfigParser</li>
	 *   <li>Configures message templates and field definitions</li>
	 *   <li>Returns ready-to-use MessageFactory instance</li>
	 * </ol>
	 * 
	 * <p><strong>Configuration File Structure:</strong></p>
	 * <p>The j8583.xml file defines:</p>
	 * <ul>
	 *   <li>Message type indicators (MTI) and their templates</li>
	 *   <li>Data element field definitions and types</li>
	 *   <li>Field lengths and encoding specifications</li>
	 *   <li>Composite field structures</li>
	 * </ul>
	 * 
	 * @return a fully configured MessageFactory instance for ISO 8583 message processing
	 * @throws FileNotFoundException if the j8583.xml configuration file is not found
	 * @throws UncheckedIOException if an I/O error occurs while reading the configuration
	 * @throws RuntimeException if configuration parsing fails or unexpected errors occur
	 */
	@Bean
	MessageFactory<IsoMessage> isoMessageFactory() {
		MessageFactory<IsoMessage> factory = new MessageFactory<>();
		try (InputStream xmlConfig = MessageFactoryConfig.class.getResourceAsStream(DEFAULT_CONFIG)) {
			if (xmlConfig == null) {
				logger.error("ISO 8583 config file not found: {}", DEFAULT_CONFIG);
				throw new FileNotFoundException("Configuration file missing: " + DEFAULT_CONFIG);
			}

			logger.info("Loading ISO 8583 configuration from: {}", DEFAULT_CONFIG);
			ConfigParser.configureFromReader(factory, new InputStreamReader(xmlConfig, StandardCharsets.UTF_8));
			
			factory.setCharacterEncoding(StandardCharsets.UTF_8.name());
			factory.setUseBinaryBitmap(true);
			factory.setUseBinaryMessages(true);  
			factory.setBinaryFields(true);
			
			logger.info("MessageFactory configured successfully.");
			return factory;

		} catch (IOException e) {
			logger.error("IOException while reading ISO 8583 config file: {}", DEFAULT_CONFIG, e);
			throw new UncheckedIOException("Failed to read config file", e);

		} catch (Exception e) {
			logger.error("Unexpected error during MessageFactory creation", e);
			throw new RuntimeException("Factory setup failed", e);
		}
	}
}
