package cz.jbenak.npos.backend.model.entities.item;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import cz.jbenak.npos.backend.model.entities.general.MeasureUnitEntity;
import cz.jbenak.npos.backend.model.entities.general.Vat;
import cz.jbenak.npos.backend.model.enums.ItemType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.envers.Audited;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Audited
@Entity
@Table(name = "items")
public class Item extends AbstractAuditableEntity<String> {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    private String id;

    @Column(name = "plu")
    private String plu;

    @NonNull
    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description")
    private String description;

    @NonNull
    @Column(name = "type", nullable = false)
    @Enumerated(EnumType.STRING)
    private ItemType type;

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private ItemCategory category;

    @ManyToOne
    @JoinColumn(name = "vat_id", nullable = false)
    private Vat vat;

    @ManyToOne
    @JoinColumn(name = "measure_unit_id", nullable = false)
    private MeasureUnitEntity measureUnit;

    @Builder.Default
    @Column(name = "stock_item", nullable = false)
    private boolean stockItem = true;

    @Builder.Default
    @Column(name = "non_divisible", nullable = false)
    private boolean nonDivisible = false;

    @Builder.Default
    @Column(name = "minimum_selling_quantity", nullable = false)
    private BigDecimal minimumSellingQuantity = BigDecimal.ONE;

    @Column(name = "maximum_selling_quantity")
    private BigDecimal maximumSellingQuantity;

    @Builder.Default
    @Column(name = "discountable", nullable = false)
    private boolean discountable = true;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Column(name = "margin", nullable = false, precision = 5, scale = 2)
    private BigDecimal margin;

    @Column(name = "selling_price", precision = 10, scale = 2)
    private BigDecimal sellingPrice;

    @Column(name = "purchase_price", precision = 10, scale = 2)
    private BigDecimal purchasePrice;

    @Lob
    @Column(name = "image")
    private byte[] image;

    @ManyToOne
    @JoinColumn(name = "compare_unit_id")
    private MeasureUnitEntity compareUnit;

    @Column(name = "compare_unit_quantity", precision = 10, scale = 2)
    private BigDecimal compareUnitQuantity;

    @Column(name = "quantity_to_compare_unit", precision = 10, scale = 2)
    private BigDecimal quantityToCompareUnit;

    @OneToMany(mappedBy = "itemEntity")
    @ToString.Exclude
    private List<ItemBarcode> barcodes;
}
