package com.starenterprisesolutions.fintechplatform.user.queries;

import com.starenterprisesolutions.fintechplatform.shared.exception.ResourceNotFoundException;
import com.starenterprisesolutions.fintechplatform.user.domain.User;
import com.starenterprisesolutions.fintechplatform.user.domain.UserRepository;
import com.starenterprisesolutions.fintechplatform.user.dtos.UserResponseDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class GetUserQueryHandler {

    private final UserRepository userRepository;
    
    @Transactional(readOnly = true)
    public UserResponseDto handle(GetUserQuery query) {
        log.debug("Fetching user: {}", query.getUserId());
        
        User user;
        if (query.getKeycloakId() != null) {
            user = userRepository.findByKeycloakId(query.getKeycloakId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        } else {
            user = userRepository.findById(query.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        }
        
        return UserResponseDto.builder()
            .id(user.getId().toString())
            .email(user.getEmail())
            .firstName(user.getFirstName())
            .lastName(user.getLastName())
            .country(user.getCountry())
            .kycStatus(user.getKycStatus())
            .active(user.getActive())
            .kycCompletedAt(user.getKycCompletedAt())
            .createdAt(user.getCreatedAt())
            .build();
    }
}