package com.oms.auth.security.model;



import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AppUser {
    private String username;
    private String password;  // stored as BCrypt hash
    private Role role;
}