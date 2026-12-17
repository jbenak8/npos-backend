package cz.jbenak.npos.backend.model.entities.general;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import cz.jbenak.npos.backend.model.entities.financial.CurrencyEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.NaturalId;
import org.hibernate.envers.Audited;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Audited
@Entity
@Table(name = "countries")
public class CountryEntity extends AbstractAuditableEntity<UUID> {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NaturalId
    @NonNull
    @Column(name = "code", nullable = false, unique = true)
    private String code;

    @NonNull
    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @NonNull
    @Column(name = "common_name", nullable = false)
    private String commonName;

    @NonNull
    @Column(name = "official_name", nullable = false)
    private String officialName;

    @Column(name = "in_eu", nullable = false)
    @Builder.Default
    private boolean inEU = false;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "country_currencies",
            joinColumns = @JoinColumn(name = "country_id"),
            inverseJoinColumns = @JoinColumn(name = "currency_id"),
            indexes = @Index(name = "idx_country_currencies_country_id", columnList = "country_id")
    )
    @ToString.Exclude
    private List<CurrencyEntity> currencies;
}
