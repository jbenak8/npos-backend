package cz.jbenak.npos.backend.model.enums;

/**
 * Kind of a movement on a customer bonus points balance.
 */
public enum BonusTransactionType {

    EARNED,
    REDEEMED,
    /** Manual correction made in back office. */
    ADJUSTED,
    EXPIRED
}
