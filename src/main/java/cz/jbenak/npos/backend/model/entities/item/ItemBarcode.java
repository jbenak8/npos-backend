package cz.jbenak.npos.backend.model.entities.item;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.envers.Audited;
import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;

@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Audited
@Entity
@Table(name = "item_barcode",
        indexes = @Index(name = "idx_item_barcode_item_id", columnList = "item_id"))
public class ItemBarcode extends AbstractAuditableEntity<String> {

    @Id
    @Column(name = "barcode", nullable = false, unique = true)
    private String barcode;

    @ManyToOne
    @JoinColumn(name = "item_id")
    private Item itemEntity;

    @Builder.Default
    @Column(name = "quantity", nullable = false, precision = 10, scale = 3)
    private BigDecimal quantity = BigDecimal.ONE;

    @Override
    public @Nullable String getId() {
        return barcode;
    }
}
