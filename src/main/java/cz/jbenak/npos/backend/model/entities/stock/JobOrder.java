package cz.jbenak.npos.backend.model.entities.stock;

import cz.jbenak.npos.backend.model.entities.common.AbstractDocument;
import cz.jbenak.npos.backend.model.entities.common.DocumentTotals;
import cz.jbenak.npos.backend.model.entities.common.PartnerSnapshot;
import cz.jbenak.npos.backend.model.entities.financial.CurrencyEntity;
import cz.jbenak.npos.backend.model.entities.general.UserEntity;
import cz.jbenak.npos.backend.model.entities.invoicing.Invoice;
import cz.jbenak.npos.backend.model.entities.partners.PartnerEntity;
import cz.jbenak.npos.backend.model.enums.JobOrderStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Job order (zakázkový list) - order of services for a customer, optionally with material issued from a warehouse.
 * <p>
 * Material lines decrease stock of the {@link #warehouse} when the order is handed over.
 * The order is billed by an invoice or paid on a cash register.
 * </p>
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "job_orders",
        uniqueConstraints = @UniqueConstraint(name = "uc_job_orders_document_number", columnNames = "document_number"))
public class JobOrder extends AbstractDocument {

    /**
     * Customer from the partner register. Null for a one-off customer described only by {@link #customerSnapshot}.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    @ToString.Exclude
    private PartnerEntity customer;

    @Embedded
    private PartnerSnapshot customerSnapshot;

    @Column(name = "contact_phone")
    private String contactPhone;

    @Column(name = "contact_email")
    private String contactEmail;

    /**
     * Warehouse the material is issued from. Null if the order contains services only.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_id")
    @ToString.Exclude
    private Warehouse warehouse;

    /**
     * Short description of what is ordered.
     */
    @Column(name = "subject", nullable = false)
    private String subject;

    @Lob
    @Column(name = "description")
    private String description;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private JobOrderStatus status = JobOrderStatus.ACCEPTED;

    @Column(name = "accepted_at", nullable = false)
    private LocalDateTime acceptedAt;

    /**
     * Agreed date of completion.
     */
    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "handed_over_at")
    private LocalDateTime handedOverAt;

    /**
     * Employee responsible for the order.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to_id")
    @ToString.Exclude
    private UserEntity assignedTo;

    /**
     * Price including VAT estimated when the order was accepted.
     */
    @Column(name = "estimated_price", precision = 14, scale = 2)
    private BigDecimal estimatedPrice;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "currency_code", nullable = false)
    @ToString.Exclude
    private CurrencyEntity currency;

    @Builder.Default
    @Column(name = "exchange_rate", nullable = false, precision = 12, scale = 6)
    private BigDecimal exchangeRate = BigDecimal.ONE;

    @Embedded
    @Builder.Default
    private DocumentTotals totals = new DocumentTotals();

    /**
     * Invoice by which the order was billed.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id")
    @ToString.Exclude
    private Invoice invoice;

    @OneToMany(mappedBy = "jobOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("lineNumber")
    @Builder.Default
    @ToString.Exclude
    private List<JobOrderLine> lines = new ArrayList<>();
}
