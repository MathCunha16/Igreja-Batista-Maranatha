package br.com.maranatha.application.port.out.external.billing;

import br.com.maranatha.domain.model.Billing;

public interface BillingPort {
   String createBilling(Billing billing, String asaasCustomerId);

   void refundBilling(String externalServiceTransactionId);

   void deleteBilling(String externalServiceTransactionId);
}
