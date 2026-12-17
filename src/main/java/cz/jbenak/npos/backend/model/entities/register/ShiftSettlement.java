package cz.jbenak.npos.backend.model.entities.register;

import cz.jbenak.npos.backend.model.entities.common.AbstractDocument;
import cz.jbenak.npos.backend.model.entities.common.DenominationCount;
import cz.jbenak.npos.backend.model.entities.general.UserEntity;
import cz.jbenak.npos.backend.model.enums.DocumentStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Settlement of a shift (vyúčtování směny) - comparison of takings expected according to the documents
 * of the shift with the amounts counted by the cashier. All amounts are in billing currency including VAT.
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "shift_settlements", uniqueConstraints = {
        @UniqueConstraint(name = "uc_shift_settlements_document_number", columnNames = "document_number"),
        @UniqueConstraint(name = "uc_shift_settlements_shift", columnNames = "shift_id")})
public class ShiftSettlement extends AbstractDocument {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shift_id", nullable = false)
    @ToString.Exclude
    private Shift shift;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private DocumentStatus status = DocumentStatus.DRAFT;

    @Column(name = "settled_at", nullable = false)
    private LocalDateTime settledAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "settled_by_id", nullable = false)
    @ToString.Exclude
    private UserEntity settledBy;

    @Builder.Default
    @Column(name = "receipt_count", nullable = false)
    private int receiptCount = 0;

    @Builder.Default
    @Column(name = "return_count", nullable = false)
    private int returnCount = 0;

    @Builder.Default
    @Column(name = "cancellation_count", nullable = false)
    private int cancellationCount = 0;

    @Builder.Default
    @Column(name = "sales_total", nullable = false, precision = 14, scale = 2)
    private BigDecimal salesTotal = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "returns_total", nullable = false, precision = 14, scale = 2)
    private BigDecimal returnsTotal = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "discounts_total", nullable = false, precision = 14, scale = 2)
    private BigDecimal discountsTotal = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "cash_income_total", nullable = false, precision = 14, scale = 2)
    private BigDecimal cashIncomeTotal = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "cash_expense_total", nullable = false, precision = 14, scale = 2)
    private BigDecimal cashExpenseTotal = BigDecimal.ZERO;

    /**
     * Cash in the drawer at the beginning of the shift.
     */
    @Builder.Default
    @Column(name = "opening_cash", nullable = false, precision = 14, scale = 2)
    private BigDecimal openingCash = BigDecimal.ZERO;

    /**
     * Cash which should be in the drawer according to the documents of the shift.
     */
    @Builder.Default
    @Column(name = "expected_cash", nullable = false, precision = 14, scale = 2)
    private BigDecimal expectedCash = BigDecimal.ZERO;

    /**
     * Cash counted by the cashier.
     */
    @Builder.Default
    @Column(name = "counted_cash", nullable = false, precision = 14, scale = 2)
    private BigDecimal countedCash = BigDecimal.ZERO;

    /**
     * Counted cash minus expected cash - negative for a shortage.
     */
    @Builder.Default
    @Column(name = "cash_difference", nullable = false, precision = 14, scale = 2)
    private BigDecimal cashDifference = BigDecimal.ZERO;

    /**
     * Cash handed over from the drawer to the safe or bank (odvod).
     */
    @Builder.Default
    @Column(name = "cash_deposit", nullable = false, precision = 14, scale = 2)
    private BigDecimal cashDeposit = BigDecimal.ZERO;

    /**
     * Cash left in the drawer for the next shift.
     */
    @Builder.Default
    @Column(name = "cash_left", nullable = false, precision = 14, scale = 2)
    private BigDecimal cashLeft = BigDecimal.ZERO;

    /**
     * Takings by payment methods.
     */
    @OneToMany(mappedBy = "settlement", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude
    private List<ShiftSettlementLine> lines = new ArrayList<>();

    /**
     * Cash count (výčetka) of the drawer.
     */
    @ElementCollection
    @CollectionTable(name = "shift_settlement_denominations", joinColumns = @JoinColumn(name = "shift_settlement_id"),
            indexes = @Index(name = "idx_shift_settlement_denominations_shift_settlement_id", columnList = "shift_settlement_id"))
    @Builder.Default
    @ToString.Exclude
    private List<DenominationCount> denominations = new ArrayList<>();
}
