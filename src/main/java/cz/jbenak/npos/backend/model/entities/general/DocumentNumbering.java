package cz.jbenak.npos.backend.model.entities.general;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import cz.jbenak.npos.backend.model.enums.DocumentType;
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
@Audited
@Entity
@Table(name = "document_numbering")
public class DocumentNumbering extends AbstractAuditableEntity<UUID> {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @NonNull
    @NaturalId
    @Column(name = "type", nullable = false, unique = true)
    private DocumentType type;

    @NonNull
    @Column(name = "prefix", nullable = false)
    private String prefix;

    @NonNull
    @Column(name = "suffix", nullable = false)
    private String suffix;

    @Column(name = "length", nullable = false)
    private int length = 3;

    @Column(name = "count_from", nullable = false)
    private int countFrom = 1;

    @Column(name = "account")
    private String account;

}
