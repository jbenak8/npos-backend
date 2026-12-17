package cz.jbenak.npos.backend.model.entities.stock;

import cz.jbenak.npos.backend.model.entities.common.AbstractDocument;
import cz.jbenak.npos.backend.model.entities.general.UserEntity;
import cz.jbenak.npos.backend.model.entities.item.ItemCategory;
import cz.jbenak.npos.backend.model.enums.StockTakeStatus;
import cz.jbenak.npos.backend.model.enums.StockTakeType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Stock take (inventura) of a warehouse.
 * <p>
 * When the stock take is opened, expected quantities are captured to its lines. After counting,
 * closing of the stock take posts the differences to stock as surpluses and shortages.
 * </p>
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "stock_takes",
        uniqueConstraints = @UniqueConstraint(name = "uc_stock_takes_document_number", columnNames = "document_number"))
public class StockTake extends AbstractDocument {

    @Column(name = "name", nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_id", nullable = false)
    @ToString.Exclude
    private Warehouse warehouse;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private StockTakeType type = StockTakeType.FULL;

    /**
     * Item category a partial stock take is limited to.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    @ToString.Exclude
    private ItemCategory category;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private StockTakeStatus status = StockTakeStatus.OPEN;

    /**
     * Moment the expected quantities were captured.
     */
    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt;

    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsible_user_id")
    @ToString.Exclude
    private UserEntity responsibleUser;

    /**
     * Value of expected stock in purchase prices without VAT.
     */
    @Builder.Default
    @Column(name = "expected_value", nullable = false, precision = 14, scale = 2)
    private BigDecimal expectedValue = BigDecimal.ZERO;

    /**
     * Value of counted stock in purchase prices without VAT.
     */
    @Builder.Default
    @Column(name = "counted_value", nullable = false, precision = 14, scale = 2)
    private BigDecimal countedValue = BigDecimal.ZERO;

    /**
     * Counted value minus expected value - negative for a shortage.
     */
    @Builder.Default
    @Column(name = "difference_value", nullable = false, precision = 14, scale = 2)
    private BigDecimal differenceValue = BigDecimal.ZERO;

    @OneToMany(mappedBy = "stockTake", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude
    private List<StockTakeLine> lines = new ArrayList<>();
}
