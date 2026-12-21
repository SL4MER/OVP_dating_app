package com.dating.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.Set;

/** Всё, что пользователь может изменить в своём профиле, плюс назначение ролей, доступное только администраторам. */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class AdminUserUpdateRequest extends UserUpdateRequest {
    /** Новый набор ролей пользователя (например, {@code ROLE_USER}); если {@code null}, роли не меняются. */
    private Set<String> roles;
}
