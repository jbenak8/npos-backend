package cz.jbenak.npos.backend.model.entities.item;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import cz.jbenak.npos.backend.model.entities.general.Vat;
import cz.jbenak.npos.backend.model.enums.ItemType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.envers.Audited;

import java.math.BigDecimal;

/**
 * Represents a category of items in the system.
 * <p>
 * Categories can be hierarchical, allowing for parent-child relationships.
 * Each category can have a specific type of items associated with it (e.g., PRODUCT or SERVICE).
 * </p>
 *
 * @author Jan Benák
 * @since 1.0.0
 */

@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Audited
@Entity
@Table(name = "item_category")
public class ItemCategory extends AbstractAuditableEntity<String> {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    private String id;

    @Column(name = "parent_id")
    private String parentId;

    @Column(name = "name", nullable = false)
    private String name;

    @Lob
    private String description;

    /**
     * <strong>Type of items in this category.</strong>
     * <p>
     * If null, category can contain any type of items.
     * But if set, only items of this type can be assigned to this category.
     * When category has parent category, this value must be the same as in parent category.
     * If parent category has null value, child category can have any type of items.
     * </p>
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "parent_item_type")
    private ItemType parentItemType;

    /**
     * <strong>VAT associated with this category.</strong>
     * <p>
     * If null, category can contain items with any VAT.
     * But if set, only items with this VAT can be assigned to this category.
     * When category has parent category, this value must be the same as in parent category.
     * </p>
     */
    @ManyToOne
    @JoinColumn(name = "vat_id")
    private Vat parentVat;

    /**
     * <strong>Margin associated with this category.</strong>
     * <p>
     * If null, category can contain items with any margin.
     * But if set, only items with this margin can be assigned to this category.
     * When category has parent category, this value must be the same as in parent category.
     * </p>
     */
    @Column(name = "parent_margin")
    private BigDecimal parentMargin;

}
