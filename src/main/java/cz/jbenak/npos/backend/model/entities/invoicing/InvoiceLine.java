package cz.jbenak.npos.backend.model.entities.invoicing;

import cz.jbenak.npos.backend.model.entities.common.AbstractDocumentLine;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

/**
 * Line of an {@link Invoice}. The item can be null for a free text line.
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "invoice_lines",
        indexes = @Index(name = "idx_invoice_lines_invoice_id", columnList = "invoice_id"))
public class InvoiceLine extends AbstractDocumentLine {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id", nullable = false)
    @ToString.Exclude
    private Invoice invoice;
}
