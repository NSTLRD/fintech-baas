package com.starenterprisesolutions.fintechplatform.shared.security;

import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.ws.rs.core.Response;
import java.util.Collections;
import java.util.List;

@Service
@Slf4j
public class KeycloakAdminService {

    @Value("${keycloak.server-url}")
    private String serverUrl;

    @Value("${keycloak.realm}")
    private String realm;

    @Value("${keycloak.admin.username}")
    private String adminUsername;

    @Value("${keycloak.admin.password}")
    private String adminPassword;

    @Value("${keycloak.admin.client-id}")
    private String adminClientId;

    private Keycloak keycloak;

    @PostConstruct
    public void init() {
        log.info("Initializing Keycloak Admin Client for realm: {}", realm);
        this.keycloak = KeycloakBuilder.builder()
                .serverUrl(serverUrl)
                .realm("master") // Use master realm for admin operations
                .username(adminUsername)
                .password(adminPassword)
                .clientId(adminClientId)
                .build();
    }

    /**
     * Create a new user in Keycloak
     */
    public String createUser(String email, String password, String firstName, String lastName) {
        log.info("Creating user in Keycloak: {}", email);

        RealmResource realmResource = keycloak.realm(realm);
        UsersResource usersResource = realmResource.users();

        // Create user representation
        UserRepresentation user = new UserRepresentation();
        user.setEnabled(true);
        user.setUsername(email);
        user.setEmail(email);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmailVerified(true);

        // Create user
        Response response = usersResource.create(user);

        if (response.getStatus() == 201) {
            String userId = extractUserIdFromLocation(response.getLocation().getPath());
            log.info("User created successfully in Keycloak with ID: {}", userId);

            // Set password
            setUserPassword(userId, password);

            // Assign default USER role
            assignRoleToUser(userId, "USER");

            response.close();
            return userId;
        } else {
            String errorMessage = response.readEntity(String.class);
            response.close();
            log.error("Failed to create user in Keycloak. Status: {}, Error: {}", response.getStatus(), errorMessage);
            throw new RuntimeException("Failed to create user in Keycloak: " + errorMessage);
        }
    }

    /**
     * Set user password
     */
    private void setUserPassword(String userId, String password) {
        RealmResource realmResource = keycloak.realm(realm);
        UserResource userResource = realmResource.users().get(userId);

        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(password);
        credential.setTemporary(false);

        userResource.resetPassword(credential);
        log.info("Password set for user: {}", userId);
    }

    /**
     * Assign role to user
     */
    public void assignRoleToUser(String userId, String roleName) {
        log.info("Assigning role {} to user {}", roleName, userId);

        RealmResource realmResource = keycloak.realm(realm);
        UserResource userResource = realmResource.users().get(userId);

        // Get role
        RoleRepresentation role = realmResource.roles().get(roleName).toRepresentation();

        // Assign role to user
        userResource.roles().realmLevel().add(Collections.singletonList(role));

        log.info("Role {} assigned successfully to user {}", roleName, userId);
    }

    /**
     * Remove role from user
     */
    public void removeRoleFromUser(String userId, String roleName) {
        log.info("Removing role {} from user {}", roleName, userId);

        RealmResource realmResource = keycloak.realm(realm);
        UserResource userResource = realmResource.users().get(userId);

        // Get role
        RoleRepresentation role = realmResource.roles().get(roleName).toRepresentation();

        // Remove role from user
        userResource.roles().realmLevel().remove(Collections.singletonList(role));

        log.info("Role {} removed successfully from user {}", roleName, userId);
    }

    /**
     * Get user roles
     */
    public List<String> getUserRoles(String userId) {
        RealmResource realmResource = keycloak.realm(realm);
        UserResource userResource = realmResource.users().get(userId);

        return userResource.roles().realmLevel().listAll().stream()
                .map(RoleRepresentation::getName)
                .toList();
    }

    /**
     * Delete user from Keycloak
     */
    public void deleteUser(String userId) {
        log.info("Deleting user from Keycloak: {}", userId);

        RealmResource realmResource = keycloak.realm(realm);
        Response response = realmResource.users().delete(userId);

        if (response.getStatus() == 204) {
            log.info("User deleted successfully from Keycloak");
        } else {
            log.error("Failed to delete user from Keycloak. Status: {}", response.getStatus());
            throw new RuntimeException("Failed to delete user from Keycloak");
        }

        response.close();
    }

    /**
     * Check if user exists in Keycloak by email
     */
    public boolean userExistsByEmail(String email) {
        RealmResource realmResource = keycloak.realm(realm);
        UsersResource usersResource = realmResource.users();

        List<UserRepresentation> users = usersResource.search(email, true);
        return !users.isEmpty();
    }

    /**
     * Extract user ID from Location header
     */
    private String extractUserIdFromLocation(String locationPath) {
        // Location path format: .../users/{userId}
        String[] parts = locationPath.split("/");
        return parts[parts.length - 1];
    }

    /**
     * Create a realm role if it doesn't exist
     */
    public void createRealmRole(String roleName, String description) {
        log.info("Creating realm role: {}", roleName);

        RealmResource realmResource = keycloak.realm(realm);

        try {
            // Check if role already exists
            realmResource.roles().get(roleName).toRepresentation();
            log.info("Role {} already exists", roleName);
        } catch (Exception e) {
            // Role doesn't exist, create it
            RoleRepresentation role = new RoleRepresentation();
            role.setName(roleName);
            role.setDescription(description);

            realmResource.roles().create(role);
            log.info("Role {} created successfully", roleName);
        }
    }
}
