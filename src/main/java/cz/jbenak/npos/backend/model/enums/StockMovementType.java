package cz.jbenak.npos.backend.model.enums;

/**
 * Kind of a single stock ledger entry.
 */
public enum StockMovementType {

    OPENING_BALANCE,
    GOODS_RECEIPT,
    GOODS_ISSUE,
    SALE,
    SALE_RETURN,
    OWN_CONSUMPTION,
    WRITE_OFF,
    CORRECTION,
    TRANSFER_IN,
    TRANSFER_OUT,
    STOCK_TAKE_SURPLUS,
    STOCK_TAKE_SHORTAGE
}
