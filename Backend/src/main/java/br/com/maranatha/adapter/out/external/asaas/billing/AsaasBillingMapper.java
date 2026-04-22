package br.com.maranatha.adapter.out.external.asaas.billing;

import br.com.maranatha.adapter.out.external.asaas.billing.dto.CreateAsaasBillingRequest;
import br.com.maranatha.domain.model.Billing;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AsaasBillingMapper {

    @Mapping(target = "value", source = "billing.amount")
    @Mapping(target = "asaasCustomerId", source = "asaasCustomerId")
    @Mapping(target = "dueDate", source = "billing.dueDate")
    @Mapping(target = "billingMethod", source = "billing.billingMethod")
    CreateAsaasBillingRequest toRequest(Billing billing, String asaasCustomerId);
}
