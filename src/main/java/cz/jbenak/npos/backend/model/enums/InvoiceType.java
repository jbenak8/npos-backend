package cz.jbenak.npos.backend.model.enums;

/**
 * Kind of an invoice.
 */
public enum InvoiceType {

    STANDARD,
    /** Advance / proforma invoice (zálohová faktura). */
    ADVANCE,
    /** Corrective document decreasing the original invoice (dobropis). */
    CREDIT_NOTE,
    /** Corrective document increasing the original invoice (vrubopis). */
    DEBIT_NOTE
}
