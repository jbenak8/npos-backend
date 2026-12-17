package cz.jbenak.npos.backend.model.entities.sales;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import cz.jbenak.npos.backend.model.entities.general.Vat;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * VAT recapitulation of a {@link SalesDocument} - tax base and tax for one VAT rate.
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "sales_document_vat_summaries",
        indexes = @Index(name = "idx_sales_document_vat_summaries_sales_document_id", columnList = "sales_document_id"))
public class SalesDocumentVatSummary extends AbstractAuditableEntity<UUID> {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_document_id", nullable = false)
    @ToString.Exclude
    private SalesDocument salesDocument;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vat_id")
    @ToString.Exclude
    private Vat vat;

    @Column(name = "vat_rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal vatRate;

    @Column(name = "base_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal baseAmount;

    @Column(name = "vat_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal vatAmount;

    @Column(name = "total_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalAmount;
}
