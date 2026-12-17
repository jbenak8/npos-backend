package cz.jbenak.npos.backend.model.enums;

/**
 * Kind of an item price.
 */
public enum PriceType {

    /** Purchase price without VAT (nákupní cena). */
    PURCHASE,
    /** Selling price including VAT (prodejní cena). */
    SELLING
}
