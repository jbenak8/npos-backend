package cz.jbenak.npos.backend.model.enums;

/**
 * Kind of an internal stock document.
 */
public enum StockDocumentType {

    /** Own consumption (vlastní spotřeba). */
    OWN_CONSUMPTION,
    /** Write-off of damaged, expired or lost goods (odpis). */
    WRITE_OFF,
    /** Manual correction of stock quantity, positive or negative (korekce). */
    CORRECTION,
    /** Transfer between two warehouses (převodka). */
    TRANSFER
}
