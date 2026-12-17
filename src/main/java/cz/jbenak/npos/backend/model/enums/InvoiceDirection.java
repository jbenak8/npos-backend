package cz.jbenak.npos.backend.model.enums;

/**
 * Distinguishes issued and received invoices.
 */
public enum InvoiceDirection {

    /** Invoice issued to a customer (faktura vydaná). */
    ISSUED,
    /** Invoice received from a supplier (faktura přijatá). */
    RECEIVED
}
