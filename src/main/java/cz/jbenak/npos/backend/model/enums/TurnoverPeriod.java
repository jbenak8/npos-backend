package cz.jbenak.npos.backend.model.enums;

/**
 * Period over which customer turnover is accumulated for a bonus program.
 */
public enum TurnoverPeriod {

    MONTH,
    QUARTER,
    YEAR,
    /** Whole life of the customer account. */
    LIFETIME
}
