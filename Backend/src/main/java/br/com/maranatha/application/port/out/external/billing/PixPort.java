package br.com.maranatha.application.port.out.external.billing;

import br.com.maranatha.application.port.out.external.billing.dto.PixData;

public interface PixPort {
    PixData getPixBilling(String externalServiceTransactionId);
}
