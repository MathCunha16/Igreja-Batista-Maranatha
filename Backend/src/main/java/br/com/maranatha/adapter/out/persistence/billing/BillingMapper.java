package br.com.maranatha.adapter.out.persistence.billing;

import br.com.maranatha.domain.model.Billing;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BillingMapper {

    @Mapping(target = "registration.id", source = "registrationId")
    BillingEntity toEntity(Billing billing);

    @Mapping(target = "registrationId", source = "registration.id")
    Billing toDomain(BillingEntity billingEntity);
}
