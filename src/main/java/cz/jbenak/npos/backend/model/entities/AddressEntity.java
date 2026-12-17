package cz.jbenak.npos.backend.model.entities;

import cz.jbenak.npos.backend.model.entities.general.CountryEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.envers.Audited;

import java.util.UUID;

@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Audited
@Entity
@Table(name = "addresses",
        indexes = @Index(name = "idx_addresses_partner_id", columnList = "partner_id"))
public class AddressEntity extends AbstractAuditableEntity<UUID> {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NonNull
    @Column(name = "house_number", nullable = false)
    private String houseNumber;

    @Column(name = "orientation_number")
    private String orientationNumber;

    @NonNull
    @Column(name = "street", nullable = false)
    private String street;

    @NonNull
    @Column(name = "city", nullable = false)
    private String city;

    @NonNull
    @Column(name = "zip_code", nullable = false)
    private String zipCode;

    @Column(name = "state")
    private String state;

    @ManyToOne(fetch = FetchType.LAZY)
    @ToString.Exclude
    private CountryEntity country;
    private String note;
}
