package cz.jbenak.npos.backend.model.entities.partners;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import cz.jbenak.npos.backend.model.enums.CustomerCardStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.NaturalId;
import org.hibernate.envers.Audited;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Customer card (zákaznická karta) by which a customer is identified on a cash register.
 * One customer account can have several cards, e.g. for individual employees of a company.
 */
@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Audited
@Entity
@Table(name = "customer_cards",
        indexes = @Index(name = "idx_customer_cards_account_id", columnList = "account_id"))
public class CustomerCard extends AbstractAuditableEntity<UUID> {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    @ToString.Exclude
    private CustomerAccount account;

    /**
     * Number of the card as it is encoded in its barcode, magnetic stripe or chip.
     */
    @NaturalId
    @Column(name = "card_number", nullable = false, unique = true, length = 50)
    private String cardNumber;

    /**
     * Name of the person using the card, if it differs from the customer.
     */
    @Column(name = "holder_name")
    private String holderName;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private CustomerCardStatus status = CustomerCardStatus.ACTIVE;

    @Column(name = "valid_from")
    private LocalDate validFrom;

    @Column(name = "valid_to")
    private LocalDate validTo;

    @Column(name = "note")
    private String note;
}
