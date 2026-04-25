package br.com.maranatha.adapter.out.external.asaas.billing;

import br.com.maranatha.adapter.out.external.asaas.billing.dto.AsaasBillingResponse;
import br.com.maranatha.application.port.out.external.billing.BillingPort;
import br.com.maranatha.domain.model.Billing;
import org.springframework.stereotype.Component;

@Component
public class AsaasBillingAdapter implements BillingPort {

    private final AsaasBillingClient asaasBillingClient;
    private final AsaasBillingMapper mapper;

    public AsaasBillingAdapter(AsaasBillingClient asaasBillingClient, AsaasBillingMapper mapper) {
        this.asaasBillingClient = asaasBillingClient;
        this.mapper = mapper;
    }

    @Override
    public String createBilling(Billing billing, String asaasCustomerId) {
        AsaasBillingResponse response = asaasBillingClient.createBilling(mapper.toRequest(billing, asaasCustomerId));
        return response.externalTransactionId();
    }

    @Override
    public void refundBilling(String externalServiceTransactionId) {
        asaasBillingClient.refundBilling(externalServiceTransactionId);
    }

    @Override
    public void deleteBilling(String externalServiceTransactionId) {
        asaasBillingClient.cancelBilling(externalServiceTransactionId);
    }
}
