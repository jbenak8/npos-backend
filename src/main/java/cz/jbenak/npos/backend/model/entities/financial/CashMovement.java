package cz.jbenak.npos.backend.model.entities.financial;

import cz.jbenak.npos.backend.model.entities.common.AbstractDocument;
import cz.jbenak.npos.backend.model.entities.common.DenominationCount;
import cz.jbenak.npos.backend.model.entities.common.PartnerSnapshot;
import cz.jbenak.npos.backend.model.entities.general.Reason;
import cz.jbenak.npos.backend.model.entities.general.UserEntity;
import cz.jbenak.npos.backend.model.entities.invoicing.Invoice;
import cz.jbenak.npos.backend.model.entities.partners.PartnerEntity;
import cz.jbenak.npos.backend.model.entities.register.CashRegister;
import cz.jbenak.npos.backend.model.entities.register.Shift;
import cz.jbenak.npos.backend.model.enums.CashMovementType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Cash movement in a store (finanční pohyb) - income or expense of cash outside of sales,
 * e.g. initial float, deposit to the safe or bank, payment of a supplier or payment of an invoice in cash.
 * <p>
 * A movement made on a cash register references its register and shift. A movement of the store
 * cash desk made in back office has both empty.
 * </p>
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "cash_movements",
        uniqueConstraints = @UniqueConstraint(name = "uc_cash_movements_type_document_number", columnNames = {"type", "document_number"}),
        indexes = @Index(name = "idx_cash_movements_occurred_at", columnList = "store_id, occurred_at"))
public class CashMovement extends AbstractDocument {

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private CashMovementType type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cash_register_id")
    @ToString.Exclude
    private CashRegister cashRegister;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shift_id")
    @ToString.Exclude
    private Shift shift;

    /**
     * User who made the movement.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cashier_id", nullable = false)
    @ToString.Exclude
    private UserEntity cashier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reason_id")
    @ToString.Exclude
    private Reason reason;

    @Column(name = "occurred_at", nullable = false)
    private LocalDateTime occurredAt;

    /**
     * Amount in {@link #currency}, always positive. The direction is given by {@link #type}.
     */
    @Column(name = "amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal amount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "currency_code", nullable = false)
    @ToString.Exclude
    private CurrencyEntity currency;

    @Builder.Default
    @Column(name = "exchange_rate", nullable = false, precision = 12, scale = 6)
    private BigDecimal exchangeRate = BigDecimal.ONE;

    /**
     * Amount converted to the billing currency.
     */
    @Column(name = "amount_base", nullable = false, precision = 14, scale = 2)
    private BigDecimal amountBase;

    /**
     * Partner who paid, resp. received the cash.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "partner_id")
    @ToString.Exclude
    private PartnerEntity partner;

    /**
     * Payer, resp. recipient as printed on the document. Used also for persons not kept in the partner register.
     */
    @Embedded
    private PartnerSnapshot partnerSnapshot;

    /**
     * Invoice paid by this movement.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id")
    @ToString.Exclude
    private Invoice invoice;

    /**
     * Cash count (výčetka) of the movement.
     */
    @ElementCollection
    @CollectionTable(name = "cash_movement_denominations", joinColumns = @JoinColumn(name = "cash_movement_id"),
            indexes = @Index(name = "idx_cash_movement_denominations_cash_movement_id", columnList = "cash_movement_id"))
    @Builder.Default
    @ToString.Exclude
    private List<DenominationCount> denominations = new ArrayList<>();
}
