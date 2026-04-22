package br.com.maranatha.adapter.out.external.asaas.pix;

import br.com.maranatha.adapter.out.external.asaas.pix.dto.AsaasPixResponse;
import br.com.maranatha.application.port.out.external.billing.dto.PixData;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AsaasPixMapper {
    PixData toPixData(AsaasPixResponse response);
}
