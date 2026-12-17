package cz.jbenak.npos.backend.model.enums;

/**
 * Activation state of a cash register installation.
 */
public enum RegisterActivationStatus {

    /** Register is defined, but no device was paired with it yet. */
    NOT_ACTIVATED,
    ACTIVATED,
    /** Activation was revoked, the device must not communicate with back office. */
    BLOCKED
}
