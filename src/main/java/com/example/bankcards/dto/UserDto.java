package com.example.bankcards.dto;

import lombok.*;

import javax.management.relation.Role;
import java.util.Set;

@Data
@Builder
public class UserDto {
    private Long id;
    private String username;
    private Set<Role> roles;
}
