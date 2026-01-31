package com.starenterprisesolutions.fintechplatform.user.queries;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GetUserQuery {
    private String userId;
    private String keycloakId;
}