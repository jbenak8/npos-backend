package cz.jbenak.npos.backend.model.enums;

/**
 * Supplier document on which a goods receipt is based.
 */
public enum GoodsReceiptSource {

    /** Received invoice (faktura přijatá). */
    INVOICE,
    /** Supplier delivery note (dodací list). */
    DELIVERY_NOTE,
    /** No supplier document (e.g. opening balance, found goods). */
    OTHER
}
