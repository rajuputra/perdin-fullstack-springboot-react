package com.dermawan.Perdin.dto;

import com.dermawan.Perdin.entity.Role;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RoleUpdateRequest {

    @NotNull(message = "Role tidak boleh kosong")
    private Role role;
}
