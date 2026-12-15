package Agri.AgriConnect.Service;

import Agri.AgriConnect.Entity.tbl_profiles;
import Agri.AgriConnect.Enum.Role;
import Agri.AgriConnect.Repository.ProfileRepository;
import Agri.AgriConnect.Repository.ProviderDetailsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final ProfileRepository profileRepository;
    private final ProviderDetailsRepository providerDetailsRepository;

    @Override
    public UserDetails loadUserByUsername(String email) {

        tbl_profiles user = profileRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        Set<Role> effectiveRoles = user.getEffectiveRoles();
        if (providerDetailsRepository.findByProfile(user).isPresent()) {
            effectiveRoles.add(Role.PROVIDER);
        }

        String[] roleNames = effectiveRoles.stream()
                .map(Role::name)
                .toArray(String[]::new);

        return org.springframework.security.core.userdetails.User
                .builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .disabled(!user.isAccountActive())
                .roles(roleNames)
                .build();
    }
}
