package com.cordatrade.platform.security;

import com.cordatrade.platform.entity.PlatformUser;
import com.cordatrade.platform.repository.PlatformUserRepository;
import java.util.Collection;
import java.util.stream.Collectors;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final PlatformUserRepository userRepository;

    public CustomUserDetailsService(PlatformUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        PlatformUser user = userRepository.findByEmail(username)
            .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        return new org.springframework.security.core.userdetails.User(
            user.getEmail(),
            user.getPasswordHash(),
            user.isActive(),
            true,
            true,
            true,
            mapAuthorities(user)
        );
    }

    private Collection<? extends GrantedAuthority> mapAuthorities(PlatformUser user) {
        return user.getPermissions().stream()
            .map(permission -> new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
            .collect(Collectors.toSet());
    }
}
