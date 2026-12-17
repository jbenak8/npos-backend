package cz.jbenak.npos.backend.model.enums;

/**
 * Life cycle of a cash register shift.
 */
public enum ShiftStatus {

    OPEN,
    /** Shift was closed on the register, settlement is not confirmed yet. */
    CLOSED,
    /** Settlement of the shift was confirmed. */
    SETTLED
}
