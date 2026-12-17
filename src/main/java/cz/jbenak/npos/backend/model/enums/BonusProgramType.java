package cz.jbenak.npos.backend.model.enums;

/**
 * Kind of a customer bonus program.
 */
public enum BonusProgramType {

    /** Customer collects points for purchases and redeems them later. */
    POINTS,
    /** Customer gets a percentage discount according to the turnover reached. */
    TURNOVER_DISCOUNT
}
