package br.com.maranatha.adapter.in.web.billing;

import br.com.maranatha.adapter.in.web.billing.dto.BillingViewResponse;
import br.com.maranatha.adapter.in.web.billing.dto.CreateBillingRequest;
import br.com.maranatha.adapter.in.web.billing.dto.PixViewResponse;
import br.com.maranatha.application.port.in.billing.CreateBillingCommand;
import br.com.maranatha.application.port.out.external.billing.dto.PixData;
import br.com.maranatha.domain.model.Billing;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface BillingWebMapper {

    @Mapping(target = "requesterId", source = "requesterId")
    CreateBillingCommand toCommand(CreateBillingRequest request, UUID requesterId);

    BillingViewResponse toResponse(Billing domain);

    PixViewResponse toPixResponse(PixData pixData);
}
