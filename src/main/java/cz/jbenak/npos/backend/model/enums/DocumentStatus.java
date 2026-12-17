package cz.jbenak.npos.backend.model.enums;

/**
 * Life cycle of back office documents (goods receipts, delivery notes, stock documents, settlements). Only a {@link #POSTED} document affects stock levels, prices and balances.
 */
public enum DocumentStatus {

    /** Being prepared (rozpracovaný), can still be edited. */
    DRAFT,
    /** Posted (zaúčtovaný) - stock movements and price changes were generated, document is read only. */
    POSTED,
    /** Cancelled (stornovaný) - effects of the document were reverted. */
    CANCELLED
}
