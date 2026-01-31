package com.starenterprisesolutions.fintechplatform.user.commands;

import com.starenterprisesolutions.fintechplatform.shared.exception.BusinessException;
import com.starenterprisesolutions.fintechplatform.shared.security.KeycloakAdminService;
import com.starenterprisesolutions.fintechplatform.user.domain.User;
import com.starenterprisesolutions.fintechplatform.user.domain.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class CreateUserCommandHandler {

    private final UserRepository userRepository;
    private final KeycloakAdminService keycloakAdminService;

    @Transactional
    public String handle(CreateUserCommand command) {
        log.info("Creating user with email: {}", command.getEmail());

        // Validate user doesn't already exist in DB
        if (userRepository.existsByEmail(command.getEmail())) {
            throw new BusinessException("User with email already exists: " + command.getEmail());
        }

        // Check if user exists in Keycloak
        if (keycloakAdminService.userExistsByEmail(command.getEmail())) {
            throw new BusinessException("User already exists in Keycloak: " + command.getEmail());
        }

        // Create user in Keycloak first
        String keycloakId;
        try {
            keycloakId = keycloakAdminService.createUser(
                    command.getEmail(),
                    command.getPassword(),
                    command.getFirstName(),
                    command.getLastName());
        } catch (Exception e) {
            log.error("Failed to create user in Keycloak", e);
            throw new BusinessException("Failed to create user in Keycloak: " + e.getMessage());
        }

        // Create user in database with Keycloak ID as primary key
        User user = User.builder()
                .id(UUID.fromString(keycloakId)) // Use Keycloak ID as primary key
                .email(command.getEmail())
                .keycloakId(keycloakId)
                .firstName(command.getFirstName())
                .lastName(command.getLastName())
                .country(command.getCountry())
                .ssn(command.getSsn())
                .kycStatus(command.getKycStatus())
                .active(true)
                .build();

        try {
            user = userRepository.save(user);
            log.info("User created successfully with ID: {} and Keycloak ID: {}", user.getId(), keycloakId);
            return user.getId().toString();
        } catch (Exception e) {
            // Rollback: delete user from Keycloak if database save fails
            log.error("Failed to save user in database, rolling back Keycloak user", e);
            try {
                keycloakAdminService.deleteUser(keycloakId);
            } catch (Exception ex) {
                log.error("Failed to rollback Keycloak user", ex);
            }
            throw new BusinessException("Failed to create user: " + e.getMessage());
        }
    }
}
