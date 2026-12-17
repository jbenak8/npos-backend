package cz.jbenak.npos.backend.model.entities.partners;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Purchases of a customer in one calendar month (stav odběrů).
 * Used for purchase overviews and for evaluation of turnover bonuses.
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "customer_turnovers",
        uniqueConstraints = @UniqueConstraint(name = "uc_customer_turnovers_account_period", columnNames = {"account_id", "period_year", "period_month"}))
public class CustomerTurnover extends AbstractAuditableEntity<UUID> {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    @ToString.Exclude
    private CustomerAccount account;

    @Column(name = "period_year", nullable = false)
    private int year;

    @Column(name = "period_month", nullable = false)
    private int month;

    /**
     * Number of purchases (sales documents and delivery notes).
     */
    @Builder.Default
    @Column(name = "document_count", nullable = false)
    private int documentCount = 0;

    @Builder.Default
    @Column(name = "turnover_net", nullable = false, precision = 14, scale = 2)
    private BigDecimal turnoverNet = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "turnover_gross", nullable = false, precision = 14, scale = 2)
    private BigDecimal turnoverGross = BigDecimal.ZERO;

    /**
     * Value including VAT of discounts and bonuses granted to the customer.
     */
    @Builder.Default
    @Column(name = "discount_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "points_earned", nullable = false)
    private long pointsEarned = 0;

    @Builder.Default
    @Column(name = "points_redeemed", nullable = false)
    private long pointsRedeemed = 0;
}
