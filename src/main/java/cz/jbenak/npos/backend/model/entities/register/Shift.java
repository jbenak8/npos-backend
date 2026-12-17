package cz.jbenak.npos.backend.model.entities.register;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import cz.jbenak.npos.backend.model.entities.general.UserEntity;
import cz.jbenak.npos.backend.model.enums.ShiftStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Shift (směna) of a cashier on a cash register. Sales documents and cash movements of the register
 * belong to the shift during which they were made; a closed shift is concluded by its {@link ShiftSettlement}.
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "shifts",
        uniqueConstraints = @UniqueConstraint(name = "uc_shifts_register_shift_number", columnNames = {"cash_register_id", "shift_number"}))
public class Shift extends AbstractAuditableEntity<UUID> {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cash_register_id", nullable = false)
    @ToString.Exclude
    private CashRegister cashRegister;

    /**
     * Sequence number of the shift on the register.
     */
    @Column(name = "shift_number", nullable = false)
    private long shiftNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cashier_id", nullable = false)
    @ToString.Exclude
    private UserEntity cashier;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ShiftStatus status = ShiftStatus.OPEN;

    @Column(name = "opened_at", nullable = false)
    private LocalDateTime openedAt;

    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    /**
     * Cash in billing currency in the drawer at the beginning of the shift.
     */
    @Builder.Default
    @Column(name = "opening_cash", nullable = false, precision = 14, scale = 2)
    private BigDecimal openingCash = BigDecimal.ZERO;

    @Column(name = "note")
    private String note;
}
