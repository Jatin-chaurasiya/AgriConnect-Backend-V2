package Agri.AgriConnect.Repository;

import Agri.AgriConnect.Entity.tbl_profiles;
import Agri.AgriConnect.Entity.tbl_provider_details;
import Agri.AgriConnect.Enum.VerificationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProviderDetailsRepository
        extends JpaRepository<tbl_provider_details, Long> {

    Optional<tbl_provider_details> findByProfile(tbl_profiles profile);

    void deleteByProfile(tbl_profiles profile);

    @Query("""
            SELECT p
            FROM tbl_provider_details p
            JOIN p.profile u
            WHERE (:verified IS NULL OR p.verified = :verified)
            AND (:verificationStatus IS NULL
                 OR p.verificationStatus = :verificationStatus
                 OR (p.verificationStatus IS NULL AND (
                     (:verificationStatus = Agri.AgriConnect.Enum.VerificationStatus.VERIFIED AND p.verified = true)
                     OR (:verificationStatus = Agri.AgriConnect.Enum.VerificationStatus.PENDING AND (p.verified = false OR p.verified IS NULL))
                 )))
            AND (:active IS NULL
                 OR (:active = true AND (u.active = true OR u.active IS NULL))
                 OR (:active = false AND u.active = false))
            AND (:keyword IS NULL OR :keyword = ''
                 OR LOWER(p.businessName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                 OR LOWER(p.phone) LIKE LOWER(CONCAT('%', :keyword, '%'))
                 OR LOWER(p.address) LIKE LOWER(CONCAT('%', :keyword, '%'))
                 OR LOWER(u.username) LIKE LOWER(CONCAT('%', :keyword, '%'))
                 OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Page<tbl_provider_details> searchProviders(
            @Param("keyword") String keyword,
            @Param("verified") Boolean verified,
            @Param("verificationStatus") VerificationStatus verificationStatus,
            @Param("active") Boolean active,
            Pageable pageable
    );
}
