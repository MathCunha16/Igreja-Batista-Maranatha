package br.com.maranatha.adapter.out.external.asaas.pix;

import br.com.maranatha.application.port.out.external.billing.PixPort;
import br.com.maranatha.application.port.out.external.billing.dto.PixData;
import org.springframework.stereotype.Component;

@Component
public class AsaasPixAdapter implements PixPort {

    private final AsaasPixClient asaasPixClient;
    private final AsaasPixMapper mapper;

    public AsaasPixAdapter(AsaasPixClient asaasPixClient, AsaasPixMapper mapper) {
        this.asaasPixClient = asaasPixClient;
        this.mapper = mapper;
    }

    @Override
    public PixData getPixBilling(String externalServiceTransactionId) {
        return mapper.toPixData(asaasPixClient.getPixData(externalServiceTransactionId));
    }
}
