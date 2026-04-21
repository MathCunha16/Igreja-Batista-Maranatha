package br.com.maranatha.adapter.out.external.asaas.customer;

import br.com.maranatha.adapter.out.external.asaas.customer.dto.AsaasCustomerResponse;
import br.com.maranatha.application.port.out.external.billing.CustomerPort;
import br.com.maranatha.domain.model.User;
import org.springframework.stereotype.Component;

@Component
public class AsaasCustomerAdapter implements CustomerPort {

    private final AsaasCustomerClient asaasCustomerClient;
    private final AsaasCustomerMapper mapper;

    public AsaasCustomerAdapter(AsaasCustomerClient asaasCustomerClient, AsaasCustomerMapper mapper) {
        this.asaasCustomerClient = asaasCustomerClient;
        this.mapper = mapper;
    }

    @Override
    public String createCustomer(User user) {
        AsaasCustomerResponse response = asaasCustomerClient.createCustomer(mapper.toRequest(user));
        return response.asaasCustomerId();
    }

    @Override
    public void deleteCustomer(String asaasCustomerId) {
        asaasCustomerClient.deleteCustomer(asaasCustomerId);
    }
}
