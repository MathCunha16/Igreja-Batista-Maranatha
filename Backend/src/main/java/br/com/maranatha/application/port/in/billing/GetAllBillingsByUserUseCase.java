package br.com.maranatha.application.port.in.billing;

import br.com.maranatha.domain.model.Billing;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface GetAllBillingsByUserUseCase {
    Page<Billing> execute (UUID requesterId, int page, int size);
}
