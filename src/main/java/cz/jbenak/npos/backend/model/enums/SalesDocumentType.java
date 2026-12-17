package cz.jbenak.npos.backend.model.enums;

/**
 * Kind of a sales document created on a cash register.
 */
public enum SalesDocumentType {

    /** Sale (paragon). */
    RECEIPT,
    /** Return of goods bought earlier (vratka). */
    RETURN,
    /** Cancellation of a whole earlier document (storno dokladu). */
    CANCELLATION
}
