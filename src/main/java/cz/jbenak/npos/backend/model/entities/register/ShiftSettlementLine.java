package cz.jbenak.npos.backend.model.entities.register;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import cz.jbenak.npos.backend.model.entities.financial.PaymentMethod;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Line of a {@link ShiftSettlement} - takings of the shift in one payment method.
 * Amounts are in the currency of the payment method.
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "shift_settlement_lines",
        uniqueConstraints = @UniqueConstraint(name = "uc_shift_settlement_lines_settlement_method", columnNames = {"shift_settlement_id", "payment_method_id"}))
public class ShiftSettlementLine extends AbstractAuditableEntity<UUID> {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shift_settlement_id", nullable = false)
    @ToString.Exclude
    private ShiftSettlement settlement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_method_id", nullable = false)
    @ToString.Exclude
    private PaymentMethod paymentMethod;

    @Builder.Default
    @Column(name = "payment_count", nullable = false)
    private int paymentCount = 0;

    /**
     * Amount according to the documents of the shift.
     */
    @Builder.Default
    @Column(name = "expected_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal expectedAmount = BigDecimal.ZERO;

    /**
     * Amount counted by the cashier. Null if the payment method is not counted.
     */
    @Column(name = "counted_amount", precision = 14, scale = 2)
    private BigDecimal countedAmount;

    /**
     * Counted amount minus expected amount.
     */
    @Column(name = "difference", precision = 14, scale = 2)
    private BigDecimal difference;
}
