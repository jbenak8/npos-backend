package cz.jbenak.npos.backend.model.entities.financial;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.envers.Audited;

@Getter
@Setter
@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Audited
@Table(name = "currencies")
public class CurrencyEntity extends AbstractAuditableEntity<String> {

    @Id
    @Column(name = "code", nullable = false, unique = true)
    private String code;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "symbol", nullable = false)
    private String symbol;

    @Column(name = "acceptable", nullable = false)
    @Builder.Default
    private boolean acceptable = false;

    @Column(name = "billing_currency", nullable = false)
    @Builder.Default
    private boolean billingCurrency = false;

    @Override
    public @NotNull String getId() {
        return code;
    }
}
