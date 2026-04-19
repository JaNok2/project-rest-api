package com.project.auth;

import com.project.user.User;
import com.project.user.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
// service that loads users from DB for Spring Security + password encoder config
public class SecurityUsers implements UserDetailsService {
    private final UserRepository repo;
    public SecurityUsers(UserRepository r){ this.repo = r; }
    @Override public UserDetails loadUserByUsername(String loginOrEmail) {
        User u = repo.findByLoginOrEmail(loginOrEmail)
                .orElseThrow(() -> new UsernameNotFoundException("not found"));
        var auth = new SimpleGrantedAuthority("ROLE_" + u.getRole().name());
        return new org.springframework.security.core.userdetails.User(
                u.getLogin(), u.getPasswordHash(), List.of(auth));
    }
}

@Configuration
class PasswordCfg {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(11);
    }
}
