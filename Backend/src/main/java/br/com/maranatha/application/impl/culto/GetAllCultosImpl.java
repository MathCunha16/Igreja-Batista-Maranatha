package br.com.maranatha.application.impl.culto;

import br.com.maranatha.application.port.in.culto.GetAllCultosUseCase;
import br.com.maranatha.application.port.out.persistence.CultoRepositoryPort;
import br.com.maranatha.domain.model.Culto;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

public class GetAllCultosImpl implements GetAllCultosUseCase {

    private final CultoRepositoryPort cultoRepositoryPort;

    public GetAllCultosImpl(CultoRepositoryPort cultoRepositoryPort) {
        this.cultoRepositoryPort = cultoRepositoryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Culto> execute(int page, int size) {
        return cultoRepositoryPort.findAll(page, size);
    }
}
