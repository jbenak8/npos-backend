package cz.jbenak.npos.backend.model.entities.eet;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

/**
 * Warning returned by EET for a data message which was accepted, but contains a non-critical error.
 */
@Getter
@Setter
@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Embeddable
public class EetWarning {

    /**
     * Code of the warning (kod_varov), 1 to 999.
     */
    @Column(name = "code", nullable = false)
    private int code;

    /**
     * Text of the warning (Varovani).
     */
    @Column(name = "message", length = 100)
    private String message;
}
