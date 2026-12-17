package cz.jbenak.npos.backend.model.entities.financial;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import cz.jbenak.npos.backend.model.enums.PaymentType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.NaturalId;
import org.hibernate.envers.Audited;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Means of payment (platební prostředek) accepted on cash registers, e.g. cash in CZK, cash in EUR,
 * payment card or a particular kind of voucher.
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Audited
@Entity
@Table(name = "payment_methods")
public class PaymentMethod extends AbstractAuditableEntity<UUID> {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NaturalId
    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    @Column(name = "name", nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private PaymentType type;

    /**
     * Currency of the payment method. If null, the billing currency is used.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "currency_code")
    @ToString.Exclude
    private CurrencyEntity currency;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private boolean active = true;

    /**
     * If true, the payment is physically kept in the cash drawer and counts into its balance.
     */
    @Builder.Default
    @Column(name = "tracked_in_drawer", nullable = false)
    private boolean trackedInDrawer = false;

    @Builder.Default
    @Column(name = "opens_drawer", nullable = false)
    private boolean opensDrawer = false;

    /**
     * If true, the payment method has to be counted by the cashier in the shift settlement.
     */
    @Builder.Default
    @Column(name = "counting_required", nullable = false)
    private boolean countingRequired = false;

    /**
     * If true, money can be returned to the customer by this payment method.
     */
    @Builder.Default
    @Column(name = "refund_allowed", nullable = false)
    private boolean refundAllowed = true;

    /**
     * If true, an overpayment is returned to the customer as change.
     */
    @Builder.Default
    @Column(name = "change_allowed", nullable = false)
    private boolean changeAllowed = false;

    /**
     * If true, payments by this method are sales registered in EET.
     */
    @Builder.Default
    @Column(name = "fiscalized", nullable = false)
    private boolean fiscalized = true;

    @Column(name = "minimum_amount", precision = 14, scale = 2)
    private BigDecimal minimumAmount;

    @Column(name = "maximum_amount", precision = 14, scale = 2)
    private BigDecimal maximumAmount;

    /**
     * Order in which payment methods are offered on the cash register.
     */
    @Builder.Default
    @Column(name = "sort_order", nullable = false)
    private int sortOrder = 0;
}
