package cz.jbenak.npos.backend.model.entities.eet;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import cz.jbenak.npos.backend.model.enums.EetSubmissionResult;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * One attempt to send a data message of a registered sale to EET and the response to it.
 * <p>
 * The submission holds the items of the element {@code Hlavicka} of the data message and the items
 * of the confirmation, resp. error message; XML names of the items are stated in parentheses.
 * </p>
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "eet_submissions",
        uniqueConstraints = @UniqueConstraint(name = "uc_eet_submissions_message_uuid", columnNames = "message_uuid"),
        indexes = @Index(name = "idx_eet_submissions_record_id", columnList = "record_id"))
public class EetSubmission extends AbstractAuditableEntity<UUID> {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "record_id", nullable = false)
    @ToString.Exclude
    private EetRecord record;

    /**
     * UUID of the data message (uuid_zpravy). Every submission, including a repeated one, has a new UUID.
     */
    @Column(name = "message_uuid", nullable = false)
    private UUID messageUuid;

    /**
     * Date and time the data message was sent (dat_odesl).
     */
    @Column(name = "sent_at", nullable = false)
    private OffsetDateTime sentAt;

    /**
     * True for the first submission of the sale, false for a repeated one (prvni_zaslani).
     */
    @Column(name = "first_submission", nullable = false)
    private boolean firstSubmission;

    /**
     * True if the data message was sent in verification mode (overeni).
     */
    @Builder.Default
    @Column(name = "verification_mode", nullable = false)
    private boolean verificationMode = false;

    /**
     * Certificate by which the data message was signed.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "certificate_id")
    @ToString.Exclude
    private EetCertificate certificate;

    @Enumerated(EnumType.STRING)
    @Column(name = "result", nullable = false)
    private EetSubmissionResult result;

    /**
     * Date and time EET accepted (dat_prij), resp. rejected (dat_odmit) the data message.
     */
    @Column(name = "responded_at")
    private OffsetDateTime respondedAt;

    /**
     * Confirmation code (pok) from the confirmation message.
     */
    @Column(name = "confirmation_code", length = 39)
    private String confirmationCode;

    /**
     * True if the response came from a non-production environment (test).
     */
    @Builder.Default
    @Column(name = "test_environment", nullable = false)
    private boolean testEnvironment = false;

    /**
     * Error code (kod) from the error message, -999 to 999.
     */
    @Column(name = "error_code")
    private Integer errorCode;

    /**
     * Text of the error from the error message (Chyba), or description of a communication failure.
     */
    @Column(name = "error_message", length = 1000)
    private String errorMessage;

    /**
     * Warnings about non-critical errors returned in the response (Varovani).
     */
    @ElementCollection
    @CollectionTable(name = "eet_submission_warnings", joinColumns = @JoinColumn(name = "submission_id"),
            indexes = @Index(name = "idx_eet_submission_warnings_submission_id", columnList = "submission_id"))
    @Builder.Default
    @ToString.Exclude
    private List<EetWarning> warnings = new ArrayList<>();
}
