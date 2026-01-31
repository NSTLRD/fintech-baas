package com.starenterprisesolutions.fintechplatform.user.dtos;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssignRolesRequestDto {

    @NotEmpty(message = "At least one role is required")
    private List<String> roles;
}
