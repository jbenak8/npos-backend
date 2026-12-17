package cz.jbenak.npos.backend.model.enums;

/**
 * Extent of a stock take (inventura).
 */
public enum StockTakeType {

    /** All items of the warehouse. */
    FULL,
    /** Selected items or one item category only. */
    PARTIAL
}
