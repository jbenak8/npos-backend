package cz.jbenak.npos.backend.model.entities.register;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import cz.jbenak.npos.backend.model.enums.DeviceConnectionType;
import cz.jbenak.npos.backend.model.enums.DeviceType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.envers.Audited;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Hardware device connected to a cash register (printer, cash drawer, customer display, scanner,
 * scale, payment terminal...) and its settings.
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Audited
@Entity
@Table(name = "cash_register_devices",
        indexes = @Index(name = "idx_cash_register_devices_cash_register_id", columnList = "cash_register_id"))
public class CashRegisterDevice extends AbstractAuditableEntity<UUID> {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cash_register_id", nullable = false)
    @ToString.Exclude
    private CashRegister cashRegister;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private DeviceType type;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "manufacturer")
    private String manufacturer;

    @Column(name = "model")
    private String model;

    @Enumerated(EnumType.STRING)
    @Column(name = "connection_type", nullable = false)
    private DeviceConnectionType connectionType;

    /**
     * Where the device is connected - port name, IP address with port, or name of the driver or service.
     */
    @Column(name = "connection_address")
    private String connectionAddress;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private boolean active = true;

    /**
     * Settings specific for the device type as key - value pairs,
     * e.g. baud rate, code page, paper width or number of display lines.
     */
    @ElementCollection
    @CollectionTable(name = "cash_register_device_parameters", joinColumns = @JoinColumn(name = "device_id"))
    @MapKeyColumn(name = "parameter_key", length = 100)
    @Column(name = "parameter_value", length = 1000)
    @Builder.Default
    @ToString.Exclude
    private Map<String, String> parameters = new HashMap<>();
}
