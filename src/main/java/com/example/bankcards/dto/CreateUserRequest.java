package com.example.bankcards.dto;

import lombok.*;

import javax.management.relation.Role;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateUserRequest {
    private String username;
    private String password;
    private Set<Role> roles;
}
