package cz.jbenak.npos.backend.model.entities.partners;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import cz.jbenak.npos.backend.model.entities.discount.BonusProgram;
import cz.jbenak.npos.backend.model.entities.discount.Discount;
import cz.jbenak.npos.backend.model.enums.InvoicingPeriod;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Customer account (karta odběratele) - trade conditions of a customer and the current state of their purchases.
 * <p>
 * It extends a {@link PartnerEntity} of a customer type with conditions of purchases on credit, discount
 * and bonus program. The running balances are updated by posted sales documents, delivery notes, invoices
 * and their payments; monthly history is kept in {@link CustomerTurnover}.
 * Blocking of a customer is controlled by the {@code locked} flag of the partner.
 * </p>
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Audited
@Entity
@Table(name = "customer_accounts")
public class CustomerAccount extends AbstractAuditableEntity<UUID> {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "partner_id", nullable = false, unique = true)
    @ToString.Exclude
    private PartnerEntity partner;

    @Column(name = "customer_number", nullable = false, unique = true, length = 20)
    private String customerNumber;

    /**
     * If true, the customer can buy on credit - purchases are billed by an invoice.
     */
    @Builder.Default
    @Column(name = "invoice_allowed", nullable = false)
    private boolean invoiceAllowed = false;

    /**
     * Due period of invoices in days. If null, the default of the company applies.
     */
    @Column(name = "invoice_due_days")
    private Integer invoiceDueDays;

    @Enumerated(EnumType.STRING)
    @Column(name = "invoicing_period")
    private InvoicingPeriod invoicingPeriod;

    /**
     * Maximal sum of not yet billed and unpaid purchases. Null means no limit.
     */
    @Column(name = "credit_limit", precision = 14, scale = 2)
    private BigDecimal creditLimit;

    /**
     * Standing discount of the customer.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "discount_id")
    @ToString.Exclude
    private Discount discount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bonus_program_id")
    @ToString.Exclude
    private BonusProgram bonusProgram;

    /**
     * Current balance of bonus points, the sum of {@link CustomerBonusTransaction} records.
     */
    @NotAudited
    @Builder.Default
    @Column(name = "points_balance", nullable = false)
    private long pointsBalance = 0;

    /**
     * Value including VAT of all purchases of the customer.
     */
    @NotAudited
    @Builder.Default
    @Column(name = "total_turnover", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalTurnover = BigDecimal.ZERO;

    /**
     * Value including VAT of purchases on credit which were not invoiced yet.
     */
    @NotAudited
    @Builder.Default
    @Column(name = "unbilled_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal unbilledAmount = BigDecimal.ZERO;

    /**
     * Amount due of issued invoices which were not paid yet.
     */
    @NotAudited
    @Builder.Default
    @Column(name = "unpaid_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal unpaidAmount = BigDecimal.ZERO;

    @NotAudited
    @Column(name = "last_purchase_at")
    private LocalDateTime lastPurchaseAt;

    @NotAudited
    @Version
    @Column(name = "version", nullable = false)
    private long version;

    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude
    private List<CustomerCard> cards = new ArrayList<>();
}
