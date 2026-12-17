package cz.jbenak.npos.backend.model.entities.stock;

import cz.jbenak.npos.backend.model.entities.common.AbstractDocumentLine;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

/**
 * Line of a {@link DeliveryNote}. Unit prices are selling prices in the currency of the delivery note.
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "delivery_note_lines",
        indexes = @Index(name = "idx_delivery_note_lines_delivery_note_id", columnList = "delivery_note_id"))
@AssociationOverride(name = "item", joinColumns = @JoinColumn(name = "item_id", nullable = false))
public class DeliveryNoteLine extends AbstractDocumentLine {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "delivery_note_id", nullable = false)
    @ToString.Exclude
    private DeliveryNote deliveryNote;

    /**
     * Purchase price of one unit without VAT at the time of the issue, kept for margin evaluation.
     */
    @Column(name = "unit_purchase_price", precision = 14, scale = 4)
    private BigDecimal unitPurchasePrice;
}
