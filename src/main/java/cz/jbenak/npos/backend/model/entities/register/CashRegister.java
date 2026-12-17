package cz.jbenak.npos.backend.model.entities.register;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import cz.jbenak.npos.backend.model.entities.general.StoreEntity;
import cz.jbenak.npos.backend.model.entities.stock.Warehouse;
import cz.jbenak.npos.backend.model.enums.RegisterActivationStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Cash register (pokladna) of a store with its activation state, settings and hardware.
 * <p>
 * A register is defined in back office first. The installed POS application is then paired with it
 * by the one-time {@link #activationCode}; since that moment the register is bound to the device
 * identified by {@link #deviceId}.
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
@Table(name = "cash_registers",
        uniqueConstraints = @UniqueConstraint(name = "uc_cash_registers_store_register_number", columnNames = {"store_id", "register_number"}))
public class CashRegister extends AbstractAuditableEntity<UUID> {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    @ToString.Exclude
    private StoreEntity store;

    /**
     * Designation of the register, unique within the store. It is sent to EET as the designation
     * of the cash register device (id_pokl), so it is limited to 20 characters from the set
     * {@code 0-9 a-z A-Z . , : ; / # - _} and space.
     */
    @Column(name = "register_number", nullable = false, length = 20)
    private String registerNumber;

    @Column(name = "name", nullable = false)
    private String name;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "activation_status", nullable = false)
    private RegisterActivationStatus activationStatus = RegisterActivationStatus.NOT_ACTIVATED;

    /**
     * One-time code entered on the device to pair it with this register.
     */
    @Column(name = "activation_code", unique = true, length = 50)
    private String activationCode;

    @Column(name = "activation_code_valid_to")
    private LocalDateTime activationCodeValidTo;

    @Column(name = "activated_at")
    private LocalDateTime activatedAt;

    /**
     * Identifier of the device (hardware fingerprint) the register was activated on.
     */
    @Column(name = "device_id")
    private String deviceId;

    /**
     * Version of the POS application reported by the register.
     */
    @NotAudited
    @Column(name = "application_version", length = 50)
    private String applicationVersion;

    /**
     * Last time the register communicated with back office.
     */
    @NotAudited
    @Column(name = "last_seen_at")
    private LocalDateTime lastSeenAt;

    /**
     * Warehouse the sales of this register are issued from. If null, the default warehouse of the store is used.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_id")
    @ToString.Exclude
    private Warehouse warehouse;

    /**
     * Maximal amount of cash in the drawer, above which the cashier is asked to make a deposit to the safe.
     */
    @Column(name = "drawer_cash_limit", precision = 14, scale = 2)
    private BigDecimal drawerCashLimit;

    @Lob
    @Column(name = "receipt_header")
    private String receiptHeader;

    @Lob
    @Column(name = "receipt_footer")
    private String receiptFooter;

    @Embedded
    @Builder.Default
    private EetRegisterSettings eet = new EetRegisterSettings();

    /**
     * Other settings of the POS application as key - value pairs.
     */
    @ElementCollection
    @CollectionTable(name = "cash_register_parameters", joinColumns = @JoinColumn(name = "cash_register_id"))
    @MapKeyColumn(name = "parameter_key", length = 100)
    @Column(name = "parameter_value", length = 1000)
    @Builder.Default
    @ToString.Exclude
    private Map<String, String> parameters = new HashMap<>();

    @OneToMany(mappedBy = "cashRegister", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude
    private List<CashRegisterDevice> devices = new ArrayList<>();
}
