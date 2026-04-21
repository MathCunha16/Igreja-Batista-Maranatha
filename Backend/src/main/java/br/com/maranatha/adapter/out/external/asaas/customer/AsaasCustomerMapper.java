package br.com.maranatha.adapter.out.external.asaas.customer;

import br.com.maranatha.adapter.out.external.asaas.customer.dto.CreateAsaasCustomerRequest;
import br.com.maranatha.domain.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AsaasCustomerMapper {

    @Mapping(target = "name", source = "fullName")
    CreateAsaasCustomerRequest toRequest(User user);
}
