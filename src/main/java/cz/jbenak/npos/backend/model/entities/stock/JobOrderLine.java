package cz.jbenak.npos.backend.model.entities.stock;

import cz.jbenak.npos.backend.model.entities.common.AbstractDocumentLine;
import cz.jbenak.npos.backend.model.enums.ItemType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

/**
 * Line of a {@link JobOrder} - performed service or used material.
 * The item can be null for work described by free text only.
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "job_order_lines",
        indexes = @Index(name = "idx_job_order_lines_job_order_id", columnList = "job_order_id"))
public class JobOrderLine extends AbstractDocumentLine {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_order_id", nullable = false)
    @ToString.Exclude
    private JobOrder jobOrder;

    /**
     * Service or material. Only {@link ItemType#PRODUCT} lines with a stock item affect stock.
     */
    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private ItemType type = ItemType.SERVICE;

    /**
     * Purchase price of one unit of material without VAT at the time of the issue, kept for margin evaluation.
     */
    @Column(name = "unit_purchase_price", precision = 14, scale = 4)
    private BigDecimal unitPurchasePrice;
}
