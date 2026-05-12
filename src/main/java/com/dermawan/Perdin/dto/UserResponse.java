package com.dermawan.Perdin.dto;

import com.dermawan.Perdin.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserResponse {
    private Long id;
    private String username;
    private Role role;

}
