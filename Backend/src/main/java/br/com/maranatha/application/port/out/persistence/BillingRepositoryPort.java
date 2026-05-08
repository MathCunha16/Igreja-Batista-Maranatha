package br.com.maranatha.application.port.out.persistence;

import br.com.maranatha.domain.model.Billing;
import br.com.maranatha.domain.model.enums.BillingStatus;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BillingRepositoryPort {

    Billing save(Billing billing);

    void flush();

    Optional<Billing> findById(UUID id);

    Optional<Billing> findByRegistrationId(UUID registrationId);

    Optional<Billing> findByExternalTransactionId(String externalTransactionId);

    Optional<Billing> findByIdAndUserId(UUID id, UUID userId);

    List<Billing> findAllByStatus(BillingStatus status);

    Page<Billing> findAllByUserId(UUID userId, int page, int size);

    List<Billing> findAllByRegistrationIds(List<UUID> registrationIds);

    boolean existsById(UUID id);

}
