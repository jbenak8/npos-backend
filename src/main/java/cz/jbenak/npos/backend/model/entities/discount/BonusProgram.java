package cz.jbenak.npos.backend.model.entities.discount;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import cz.jbenak.npos.backend.model.enums.BonusProgramType;
import cz.jbenak.npos.backend.model.enums.TurnoverPeriod;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.NaturalId;
import org.hibernate.envers.Audited;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Customer bonus program (zákaznický bonus).
 * <p>
 * In a {@link BonusProgramType#POINTS} program customers collect points for their purchases and redeem them
 * as a discount. In a {@link BonusProgramType#TURNOVER_DISCOUNT} program customers get a percentage discount
 * given by the {@link #tiers} according to their turnover in the {@link #turnoverPeriod}.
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
@Table(name = "bonus_programs")
public class BonusProgram extends AbstractAuditableEntity<UUID> {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NaturalId
    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    @Column(name = "name", nullable = false)
    private String name;

    @Lob
    @Column(name = "description")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private BonusProgramType type;

    /**
     * Purchase value including VAT for which the customer earns one point.
     */
    @Column(name = "amount_per_point", precision = 14, scale = 2)
    private BigDecimal amountPerPoint;

    /**
     * Value of one point including VAT when it is redeemed.
     */
    @Column(name = "point_value", precision = 14, scale = 4)
    private BigDecimal pointValue;

    /**
     * Minimal number of points which can be redeemed at once.
     */
    @Column(name = "minimum_points_to_redeem")
    private Long minimumPointsToRedeem;

    /**
     * Number of months after which earned points expire. Null if points do not expire.
     */
    @Column(name = "points_validity_months")
    private Integer pointsValidityMonths;

    /**
     * Period over which turnover is accumulated for {@link #tiers}.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "turnover_period")
    private TurnoverPeriod turnoverPeriod;

    @Column(name = "valid_from")
    private LocalDate validFrom;

    @Column(name = "valid_to")
    private LocalDate validTo;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private boolean active = true;

    @OneToMany(mappedBy = "bonusProgram", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("turnoverFrom")
    @Builder.Default
    @ToString.Exclude
    private List<BonusProgramTier> tiers = new ArrayList<>();
}
