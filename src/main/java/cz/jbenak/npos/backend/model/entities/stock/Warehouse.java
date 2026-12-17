package cz.jbenak.npos.backend.model.entities.stock;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import cz.jbenak.npos.backend.model.entities.general.StoreEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.NaturalId;
import org.hibernate.envers.Audited;

import java.util.UUID;

/**
 * Warehouse (sklad) of a store. Stock levels and stock movements are kept per warehouse.
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Audited
@Entity
@Table(name = "warehouses")
public class Warehouse extends AbstractAuditableEntity<UUID> {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NaturalId
    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    @Column(name = "name", nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    @ToString.Exclude
    private StoreEntity store;

    /**
     * Default warehouse of the store - sales from cash registers are issued from it,
     * unless the register has its own warehouse set.
     */
    @Builder.Default
    @Column(name = "default_warehouse", nullable = false)
    private boolean defaultWarehouse = false;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Lob
    @Column(name = "note")
    private String note;
}
