package cz.jbenak.npos.backend.model.entities.common;

import cz.jbenak.npos.backend.model.entities.financial.CurrencyDenomination;
import jakarta.persistence.*;
import lombok.*;

/**
 * One row of a cash count (výčetka) - number of pieces of one banknote or coin.
 */
@Getter
@Setter
@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Embeddable
public class DenominationCount {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "denomination_id", nullable = false)
    @ToString.Exclude
    private CurrencyDenomination denomination;

    @Column(name = "pieces", nullable = false)
    private int pieces;
}
