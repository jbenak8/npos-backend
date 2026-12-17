package cz.jbenak.npos.backend.model.enums;

/**
 * Where a discount applied on a sales document came from.
 */
public enum DiscountOrigin {

    /** Entered ad hoc by the cashier. */
    MANUAL,
    /** Discount definition chosen by the cashier or applied automatically. */
    DEFINITION,
    /** Standing discount of the customer account. */
    CUSTOMER,
    /** Turnover tier of a bonus program. */
    BONUS_TIER,
    /** Redemption of bonus points. */
    BONUS_REDEMPTION
}
