package br.com.maranatha.application.impl.culto;

import br.com.maranatha.application.port.in.culto.SearchCultosQuery;
import br.com.maranatha.application.port.in.culto.SearchCultosUseCase;
import br.com.maranatha.application.port.out.persistence.CultoRepositoryPort;
import br.com.maranatha.domain.model.Culto;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

public class SearchCultosImpl implements SearchCultosUseCase {

    private final CultoRepositoryPort cultoRepositoryPort;

    public SearchCultosImpl(CultoRepositoryPort cultoRepositoryPort) {
        this.cultoRepositoryPort = cultoRepositoryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Culto> execute(SearchCultosQuery query) {
        return cultoRepositoryPort.search(
                query.searchTerm(),
                query.page(),
                query.size()
        );
    }
}
