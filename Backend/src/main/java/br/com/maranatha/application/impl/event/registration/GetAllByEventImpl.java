package br.com.maranatha.application.impl.event.registration;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.event.registration.GetAllByEventUseCase;
import br.com.maranatha.application.port.in.event.registration.RegistrationWithUserDetails;
import br.com.maranatha.application.port.out.persistence.BillingRepositoryPort;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.application.port.out.persistence.RegistrationRepositoryPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.domain.model.Billing;
import br.com.maranatha.domain.model.Registration;
import br.com.maranatha.domain.model.User;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

public class GetAllByEventImpl implements GetAllByEventUseCase {

    private final RegistrationRepositoryPort registrationRepositoryPort;
    private final EventRepositoryPort eventRepositoryPort;
    private final UserRepositoryPort userRepositoryPort;
    private final BillingRepositoryPort billingRepositoryPort;
    private final FileStorageUtil fileStorageUtil;

    public GetAllByEventImpl(RegistrationRepositoryPort registrationRepositoryPort, EventRepositoryPort eventRepositoryPort, UserRepositoryPort userRepositoryPort, BillingRepositoryPort billingRepositoryPort, FileStorageUtil fileStorageUtil) {
        this.registrationRepositoryPort = registrationRepositoryPort;
        this.eventRepositoryPort = eventRepositoryPort;
        this.userRepositoryPort = userRepositoryPort;
        this.billingRepositoryPort = billingRepositoryPort;
        this.fileStorageUtil = fileStorageUtil;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RegistrationWithUserDetails> execute(UUID eventId, int page, int size) {

        if (!eventRepositoryPort.existsById(eventId)) {
            throw new ResourceNotFoundException("Event", eventId);
        }

        Page<Registration> registrations = registrationRepositoryPort.findAllByEventId(eventId, page, size);

        List<UUID> userIds = registrations
                .stream()
                .map(Registration::getUserId)
                .toList();

        List<User> users = userRepositoryPort.findAllById(userIds);

        Map<UUID, User> usersById = users.stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));

        List<UUID> registrationIds = registrations.stream()
                .map(Registration::getId)
                .toList();

        Map<UUID, UUID> billingIdsByRegistrationId = billingRepositoryPort.findAllByRegistrationIds(registrationIds)
                .stream()
                .collect(Collectors.toMap(Billing::getRegistrationId, Billing::getId));

        return registrations.map(registration -> {
            User user = usersById.get(registration.getUserId());

            if (user == null) {
                throw new ResourceNotFoundException("User", registration.getUserId());
            }

            String profileImageUrl = user.getProfileImageKey() != null
                    ? fileStorageUtil.buildPublicUrl(user.getProfileImageKey())
                    : null;

            UUID billingId = billingIdsByRegistrationId.get(registration.getId());

            return new RegistrationWithUserDetails(
                    registration,
                    user.getFullName(),
                    profileImageUrl,
                    billingId
            );
        });
    }
}