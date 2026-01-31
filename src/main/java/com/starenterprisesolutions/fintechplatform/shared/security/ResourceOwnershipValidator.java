package com.starenterprisesolutions.fintechplatform.shared.security;

import com.starenterprisesolutions.fintechplatform.shared.exception.UnauthorizedAccessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class ResourceOwnershipValidator {

    public void validateOwnership(String authenticatedUserId, String resourceUserId, String resourceType) {
        if (!authenticatedUserId.equals(resourceUserId)) {
            log.warn("Unauthorized access attempt: user {} tried to access {} belonging to user {}", 
                authenticatedUserId, resourceType, resourceUserId);
            throw new UnauthorizedAccessException(
                String.format("You do not have permission to access this %s", resourceType)
            );
        }
    }
}