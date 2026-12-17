package cz.jbenak.npos.backend.model.enums;

/**
 * Result of one attempt to send a data message to EET.
 */
public enum EetSubmissionResult {

    /** Confirmation message with a confirmation code (POK) was received. */
    CONFIRMED,
    /** Message sent in verification mode was processed (error code 0), sale is not registered. */
    VERIFIED,
    /** Error message with a critical error was received. */
    REJECTED,
    /** No response, connection failure or temporary technical error (error code -1) - send again later. */
    TECHNICAL_ERROR
}
