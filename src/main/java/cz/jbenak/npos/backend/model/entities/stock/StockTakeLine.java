package cz.jbenak.npos.backend.model.entities.stock;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import cz.jbenak.npos.backend.model.entities.general.UserEntity;
import cz.jbenak.npos.backend.model.entities.item.Item;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Line of a {@link StockTake} - expected and counted quantity of one item.
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "stock_take_lines",
        uniqueConstraints = @UniqueConstraint(name = "uc_stock_take_lines_stock_take_item", columnNames = {"stock_take_id", "item_id"}))
public class StockTakeLine extends AbstractAuditableEntity<UUID> {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stock_take_id", nullable = false)
    @ToString.Exclude
    private StockTake stockTake;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    @ToString.Exclude
    private Item item;

    /**
     * Stock according to the records at the moment the stock take was opened.
     */
    @Column(name = "expected_quantity", nullable = false, precision = 12, scale = 3)
    private BigDecimal expectedQuantity;

    /**
     * Physically counted stock. Null until the item is counted.
     */
    @Column(name = "counted_quantity", precision = 12, scale = 3)
    private BigDecimal countedQuantity;

    /**
     * Counted quantity minus expected quantity - negative for a shortage.
     */
    @Column(name = "difference_quantity", precision = 12, scale = 3)
    private BigDecimal differenceQuantity;

    /**
     * Purchase price of one unit without VAT in which the difference is valued.
     */
    @Column(name = "unit_purchase_price", precision = 14, scale = 4)
    private BigDecimal unitPurchasePrice;

    /**
     * Selling price of one unit including VAT at the time of the stock take.
     */
    @Column(name = "unit_selling_price", precision = 14, scale = 4)
    private BigDecimal unitSellingPrice;

    @Column(name = "difference_value", precision = 14, scale = 2)
    private BigDecimal differenceValue;

    @Column(name = "counted_at")
    private LocalDateTime countedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "counted_by_id")
    @ToString.Exclude
    private UserEntity countedBy;

    @Column(name = "note")
    private String note;
}
