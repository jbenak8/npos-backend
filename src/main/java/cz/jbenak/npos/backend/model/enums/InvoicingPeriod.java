package cz.jbenak.npos.backend.model.enums;

/**
 * How often purchases of a customer on credit are invoiced.
 */
public enum InvoicingPeriod {

    /** Every purchase is invoiced immediately. */
    IMMEDIATE,
    WEEKLY,
    BIWEEKLY,
    MONTHLY
}
