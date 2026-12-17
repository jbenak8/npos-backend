package cz.jbenak.npos.backend.model.enums;

/**
 * What a discount is applied to.
 */
public enum DiscountScope {

    /** Single document line (sleva na položku). */
    ITEM,
    /** Whole document (sleva na doklad). */
    DOCUMENT
}
