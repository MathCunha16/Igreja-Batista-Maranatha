package br.com.maranatha.application.port.in.ministry;

import org.springframework.data.domain.Page;

import java.util.UUID;

public interface GetAllMembersUseCase {
    Page<MinistryMemberOutput> execute(UUID ministryId, int page, int size);
}
