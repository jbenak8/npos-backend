package cz.jbenak.npos.backend.model.entities.partners;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import cz.jbenak.npos.backend.model.entities.AddressEntity;
import cz.jbenak.npos.backend.model.enums.PartnerType;
import cz.jbenak.npos.backend.model.enums.PaymentType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.envers.Audited;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Audited
@Entity
@Table(name = "partners")
public class PartnerEntity extends AbstractAuditableEntity<UUID> {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NonNull
    @Column(name = "name", nullable = false)
    private String name;

    @NonNull
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    PartnerType type;

    /**
     * Registration number of company
     * if null, partner is usually an end customer
     */
    @Column(name = "registration_number")
    private String registrationNumber;

    /**
     * VAT identification number
     * if null, company is not registered for VAT
     */
    @Column(name = "vat_id")
    private String vatId;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Column(name = "locked", nullable = false)
    private boolean locked = false;

    @Column(name = "locking_reason")
    private String lockingReason;

    @Column(name = "reliable", nullable = false)
    private boolean reliable = true;

    @NonNull
    @Column(name = "phone", nullable = false)
    private String phone;

    @NonNull
    @Column(name = "website", nullable = false)
    private String website;

    @NonNull
    @Column(name = "email", nullable = false)
    private String email;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "primary_address_id")
    private AddressEntity primaryAddress;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "partner_id")
    @ToString.Exclude
    private List<AddressEntity> otherAddresses;

    @Column(name = "bank_account_number")
    private String bankAccountNumber;

    @Column(name = "bank_account_iban")
    private String bankAccountIban;

    @Column(name = "bank_account_bic")
    private String bankAccountBic;

    @Column(name = "bank_name")
    private String bankName;

    @Column(name = "contact_person_name")
    private String contactPersonName;

    @Column(name = "contact_person_email")
    private String contactPersonEmail;

    @Column(name = "contact_person_phone")
    private String contactPersonPhone;

    @Column(name = "preferred_payment_type")
    @Enumerated(EnumType.STRING)
    private PaymentType preferredPaymentType;

    @Column(name = "note")
    @Lob
    private String note;
}
