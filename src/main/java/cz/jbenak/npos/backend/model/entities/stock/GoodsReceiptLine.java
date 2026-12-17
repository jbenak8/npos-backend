package cz.jbenak.npos.backend.model.entities.stock;

import cz.jbenak.npos.backend.model.entities.common.AbstractDocumentLine;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

/**
 * Line of a {@link GoodsReceipt}. Unit prices are purchase prices in the currency of the receipt.
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "goods_receipt_lines",
        indexes = @Index(name = "idx_goods_receipt_lines_goods_receipt_id", columnList = "goods_receipt_id"))
@AssociationOverride(name = "item", joinColumns = @JoinColumn(name = "item_id", nullable = false))
public class GoodsReceiptLine extends AbstractDocumentLine {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "goods_receipt_id", nullable = false)
    @ToString.Exclude
    private GoodsReceipt goodsReceipt;

    /**
     * Share of additional acquisition costs of the receipt allocated to this line, in billing currency.
     */
    @Builder.Default
    @Column(name = "additional_cost", nullable = false, precision = 14, scale = 2)
    private BigDecimal additionalCost = BigDecimal.ZERO;

    /**
     * Cost price of one unit in billing currency without VAT - purchase price after discount
     * converted by the exchange rate, plus allocated additional costs. Stock is valued in this price.
     */
    @Column(name = "unit_cost_price", nullable = false, precision = 14, scale = 4)
    private BigDecimal unitCostPrice;

    /**
     * Purchase price of the item before the receipt was posted.
     */
    @Column(name = "previous_purchase_price", precision = 14, scale = 4)
    private BigDecimal previousPurchasePrice;

    /**
     * New selling price including VAT to be set on the item when the receipt is posted.
     * If null, the selling price stays unchanged.
     */
    @Column(name = "new_selling_price", precision = 14, scale = 2)
    private BigDecimal newSellingPrice;

    /**
     * Selling price of the item before the receipt was posted.
     */
    @Column(name = "previous_selling_price", precision = 14, scale = 2)
    private BigDecimal previousSellingPrice;
}
