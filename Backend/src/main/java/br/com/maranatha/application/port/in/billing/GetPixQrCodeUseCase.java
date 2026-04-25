package br.com.maranatha.application.port.in.billing;

import br.com.maranatha.application.port.out.external.billing.dto.PixData;

import java.util.UUID;

public interface GetPixQrCodeUseCase {
    PixData execute(UUID billingId, UUID requesterId);
}
