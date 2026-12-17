package cz.jbenak.npos.backend.model.enums;

/**
 * What caused an item price change.
 */
public enum PriceChangeSource {

    /** Manual edit of the item. */
    MANUAL,
    /** Posting of a goods receipt. */
    GOODS_RECEIPT,
    /** Bulk import or bulk re-pricing. */
    IMPORT
}
