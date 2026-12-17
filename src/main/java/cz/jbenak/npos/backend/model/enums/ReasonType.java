package cz.jbenak.npos.backend.model.enums;

/**
 * Operation for which a reason code can be chosen.
 */
public enum ReasonType {

    RETURN,
    CANCELLATION,
    DISCOUNT,
    PRICE_CHANGE,
    WRITE_OFF,
    STOCK_CORRECTION,
    OWN_CONSUMPTION,
    CASH_INCOME,
    CASH_EXPENSE
}
