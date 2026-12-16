package cz.jbenak.npos.backend.config;

import cz.jbenak.npos.backend.security.SecurityUtils;
import lombok.AllArgsConstructor;
import lombok.NonNull;
import org.springframework.data.domain.AuditorAware;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component( "auditorAwareProvider")
@AllArgsConstructor
public class AuditorProvider implements AuditorAware<String> {

    @Override
    @NonNull
    public Optional<String> getCurrentAuditor() {
        return Optional.of( SecurityUtils.getCurrentUsername());
    }
}
