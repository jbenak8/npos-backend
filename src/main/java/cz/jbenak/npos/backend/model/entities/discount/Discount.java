package cz.jbenak.npos.backend.model.entities.discount;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import cz.jbenak.npos.backend.model.enums.DiscountScope;
import cz.jbenak.npos.backend.model.enums.DiscountValueType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.NaturalId;
import org.hibernate.envers.Audited;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Definition of a discount (sleva) - percentage or fixed amount, applied to a single line or to a whole document.
 * <p>
 * A discount is either chosen by the cashier ({@link #manual}), applied automatically when its conditions are met,
 * or assigned to a customer account. If {@link #targets} are empty, the discount applies to all
 * discountable items, otherwise only to the listed items and categories.
 * </p>
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Audited
@Entity
@Table(name = "discounts")
public class Discount extends AbstractAuditableEntity<UUID> {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NaturalId
    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    /**
     * Name printed on documents.
     */
    @Column(name = "name", nullable = false)
    private String name;

    @Lob
    @Column(name = "description")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "value_type", nullable = false)
    private DiscountValueType valueType;

    @Enumerated(EnumType.STRING)
    @Column(name = "scope", nullable = false)
    private DiscountScope scope;

    /**
     * Percent for {@link DiscountValueType#PERCENTAGE}, amount including VAT for {@link DiscountValueType#AMOUNT}.
     */
    @Column(name = "discount_value", nullable = false, precision = 14, scale = 2)
    private BigDecimal value;

    @Column(name = "valid_from")
    private LocalDateTime validFrom;

    @Column(name = "valid_to")
    private LocalDateTime validTo;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private boolean active = true;

    /**
     * If true, the discount is offered to the cashier for selection.
     * If false, it is applied automatically or through a customer account only.
     */
    @Builder.Default
    @Column(name = "manual", nullable = false)
    private boolean manual = true;

    /**
     * If false, the discount cannot be combined with other discounts on the same line, resp. document.
     */
    @Builder.Default
    @Column(name = "combinable", nullable = false)
    private boolean combinable = true;

    /**
     * If true, the discount can be applied only on documents with an identified customer.
     */
    @Builder.Default
    @Column(name = "customer_only", nullable = false)
    private boolean customerOnly = false;

    /**
     * Minimal value including VAT of the line, resp. document, from which the discount applies.
     */
    @Column(name = "minimum_amount", precision = 14, scale = 2)
    private BigDecimal minimumAmount;

    /**
     * Upper limit of the resulting discount including VAT.
     */
    @Column(name = "maximum_discount_amount", precision = 14, scale = 2)
    private BigDecimal maximumDiscountAmount;

    /**
     * Order in which automatic discounts are evaluated - lower number first.
     */
    @Builder.Default
    @Column(name = "priority", nullable = false)
    private int priority = 0;

    @OneToMany(mappedBy = "discount", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude
    private List<DiscountTarget> targets = new ArrayList<>();
}
