package com.starenterprisesolutions.fintechplatform.user.api;

import com.starenterprisesolutions.fintechplatform.shared.security.KeycloakAdminService;
import com.starenterprisesolutions.fintechplatform.user.commands.CreateUserCommand;
import com.starenterprisesolutions.fintechplatform.user.domain.User;
import com.starenterprisesolutions.fintechplatform.user.dtos.AssignRolesRequestDto;
import com.starenterprisesolutions.fintechplatform.user.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "User", description = "User Management")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;
    private final KeycloakAdminService keycloakAdminService;

    @PostMapping
    @Operation(summary = "Create a new user", description = "Creates a new user in both Keycloak and the database. The user is assigned the USER role by default.")
    public ResponseEntity<String> createUser(@Valid @RequestBody CreateUserCommand command) {
        String userId = userService.createUser(command);
        return ResponseEntity.ok(userId);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get current user profile")
    public ResponseEntity<User> getCurrentUser(@AuthenticationPrincipal Jwt jwt) {
        String keycloakId = jwt.getSubject();
        return userService.findByKeycloakId(keycloakId)
                .map(user -> ResponseEntity.ok(user))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{userId}/roles")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Assign roles to user", description = "Assigns one or more roles to a user in Keycloak. Available roles: USER, ADMIN")
    public ResponseEntity<String> assignRoles(
            @PathVariable UUID userId,
            @Valid @RequestBody AssignRolesRequestDto request) {

        User user = userService.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        for (String role : request.getRoles()) {
            keycloakAdminService.assignRoleToUser(user.getKeycloakId(), role);
        }

        return ResponseEntity.ok("Roles assigned successfully");
    }

    @DeleteMapping("/{userId}/roles/{roleName}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Remove role from user", description = "Removes a specific role from a user in Keycloak")
    public ResponseEntity<String> removeRole(
            @PathVariable UUID userId,
            @PathVariable String roleName) {

        User user = userService.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        keycloakAdminService.removeRoleFromUser(user.getKeycloakId(), roleName);

        return ResponseEntity.ok("Role removed successfully");
    }

    @GetMapping("/{userId}/roles")
    @PreAuthorize("hasRole('ADMIN') or @userService.isCurrentUser(#userId, authentication)")
    @Operation(summary = "Get user roles", description = "Retrieves all roles assigned to a user in Keycloak")
    public ResponseEntity<List<String>> getUserRoles(@PathVariable UUID userId) {
        User user = userService.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<String> roles = keycloakAdminService.getUserRoles(user.getKeycloakId());

        return ResponseEntity.ok(roles);
    }

    @PostMapping("/roles")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a new realm role", description = "Creates a new role in the Keycloak realm if it doesn't already exist")
    public ResponseEntity<String> createRole(
            @RequestParam String roleName,
            @RequestParam(required = false) String description) {

        keycloakAdminService.createRealmRole(roleName, description);

        return ResponseEntity.ok("Role created successfully");
    }
}