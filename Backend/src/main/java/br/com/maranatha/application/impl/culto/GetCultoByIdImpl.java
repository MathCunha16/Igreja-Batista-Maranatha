package br.com.maranatha.application.impl.culto;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.culto.GetCultoByIdUseCase;
import br.com.maranatha.application.port.out.persistence.CultoRepositoryPort;
import br.com.maranatha.domain.model.Culto;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class GetCultoByIdImpl implements GetCultoByIdUseCase {

    private final CultoRepositoryPort cultoRepositoryPort;

    public GetCultoByIdImpl(CultoRepositoryPort cultoRepositoryPort) {
        this.cultoRepositoryPort = cultoRepositoryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public Culto execute(UUID id) {
        return cultoRepositoryPort.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Culto", id));
    }
}
