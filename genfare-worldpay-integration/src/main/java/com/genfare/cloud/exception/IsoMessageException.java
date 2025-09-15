package com.genfare.cloud.exception;

/**
 * Exception thrown when ISO 8583 message construction or processing fails.
 * 
 * <p>This exception is thrown when errors occur during ISO 8583 message creation,
 * serialization, or parsing operations. It indicates issues with message structure,
 * field encoding, or configuration problems that prevent proper message handling.</p>
 * 
 * <p>Common scenarios that trigger this exception:</p>
 * <ul>
 *   <li>Invalid field data during message construction</li>
 *   <li>Message factory configuration errors</li>
 *   <li>Field encoding/decoding failures</li>
 *   <li>Message parsing errors from malformed data</li>
 * </ul>
 * 
 * @author Amar Alte
 * @version 1.0
 * @since 1.0
 * @see com.solab.iso8583.IsoMessage
 */
public class IsoMessageException extends RuntimeException {
	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a new ISO message exception with the specified detail message.
	 * 
	 * @param message the detail message explaining the cause of the exception
	 */
	public IsoMessageException(String message) {
		super(message);
	}

	/**
	 * Constructs a new ISO message exception with the specified detail message and cause.
	 * 
	 * @param message the detail message explaining the cause of the exception
	 * @param cause the underlying cause of this exception
	 */
	public IsoMessageException(String message, Throwable cause) {
		super(message, cause);
	}
}