package cz.jbenak.npos.backend.model.enums;

/**
 * Life cycle of an invoice.
 */
public enum InvoiceStatus {

    DRAFT,
    /** Issued to the customer, resp. approved in case of a received invoice. */
    ISSUED,
    PARTIALLY_PAID,
    PAID,
    CANCELLED
}
