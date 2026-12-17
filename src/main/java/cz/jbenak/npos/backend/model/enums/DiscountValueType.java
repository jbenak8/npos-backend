package cz.jbenak.npos.backend.model.enums;

/**
 * How the value of a discount is expressed.
 */
public enum DiscountValueType {

    /** Percentage of the price (procentní sleva). */
    PERCENTAGE,
    /** Fixed amount in billing currency (hodnotová sleva). */
    AMOUNT
}
