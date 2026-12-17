package cz.jbenak.npos.backend.model.entities.item;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import cz.jbenak.npos.backend.model.entities.partners.PartnerEntity;
import cz.jbenak.npos.backend.model.entities.stock.GoodsReceipt;
import cz.jbenak.npos.backend.model.enums.PriceChangeSource;
import cz.jbenak.npos.backend.model.enums.PriceType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * History of purchase and selling prices of an item.
 * <p>
 * One record describes the price valid in the period from {@link #validFrom} to {@link #validTo}.
 * The record with empty {@link #validTo} holds the current price. Who changed the price is
 * stored in the audit columns.
 * </p>
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "item_price_history",
        indexes = @Index(name = "idx_item_price_history_item", columnList = "item_id, price_type, valid_from"))
public class ItemPriceHistory extends AbstractAuditableEntity<UUID> {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    @ToString.Exclude
    private Item item;

    @Enumerated(EnumType.STRING)
    @Column(name = "price_type", nullable = false)
    private PriceType priceType;

    /**
     * Price valid in the period of this record - purchase price without VAT, resp. selling price including VAT.
     */
    @Column(name = "price", nullable = false, precision = 14, scale = 4)
    private BigDecimal price;

    /**
     * Price valid before this record. Null for the first price of the item.
     */
    @Column(name = "previous_price", precision = 14, scale = 4)
    private BigDecimal previousPrice;

    @Column(name = "valid_from", nullable = false)
    private LocalDateTime validFrom;

    @Column(name = "valid_to")
    private LocalDateTime validTo;

    @Enumerated(EnumType.STRING)
    @Column(name = "source", nullable = false)
    private PriceChangeSource source;

    /**
     * Goods receipt which caused the change.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "goods_receipt_id")
    @ToString.Exclude
    private GoodsReceipt goodsReceipt;

    /**
     * Supplier the purchase price comes from.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    @ToString.Exclude
    private PartnerEntity supplier;

    @Column(name = "note")
    private String note;
}
