package cz.jbenak.npos.backend.model.entities.stock;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import cz.jbenak.npos.backend.model.entities.item.Item;
import cz.jbenak.npos.backend.model.enums.DocumentType;
import cz.jbenak.npos.backend.model.enums.StockMovementType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Stock ledger entry (pohyb zboží) - one change of the quantity of an item in a warehouse.
 * <p>
 * Entries are generated when a document is posted (goods receipt, delivery note, sales document,
 * stock document, stock take) and are never edited afterwards. A cancelled document creates opposite entries.
 * The source document is referenced by its type and id, because it can be any of the document entities.
 * </p>
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "stock_movements", indexes = {
        @Index(name = "idx_stock_movements_item", columnList = "item_id, warehouse_id, movement_date"),
        @Index(name = "idx_stock_movements_document", columnList = "document_id")})
public class StockMovement extends AbstractAuditableEntity<UUID> {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_id", nullable = false)
    @ToString.Exclude
    private Warehouse warehouse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    @ToString.Exclude
    private Item item;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private StockMovementType type;

    @Column(name = "movement_date", nullable = false)
    private LocalDateTime movementDate;

    /**
     * Change of the stock - positive for receipts, negative for issues.
     */
    @Column(name = "quantity", nullable = false, precision = 12, scale = 3)
    private BigDecimal quantity;

    /**
     * Stock of the item in the warehouse after this movement.
     */
    @Column(name = "quantity_after", nullable = false, precision = 12, scale = 3)
    private BigDecimal quantityAfter;

    /**
     * Purchase price without VAT in which the movement is valued.
     */
    @Column(name = "unit_purchase_price", precision = 14, scale = 4)
    private BigDecimal unitPurchasePrice;

    /**
     * Selling price including VAT, filled for sales and issues.
     */
    @Column(name = "unit_selling_price", precision = 14, scale = 4)
    private BigDecimal unitSellingPrice;

    @Enumerated(EnumType.STRING)
    @Column(name = "document_type", nullable = false)
    private DocumentType documentType;

    @Column(name = "document_id", nullable = false)
    private UUID documentId;

    @Column(name = "document_number", nullable = false, length = 30)
    private String documentNumber;

    @Column(name = "note")
    private String note;
}
