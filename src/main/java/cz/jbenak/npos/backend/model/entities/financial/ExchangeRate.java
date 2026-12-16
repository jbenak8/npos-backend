package cz.jbenak.npos.backend.model.entities.financial;

import cz.jbenak.npos.backend.model.entities.AbstractAuditableEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.envers.Audited;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Audited
@Table(name = "exchange_rate")
public class ExchangeRate extends AbstractAuditableEntity<UUID> {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, unique = true)
    private UUID id;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "currency_from", nullable = false)
    private CurrencyEntity currencyFrom;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "currency_to", nullable = false)
    @ToString.Exclude
    private CurrencyEntity currencyTo;

    @Column(name = "rate", nullable = false, precision = 10, scale = 3)
    private BigDecimal rate;

    @Column(name = "valid_from", nullable = false)
    private LocalDateTime validFrom;

    @Column(name = "valid_to")
    private LocalDateTime validTo;
}
