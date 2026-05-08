package br.com.maranatha.adapter.out.persistence.billing;

import br.com.maranatha.domain.model.enums.BillingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataBillingRepository extends JpaRepository<BillingEntity, UUID> {

    @EntityGraph(attributePaths = "registration")
    Optional<BillingEntity> findByRegistration_Id(UUID registrationId);

    @EntityGraph(attributePaths = "registration")
    Optional<BillingEntity> findByExternalTransactionId(String externalTransactionId);

    @EntityGraph(attributePaths = "registration")
    Optional<BillingEntity> findByIdAndRegistration_User_Id(UUID id, UUID registrationUserId);

    @EntityGraph(attributePaths = "registration")
    List<BillingEntity> findAllByStatus(BillingStatus status);

    @EntityGraph(attributePaths = "registration")
    Page<BillingEntity> findAllByRegistration_User_Id(UUID registrationUserId, Pageable pageable);

    List<BillingEntity> findAllByRegistration_IdIn(List<UUID> registrationIds);
}
