package cz.jbenak.npos.backend.model.entities.eet;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import cz.jbenak.npos.backend.model.enums.EetEnvironment;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Cash register certificate for EET, by which data messages of registered sales are signed.
 * <p>
 * The certificate is issued to a taxpayer by the tax portal and can be shared by several cash registers.
 * The key store contains the private key, so it is excluded from audit history and its password
 * must be stored encrypted.
 * </p>
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Audited
@Entity
@Table(name = "eet_certificates")
public class EetCertificate extends AbstractAuditableEntity<UUID> {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "name", nullable = false)
    private String name;

    /**
     * EIČ of the taxpayer the certificate was issued to, including the country code, e.g. CZ683555118.
     * It is sent to EET as the EIČ of the taxpayer (eic_popl).
     */
    @Column(name = "taxpayer_eic", nullable = false, length = 12)
    private String taxpayerEic;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "environment", nullable = false)
    private EetEnvironment environment = EetEnvironment.PRODUCTION;

    /**
     * Key store with the certificate and its private key in PKCS#12 format.
     */
    @NotAudited
    @Lob
    @Column(name = "keystore", nullable = false)
    @ToString.Exclude
    private byte[] keystore;

    /**
     * Encrypted password of the key store.
     */
    @NotAudited
    @Column(name = "keystore_password", nullable = false, length = 1000)
    @ToString.Exclude
    private String keystorePassword;

    @Column(name = "serial_number")
    private String serialNumber;

    @Column(name = "subject")
    private String subject;

    @Column(name = "issuer")
    private String issuer;

    @Column(name = "valid_from")
    private LocalDateTime validFrom;

    @Column(name = "valid_to")
    private LocalDateTime validTo;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private boolean active = true;
}
