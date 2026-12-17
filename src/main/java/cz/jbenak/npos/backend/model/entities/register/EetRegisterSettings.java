package cz.jbenak.npos.backend.model.entities.register;

import cz.jbenak.npos.backend.model.entities.eet.EetCertificate;
import jakarta.persistence.*;
import lombok.*;

/**
 * EET settings of a cash register. XML names of the corresponding items of the EET data message
 * are stated in parentheses.
 */
@Getter
@Setter
@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Embeddable
public class EetRegisterSettings {

    /**
     * If true, sales of the register are registered in EET.
     */
    @Builder.Default
    @Column(name = "eet_enabled", nullable = false)
    private boolean enabled = false;

    /**
     * If true, data messages are sent in verification mode (overeni) - they are only checked by EET,
     * sales are not registered.
     */
    @Builder.Default
    @Column(name = "eet_verification_mode", nullable = false)
    private boolean verificationMode = false;

    /**
     * Certificate used for signing of data messages.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "eet_certificate_id")
    @ToString.Exclude
    private EetCertificate certificate;

    /**
     * Number of the evidence unit (id_jednotky) assigned to the taxpayer by the tax portal, 1 to 999 999 999.
     */
    @Column(name = "eet_unit_id")
    private Integer unitId;

    /**
     * EIČ of the taxpayer who authorized the operator of the register to register sales on their behalf
     * (eic_poverujiciho). Null if the operator registers own sales.
     */
    @Column(name = "eet_authorizing_taxpayer_eic", length = 12)
    private String authorizingTaxpayerEic;

    /**
     * If true, sales are registered on behalf of several authorizing taxpayers (povereni_vice_popl).
     */
    @Builder.Default
    @Column(name = "eet_multiple_authorizing_taxpayers", nullable = false)
    private boolean multipleAuthorizingTaxpayers = false;
}
