package cz.jbenak.npos.backend.model.entities.invoicing;

import cz.jbenak.npos.backend.model.entities.common.AbstractDocument;
import cz.jbenak.npos.backend.model.entities.common.DocumentTotals;
import cz.jbenak.npos.backend.model.entities.common.PartnerSnapshot;
import cz.jbenak.npos.backend.model.entities.financial.CurrencyEntity;
import cz.jbenak.npos.backend.model.entities.partners.PartnerEntity;
import cz.jbenak.npos.backend.model.enums.InvoiceDirection;
import cz.jbenak.npos.backend.model.enums.InvoiceStatus;
import cz.jbenak.npos.backend.model.enums.InvoiceType;
import cz.jbenak.npos.backend.model.enums.PaymentType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Issued or received invoice (faktura vydaná / přijatá), including advance invoices, credit and debit notes.
 * <p>
 * The document number is the own evidence number from the number series in both directions,
 * the number assigned by the supplier of a received invoice is kept in {@link #externalNumber}.
 * </p>
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "invoices",
        uniqueConstraints = @UniqueConstraint(name = "uc_invoices_direction_document_number", columnNames = {"direction", "document_number"}),
        indexes = {
                @Index(name = "idx_invoices_partner", columnList = "partner_id"),
                @Index(name = "idx_invoices_due_date", columnList = "due_date")})
public class Invoice extends AbstractDocument {

    @Enumerated(EnumType.STRING)
    @Column(name = "direction", nullable = false)
    private InvoiceDirection direction;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private InvoiceType type = InvoiceType.STANDARD;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private InvoiceStatus status = InvoiceStatus.DRAFT;

    /**
     * Customer of an issued invoice, resp. supplier of a received invoice.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "partner_id", nullable = false)
    @ToString.Exclude
    private PartnerEntity partner;

    /**
     * Partner data as stated on the invoice.
     */
    @Embedded
    private PartnerSnapshot partnerSnapshot;

    /**
     * Invoice number assigned by the supplier. Filled for received invoices only.
     */
    @Column(name = "external_number", length = 50)
    private String externalNumber;

    @Column(name = "variable_symbol", length = 10)
    private String variableSymbol;

    @Column(name = "constant_symbol", length = 4)
    private String constantSymbol;

    @Column(name = "specific_symbol", length = 10)
    private String specificSymbol;

    /**
     * Number of the order the invoice relates to.
     */
    @Column(name = "order_number", length = 50)
    private String orderNumber;

    @Column(name = "issue_date", nullable = false)
    private LocalDate issueDate;

    /**
     * Date of taxable supply (DUZP).
     */
    @Column(name = "taxable_supply_date")
    private LocalDate taxableSupplyDate;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    /**
     * Date a received invoice was delivered.
     */
    @Column(name = "received_date")
    private LocalDate receivedDate;

    /**
     * Date the invoice was fully paid.
     */
    @Column(name = "paid_date")
    private LocalDate paidDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_type", nullable = false)
    private PaymentType paymentType;

    /**
     * Bank account the invoice is to be paid to.
     */
    @Column(name = "bank_account")
    private String bankAccount;

    @Column(name = "bank_iban")
    private String bankIban;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "currency_code", nullable = false)
    @ToString.Exclude
    private CurrencyEntity currency;

    /**
     * Exchange rate of the invoice currency to the billing currency.
     */
    @Builder.Default
    @Column(name = "exchange_rate", nullable = false, precision = 12, scale = 6)
    private BigDecimal exchangeRate = BigDecimal.ONE;

    @Embedded
    @Builder.Default
    private DocumentTotals totals = new DocumentTotals();

    /**
     * Amount of advance payments deducted from the invoice.
     */
    @Builder.Default
    @Column(name = "advance_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal advanceAmount = BigDecimal.ZERO;

    /**
     * Sum of {@link #payments}.
     */
    @Builder.Default
    @Column(name = "paid_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal paidAmount = BigDecimal.ZERO;

    /**
     * Amount which remains to be paid - total minus advances and payments.
     */
    @Builder.Default
    @Column(name = "amount_due", nullable = false, precision = 14, scale = 2)
    private BigDecimal amountDue = BigDecimal.ZERO;

    /**
     * Reverse charge (přenesená daňová povinnost) - VAT is declared by the customer.
     */
    @Builder.Default
    @Column(name = "reverse_charge", nullable = false)
    private boolean reverseCharge = false;

    /**
     * Original invoice corrected by this credit or debit note.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "corrected_invoice_id")
    @ToString.Exclude
    private Invoice correctedInvoice;

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("lineNumber")
    @Builder.Default
    @ToString.Exclude
    private List<InvoiceLine> lines = new ArrayList<>();

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude
    private List<InvoiceVatSummary> vatSummaries = new ArrayList<>();

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("paymentDate")
    @Builder.Default
    @ToString.Exclude
    private List<InvoicePayment> payments = new ArrayList<>();
}
