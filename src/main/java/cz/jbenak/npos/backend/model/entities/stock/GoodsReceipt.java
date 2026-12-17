package cz.jbenak.npos.backend.model.entities.stock;

import cz.jbenak.npos.backend.model.entities.common.AbstractDocument;
import cz.jbenak.npos.backend.model.entities.common.DocumentTotals;
import cz.jbenak.npos.backend.model.entities.financial.CurrencyEntity;
import cz.jbenak.npos.backend.model.entities.invoicing.Invoice;
import cz.jbenak.npos.backend.model.entities.partners.PartnerEntity;
import cz.jbenak.npos.backend.model.enums.DocumentStatus;
import cz.jbenak.npos.backend.model.enums.GoodsReceiptSource;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Goods receipt (skladová příjemka) - receipt of goods from a supplier to a warehouse,
 * based on a received invoice or a supplier delivery note.
 * <p>
 * Posting of the receipt increases stock, recalculates purchase prices of the received items
 * and optionally sets their new selling prices. Every price change is recorded in
 * {@link cz.jbenak.npos.backend.model.entities.item.ItemPriceHistory}.
 * </p>
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "goods_receipts",
        uniqueConstraints = @UniqueConstraint(name = "uc_goods_receipts_document_number", columnNames = "document_number"))
public class GoodsReceipt extends AbstractDocument {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_id", nullable = false)
    @ToString.Exclude
    private Warehouse warehouse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    @ToString.Exclude
    private PartnerEntity supplier;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "source", nullable = false)
    private GoodsReceiptSource source = GoodsReceiptSource.DELIVERY_NOTE;

    /**
     * Number of the supplier's invoice or delivery note.
     */
    @Column(name = "supplier_document_number", length = 50)
    private String supplierDocumentNumber;

    @Column(name = "supplier_document_date")
    private LocalDate supplierDocumentDate;

    /**
     * Received invoice the receipt was matched with. When goods are received on a delivery note,
     * the invoice is assigned later, once it arrives.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id")
    @ToString.Exclude
    private Invoice invoice;

    /**
     * Date and time the goods were physically received.
     */
    @Column(name = "receipt_date", nullable = false)
    private LocalDateTime receiptDate;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private DocumentStatus status = DocumentStatus.DRAFT;

    @Column(name = "posted_at")
    private LocalDateTime postedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "currency_code", nullable = false)
    @ToString.Exclude
    private CurrencyEntity currency;

    /**
     * Exchange rate of the document currency to the billing currency.
     */
    @Builder.Default
    @Column(name = "exchange_rate", nullable = false, precision = 12, scale = 6)
    private BigDecimal exchangeRate = BigDecimal.ONE;

    /**
     * Additional acquisition costs in billing currency (transport, duty, packaging...),
     * which are allocated to cost prices of the lines.
     */
    @Builder.Default
    @Column(name = "additional_costs", nullable = false, precision = 14, scale = 2)
    private BigDecimal additionalCosts = BigDecimal.ZERO;

    /**
     * If true, posting of the receipt updates purchase prices of the received items.
     */
    @Builder.Default
    @Column(name = "update_purchase_prices", nullable = false)
    private boolean updatePurchasePrices = true;

    @Embedded
    @Builder.Default
    private DocumentTotals totals = new DocumentTotals();

    @OneToMany(mappedBy = "goodsReceipt", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("lineNumber")
    @Builder.Default
    @ToString.Exclude
    private List<GoodsReceiptLine> lines = new ArrayList<>();
}
