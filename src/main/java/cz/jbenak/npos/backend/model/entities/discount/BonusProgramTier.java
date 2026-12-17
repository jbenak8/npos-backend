package cz.jbenak.npos.backend.model.entities.discount;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.envers.Audited;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Turnover tier of a {@link BonusProgram} - discount the customer gets after reaching the given turnover.
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Audited
@Entity
@Table(name = "bonus_program_tiers",
        uniqueConstraints = @UniqueConstraint(name = "uc_bonus_program_tiers_program_turnover", columnNames = {"bonus_program_id", "turnover_from"}))
public class BonusProgramTier extends AbstractAuditableEntity<UUID> {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bonus_program_id", nullable = false)
    @ToString.Exclude
    private BonusProgram bonusProgram;

    /**
     * Turnover including VAT from which the tier applies.
     */
    @Column(name = "turnover_from", nullable = false, precision = 14, scale = 2)
    private BigDecimal turnoverFrom;

    @Column(name = "discount_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal discountPercent;
}
