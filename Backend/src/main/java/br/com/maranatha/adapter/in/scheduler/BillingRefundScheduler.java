package br.com.maranatha.adapter.in.scheduler;

import br.com.maranatha.application.port.out.external.billing.BillingPort;
import br.com.maranatha.application.port.out.persistence.BillingRepositoryPort;
import br.com.maranatha.application.port.out.persistence.RegistrationRepositoryPort;
import br.com.maranatha.domain.model.Billing;
import br.com.maranatha.domain.model.Registration;
import br.com.maranatha.domain.model.enums.BillingStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class BillingRefundScheduler {

    private static final Logger log = LoggerFactory.getLogger(BillingRefundScheduler.class);
    private final BillingRepositoryPort billingRepositoryPort;
    private final RegistrationRepositoryPort registrationRepositoryPort;
    private final BillingPort billingPort;

    public BillingRefundScheduler(BillingRepositoryPort billingRepositoryPort, 
                                  RegistrationRepositoryPort registrationRepositoryPort, 
                                  BillingPort billingPort) {
        this.billingRepositoryPort = billingRepositoryPort;
        this.registrationRepositoryPort = registrationRepositoryPort;
        this.billingPort = billingPort;
    }

    @Scheduled(fixedDelay = 300000)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void processPendingRefunds() {
        billingRepositoryPort.findAllByStatus(BillingStatus.REFUND_REQUESTED)
                .forEach(this::tryRefund);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void handleRefundEvent(UUID billingId) {
        billingRepositoryPort.findById(billingId)
                .ifPresent(this::tryRefund);
    }

    private void tryRefund(Billing billing) {
        if (billing.getStatus() != BillingStatus.REFUND_REQUESTED) {
            return;
        }

        try {
            billingPort.refundBilling(billing.getExternalTransactionId());

            Registration registration = registrationRepositoryPort.findById(billing.getRegistrationId())
                    .orElseThrow();

            billing.changeStatusTo(BillingStatus.PROCESSING_REFUND);
            registration.changeStatusTo(BillingStatus.PROCESSING_REFUND);

            billing.setUpdatedAt(LocalDateTime.now());
            registration.setUpdatedAt(LocalDateTime.now());

            billingRepositoryPort.save(billing);
            registrationRepositoryPort.save(registration);
            
            log.info("Billing {} and Registration {} moved to PROCESSING_REFUND", billing.getId(), registration.getId());

        } catch (Exception e) {
            log.warn("Error refunding billing {}, will retry later. Reason: {}", billing.getId(), e.getMessage());
        }
    }
}
