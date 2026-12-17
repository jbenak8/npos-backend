package cz.jbenak.npos.backend.model.enums;

/**
 * Life cycle of a stock take (inventura).
 */
public enum StockTakeStatus {

    /** Expected quantities were captured, counting is in progress. */
    OPEN,
    /** Counting is finished, differences wait for approval. */
    COUNTED,
    /** Differences were posted to stock. */
    CLOSED,
    CANCELLED
}
