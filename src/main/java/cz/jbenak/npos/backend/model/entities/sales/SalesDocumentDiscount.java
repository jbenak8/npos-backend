package cz.jbenak.npos.backend.model.entities.sales;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import cz.jbenak.npos.backend.model.entities.discount.Discount;
import cz.jbenak.npos.backend.model.entities.general.Reason;
import cz.jbenak.npos.backend.model.enums.DiscountOrigin;
import cz.jbenak.npos.backend.model.enums.DiscountValueType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Discount applied on a {@link SalesDocument}.
 * <p>
 * A discount with a {@link #line} is a discount of that line (sleva na položku),
 * a discount without it is a discount of the whole document (sleva na doklad).
 * </p>
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "sales_document_discounts",
        indexes = @Index(name = "idx_sales_document_discounts_sales_document_id", columnList = "sales_document_id"))
public class SalesDocumentDiscount extends AbstractAuditableEntity<UUID> {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_document_id", nullable = false)
    @ToString.Exclude
    private SalesDocument salesDocument;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "line_id")
    @ToString.Exclude
    private SalesDocumentLine line;

    @Enumerated(EnumType.STRING)
    @Column(name = "origin", nullable = false)
    private DiscountOrigin origin;

    /**
     * Discount definition which was applied. Null for an ad hoc discount entered by the cashier.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "discount_id")
    @ToString.Exclude
    private Discount discount;

    @Enumerated(EnumType.STRING)
    @Column(name = "value_type", nullable = false)
    private DiscountValueType valueType;

    /**
     * Percent or amount the discount was calculated from, according to {@link #valueType}.
     */
    @Column(name = "discount_value", nullable = false, precision = 14, scale = 2)
    private BigDecimal value;

    /**
     * Resulting discount including VAT.
     */
    @Column(name = "amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal amount;

    /**
     * Number of bonus points redeemed by this discount.
     */
    @Column(name = "points_redeemed")
    private Long pointsRedeemed;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reason_id")
    @ToString.Exclude
    private Reason reason;

    /**
     * Text of the discount printed on the document.
     */
    @Column(name = "description")
    private String description;
}
