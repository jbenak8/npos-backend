package cz.jbenak.npos.backend.model.entities.partners;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import cz.jbenak.npos.backend.model.entities.discount.BonusProgram;
import cz.jbenak.npos.backend.model.entities.sales.SalesDocument;
import cz.jbenak.npos.backend.model.enums.BonusTransactionType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Movement on the bonus points balance of a customer account - points earned by a purchase,
 * redeemed as a discount, corrected manually or expired.
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "customer_bonus_transactions",
        indexes = @Index(name = "idx_customer_bonus_transactions_account", columnList = "account_id, occurred_at"))
public class CustomerBonusTransaction extends AbstractAuditableEntity<UUID> {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    @ToString.Exclude
    private CustomerAccount account;

    /**
     * Card used for the purchase.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "card_id")
    @ToString.Exclude
    private CustomerCard card;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bonus_program_id", nullable = false)
    @ToString.Exclude
    private BonusProgram bonusProgram;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private BonusTransactionType type;

    /**
     * Change of the balance - positive for earned points, negative for redeemed and expired points.
     */
    @Column(name = "points", nullable = false)
    private long points;

    /**
     * Value including VAT the points relate to - purchase value for earned points, discount for redeemed points.
     */
    @Column(name = "amount", precision = 14, scale = 2)
    private BigDecimal amount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_document_id")
    @ToString.Exclude
    private SalesDocument salesDocument;

    @Column(name = "occurred_at", nullable = false)
    private LocalDateTime occurredAt;

    /**
     * Date the earned points expire.
     */
    @Column(name = "expires_on")
    private LocalDate expiresOn;

    @Column(name = "note")
    private String note;
}
