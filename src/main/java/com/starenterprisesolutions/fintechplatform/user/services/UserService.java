package com.starenterprisesolutions.fintechplatform.user.services;

import com.starenterprisesolutions.fintechplatform.user.commands.CreateUserCommand;
import com.starenterprisesolutions.fintechplatform.user.commands.CreateUserCommandHandler;
import com.starenterprisesolutions.fintechplatform.user.domain.User;
import com.starenterprisesolutions.fintechplatform.user.domain.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final CreateUserCommandHandler createUserCommandHandler;

    public String createUser(CreateUserCommand command) {
        return createUserCommandHandler.handle(command);
    }

    public Optional<User> findByKeycloakId(String keycloakId) {
        return userRepository.findByKeycloakId(keycloakId);
    }

    public Optional<User> findById(String id) {
        return userRepository.findById(id);
    }

    public Optional<User> findById(UUID id) {
        return userRepository.findById(id.toString());
    }

    public boolean isCurrentUser(UUID userId, Authentication authentication) {
        if (authentication == null || authentication.getPrincipal() == null) {
            return false;
        }

        Jwt jwt = (Jwt) authentication.getPrincipal();
        String keycloakId = jwt.getSubject();

        Optional<User> user = findById(userId);
        return user.isPresent() && user.get().getKeycloakId().equals(keycloakId);
    }
}