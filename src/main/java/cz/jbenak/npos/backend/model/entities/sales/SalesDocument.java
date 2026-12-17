package cz.jbenak.npos.backend.model.entities.sales;

import cz.jbenak.npos.backend.model.entities.common.AbstractDocument;
import cz.jbenak.npos.backend.model.entities.common.DocumentTotals;
import cz.jbenak.npos.backend.model.entities.common.PartnerSnapshot;
import cz.jbenak.npos.backend.model.entities.financial.CurrencyEntity;
import cz.jbenak.npos.backend.model.entities.general.Reason;
import cz.jbenak.npos.backend.model.entities.general.UserEntity;
import cz.jbenak.npos.backend.model.entities.invoicing.Invoice;
import cz.jbenak.npos.backend.model.entities.partners.CustomerAccount;
import cz.jbenak.npos.backend.model.entities.partners.CustomerCard;
import cz.jbenak.npos.backend.model.entities.register.CashRegister;
import cz.jbenak.npos.backend.model.entities.register.Shift;
import cz.jbenak.npos.backend.model.entities.stock.DeliveryNote;
import cz.jbenak.npos.backend.model.entities.stock.JobOrder;
import cz.jbenak.npos.backend.model.enums.SalesDocumentStatus;
import cz.jbenak.npos.backend.model.enums.SalesDocumentType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Sales document created on a cash register (prodejní doklad / paragon) - sale, return or cancellation.
 * <p>
 * Documents are created by cash registers and transferred to back office, where they are read only.
 * The document number is assigned by the register, therefore it is unique per register.
 * Quantities and amounts of returns and cancellations are negative.
 * </p>
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "sales_documents",
        uniqueConstraints = @UniqueConstraint(name = "uc_sales_documents_register_document_number", columnNames = {"cash_register_id", "document_number"}),
        indexes = {
                @Index(name = "idx_sales_documents_issued_at", columnList = "store_id, issued_at"),
                @Index(name = "idx_sales_documents_shift", columnList = "shift_id"),
                @Index(name = "idx_sales_documents_customer_account", columnList = "customer_account_id")})
public class SalesDocument extends AbstractDocument {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cash_register_id", nullable = false)
    @ToString.Exclude
    private CashRegister cashRegister;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shift_id", nullable = false)
    @ToString.Exclude
    private Shift shift;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cashier_id", nullable = false)
    @ToString.Exclude
    private UserEntity cashier;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private SalesDocumentType type = SalesDocumentType.RECEIPT;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private SalesDocumentStatus status = SalesDocumentStatus.COMPLETED;

    /**
     * Sequence number of the document on the register.
     */
    @Column(name = "sequence_number", nullable = false)
    private long sequenceNumber;

    /**
     * Date and time the document was paid and closed on the register.
     */
    @Column(name = "issued_at", nullable = false)
    private LocalDateTime issuedAt;

    /**
     * Customer account, if the customer was identified.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_account_id")
    @ToString.Exclude
    private CustomerAccount customerAccount;

    /**
     * Customer card by which the customer was identified.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_card_id")
    @ToString.Exclude
    private CustomerCard customerCard;

    /**
     * Buyer as printed on the document, when the customer asked for a document with their identification.
     */
    @Embedded
    private PartnerSnapshot buyer;

    /**
     * Original document, for returns and cancellations.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "original_document_id")
    @ToString.Exclude
    private SalesDocument originalDocument;

    /**
     * Reason of the return or cancellation.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reason_id")
    @ToString.Exclude
    private Reason reason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "currency_code", nullable = false)
    @ToString.Exclude
    private CurrencyEntity currency;

    @Embedded
    @Builder.Default
    private DocumentTotals totals = new DocumentTotals();

    /**
     * Sum of all discounts of the document including VAT, both line and document level.
     */
    @Builder.Default
    @Column(name = "discount_total", nullable = false, precision = 14, scale = 2)
    private BigDecimal discountTotal = BigDecimal.ZERO;

    /**
     * Cash returned to the customer as change.
     */
    @Builder.Default
    @Column(name = "change_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal changeAmount = BigDecimal.ZERO;

    /**
     * Invoice paid by this document, resp. issued for it.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id")
    @ToString.Exclude
    private Invoice invoice;

    /**
     * Delivery note billed by this document.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "delivery_note_id")
    @ToString.Exclude
    private DeliveryNote deliveryNote;

    /**
     * Job order billed by this document.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_order_id")
    @ToString.Exclude
    private JobOrder jobOrder;

    /**
     * True once stock movements, customer balances and bonus points were updated according to the document.
     */
    @Builder.Default
    @Column(name = "processed", nullable = false)
    private boolean processed = false;

    @OneToMany(mappedBy = "salesDocument", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("lineNumber")
    @Builder.Default
    @ToString.Exclude
    private List<SalesDocumentLine> lines = new ArrayList<>();

    @OneToMany(mappedBy = "salesDocument", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("lineNumber")
    @Builder.Default
    @ToString.Exclude
    private List<SalesDocumentPayment> payments = new ArrayList<>();

    @OneToMany(mappedBy = "salesDocument", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude
    private List<SalesDocumentVatSummary> vatSummaries = new ArrayList<>();

    @OneToMany(mappedBy = "salesDocument", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude
    private List<SalesDocumentDiscount> discounts = new ArrayList<>();
}
