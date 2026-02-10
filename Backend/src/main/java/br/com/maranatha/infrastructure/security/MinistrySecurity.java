package br.com.maranatha.infrastructure.security;

import br.com.maranatha.application.port.out.persistence.MinistryRepositoryPort;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component("ministrySecurity")
public class MinistrySecurity {

    private final MinistryRepositoryPort ministryRepositoryPort;

    public MinistrySecurity(MinistryRepositoryPort ministryRepositoryPort) {
        this.ministryRepositoryPort = ministryRepositoryPort;
    }

    public boolean isLeader(UUID ministryId, Authentication authentication) {
        if (ministryId == null || authentication == null) {
            return false;
        }

        if (!(authentication.getPrincipal() instanceof Jwt jwt)) {
            return false;
        }

        String subject = jwt.getClaimAsString("sub");
        if (subject == null) {
            return false;
        }

        UUID authenticatedUserId;
        try {
            authenticatedUserId = UUID.fromString(subject);
        } catch (IllegalArgumentException e) {
            return false;
        }

        return ministryRepositoryPort.findById(ministryId)
                .map(ministry -> ministry.getLeaderId().equals(authenticatedUserId))
                .orElse(false);
    }

}
