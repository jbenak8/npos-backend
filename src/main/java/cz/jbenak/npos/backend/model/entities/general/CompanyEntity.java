package cz.jbenak.npos.backend.model.entities.general;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import cz.jbenak.npos.backend.model.enums.PaymentType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.envers.Audited;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Audited
@Entity
@Table(name = "company")
public class CompanyEntity extends AbstractAuditableEntity<UUID> {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NonNull
    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "name_second_line")
    private String nameSecondLine;

    /**
     * VAT identification number
     * if null, company is not registered for VAT
     */
    @Column(name = "vat_id")
    private String vatId;

    @NonNull
    @Column(name = "registration_number", nullable = false)
    private String registrationNumber;

    @Column(name = "bank_account")
    private String bankAccount;

    @Column(name = "bank_name")
    private String bankName;

    @Column(name = "bank_iban")
    private String bankIban;

    @Column(name = "bank_bic")
    private String bankBic;

    @NonNull
    @Column(name = "street", nullable = false)
    private String email;

    @NonNull
    @Column(name = "city", nullable = false)
    private String city;

    @NonNull
    @Column(name = "zip_code", nullable = false)
    private String zipCode;

    @NonNull
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "country_id", nullable = false)
    @ToString.Exclude
    private CountryEntity country;

    @NonNull
    @Column(name = "phone", nullable = false)
    private String phone;

    @NonNull
    @Column(name = "website", nullable = false)
    private String website;

    @NonNull
    @Column(name = "registration", nullable = false)
    private String registration;

    @Column(name = "default_payment_period")
    private int defaultPaymentPeriod = 15;
    @Lob
    @Column(name = "logo")
    private byte @Nullable [] logo;

    @Lob
    @Column(name = "invoice_note")
    private String invoiceNote;

    @NonNull
    @Enumerated(EnumType.STRING)
    @Column(name = "default_payment_type", nullable = false)
    PaymentType defaultPaymentType = PaymentType.BANK_TRANSFER;
}
