package cz.jbenak.npos.backend.model.entities.stock;

import cz.jbenak.npos.backend.model.entities.AddressEntity;
import cz.jbenak.npos.backend.model.entities.common.AbstractDocument;
import cz.jbenak.npos.backend.model.entities.common.DocumentTotals;
import cz.jbenak.npos.backend.model.entities.common.PartnerSnapshot;
import cz.jbenak.npos.backend.model.entities.financial.CurrencyEntity;
import cz.jbenak.npos.backend.model.entities.invoicing.Invoice;
import cz.jbenak.npos.backend.model.entities.partners.PartnerEntity;
import cz.jbenak.npos.backend.model.enums.DocumentStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Delivery note (dodací list) - issue of goods from a warehouse to a customer.
 * <p>
 * Posting of the delivery note decreases stock. Until it is invoiced or paid on a cash register,
 * its value counts into not yet billed purchases of the customer
 * (see {@link cz.jbenak.npos.backend.model.entities.partners.CustomerAccount}).
 * </p>
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "delivery_notes",
        uniqueConstraints = @UniqueConstraint(name = "uc_delivery_notes_document_number", columnNames = "document_number"))
public class DeliveryNote extends AbstractDocument {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_id", nullable = false)
    @ToString.Exclude
    private Warehouse warehouse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    @ToString.Exclude
    private PartnerEntity customer;

    /**
     * Customer data as printed on the document.
     */
    @Embedded
    private PartnerSnapshot customerSnapshot;

    /**
     * Place of delivery, if it differs from the primary address of the customer.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "delivery_address_id")
    @ToString.Exclude
    private AddressEntity deliveryAddress;

    @Column(name = "issue_date", nullable = false)
    private LocalDateTime issueDate;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private DocumentStatus status = DocumentStatus.DRAFT;

    @Column(name = "posted_at")
    private LocalDateTime postedAt;

    /**
     * Number of the customer's order.
     */
    @Column(name = "order_number", length = 50)
    private String orderNumber;

    /**
     * Name of the person who took over the goods.
     */
    @Column(name = "received_by")
    private String receivedBy;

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
     * Invoice by which the delivery note was billed.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id")
    @ToString.Exclude
    private Invoice invoice;

    @OneToMany(mappedBy = "deliveryNote", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("lineNumber")
    @Builder.Default
    @ToString.Exclude
    private List<DeliveryNoteLine> lines = new ArrayList<>();
}
