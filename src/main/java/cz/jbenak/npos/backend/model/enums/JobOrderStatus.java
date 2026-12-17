package cz.jbenak.npos.backend.model.enums;

/**
 * Life cycle of a job order (zakázkový list).
 */
public enum JobOrderStatus {

    /** Order was accepted from the customer. */
    ACCEPTED,
    IN_PROGRESS,
    /** Work is finished, order waits for hand over. */
    COMPLETED,
    /** Handed over to the customer and billed. */
    HANDED_OVER,
    CANCELLED
}
