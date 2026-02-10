package br.com.maranatha.application.impl.ministry;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.ministry.DeleteMinistryCommand;
import br.com.maranatha.application.port.in.ministry.DeleteMinistryUseCase;
import br.com.maranatha.application.port.out.persistence.MinistryRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.domain.model.Ministry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

public class DeleteMinistryImpl implements DeleteMinistryUseCase {

    private final MinistryRepositoryPort ministryRepositoryPort;
    private final FileStoragePort fileStoragePort;

    private final Logger logger = LoggerFactory.getLogger(DeleteMinistryImpl.class);

    public DeleteMinistryImpl(MinistryRepositoryPort ministryRepositoryPort, FileStoragePort fileStoragePort) {
        this.ministryRepositoryPort = ministryRepositoryPort;
        this.fileStoragePort = fileStoragePort;
    }

    @Override
    @Transactional
    public void execute(DeleteMinistryCommand command) {
        Ministry ministry = ministryRepositoryPort.findById(command.ministryId())
                .orElseThrow(() -> new ResourceNotFoundException("Ministry", command.ministryId()));

        String imageKey = ministry.getImageKey();
        if (imageKey != null && !imageKey.isBlank()) {
            try {
                fileStoragePort.delete(imageKey);
            } catch (Exception e) {
                logger.error("Error deleting old photo {}", imageKey, e);
            }
        }

        ministryRepositoryPort.deleteById(command.ministryId());

    }
}
