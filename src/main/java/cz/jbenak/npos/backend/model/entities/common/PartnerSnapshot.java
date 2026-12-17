package cz.jbenak.npos.backend.model.entities.common;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

/**
 * Identification of a business partner as it was printed on a document.
 * <p>
 * Documents keep their own copy, so they stay unchanged when the partner record is edited later.
 * It is also used for one-off partners, who are not kept in the partner register.
 * </p>
 */
@Getter
@Setter
@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Embeddable
public class PartnerSnapshot {

    @Column(name = "partner_name")
    private String name;

    @Column(name = "partner_registration_number")
    private String registrationNumber;

    @Column(name = "partner_vat_id")
    private String vatId;

    /**
     * Street including house number.
     */
    @Column(name = "partner_street")
    private String street;

    @Column(name = "partner_city")
    private String city;

    @Column(name = "partner_zip_code")
    private String zipCode;

    @Column(name = "partner_country")
    private String country;
}
