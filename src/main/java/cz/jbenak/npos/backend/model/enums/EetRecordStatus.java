package cz.jbenak.npos.backend.model.enums;

/**
 * State of registration of one sale in EET.
 */
public enum EetRecordStatus {

    /** Not confirmed yet - waits for the first or a repeated submission. */
    PENDING,
    /** Confirmation code (POK) was received. */
    CONFIRMED,
    /** Rejected with a critical error, data must be fixed before the next submission. */
    REJECTED
}
