package cz.jbenak.npos.backend.model.entities.invoicing;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import cz.jbenak.npos.backend.model.entities.financial.CashMovement;
import cz.jbenak.npos.backend.model.enums.PaymentType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Payment (úhrada) of an {@link Invoice}, full or partial, in the currency of the invoice.
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "invoice_payments",
        indexes = @Index(name = "idx_invoice_payments_invoice_id", columnList = "invoice_id"))
public class InvoicePayment extends AbstractAuditableEntity<UUID> {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id", nullable = false)
    @ToString.Exclude
    private Invoice invoice;

    @Column(name = "payment_date", nullable = false)
    private LocalDate paymentDate;

    @Column(name = "amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_type", nullable = false)
    private PaymentType paymentType;

    /**
     * Identification of the payment, e.g. number of the bank statement.
     */
    @Column(name = "payment_reference")
    private String paymentReference;

    /**
     * Cash movement of the store by which the invoice was paid in cash.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cash_movement_id")
    @ToString.Exclude
    private CashMovement cashMovement;

    @Column(name = "note")
    private String note;
}
