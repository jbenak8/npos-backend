package cz.jbenak.npos.backend.model.entities.general;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.NaturalId;
import org.hibernate.envers.Audited;

import java.util.UUID;

@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Audited
@Table(name = "measure_units")
public class MeasureUnitEntity extends AbstractAuditableEntity<UUID> {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NonNull
    @NaturalId
    @Column(name = "unit", nullable = false, unique = true)
    private String unit;

    @NonNull
    @Column(name = "name", nullable = false, unique = true)
    private String name;
}
