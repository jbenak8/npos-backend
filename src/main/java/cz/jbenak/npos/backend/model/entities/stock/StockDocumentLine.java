package cz.jbenak.npos.backend.model.entities.stock;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import cz.jbenak.npos.backend.model.entities.general.MeasureUnitEntity;
import cz.jbenak.npos.backend.model.entities.general.Reason;
import cz.jbenak.npos.backend.model.entities.item.Item;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Line of a {@link StockDocument}.
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "stock_document_lines",
        indexes = @Index(name = "idx_stock_document_lines_stock_document_id", columnList = "stock_document_id"))
public class StockDocumentLine extends AbstractAuditableEntity<UUID> {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stock_document_id", nullable = false)
    @ToString.Exclude
    private StockDocument stockDocument;

    @Column(name = "line_number", nullable = false)
    private int lineNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    @ToString.Exclude
    private Item item;

    /**
     * Moved quantity. It is always positive, except for corrections,
     * where a positive value increases and a negative value decreases stock.
     */
    @Column(name = "quantity", nullable = false, precision = 12, scale = 3)
    private BigDecimal quantity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "measure_unit_id")
    @ToString.Exclude
    private MeasureUnitEntity measureUnit;

    /**
     * Purchase price of one unit without VAT in which the movement is valued.
     */
    @Column(name = "unit_purchase_price", nullable = false, precision = 14, scale = 4)
    private BigDecimal unitPurchasePrice;

    /**
     * Selling price of one unit including VAT at the time of the movement.
     */
    @Column(name = "unit_selling_price", precision = 14, scale = 4)
    private BigDecimal unitSellingPrice;

    @Column(name = "total_purchase_value", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalPurchaseValue;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reason_id")
    @ToString.Exclude
    private Reason reason;

    @Column(name = "note")
    private String note;
}
