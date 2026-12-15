package Agri.AgriConnect.Entity;

import Agri.AgriConnect.Enum.VerificationStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "tbl_provider_details")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class tbl_provider_details {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profile_id", nullable = false, unique = true)
    private tbl_profiles profile;

    @Column(nullable = false)
    private String businessName;

    @Column(nullable = false)
    private String phone;

    @Column(nullable = false)
    private String address;

    @Builder.Default
    @Column(nullable = false)
    private Boolean verified = false;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status")
    private VerificationStatus verificationStatus = VerificationStatus.PENDING;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @Column(name = "deactivation_reason", length = 500)
    private String deactivationReason;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    @Column(name = "deactivated_at")
    private LocalDateTime deactivatedAt;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public VerificationStatus getEffectiveVerificationStatus() {
        if (this.verificationStatus != null) {
            return this.verificationStatus;
        }
        return Boolean.TRUE.equals(this.verified)
                ? VerificationStatus.VERIFIED
                : VerificationStatus.PENDING;
    }
}
