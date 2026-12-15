package Agri.AgriConnect.Entity;

import Agri.AgriConnect.Enum.Role;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "tbl_profiles")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class tbl_profiles {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String language;

    @Enumerated(EnumType.STRING)
    private Role role;

    @Builder.Default
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "tbl_profile_roles", joinColumns = @JoinColumn(name = "profile_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "role")
    private Set<Role> roles = new HashSet<>();

    @Column(name = "profile_image_url")
    private String profileImageUrl;

    @Builder.Default
    @Column(nullable = false)
    private Boolean active = true;

    @Column(name = "deactivation_reason", length = 500)
    private String deactivationReason;

    @Column(name = "deactivated_at")
    private LocalDateTime deactivatedAt;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public boolean isAccountActive() {
        return active == null || active;
    }

    public Set<Role> getEffectiveRoles() {
        Set<Role> effective = EnumSet.noneOf(Role.class);
        if (this.role != null) {
            effective.add(this.role);
        }
        if (this.roles != null) {
            effective.addAll(this.roles);
        }
        return effective;
    }

    public boolean hasRole(Role targetRole) {
        return targetRole != null && getEffectiveRoles().contains(targetRole);
    }

    public void addRole(Role newRole) {
        if (newRole == null) {
            return;
        }
        if (this.roles == null) {
            this.roles = new HashSet<>();
        }
        if (this.role != null) {
            this.roles.add(this.role);
        }
        this.roles.add(newRole);
        if (this.role == null) {
            this.role = newRole;
        }
    }
}
