package br.com.maranatha.application.port.out.external.billing;

import br.com.maranatha.domain.model.User;

public interface CustomerPort {
    String createCustomer(User user);

    void deleteCustomer(String asaasCustomerId);
}
