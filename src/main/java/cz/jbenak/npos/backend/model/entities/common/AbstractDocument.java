package cz.jbenak.npos.backend.model.entities.common;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import cz.jbenak.npos.backend.model.entities.general.StoreEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.util.UUID;

/**
 * Common header of all numbered documents (stock documents, invoices, sales documents, cash documents...).
 * <p>
 * The document number comes from the number series of the document
 * (see {@link cz.jbenak.npos.backend.model.entities.general.DocumentNumbering}), its uniqueness is declared
 * by the particular entity, because the scope differs (e.g. sales documents are unique per cash register).
 * </p>
 */
@Getter
@Setter
@ToString
@SuperBuilder
@NoArgsConstructor
@MappedSuperclass
public abstract class AbstractDocument extends AbstractAuditableEntity<UUID> {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "document_number", nullable = false, length = 30)
    private String documentNumber;

    /**
     * Store the document belongs to.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    @ToString.Exclude
    private StoreEntity store;

    @Lob
    @Column(name = "note")
    private String note;
}
