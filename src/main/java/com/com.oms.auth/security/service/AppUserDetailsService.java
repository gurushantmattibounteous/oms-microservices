package com.oms.auth.security.service;

import com.oms.auth.security.model.AppUser;
import com.oms.auth.security.model.Role;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class AppUserDetailsService implements UserDetailsService {

    // Three hardcoded users - in production this would come from a database
    // Passwords are stored as BCrypt hashes, never plain text
    private static final Map<String, AppUser> USERS = Map.of(
            "admin",  new AppUser("admin",
                    new BCryptPasswordEncoder().encode("admin123"), Role.ADMIN),
            "trader", new AppUser("trader",
                    new BCryptPasswordEncoder().encode("trader123"), Role.TRADER),
            "viewer", new AppUser("viewer",
                    new BCryptPasswordEncoder().encode("viewer123"), Role.VIEWER)
    );

    // Spring Security calls this automatically during login
    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        AppUser user = USERS.get(username);
        if (user == null) {
            throw new UsernameNotFoundException("User not found: " + username);
        }

        return User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .authorities(List.of(
                        new SimpleGrantedAuthority("ROLE_" + user.getRole().name())))
                .build();
    }

    // Used by AuthController to get the AppUser after login succeeds
    public AppUser findUser(String username) {
        AppUser user = USERS.get(username);
        if (user == null) {
            throw new UsernameNotFoundException("User not found: " + username);
        }
        return user;
    }
}
