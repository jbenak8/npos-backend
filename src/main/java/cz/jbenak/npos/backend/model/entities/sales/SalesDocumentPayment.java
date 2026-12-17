package cz.jbenak.npos.backend.model.entities.sales;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import cz.jbenak.npos.backend.model.entities.financial.CurrencyEntity;
import cz.jbenak.npos.backend.model.entities.financial.PaymentMethod;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Payment of a {@link SalesDocument}. One document can be paid by several payment methods.
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "sales_document_payments",
        indexes = @Index(name = "idx_sales_document_payments_sales_document_id", columnList = "sales_document_id"))
public class SalesDocumentPayment extends AbstractAuditableEntity<UUID> {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_document_id", nullable = false)
    @ToString.Exclude
    private SalesDocument salesDocument;

    /**
     * Order of the payment within the document, starting from 1.
     */
    @Column(name = "line_number", nullable = false)
    private int lineNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_method_id", nullable = false)
    @ToString.Exclude
    private PaymentMethod paymentMethod;

    /**
     * Amount received in {@link #currency}. Negative when money is returned to the customer.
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
     * Amount converted to the currency of the document.
     */
    @Column(name = "amount_base", nullable = false, precision = 14, scale = 2)
    private BigDecimal amountBase;

    /**
     * Identifier of the transaction assigned by the payment terminal or payment provider.
     */
    @Column(name = "transaction_id")
    private String transactionId;

    @Column(name = "authorization_code", length = 50)
    private String authorizationCode;

    /**
     * Masked number of the payment card.
     */
    @Column(name = "card_number_masked", length = 30)
    private String cardNumberMasked;

    /**
     * Other identification of the payment, e.g. number of a voucher.
     */
    @Column(name = "payment_reference")
    private String paymentReference;
}
