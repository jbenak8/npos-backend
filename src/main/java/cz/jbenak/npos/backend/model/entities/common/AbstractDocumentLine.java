package cz.jbenak.npos.backend.model.entities.common;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import cz.jbenak.npos.backend.model.entities.general.MeasureUnitEntity;
import cz.jbenak.npos.backend.model.entities.general.Vat;
import cz.jbenak.npos.backend.model.entities.item.Item;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Common line of documents with priced items (goods receipts, delivery notes, job orders, invoices, sales documents).
 * <p>
 * Name, unit, prices and VAT rate are copied to the line at the time the document is created,
 * so later changes of the item do not alter existing documents.
 * Unit prices are stated before discount, line totals are after discount.
 * </p>
 */
@Getter
@Setter
@ToString
@SuperBuilder
@NoArgsConstructor
@MappedSuperclass
public abstract class AbstractDocumentLine extends AbstractAuditableEntity<UUID> {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /**
     * Order of the line within the document, starting from 1.
     */
    @Column(name = "line_number", nullable = false)
    private int lineNumber;

    /**
     * Item of the line. Can be null only for free text lines, where the document allows them.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id")
    @ToString.Exclude
    private Item item;

    @Column(name = "item_name", nullable = false)
    private String itemName;

    @Column(name = "quantity", nullable = false, precision = 12, scale = 3)
    private BigDecimal quantity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "measure_unit_id")
    @ToString.Exclude
    private MeasureUnitEntity measureUnit;

    @Column(name = "unit_price_net", nullable = false, precision = 14, scale = 4)
    private BigDecimal unitPriceNet;

    @Column(name = "unit_price_gross", nullable = false, precision = 14, scale = 4)
    private BigDecimal unitPriceGross;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vat_id")
    @ToString.Exclude
    private Vat vat;

    /**
     * VAT rate in percent valid at the time of the document.
     */
    @Column(name = "vat_rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal vatRate;

    /**
     * Total discount of the line including VAT. It is already subtracted from the line totals.
     */
    @Builder.Default
    @Column(name = "discount_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(name = "total_net", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalNet;

    @Column(name = "total_vat", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalVat;

    @Column(name = "total_gross", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalGross;

    @Column(name = "note")
    private String note;
}
