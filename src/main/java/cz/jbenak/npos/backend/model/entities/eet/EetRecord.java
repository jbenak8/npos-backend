package cz.jbenak.npos.backend.model.entities.eet;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import cz.jbenak.npos.backend.model.entities.financial.CashMovement;
import cz.jbenak.npos.backend.model.entities.register.CashRegister;
import cz.jbenak.npos.backend.model.entities.sales.SalesDocument;
import cz.jbenak.npos.backend.model.enums.EetEnvironment;
import cz.jbenak.npos.backend.model.enums.EetRecordStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Sale registered in EET 2.0 (evidovaná tržba) - data of one e-tržba and the state of its registration.
 * <p>
 * The record holds the data items of the element {@code Data} of the EET data message as they were,
 * resp. will be sent; XML names of the items are stated in parentheses. Every attempt to send the sale
 * is kept as an {@link EetSubmission}. The record is created for a sales document, or for a cash movement
 * which is a registered sale (e.g. payment of an invoice in cash).
 * </p>
 * <p>
 * Described according to the document "Elektronická evidence tržeb 2.0 - Popis datového rozhraní", version 1.2.
 * </p>
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "eet_records",
        uniqueConstraints = {
                @UniqueConstraint(name = "uc_eet_records_sale",
                        columnNames = {"taxpayer_eic", "unit_id", "register_id", "sequence_number", "sale_date_time"}),
                @UniqueConstraint(name = "uc_eet_records_confirmation_code", columnNames = "confirmation_code")},
        indexes = {
                @Index(name = "idx_eet_records_status", columnList = "status"),
                @Index(name = "idx_eet_records_sales_document", columnList = "sales_document_id")})
public class EetRecord extends AbstractAuditableEntity<UUID> {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_document_id")
    @ToString.Exclude
    private SalesDocument salesDocument;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cash_movement_id")
    @ToString.Exclude
    private CashMovement cashMovement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cash_register_id", nullable = false)
    @ToString.Exclude
    private CashRegister cashRegister;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private EetRecordStatus status = EetRecordStatus.PENDING;

    /**
     * Environment of EET the sale is registered in.
     */
    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "environment", nullable = false)
    private EetEnvironment environment = EetEnvironment.PRODUCTION;

    /**
     * EIČ of the taxpayer (eic_popl), {@code CZ} followed by 8 to 10 digits.
     */
    @Column(name = "taxpayer_eic", nullable = false, length = 12)
    private String taxpayerEic;

    /**
     * EIČ of the authorizing taxpayer (eic_poverujiciho).
     */
    @Column(name = "authorizing_taxpayer_eic", length = 12)
    private String authorizingTaxpayerEic;

    /**
     * Sale registered on behalf of several authorizing taxpayers (povereni_vice_popl).
     */
    @Builder.Default
    @Column(name = "multiple_authorizing_taxpayers", nullable = false)
    private boolean multipleAuthorizingTaxpayers = false;

    /**
     * Number of the evidence unit (id_jednotky), 1 to 999 999 999.
     */
    @Column(name = "unit_id", nullable = false)
    private int unitId;

    /**
     * Designation of the cash register device (id_pokl).
     */
    @Column(name = "register_id", nullable = false, length = 20)
    private String registerId;

    /**
     * Sequence number of the sale (porad_cis), usually the number of the sales document.
     */
    @Column(name = "sequence_number", nullable = false, length = 25)
    private String sequenceNumber;

    /**
     * Date and time of the sale (dat_trzby).
     */
    @Column(name = "sale_date_time", nullable = false)
    private OffsetDateTime saleDateTime;

    /**
     * Total amount of the sale in CZK (celk_trzba). Negative for returns and cancellations.
     */
    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    /**
     * Total amount of payments intended for subsequent drawing or settlement (urceno_cerp_zuct),
     * e.g. sale of a voucher or a received advance payment.
     */
    @Column(name = "amount_for_subsequent_drawing", precision = 10, scale = 2)
    private BigDecimal amountForSubsequentDrawing;

    /**
     * Total amount of payments which are subsequent drawing or settlement of an earlier payment (cerp_zuct),
     * e.g. payment by a voucher or settlement of an advance payment.
     */
    @Column(name = "amount_of_subsequent_drawing", precision = 10, scale = 2)
    private BigDecimal amountOfSubsequentDrawing;

    /**
     * Confirmation code (pok) assigned by EET. Its last two characters are {@code ff},
     * if it was assigned by a non-production environment.
     */
    @Column(name = "confirmation_code", length = 39)
    private String confirmationCode;

    /**
     * Date and time EET accepted the data message (dat_prij).
     */
    @Column(name = "confirmed_at")
    private OffsetDateTime confirmedAt;

    /**
     * Number of attempts to send the sale in production mode.
     */
    @Builder.Default
    @Column(name = "submission_count", nullable = false)
    private int submissionCount = 0;

    @Column(name = "last_submission_at")
    private OffsetDateTime lastSubmissionAt;

    /**
     * Error code of the last unsuccessful submission.
     */
    @Column(name = "last_error_code")
    private Integer lastErrorCode;

    @Column(name = "last_error_message")
    private String lastErrorMessage;

    @OneToMany(mappedBy = "record", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sentAt")
    @Builder.Default
    @ToString.Exclude
    private List<EetSubmission> submissions = new ArrayList<>();
}
