package cz.jbenak.npos.backend.model.entities.common;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.math.BigDecimal;

/**
 * Totals of a priced document in the currency of the document.
 */
@Getter
@Setter
@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Embeddable
public class DocumentTotals {

    @Builder.Default
    @Column(name = "total_net", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalNet = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "total_vat", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalVat = BigDecimal.ZERO;

    /**
     * Total including VAT and {@link #rounding}.
     */
    @Builder.Default
    @Column(name = "total_gross", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalGross = BigDecimal.ZERO;

    /**
     * Rounding of the total, positive or negative.
     */
    @Builder.Default
    @Column(name = "rounding", nullable = false, precision = 14, scale = 2)
    private BigDecimal rounding = BigDecimal.ZERO;
}
