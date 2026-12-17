package cz.jbenak.npos.backend.model.entities.sales;

import cz.jbenak.npos.backend.model.entities.common.AbstractDocumentLine;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

/**
 * Line of a {@link SalesDocument}.
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "sales_document_lines",
        indexes = @Index(name = "idx_sales_document_lines_sales_document_id", columnList = "sales_document_id"))
@AssociationOverride(name = "item", joinColumns = @JoinColumn(name = "item_id", nullable = false))
public class SalesDocumentLine extends AbstractDocumentLine {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_document_id", nullable = false)
    @ToString.Exclude
    private SalesDocument salesDocument;

    /**
     * Barcode by which the item was registered, if it was scanned.
     */
    @Column(name = "barcode")
    private String barcode;

    /**
     * Selling price of one unit including VAT according to the item record at the time of the sale.
     */
    @Column(name = "original_unit_price", nullable = false, precision = 14, scale = 4)
    private BigDecimal originalUnitPrice;

    /**
     * True if the cashier changed the unit price manually.
     */
    @Builder.Default
    @Column(name = "price_changed_manually", nullable = false)
    private boolean priceChangedManually = false;

    /**
     * Purchase price of one unit without VAT at the time of the sale, kept for margin evaluation.
     */
    @Column(name = "unit_purchase_price", precision = 14, scale = 4)
    private BigDecimal unitPurchasePrice;

    /**
     * True if the line returns an item on a document which is otherwise a sale.
     */
    @Builder.Default
    @Column(name = "returned", nullable = false)
    private boolean returned = false;
}
