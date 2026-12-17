package cz.jbenak.npos.backend.model.entities.stock;

import cz.jbenak.npos.backend.model.entities.common.AbstractDocument;
import cz.jbenak.npos.backend.model.entities.general.Reason;
import cz.jbenak.npos.backend.model.enums.DocumentStatus;
import cz.jbenak.npos.backend.model.enums.StockDocumentType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Internal stock document (pohyb zboží) - own consumption, write-off, stock correction
 * or transfer between warehouses.
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "stock_documents",
        uniqueConstraints = @UniqueConstraint(name = "uc_stock_documents_document_number", columnNames = "document_number"))
public class StockDocument extends AbstractDocument {

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private StockDocumentType type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_id", nullable = false)
    @ToString.Exclude
    private Warehouse warehouse;

    /**
     * Receiving warehouse, filled for {@link StockDocumentType#TRANSFER} only.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_warehouse_id")
    @ToString.Exclude
    private Warehouse targetWarehouse;

    @Column(name = "movement_date", nullable = false)
    private LocalDateTime movementDate;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private DocumentStatus status = DocumentStatus.DRAFT;

    @Column(name = "posted_at")
    private LocalDateTime postedAt;

    /**
     * Reason valid for the whole document, lines can override it.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reason_id")
    @ToString.Exclude
    private Reason reason;

    /**
     * Value of the document in purchase prices without VAT.
     */
    @Builder.Default
    @Column(name = "total_purchase_value", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalPurchaseValue = BigDecimal.ZERO;

    /**
     * Value of the document in selling prices including VAT.
     */
    @Builder.Default
    @Column(name = "total_selling_value", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalSellingValue = BigDecimal.ZERO;

    @OneToMany(mappedBy = "stockDocument", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("lineNumber")
    @Builder.Default
    @ToString.Exclude
    private List<StockDocumentLine> lines = new ArrayList<>();
}
