package com.dating.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.Set;

/** Everything a user can edit about themselves, plus the role assignment only admins may change. */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class AdminUserUpdateRequest extends UserUpdateRequest {
    private Set<String> roles;
}
