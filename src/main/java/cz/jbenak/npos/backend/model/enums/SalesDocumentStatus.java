package cz.jbenak.npos.backend.model.enums;

/**
 * State of a sales document.
 */
public enum SalesDocumentStatus {

    COMPLETED,
    /** Document was cancelled by a {@link SalesDocumentType#CANCELLATION} document. */
    CANCELLED
}
