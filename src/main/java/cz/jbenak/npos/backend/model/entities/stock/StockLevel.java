package cz.jbenak.npos.backend.model.entities.stock;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import cz.jbenak.npos.backend.model.entities.item.Item;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Current stock of an item in a warehouse (skladová karta).
 * <p>
 * The record is the running result of {@link StockMovement} entries and is updated together with them.
 * </p>
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "stock_levels",
        uniqueConstraints = @UniqueConstraint(name = "uc_stock_levels_warehouse_item", columnNames = {"warehouse_id", "item_id"}))
public class StockLevel extends AbstractAuditableEntity<UUID> {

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

    @Builder.Default
    @Column(name = "quantity", nullable = false, precision = 12, scale = 3)
    private BigDecimal quantity = BigDecimal.ZERO;

    /**
     * Quantity reserved by not yet posted delivery notes and open job orders.
     */
    @Builder.Default
    @Column(name = "reserved_quantity", nullable = false, precision = 12, scale = 3)
    private BigDecimal reservedQuantity = BigDecimal.ZERO;

    /**
     * Weighted average purchase price without VAT, used for stock valuation.
     */
    @Column(name = "average_purchase_price", precision = 14, scale = 4)
    private BigDecimal averagePurchasePrice;

    @Column(name = "last_purchase_price", precision = 14, scale = 4)
    private BigDecimal lastPurchasePrice;

    @Column(name = "minimum_quantity", precision = 12, scale = 3)
    private BigDecimal minimumQuantity;

    @Column(name = "maximum_quantity", precision = 12, scale = 3)
    private BigDecimal maximumQuantity;

    @Column(name = "last_movement_at")
    private LocalDateTime lastMovementAt;

    @Column(name = "last_stock_take_at")
    private LocalDateTime lastStockTakeAt;

    @Version
    @Column(name = "version", nullable = false)
    private long version;
}
